package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

@Entity
@Table(name = "encuesta")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Encuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_encuesta")
    private Long idEncuesta;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_inscripcion", nullable = false, unique = true)
    private Inscripcion inscripcion;

    @Transient
    @JsonIgnore
    private Long idInscripcionTmp;

    @JsonProperty("id_inscripcion")
    public Long getIdInscripcion() {
        return inscripcion != null ? inscripcion.getIdInscripcion() : idInscripcionTmp;
    }

    @JsonProperty("id_inscripcion")
    public void setIdInscripcion(Long id) {
        this.idInscripcionTmp = id;
    }

    @Column(name = "calificacion", nullable = false)
    private Short calificacion;

    @Column(name = "utilidad", nullable = false, length = 20)
    private String utilidad;

    @Column(name = "comentarios", columnDefinition = "TEXT")
    private String comentarios;

    @Column(name = "fecha_respuesta", nullable = false, updatable = false)
    private OffsetDateTime fechaRespuesta;

    @Column(name = "estado_sincronizacion", nullable = false, length = 20)
    private String estadoSincronizacion = "SINCRONIZADO";

    @Column(name = "identificador_operacion", nullable = false, unique = true)
    private UUID identificadorOperacion;
}