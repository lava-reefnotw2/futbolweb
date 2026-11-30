package com.sistemas.crud;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PartidosControlador {
    private final FutbolServicio servicio;

    @GetMapping("/partidos/liga/{ligaId}")
    public List<PartidoRespuesta> partidos(@PathVariable Integer ligaId) {
        return servicio.listarpartidosporliga(ligaId);
    }
    @GetMapping({"/clasificacion/liga/{ligaId}", "/clasificaciones/liga/{ligaId}"})
    public List<ClasificacionDTO> clasificacion(@PathVariable Integer ligaId) {
        return servicio.obtenerClasificacionPorLiga(ligaId);
    }
    @PostMapping("/partidos")
    public ResponseEntity<PartidoRespuesta> guardar(@RequestBody PartidoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.guardarpartido(dto));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> validacion(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", ex.getMessage()));
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> dependencia(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("mensaje", ex.getReason()));
    }
}
