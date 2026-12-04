package com.duoc.cursos.common.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Responsable asignado a un proyecto o a un evento.
 *
 * El contrato es el mismo que consumen la web y la app Android:
 * {@code id_usuario}, {@code nombre}, {@code correo} y {@code rol}
 * (DOCENTE o VOLUNTARIO).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ResponsableRef {

    private Long idUsuario;
    private String nombre;
    private String correo;
    private String rol;
}
