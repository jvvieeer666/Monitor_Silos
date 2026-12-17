package com.duoc.movimientos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movimientos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "siloId es obligatorio")
    private Long siloId;

    @NotNull(message = "El tipo es obligatorio")
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipo;

    @NotNull
    @Positive(message = "La cantidad debe ser mayor a 0")
    private Double cantidadKg;

    // Si viene vacío, el servidor pone la fecha actual
    private String fecha;

    @NotBlank(message = "El operario es obligatorio")
    private String operario;
}
