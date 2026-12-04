package com.duoc.cursos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Persona responsable de un proyecto (docente o voluntario).
 *
 * La tabla {@code proyecto_responsable} la crea Hibernate ({@code ddl-auto:
 * update}); es la que permite que el panel del voluntario vea los proyectos y
 * eventos que le asignan.
 */
@Entity
@Table(name = "proyecto_responsable")
@Data
public class ProyectoResponsable {

    public static final String ROL_DOCENTE = "DOCENTE";
    public static final String ROL_VOLUNTARIO = "VOLUNTARIO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proyecto_responsable")
    private Long idProyectoResponsable;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_proyecto", nullable = false)
    private Proyecto proyecto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private SupabaseUsuario usuario;

    @Column(name = "rol", nullable = false, length = 20)
    private String rol;
}
