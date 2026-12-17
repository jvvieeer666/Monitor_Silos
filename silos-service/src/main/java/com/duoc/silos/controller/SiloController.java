package com.duoc.silos.controller;

import com.duoc.silos.model.Silo;
import com.duoc.silos.repository.GranjaRepository;
import com.duoc.silos.repository.SiloRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/silos")
@RequiredArgsConstructor
public class SiloController {

    private final SiloRepository siloRepo;
    private final GranjaRepository granjaRepo;

    @GetMapping
    public List<Silo> listar(@RequestParam(required = false) Long granjaId) {
        return granjaId == null ? siloRepo.findAll() : siloRepo.findByGranjaId(granjaId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Silo> obtener(@PathVariable Long id) {
        return siloRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Silo> crear(@Valid @RequestBody Silo silo) {
        if (!granjaRepo.existsById(silo.getGranjaId())) {
            return ResponseEntity.badRequest().build();
        }
        silo.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(siloRepo.save(silo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Silo> actualizar(@PathVariable Long id, @Valid @RequestBody Silo datos) {
        return siloRepo.findById(id).map(existente -> {
            existente.setGranjaId(datos.getGranjaId());
            existente.setIdentificacion(datos.getIdentificacion());
            existente.setCapacidadTotalKg(datos.getCapacidadTotalKg());
            existente.setNivelActualKg(datos.getNivelActualKg());
            return ResponseEntity.ok(siloRepo.save(existente));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Suma (carga) o resta (consumo/descarga) kilos al nivel del silo. Lo usa movimientos-service. */
    @PatchMapping("/{id}/nivel")
    public ResponseEntity<Silo> ajustarNivel(@PathVariable Long id, @RequestParam double delta) {
        return siloRepo.findById(id).map(silo -> {
            double nuevo = Math.max(0, Math.min(silo.getCapacidadTotalKg(), silo.getNivelActualKg() + delta));
            silo.setNivelActualKg(nuevo);
            return ResponseEntity.ok(siloRepo.save(silo));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!siloRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        siloRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
