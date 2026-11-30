package com.sistemas.crud;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LigaRepositorio extends JpaRepository<Liga, Integer> {

    boolean existsByNombre(String nombre);
}
