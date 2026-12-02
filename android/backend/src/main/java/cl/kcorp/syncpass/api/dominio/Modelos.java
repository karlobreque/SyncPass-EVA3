package cl.kcorp.syncpass.api.dominio;

import java.util.List;

/**
 * Modelo de lectura que expone la API.
 *
 * Los nombres Java están en camelCase y Jackson los serializa en snake_case
 * (configurado en application.yml) para que coincidan exactamente con el
 * contrato que ya consume la web en /api/supabase/...
 */
public final class Modelos {

    private Modelos() {
    }

    public record RolItem(
        int idRol,
        String nombre,
        String descripcion
    ) {
    }

    public record UsuarioItem(
        int idUsuario,
        int idRol,
        String rolNombre,
        String nombreUsuario,
        String nombreMostrar,
        String correo,
        String estado,
        String fechaCreacion
    ) {
    }

    public record UnidadVecinal(
        int idUnidad,
        String nombre,
        String direccionReferencial,
        Double latitud,
        Double longitud
    ) {
    }

    public record AreaTematica(
        int idArea,
        String nombre,
        String descripcion
    ) {
    }

    public record Responsable(
        int idUsuario,
        String nombre,
        String correo,
        String rol
    ) {
    }

    public record ProyectoRef(
        int idProyecto,
        String titulo
    ) {
    }

    public record EventoRef(
        int idEvento,
        String nombre
    ) {
    }

    public record Proyecto(
        int idProyecto,
        int idCoordinador,
        UsuarioItem coordinador,
        int idUnidad,
        UnidadVecinal unidad,
        int idArea,
        AreaTematica area,
        String titulo,
        String descripcion,
        String fechaInicio,
        String fechaTermino,
        String estado,
        List<Responsable> docentes,
        List<Responsable> voluntarios,
        String creadoPor,
        String creadoEn
    ) {
    }

    public record Evento(
        int idEvento,
        int idProyecto,
        ProyectoRef proyecto,
        String nombre,
        String descripcion,
        String fechaInicio,
        String fechaTermino,
        int cuposMaximos,
        String recinto,
        String direccion,
        String region,
        String comuna,
        Double latitud,
        Double longitud,
        int radioValidacionMetros,
        String estado,
        List<Responsable> responsables,
        String creadoPor,
        String creadoEn
    ) {
    }

    public record Asistencia(
        int idAsistencia,
        int idInscripcion,
        String fechaMarcacion,
        Double latitud,
        Double longitud,
        String estadoValidacion,
        String estadoSincronizacion,
        String identificadorOperacion,
        String registradoPor
    ) {
    }

    public record Encuesta(
        int idEncuesta,
        int idInscripcion,
        int calificacion,
        String utilidad,
        String comentarios,
        String fechaRespuesta,
        String estadoSincronizacion,
        String identificadorOperacion
    ) {
    }

    public record Inscripcion(
        int idInscripcion,
        int idUsuario,
        UsuarioItem usuario,
        int idEvento,
        EventoRef evento,
        String estado,
        String fechaInscripcion,
        Asistencia asistencia,
        Encuesta encuesta
    ) {
    }
}
