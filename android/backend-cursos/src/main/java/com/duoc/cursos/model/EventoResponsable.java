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
 * Persona responsable de un evento (docente o voluntario).
 *
 * Es lo que usa la app Android para mostrar en el panel del voluntario solo
 * los eventos que le corresponden.
 */
@Entity
@Table(name = "evento_responsable")
@Data
public class EventoResponsable {

    public static final String ROL_DOCENTE = "DOCENTE";
    public static final String ROL_VOLUNTARIO = "VOLUNTARIO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento_responsable")
    private Long idEventoResponsable;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private SupabaseUsuario usuario;

    @Column(name = "rol", nullable = false, length = 20)
    private String rol;
}
