package com.sistemas.crud;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "partido")
@Data
public class Partido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "equipo_local_id")
    private Integer localId;
    @Column(name = "equipo_visitante_id")
    private Integer visitanteId;
    @Column(name = "liga_id")
    private Integer ligaId;
    private Integer golesLocal;
    private Integer golesVisitante;
    private LocalDate fecha;
}
