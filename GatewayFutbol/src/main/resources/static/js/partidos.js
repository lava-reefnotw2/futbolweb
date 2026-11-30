document.addEventListener('DOMContentLoaded', () => {
  const selectLiga = document.getElementById('select-liga');
  const infoLigaPais = document.getElementById('info-liga-pais');
  const selectLocal = document.getElementById('select-local');
  const selectVisitante = document.getElementById('select-visitante');
  const inputGolesLocal = document.getElementById('goles-local');
  const inputGolesVisitante = document.getElementById('goles-visitante');
  const inputFecha = document.getElementById('fecha-partido');
  const formPartido = document.getElementById('form-partido');
  const tablaBody = document.getElementById('tabla-partidos-body');
  const contadorPartidos = document.getElementById('contador-partidos');
  const contenedorAlerta = document.getElementById('contenedor-alerta');
  const tablaClasificacionBody = document.getElementById('tabla-clasificacion-body');
  const badgeLigaClasificacion = document.getElementById('badge-liga-clasificacion');

  // Establecer fecha de hoy por defecto
  const hoy = new Date().toISOString().split('T')[0];
  inputFecha.value = hoy;

  // Obtener ligaId inicial desde URL (ej: partidos.html?ligaId=2)
  const urlParams = new URLSearchParams(window.location.search);
  let ligaActualId = urlParams.get('ligaId') ? parseInt(urlParams.get('ligaId'), 10) : null;
  let ligasDisponibles = [];

  // Función para mostrar alertas amigables
  function mostrarAlerta(mensaje, tipo = 'danger') {
    contenedorAlerta.innerHTML = `
      <div class="alert alert-${tipo}">
        <span>${tipo === 'danger' ? '⚠️' : '✅'}</span>
        <span>${mensaje}</span>
      </div>
    `;
    // Scroll suave hacia la alerta
    contenedorAlerta.scrollIntoView({ behavior: 'smooth', block: 'nearest' });

    if (tipo === 'success') {
      setTimeout(() => {
        contenedorAlerta.innerHTML = '';
      }, 5000);
    }
  }

  function limpiarAlerta() {
    contenedorAlerta.innerHTML = '';
  }

  const API_BASE = ''; // Las consultas pasan por el gateway que sirve esta web.

  // 1. Cargar Ligas
  fetch(`${API_BASE}/api/ligas`)
    .then(res => {
      if (!res.ok) throw new Error('Error al obtener ligas');
      return res.json();
    })
    .then(ligas => {
      ligasDisponibles = ligas;
      if (!ligas || ligas.length === 0) {
        selectLiga.innerHTML = '<option value="" disabled selected>No hay ligas disponibles</option>';
        mostrarAlerta('No se encontraron ligas en la base de datos.', 'danger');
        return;
      }

      selectLiga.innerHTML = ligas.map(liga => 
        `<option value="${liga.id}">${liga.nombre}</option>`
      ).join('');

      // Si no hay parámetro de URL o no coincide, seleccionar la primera
      const existeLiga = ligas.find(l => l.id === ligaActualId);
      if (!existeLiga) {
        ligaActualId = ligas[0].id;
      }

      selectLiga.value = ligaActualId;
      actualizarInfoLiga();
      cargarEquiposYPartidos(ligaActualId);
    })
    .catch(err => {
      console.error(err);
      mostrarAlerta('Error de conexión con el servidor al cargar las ligas.', 'danger');
    });

  // Cambio de liga en el select
  selectLiga.addEventListener('change', (e) => {
    ligaActualId = parseInt(e.target.value, 10);
    // Actualizar URL sin recargar
    const newUrl = `${window.location.pathname}?ligaId=${ligaActualId}`;
    window.history.replaceState({ path: newUrl }, '', newUrl);

    actualizarInfoLiga();
    limpiarAlerta();
    cargarEquiposYPartidos(ligaActualId);
  });

  function actualizarInfoLiga() {
    const liga = ligasDisponibles.find(l => l.id === ligaActualId);
    if (liga) {
      infoLigaPais.textContent = `País: ${liga.pais || 'No especificado'}`;
      if (badgeLigaClasificacion) {
        badgeLigaClasificacion.textContent = liga.nombre;
        badgeLigaClasificacion.title = liga.nombre;
      }
    }
  }

  // 2. Cargar Equipos, Partidos y Clasificación de la Liga
  function cargarEquiposYPartidos(ligaId) {
    cargarEquipos(ligaId);
    cargarPartidos(ligaId);
    cargarClasificacion(ligaId);
  }

  function cargarEquipos(ligaId) {
    selectLocal.innerHTML = '<option value="" disabled selected>Cargando equipos...</option>';
    selectVisitante.innerHTML = '<option value="" disabled selected>Cargando equipos...</option>';

    fetch(`${API_BASE}/api/ligas/${ligaId}/equipos`)
      .then(res => {
        if (!res.ok) throw new Error('Error al cargar equipos de la liga');
        return res.json();
      })
      .then(equipos => {
        if (!equipos || equipos.length === 0) {
          selectLocal.innerHTML = '<option value="" disabled selected>No hay equipos registrados</option>';
          selectVisitante.innerHTML = '<option value="" disabled selected>No hay equipos registrados</option>';
          return;
        }

        const opcionesHtml = `
          <option value="" disabled selected>-- Elige un equipo --</option>
          ${equipos.map(eq => `<option value="${eq.id}">${eq.nombre}</option>`).join('')}
        `;

        selectLocal.innerHTML = opcionesHtml;
        selectVisitante.innerHTML = opcionesHtml;
      })
      .catch(err => {
        console.error(err);
        mostrarAlerta('No se pudieron obtener los equipos de esta liga.', 'danger');
      });
  }

  // 3. Cargar Partidos Guardados
  function cargarPartidos(ligaId) {
    tablaBody.innerHTML = `
      <tr>
        <td colspan="6" class="empty-state">
          <div class="empty-icon">⏳</div>
          <p>Cargando partidos guardados...</p>
        </td>
      </tr>
    `;

    fetch(`${API_BASE}/api/partidos/liga/${ligaId}`)
      .then(res => {
        if (!res.ok) throw new Error('Error al cargar partidos de la liga');
        return res.json();
      })
      .then(partidos => {
        if (!partidos || partidos.length === 0) {
          contadorPartidos.textContent = '0 partidos';
          tablaBody.innerHTML = `
            <tr>
              <td colspan="6" class="empty-state">
                <div class="empty-icon">⚽</div>
                <p>Aún no hay partidos registrados en esta liga.</p>
                <span style="font-size: 0.85rem; color: var(--text-muted);">
                  Completa el formulario superior para registrar el primer resultado.
                </span>
              </td>
            </tr>
          `;
          return;
        }

        contadorPartidos.textContent = `${partidos.length} partido${partidos.length > 1 ? 's' : ''}`;

        tablaBody.innerHTML = partidos.map((p, index) => {
          let resultadoBadge = '';
          const gLocal = p.golesLocal;
          const gVis = p.golesVisitante;

          if (gLocal > gVis) {
            resultadoBadge = `<span style="color: #16a34a; font-weight: 700;">Gana ${p.local ? p.local.nombre : 'Local'}</span>`;
          } else if (gVis > gLocal) {
            resultadoBadge = `<span style="color: #2563eb; font-weight: 700;">Gana ${p.visitante ? p.visitante.nombre : 'Visitante'}</span>`;
          } else {
            resultadoBadge = `<span style="color: #64748b; font-weight: 700;">Empate</span>`;
          }

          const fechaFormateada = p.fecha ? p.fecha : 'S/F';

          return `
            <tr>
              <td style="color: var(--text-muted); font-size: 0.85rem; font-weight: 600;">#${p.id || (index + 1)}</td>
              <td>${fechaFormateada}</td>
              <td class="team-cell">${p.local ? p.local.nombre : 'Local'}</td>
              <td style="text-align: center;">
                <span class="badge-score">${gLocal} - ${gVis}</span>
              </td>
              <td class="team-cell">${p.visitante ? p.visitante.nombre : 'Visitante'}</td>
              <td>${resultadoBadge}</td>
            </tr>
          `;
        }).join('');
      })
      .catch(err => {
        console.error(err);
        tablaBody.innerHTML = `
          <tr>
            <td colspan="6" class="empty-state" style="color: #ef4444;">
              ⚠️ Error al obtener los partidos de la liga.
            </td>
          </tr>
        `;
      });
  }

  // 3.5 Cargar Tabla de Clasificación de la Liga
  function cargarClasificacion(ligaId) {
    if (!tablaClasificacionBody) return;

    tablaClasificacionBody.innerHTML = `
      <tr>
        <td colspan="4" style="text-align: center; padding: 15px; color: #666;">
          Calculando posiciones...
        </td>
      </tr>
    `;

    fetch(`${API_BASE}/api/clasificacion/liga/${ligaId}`)
      .then(res => {
        if (!res.ok) throw new Error('Error al cargar la clasificación desde el servidor');
        return res.json();
      })
      .then(clasificaciones => {
        renderizarClasificacion(clasificaciones);
      })
      .catch(err => {
        console.error('No se pudo consultar la clasificación:', err);
        tablaClasificacionBody.innerHTML = '<tr><td colspan="10">No se pudo cargar la clasificación. Comprueba los servicios.</td></tr>';
      });
  }

  function renderizarClasificacion(lista) {
    if (!tablaClasificacionBody) return;

    if (!lista || lista.length === 0) {
      tablaClasificacionBody.innerHTML = `
        <tr>
          <td colspan="10" style="text-align: center; padding: 15px; color: #666;">
            Aún no hay partidos registrados en esta liga.
          </td>
        </tr>
      `;
      return;
    }

    tablaClasificacionBody.innerHTML = lista.map((item, index) => {
      const pos = item.posicion || (index + 1);
      let badgeClass = 'standings-badge-pos';
      if (pos === 1) badgeClass = 'standings-badge-pos standings-pos-1';
      else if (pos === 2) badgeClass = 'standings-badge-pos standings-pos-2';
      else if (pos === 3) badgeClass = 'standings-badge-pos standings-pos-3';

      const nombre = item.equipoNombre || 'Equipo';
      const pj = item.partidosJugados != null ? item.partidosJugados : 0;
      const pg = item.partidosGanados != null ? item.partidosGanados : 0;
      const pe = item.partidosEmpatados != null ? item.partidosEmpatados : 0;
      const pp = item.partidosPerdidos != null ? item.partidosPerdidos : 0;
      const gf = item.golesFavor != null ? item.golesFavor : 0;
      const gc = item.golesContra != null ? item.golesContra : 0;
      const dg = item.diferenciaGoles != null ? item.diferenciaGoles : (gf - gc);
      const dgClass = dg > 0 ? 'dg-positive' : (dg < 0 ? 'dg-negative' : 'dg-zero');
      const dgSign = dg > 0 ? `+${dg}` : `${dg}`;
      const puntos = item.puntos != null ? item.puntos : (pg * 3 + pe);

      return `
        <tr>
          <td style="text-align: center;">
            <span class="${badgeClass}">${pos}</span>
          </td>
          <td style="font-weight: 600; color: #1e293b; white-space: nowrap;">${nombre}</td>
          <td style="text-align: center; color: #64748b; font-weight: 600;">${pj}</td>
          <td style="text-align: center; color: #16a34a; font-weight: 600;">${pg}</td>
          <td style="text-align: center; color: #d97706; font-weight: 600;">${pe}</td>
          <td style="text-align: center; color: #dc2626; font-weight: 600;">${pp}</td>
          <td style="text-align: center; font-weight: 600;">${gf}</td>
          <td style="text-align: center; color: #64748b; font-weight: 600;">${gc}</td>
          <td style="text-align: center;" class="${dgClass}">${dgSign}</td>
          <td style="text-align: center; font-weight: 800; color: #16a34a; font-size: 1.02rem;">${puntos}</td>
        </tr>
      `;
    }).join('');
  }

  // 4. Validación y Guardado de Partido
  formPartido.addEventListener('submit', (e) => {
    e.preventDefault();
    limpiarAlerta();

    const idLocal = selectLocal.value ? parseInt(selectLocal.value, 10) : null;
    const idVisitante = selectVisitante.value ? parseInt(selectVisitante.value, 10) : null;
    const golesLocalStr = inputGolesLocal.value.trim();
    const golesVisitanteStr = inputGolesVisitante.value.trim();
    const fecha = inputFecha.value;

    // Validación 1: Selección de ambos equipos
    if (!idLocal || !idVisitante) {
      mostrarAlerta('Debes seleccionar tanto el equipo local como el equipo visitante.', 'danger');
      return;
    }

    // Validación 2: local ≠ visitante
    if (idLocal === idVisitante) {
      mostrarAlerta('El equipo local y el equipo visitante deben ser diferentes.', 'danger');
      return;
    }

    // Validación 3: goles enteros >= 0
    const golesLocal = Number(golesLocalStr);
    const golesVisitante = Number(golesVisitanteStr);

    if (!Number.isInteger(golesLocal) || golesLocal < 0) {
      mostrarAlerta('Los goles del equipo local deben ser un número entero mayor o igual a 0.', 'danger');
      inputGolesLocal.focus();
      return;
    }

    if (!Number.isInteger(golesVisitante) || golesVisitante < 0) {
      mostrarAlerta('Los goles del equipo visitante deben ser un número entero mayor o igual a 0.', 'danger');
      inputGolesVisitante.focus();
      return;
    }

    if (!fecha) {
      mostrarAlerta('Debes seleccionar una fecha para el partido.', 'danger');
      return;
    }

    // Construcción del payload
    const partidoPayload = {
      idLiga: ligaActualId,
      idLocal: idLocal,
      idVisitante: idVisitante,
      golesLocal: golesLocal,
      golesVisitante: golesVisitante,
      fecha: fecha
    };

    const btnGuardar = document.getElementById('btn-guardar');
    btnGuardar.disabled = true;
    btnGuardar.textContent = '⏳ Guardando...';

    fetch(`${API_BASE}/api/partidos`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(partidoPayload)
    })
      .then(async (res) => {
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
          const mensajeError = data.mensaje || data.error || 'Error al guardar el partido.';
          throw new Error(mensajeError);
        }
        return data;
      })
      .then(partidoCreado => {
        mostrarAlerta('¡Partido guardado exitosamente!', 'success');
        // Resetear campos de marcador
        inputGolesLocal.value = '0';
        inputGolesVisitante.value = '0';
        // Recargar tabla de partidos y tabla de clasificación
        cargarPartidos(ligaActualId);
        cargarClasificacion(ligaActualId);
      })
      .catch(err => {
        console.error(err);
        mostrarAlerta(err.message, 'danger');
      })
      .finally(() => {
        btnGuardar.disabled = false;
        btnGuardar.textContent = '💾 Guardar Partido';
      });
  });
});
