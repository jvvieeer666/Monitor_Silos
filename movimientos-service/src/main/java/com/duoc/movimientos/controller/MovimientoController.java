package com.duoc.movimientos.controller;

import com.duoc.movimientos.model.Movimiento;
import com.duoc.movimientos.repository.MovimientoRepository;
import com.duoc.movimientos.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoRepository repo;
    private final MovimientoService service;

    @GetMapping
    public List<Movimiento> listar(@RequestParam(required = false) Long siloId) {
        return siloId == null ? repo.findAllByOrderByIdDesc() : repo.findBySiloIdOrderByIdDesc(siloId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Movimiento> obtener(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Movimiento> crear(@Valid @RequestBody Movimiento movimiento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(movimiento));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Movimiento> actualizar(@PathVariable Long id, @Valid @RequestBody Movimiento datos) {
        return repo.findById(id).map(existente -> {
            existente.setSiloId(datos.getSiloId());
            existente.setTipo(datos.getTipo());
            existente.setCantidadKg(datos.getCantidadKg());
            existente.setOperario(datos.getOperario());
            if (datos.getFecha() != null && !datos.getFecha().isBlank()) {
                existente.setFecha(datos.getFecha());
            }
            return ResponseEntity.ok(repo.save(existente));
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
