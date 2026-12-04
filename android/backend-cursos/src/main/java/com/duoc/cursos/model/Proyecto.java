package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.duoc.cursos.common.dto.ResponsableRef;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "proyecto")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proyecto")
    private Long idProyecto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_coordinador", nullable = false)
    private SupabaseUsuario coordinador;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_unidad", nullable = false)
    private UnidadVecinal unidad;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_area", nullable = false)
    private AreaTematica area;

    @Transient
    @JsonIgnore
    private Long idCoordinadorTmp;

    @Transient
    @JsonIgnore
    private Long idUnidadTmp;

    @Transient
    @JsonIgnore
    private Long idAreaTmp;

    @JsonProperty("id_coordinador")
    public Long getIdCoordinador() {
        return coordinador != null ? coordinador.getIdUsuario() : idCoordinadorTmp;
    }

    @JsonProperty("id_coordinador")
    public void setIdCoordinador(Long id) {
        this.idCoordinadorTmp = id;
    }

    @JsonProperty("id_unidad")
    public Long getIdUnidad() {
        return unidad != null ? unidad.getIdUnidad() : idUnidadTmp;
    }

    @JsonProperty("id_unidad")
    public void setIdUnidad(Long id) {
        this.idUnidadTmp = id;
    }

    @JsonProperty("id_area")
    public Long getIdArea() {
        return area != null ? area.getIdArea() : idAreaTmp;
    }

    @JsonProperty("id_area")
    public void setIdArea(Long id) {
        this.idAreaTmp = id;
    }

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_termino", nullable = false)
    private LocalDate fechaTermino;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "PLANIFICADO";

    /**
     * Filas de {@code proyecto_responsable}. No se serializa: la web y Android
     * consumen {@code docentes} y {@code voluntarios}.
     */
    @OneToMany(mappedBy = "proyecto", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ProyectoResponsable> filasResponsables = new ArrayList<>();

    /** Ids de los docentes a cargo (entrada de la API). */
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Long> docentesIds;

    /** Ids de los voluntarios a cargo (entrada de la API). */
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Long> voluntariosIds;

    @JsonProperty("docentes")
    public List<ResponsableRef> getDocentes() {
        return refs(ProyectoResponsable.ROL_DOCENTE);
    }

    @JsonProperty("voluntarios")
    public List<ResponsableRef> getVoluntarios() {
        return refs(ProyectoResponsable.ROL_VOLUNTARIO);
    }

    private List<ResponsableRef> refs(String rol) {
        List<ResponsableRef> salida = new ArrayList<>();
        if (filasResponsables == null) {
            return salida;
        }
        for (ProyectoResponsable fila : filasResponsables) {
            if (fila.getUsuario() == null || !rol.equals(fila.getRol())) {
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