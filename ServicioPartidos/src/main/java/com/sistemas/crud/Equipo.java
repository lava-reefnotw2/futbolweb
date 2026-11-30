package com.sistemas.crud;

public record Equipo(Integer id, String nombre, Liga liga) {
    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public Liga getLiga() { return liga; }
}
