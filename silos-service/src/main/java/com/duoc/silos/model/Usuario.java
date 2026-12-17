package com.duoc.silos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String nombre;
    @Enumerated(EnumType.STRING)
    private Rol rol;
    @JsonIgnore private String passwordHash;
    private String pregunta;
    @JsonIgnore private String respuestaHash;
}
