package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

@Entity
@Table(name = "asistencia")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asistencia")
    private Long idAsistencia;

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

    @Column(name = "fecha_marcacion", nullable = false)
    private OffsetDateTime fechaMarcacion;

    @Column(name = "latitud", precision = 9, scale = 6)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 9, scale = 6)
    private BigDecimal longitud;

    @Column(name = "estado_validacion", nullable = false, length = 20)
    private String estadoValidacion = "PENDIENTE";

    @Column(name = "estado_sincronizacion", nullable = false, length = 20)
    private String estadoSincronizacion = "SINCRONIZADO";

    @Column(name = "identificador_operacion", nullable = false, unique = true)
    private UUID identificadorOperacion;
}