package com.duoc.silos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "silos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Silo {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "granjaId es obligatorio")
    private Long granjaId;

    @NotBlank(message = "La identificación es obligatoria")
    private String identificacion;

    @NotNull
    @Positive(message = "La capacidad debe ser mayor a 0")
    private Double capacidadTotalKg;

    @NotNull
    @PositiveOrZero(message = "El nivel no puede ser negativo")
    private Double nivelActualKg;

    // Se calculan solos al guardar
    private String fechaActualizacion;

    @Enumerated(EnumType.STRING)
    private EstadoSilo estado;

    @PrePersist
    @PreUpdate
    void antesDeGuardar() {
        fechaActualizacion = LocalDateTime.now().format(FMT);
        double pct = capacidadTotalKg > 0 ? (nivelActualKg / capacidadTotalKg) * 100 : 0;
        if (pct < 15) {
            estado = EstadoSilo.CRITICO;
        } else if (pct < 35) {
            estado = EstadoSilo.ADVERTENCIA;
        } else {
            estado = EstadoSilo.NORMAL;
        }
    }
}
