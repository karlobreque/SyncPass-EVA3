package cl.kcorp.syncpass.api.web;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.List;

/**
 * Cuerpos de petición. Se aceptan tanto snake_case (lo que envía la web)
 * como camelCase (lo que envía la app Android) mediante @JsonAlias.
 */
public final class Peticiones {

    private Peticiones() {
    }

    public record UsuarioRequest(
        @JsonAlias({"id_rol", "idRol"}) Integer idRol,
        @JsonAlias({"nombre_usuario", "nombreUsuario"}) String nombreUsuario,
        @JsonAlias({"nombre_mostrar", "nombreMostrar"}) String nombreMostrar,
        String correo,
        String estado
    ) {
    }

    public record UsuarioMeRequest(
        String email,
        @JsonAlias({"nombre_mostrar", "nombreMostrar"}) String nombreMostrar
    ) {
    }

    public record ProyectoRequest(
        @JsonAlias({"id_unidad", "idUnidad"}) Integer idUnidad,
        @JsonAlias({"id_area", "idArea"}) Integer idArea,
        String titulo,
        String descripcion,
        @JsonAlias({"fecha_inicio", "fechaInicio"}) String fechaInicio,
        @JsonAlias({"fecha_termino", "fechaTermino"}) String fechaTermino,
        String estado,
        @JsonAlias({"docentes_ids", "docentesIds"}) List<Integer> docentesIds,
        @JsonAlias({"voluntarios_ids", "voluntariosIds"}) List<Integer> voluntariosIds,
        @JsonAlias({"creado_por", "creadoPor"}) String creadoPor
    ) {
    }

    public record EventoRequest(
        @JsonAlias({"id_proyecto", "idProyecto"}) Integer idProyecto,
        String nombre,
        String descripcion,
        @JsonAlias({"fecha_inicio", "fechaInicio"}) String fechaInicio,
        @JsonAlias({"fecha_termino", "fechaTermino"}) String fechaTermino,
        @JsonAlias({"cupos_maximos", "cuposMaximos"}) Integer cuposMaximos,
        String recinto,
        String direccion,
        String region,
        String comuna,
        Double latitud,
        Double longitud,
        @JsonAlias({"radio_validacion_metros", "radioValidacionMetros"}) Integer radioValidacionMetros,
        String estado,
        @JsonAlias({"docentes_ids", "docentesIds"}) List<Integer> docentesIds,
        @JsonAlias({"voluntarios_ids", "voluntariosIds"}) List<Integer> voluntariosIds,
        @JsonAlias({"creado_por", "creadoPor"}) String creadoPor
    ) {
    }

    public record InscripcionRequest(
        @JsonAlias({"id_usuario", "idUsuario"}) Integer idUsuario,
        @JsonAlias({"id_evento", "idEvento"}) Integer idEvento,
        String estado
    ) {
    }

    public record AsistenciaRequest(
        @JsonAlias({"id_inscripcion", "idInscripcion"}) Integer idInscripcion,
        Double latitud,
        Double longitud,
        @JsonAlias({"fecha_marcacion", "fechaMarcacion"}) String fechaMarcacion,
        @JsonAlias({"estado_validacion", "estadoValidacion"}) String estadoValidacion,
        @JsonAlias({"identificador_operacion", "identificadorOperacion"}) String identificadorOperacion,
        @JsonAlias({"registrado_por", "registradoPor"}) String registradoPor
    ) {
    }

    public record EncuestaRequest(
        @JsonAlias({"id_inscripcion", "idInscripcion"}) Integer idInscripcion,
        Integer calificacion,
        String utilidad,
        String comentarios,
        @JsonAlias({"identificador_operacion", "identificadorOperacion"}) String identificadorOperacion
    ) {
    }

    public record AccionSync(
        String tipo,
        String clave,
        AsistenciaRequest asistencia,
        EncuestaRequest encuesta
    ) {
    }

    public record LoteSyncRequest(
        List<AccionSync> acciones
    ) {
    }

    public record ResultadoSync(
        String clave,
        String estado,
        String mensaje,
        Integer id
    ) {
    }
}
