package com.sistemas.crud;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FutbolServicio {

    private final ClienteCompeticiones competiciones;
    private final PartidoRepositorio partidorepo;

    @Value("${futbol.clasificacion.puntos-victoria:3}")
    private int puntosVictoria = 3;

    @Value("${futbol.clasificacion.puntos-empate:1}")
    private int puntosEmpate = 1;

    public List<PartidoRespuesta> listarpartidosporliga(Integer ligaId) {
        Liga liga = competiciones.liga(ligaId);
        java.util.Map<Integer, Equipo> equipos = new java.util.HashMap<>();
        competiciones.equipos(ligaId).forEach(e -> equipos.put(e.getId(), e));
        return partidorepo.findByLigaIdOrderByIdDesc(ligaId).stream()
                .map(p -> PartidoRespuesta.de(p, equipos.get(p.getLocalId()), equipos.get(p.getVisitanteId()), liga))
                .toList();
    }

    public List<ClasificacionDTO> obtenerClasificacionPorLiga(Integer ligaId) {
        List<Equipo> equipos = competiciones.equipos(ligaId);
        List<Partido> partidos = partidorepo.findByLigaIdOrderByIdDesc(ligaId);

        java.util.Map<Integer, ClasificacionDTO> tabla = new java.util.LinkedHashMap<>();

        for (Equipo eq : equipos) {
            ClasificacionDTO dto = ClasificacionDTO.builder()
                    .equipoId(eq.getId())
                    .equipoNombre(eq.getNombre())
                    .partidosJugados(0)
                    .partidosGanados(0)
                    .partidosEmpatados(0)
                    .partidosPerdidos(0)
                    .golesFavor(0)
                    .golesContra(0)
                    .diferenciaGoles(0)
                    .puntos(0)
                    .build();
            tabla.put(eq.getId(), dto);
        }

        for (Partido p : partidos) {
            if (p.getLocalId() != null && p.getVisitanteId() != null &&
                tabla.containsKey(p.getLocalId()) && tabla.containsKey(p.getVisitanteId())) {

                ClasificacionDTO localDto = tabla.get(p.getLocalId());
                ClasificacionDTO visDto = tabla.get(p.getVisitanteId());

                int gfLocal = p.getGolesLocal() != null ? p.getGolesLocal() : 0;
                int gfVis = p.getGolesVisitante() != null ? p.getGolesVisitante() : 0;

                // Partidos Jugados
                localDto.setPartidosJugados(localDto.getPartidosJugados() + 1);
                visDto.setPartidosJugados(visDto.getPartidosJugados() + 1);

                // Goles a Favor y Goles en Contra
                localDto.setGolesFavor(localDto.getGolesFavor() + gfLocal);
                localDto.setGolesContra(localDto.getGolesContra() + gfVis);

                visDto.setGolesFavor(visDto.getGolesFavor() + gfVis);
                visDto.setGolesContra(visDto.getGolesContra() + gfLocal);

                // Sistema de puntaje configurable desde Config Server (predeterminado: 3 victoria, 1 empate)
                if (gfLocal > gfVis) {
                    localDto.setPartidosGanados(localDto.getPartidosGanados() + 1);
                    localDto.setPuntos(localDto.getPuntos() + puntosVictoria);

                    visDto.setPartidosPerdidos(visDto.getPartidosPerdidos() + 1);
                } else if (gfVis > gfLocal) {
                    visDto.setPartidosGanados(visDto.getPartidosGanados() + 1);
                    visDto.setPuntos(visDto.getPuntos() + puntosVictoria);

                    localDto.setPartidosPerdidos(localDto.getPartidosPerdidos() + 1);
                } else {
                    localDto.setPartidosEmpatados(localDto.getPartidosEmpatados() + 1);
                    localDto.setPuntos(localDto.getPuntos() + puntosEmpate);

                    visDto.setPartidosEmpatados(visDto.getPartidosEmpatados() + 1);
                    visDto.setPuntos(visDto.getPuntos() + puntosEmpate);
                }
            }
        }

        List<ClasificacionDTO> clasificacion = new java.util.ArrayList<>(tabla.values());
        for (ClasificacionDTO dto : clasificacion) {
            dto.setDiferenciaGoles(dto.getGolesFavor() - dto.getGolesContra());
        }

        // Criterio de desempate oficial:
        // 1. Puntos descendente
        // 2. Diferencia de goles descendente
        // 3. Goles a favor descendente
        // 4. Nombre alfabético
        clasificacion.sort((a, b) -> {
            int compPuntos = Integer.compare(b.getPuntos(), a.getPuntos());
            if (compPuntos != 0) return compPuntos;
            int compDif = Integer.compare(b.getDiferenciaGoles(), a.getDiferenciaGoles());
            if (compDif != 0) return compDif;
            int compGf = Integer.compare(b.getGolesFavor(), a.getGolesFavor());
            if (compGf != 0) return compGf;
            return a.getEquipoNombre().compareToIgnoreCase(b.getEquipoNombre());
        });

        for (int i = 0; i < clasificacion.size(); i++) {
            clasificacion.get(i).setPosicion(i + 1);
        }

        return clasificacion;
    }

    public PartidoRespuesta guardarpartido(PartidoDTO dto) {
        if (dto.getIdLocal() == null || dto.getIdVisitante() == null) {
            throw new IllegalArgumentException("Debe seleccionar tanto el equipo local como el equipo visitante.");
        }

        if (dto.getIdLocal().equals(dto.getIdVisitante())) {
            throw new IllegalArgumentException("El equipo local y el equipo visitante deben ser diferentes.");
        }

        if (dto.getGolesLocal() == null || dto.getGolesLocal() < 0) {
            throw new IllegalArgumentException("Los goles del equipo local deben ser un número entero mayor o igual a 0.");
        }

        if (dto.getGolesVisitante() == null || dto.getGolesVisitante() < 0) {
            throw new IllegalArgumentException("Los goles del equipo visitante deben ser un número entero mayor o igual a 0.");
        }

        Equipo local = competiciones.equipo(dto.getIdLocal());
        Equipo visitante = competiciones.equipo(dto.getIdVisitante());
        Integer ligaId = dto.getIdLiga() != null ? dto.getIdLiga()
                : local.getLiga() != null ? local.getLiga().getId() : null;
        if (ligaId == null) throw new IllegalArgumentException("Debe seleccionar una liga.");
        Liga liga = competiciones.liga(ligaId);
        if (local.getLiga() == null || visitante.getLiga() == null
                || !ligaId.equals(local.getLiga().getId()) || !ligaId.equals(visitante.getLiga().getId())) {
            throw new IllegalArgumentException("Ambos equipos deben pertenecer a la liga seleccionada.");
        }

        LocalDate fechaPartido = dto.getFecha() != null ? dto.getFecha() : LocalDate.now();

        Partido partido = new Partido();
        partido.setLocalId(local.getId());
        partido.setVisitanteId(visitante.getId());
        partido.setLigaId(liga.getId());
        partido.setGolesLocal(dto.getGolesLocal());
        partido.setGolesVisitante(dto.getGolesVisitante());
        partido.setFecha(fechaPartido);

        return PartidoRespuesta.de(partidorepo.save(partido), local, visitante, liga);
    }
}
