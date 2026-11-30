package com.sistemas.crud;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CompeticionesControlador {
    private final LigaRepositorio ligas;
    private final EquipoRepositorio equipos;

    @GetMapping("/ligas")
    public List<Liga> ligas() { return ligas.findAll(); }

    @GetMapping("/ligas/{id}")
    public Liga liga(@PathVariable Integer id) {
        return ligas.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La liga no existe"));
    }

    @GetMapping({"/ligas/{id}/equipos", "/equipos/liga/{id}"})
    public List<Equipo> equipos(@PathVariable Integer id) {
        liga(id);
        return equipos.findByLigaId(id);
    }

    @GetMapping("/equipos/{id}")
    public Equipo equipo(@PathVariable Integer id) {
        return equipos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El equipo no existe"));
    }
}
