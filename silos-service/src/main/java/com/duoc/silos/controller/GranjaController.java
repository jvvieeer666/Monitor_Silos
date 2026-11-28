package com.duoc.silos.controller;

import com.duoc.silos.dto.GranjaDto;
import com.duoc.silos.model.Granja;
import com.duoc.silos.repository.GranjaRepository;
import com.duoc.silos.repository.SiloRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/granjas")
@RequiredArgsConstructor
public class GranjaController {

    private final GranjaRepository granjaRepo;
    private final SiloRepository siloRepo;

    @GetMapping
    public List<GranjaDto> listar() {
        return granjaRepo.findAll().stream().map(this::aDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<GranjaDto> obtener(@PathVariable Long id) {
        return granjaRepo.findById(id)
                .map(g -> ResponseEntity.ok(aDto(g)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<GranjaDto> crear(@Valid @RequestBody Granja granja) {
        granja.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(aDto(granjaRepo.save(granja)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GranjaDto> actualizar(@PathVariable Long id, @Valid @RequestBody Granja datos) {
        return granjaRepo.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setUbicacion(datos.getUbicacion());
            existente.setLatitud(datos.getLatitud());
            existente.setLongitud(datos.getLongitud());
            return ResponseEntity.ok(aDto(granjaRepo.save(existente)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!granjaRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        siloRepo.deleteByGranjaId(id);
        granjaRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private GranjaDto aDto(Granja g) {
        return new GranjaDto(g.getId(), g.getNombre(), g.getUbicacion(),
                g.getLatitud(), g.getLongitud(), siloRepo.findByGranjaId(g.getId()));
    }
}
