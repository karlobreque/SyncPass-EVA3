package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

@Entity
@Table(name = "usuario")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class SupabaseUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 60)
    private String nombreUsuario;

    @Column(name = "nombre_mostrar", nullable = false, length = 100)
    private String nombreMostrar;

    @Column(name = "correo", unique = true, length = 150)
    private String correo;

    @Column(name = "estado", nullable = false, length = 15)
    private String estado = "ACTIVO";

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @Transient
    @JsonIgnore
    private Long idRolTmp;

    @JsonProperty("id_rol")
    public Long getIdRol() {
        return rol != null ? rol.getIdRol() : idRolTmp;
    }

    @JsonProperty("id_rol")
    public void setIdRol(Long id) {
        this.idRolTmp = id;
    }
}