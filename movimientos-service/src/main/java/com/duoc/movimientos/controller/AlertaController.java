package com.duoc.movimientos.controller;

import com.duoc.movimientos.model.Alerta;
import com.duoc.movimientos.repository.AlertaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/alertas")
@RequiredArgsConstructor
public class AlertaController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AlertaRepository repo;

    @GetMapping
    public List<Alerta> listar(@RequestParam(required = false) Boolean atendida) {
        return atendida == null ? repo.findAll() : repo.findByAtendida(atendida);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Alerta> obtener(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Alerta> crear(@Valid @RequestBody Alerta alerta) {
        alerta.setId(null);
        if (alerta.getFecha() == null || alerta.getFecha().isBlank()) {
            alerta.setFecha(LocalDateTime.now().format(FMT));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(alerta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Alerta> actualizar(@PathVariable Long id, @Valid @RequestBody Alerta datos) {
        return repo.findById(id).map(existente -> {
            existente.setSiloId(datos.getSiloId());
            existente.setMensaje(datos.getMensaje());
            existente.setNivelCritico(datos.getNivelCritico());
            existente.setAtendida(datos.isAtendida());
            return ResponseEntity.ok(repo.save(existente));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** El supervisor coordina la reposición: marca la alerta como atendida. */
    @PatchMapping("/{id}/atender")
    public ResponseEntity<Alerta> atender(@PathVariable Long id) {
        return repo.findById(id).map(alerta -> {
            alerta.setAtendida(true);
            return ResponseEntity.ok(repo.save(alerta));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
