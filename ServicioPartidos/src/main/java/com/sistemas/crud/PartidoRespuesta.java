package com.sistemas.crud;

import java.time.LocalDate;

public record PartidoRespuesta(Integer id, Equipo local, Equipo visitante, Liga liga,
        Integer golesLocal, Integer golesVisitante, LocalDate fecha) {
    public static PartidoRespuesta de(Partido p, Equipo local, Equipo visitante, Liga liga) {
        return new PartidoRespuesta(p.getId(), local, visitante, liga,
                p.getGolesLocal(), p.getGolesVisitante(), p.getFecha());
    }
}
