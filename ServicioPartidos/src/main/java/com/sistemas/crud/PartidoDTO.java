package com.sistemas.crud;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartidoDTO {

    private Integer id;
    private Integer idLiga;
    private String nombreLiga;
    private Integer idLocal;
    private String nombreLocal;
    private Integer idVisitante;
    private String nombreVisitante;
    private Integer golesLocal;
    private Integer golesVisitante;
    private LocalDate fecha;
}
