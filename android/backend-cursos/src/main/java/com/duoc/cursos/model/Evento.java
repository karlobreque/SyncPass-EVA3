package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.duoc.cursos.common.dto.ResponsableRef;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "evento")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long idEvento;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_proyecto", nullable = false)
    private Proyecto proyecto;

    @Transient
    @JsonIgnore
    private Long idProyectoTmp;

    @JsonProperty("id_proyecto")
    public Long getIdProyecto() {
        return proyecto != null ? proyecto.getIdProyecto() : idProyectoTmp;
    }

    @JsonProperty("id_proyecto")
    public void setIdProyecto(Long id) {
        this.idProyectoTmp = id;
    }

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_termino", nullable = false)
    private LocalDateTime fechaTermino;

    @Column(name = "cupos_maximos", nullable = false)
    private Integer cuposMaximos;

    @Column(name = "recinto", length = 150)
    private String recinto;

    @Column(name = "direccion", length = 200)
    private String direccion;

    /**
     * Region del catalogo cerrado de Chile que usan la web y la app Android.
     * Antes se enviaba desde ambos clientes pero el backend no la guardaba.
     */
    @Column(name = "region", length = 100)
    private String region;

    /** Comuna del catalogo cerrado de Chile (web y Android). */
    @Column(name = "comuna", length = 100)
    private String comuna;

    @Column(name = "latitud", precision = 9, scale = 6)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 9, scale = 6)
    private BigDecimal longitud;

    @Column(name = "radio_validacion_metros", nullable = false)
    private Integer radioValidacionMetros = 100;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "PROGRAMADO";

    /**
     * Filas de {@code evento_responsable}. No se serializa: la web y Android
     * consumen {@code responsables}.
     */
    @OneToMany(mappedBy = "evento", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<EventoResponsable> filasResponsables = new ArrayList<>();

    /** Ids de los docentes responsables (entrada de la API). */
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Long> docentesIds;

    /** Ids de los voluntarios responsables (entrada de la API). */
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Long> voluntariosIds;

    @JsonProperty("responsables")
    public List<ResponsableRef> getResponsables() {
        List<ResponsableRef> salida = new ArrayList<>();
        if (filasResponsables == null) {
            return salida;
        }
        for (EventoResponsable fila : filasResponsables) {
            if (fila.getUsuario() == null) {
                continue;
            }
            salida.add(ResponsableRef.builder()
                    .idUsuario(fila.getUsuario().getIdUsuario())
                    .nombre(fila.getUsuario().getNombreMostrar())
                    .correo(fila.getUsuario().getCorreo())
                    .rol(fila.getRol())
                    .build());
        }
        return salida;
    }
}