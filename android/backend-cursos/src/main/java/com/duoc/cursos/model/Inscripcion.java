package com.duoc.cursos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

@Entity
@Table(name = "inscripcion")
@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inscripcion")
    private Long idInscripcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private SupabaseUsuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @Transient
    @JsonIgnore
    private Long idUsuarioTmp;

    @Transient
    @JsonIgnore
    private Long idEventoTmp;

    @JsonProperty("id_usuario")
    public Long getIdUsuario() {
        return usuario != null ? usuario.getIdUsuario() : idUsuarioTmp;
    }

    @JsonProperty("id_usuario")
    public void setIdUsuario(Long id) {
        this.idUsuarioTmp = id;
    }

    @JsonProperty("id_evento")
    public Long getIdEvento() {
        return evento != null ? evento.getIdEvento() : idEventoTmp;
    }

    @JsonProperty("id_evento")
    public void setIdEvento(Long id) {
        this.idEventoTmp = id;
    }

    @Column(name = "fecha_inscripcion", nullable = false, updatable = false)
    private OffsetDateTime fechaInscripcion;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "INSCRITO";
}