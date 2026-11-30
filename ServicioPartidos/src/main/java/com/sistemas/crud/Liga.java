package com.sistemas.crud;

public record Liga(Integer id, String nombre, String pais) {
    public Integer getId() { return id; }
}
