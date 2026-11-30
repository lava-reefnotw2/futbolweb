package com.sistemas.crud;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FutbolServicioTests {
    private final ClienteCompeticiones cliente = mock(ClienteCompeticiones.class);
    private final PartidoRepositorio repositorio = mock(PartidoRepositorio.class);
    private final FutbolServicio servicio = new FutbolServicio(cliente, repositorio);
    private final Liga liga = new Liga(1, "Liga de prueba", "Perú");
    private final Equipo local = new Equipo(10, "Local", liga);
    private final Equipo visitante = new Equipo(20, "Visitante", liga);

    @BeforeEach
    void preparar() {
        when(cliente.liga(1)).thenReturn(liga);
        when(cliente.equipo(10)).thenReturn(local);
        when(cliente.equipo(20)).thenReturn(visitante);
        when(cliente.equipos(1)).thenReturn(List.of(local, visitante, new Equipo(30, "Sin partidos", liga)));
    }

    private PartidoDTO solicitud(int golesLocal, int golesVisitante) {
        PartidoDTO dto = new PartidoDTO();
        dto.setIdLiga(1); dto.setIdLocal(10); dto.setIdVisitante(20);
        dto.setGolesLocal(golesLocal); dto.setGolesVisitante(golesVisitante);
        return dto;
    }

    @Test
    void guardaIdentificadoresYDevuelveEquiposParaLaWeb() {
        when(repositorio.save(any())).thenAnswer(inv -> {
            Partido p = inv.getArgument(0); p.setId(99); return p;
        });
        PartidoRespuesta respuesta = servicio.guardarpartido(solicitud(2, 1));
        assertEquals(99, respuesta.id());
        assertEquals("Local", respuesta.local().nombre());
        verify(repositorio).save(argThat(p -> p.getLigaId() == 1 && p.getLocalId() == 10 && p.getVisitanteId() == 20));
    }

    @Test
    void rechazaEquiposDeOtraLigaSinGuardar() {
        when(cliente.equipo(20)).thenReturn(new Equipo(20, "Otro", new Liga(2, "Otra liga", "Perú")));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarpartido(solicitud(0, 0)));
        verifyNoInteractions(repositorio);
    }

    @Test
    void rechazaGolesNegativos() {
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarpartido(solicitud(-1, 0)));
        verifyNoInteractions(repositorio, cliente);
    }

    @Test
    void rechazaUnEquipoContraSiMismo() {
        PartidoDTO dto = solicitud(0, 0); dto.setIdVisitante(10);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarpartido(dto));
        verifyNoInteractions(repositorio, cliente);
    }

    @Test
    void clasificacionIncluyeVictoriaEmpateYEquipoSinPartidos() {
        Partido victoria = new Partido();
        victoria.setLocalId(10); victoria.setVisitanteId(20);
        victoria.setGolesLocal(2); victoria.setGolesVisitante(1);
        Partido empate = new Partido();
        empate.setLocalId(20); empate.setVisitanteId(10);
        empate.setGolesLocal(0); empate.setGolesVisitante(0);
        when(repositorio.findByLigaIdOrderByIdDesc(1)).thenReturn(List.of(victoria, empate));
        List<ClasificacionDTO> tabla = servicio.obtenerClasificacionPorLiga(1);
        assertEquals(3, tabla.size());
        assertEquals(10, tabla.get(0).getEquipoId());
        assertEquals(4, tabla.get(0).getPuntos());
        assertEquals(2, tabla.get(0).getPartidosJugados());
        assertEquals(1, tabla.get(0).getDiferenciaGoles());
        assertEquals(1, tabla.get(1).getPuntos());
        assertEquals(0, tabla.get(2).getPartidosJugados());
    }
}
