package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

@Entity
@Table(name = "rol")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long idRol;

    @Column(name = "nombre", nullable = false, unique = true, length = 40)
    private String nombre;

    @Column(name = "descripcion", length = 200)
    private String descripcion;
}