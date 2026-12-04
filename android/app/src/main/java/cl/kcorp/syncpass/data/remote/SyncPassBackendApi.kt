package cl.kcorp.syncpass.data.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato Retrofit de la API REST propia (Spring Boot).
 *
 * Es el mismo backend que consume la web (`/api/supabase/...`). Las rutas de
 * lectura y escritura replican el contrato que ya funciona en
 * `web/src/lib/syncpassApi.ts`; la cola offline usa los alias idempotentes
 * `/sync/asistencias` y `/sync/encuestas`.
 */
interface SyncPassBackendApi {

    // ---- Salud del servicio ----
    @GET("api/actuator/health")
    suspend fun health(): Response<JsonElement>

    // ---- Cola offline (idempotente) ----
    @POST("api/supabase/sync/asistencias")
    suspend fun registrarAsistencia(
        @Body body: AsistenciaSyncBody,
    ): Response<Unit>

    @POST("api/supabase/sync/encuestas")
    suspend fun registrarEncuesta(
        @Body body: EncuestaSyncBody,
    ): Response<Unit>

    // ---- Usuarios y roles ----
    @GET("api/supabase/roles")
    suspend fun roles(): Response<JsonElement>

    @GET("api/supabase/usuarios")
    suspend fun usuarios(): Response<JsonElement>

    @GET("api/supabase/usuarios/correo/{correo}")
    suspend fun usuarioPorCorreo(
        @Path("correo") correo: String,
    ): Response<JsonElement>

    @POST("api/supabase/usuarios/me")
    suspend fun usuarioMe(
        @Body body: JsonObject,
    ): Response<JsonElement>

    @POST("api/supabase/usuarios")
    suspend fun crearUsuario(
        @Body body: JsonObject,
    ): Response<JsonElement>

    @PUT("api/supabase/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Int,
        @Body body: JsonObject,
    ): Response<JsonElement>

    @DELETE("api/supabase/usuarios/{id}")
    suspend fun eliminarUsuario(
        @Path("id") id: Int,
    ): Response<JsonElement>

    // ---- Proyectos ----
    @GET("api/supabase/proyectos")
    suspend fun proyectos(): Response<JsonElement>

    @GET("api/supabase/proyectos/coordinador/{id}")
    suspend fun proyectosPorCoordinador(
        @Path("id") id: Int,
    ): Response<JsonElement>

    @POST("api/supabase/proyectos")
    suspend fun crearProyecto(
        @Query("idCoordinador") idCoordinador: Int,
        @Body body: JsonObject,
    ): Response<JsonElement>

    @PUT("api/supabase/proyectos/{id}")
    suspend fun actualizarProyecto(
        @Path("id") id: Int,
        @Body body: JsonObject,
    ): Response<JsonElement>

    @DELETE("api/supabase/proyectos/{id}")
    suspend fun eliminarProyecto(
        @Path("id") id: Int,
    ): Response<JsonElement>

    // ---- Eventos ----
    @GET("api/supabase/eventos")
    suspend fun eventos(): Response<JsonElement>

    @GET("api/supabase/eventos/proyecto/{id}")
    suspend fun eventosPorProyecto(
        @Path("id") id: Int,
    ): Response<JsonElement>

    @POST("api/supabase/eventos")
    suspend fun crearEvento(
        @Body body: JsonObject,
    ): Response<JsonElement>

    @PUT("api/supabase/eventos/{id}")
    suspend fun actualizarEvento(
        @Path("id") id: Int,
        @Body body: JsonObject,
    ): Response<JsonElement>

    @DELETE("api/supabase/eventos/{id}")
    suspend fun eliminarEvento(
        @Path("id") id: Int,
    ): Response<JsonElement>

    // ---- Inscripciones ----
    @GET("api/supabase/inscripciones/usuario/{id}")
    suspend fun inscripcionesPorUsuario(
        @Path("id") id: Int,
    ): Response<JsonElement>

    @GET("api/supabase/inscripciones/evento/{id}")
    suspend fun inscripcionesPorEvento(
        @Path("id") id: Int,
    ): Response<JsonElement>

    @POST("api/supabase/inscripciones")
    suspend fun crearInscripcion(
        @Body body: JsonObject,
    ): Response<JsonElement>

    @DELETE("api/supabase/inscripciones/{idUsuario}/{idEvento}")
    suspend fun eliminarInscripcion(
        @Path("idUsuario") idUsuario: Int,
        @Path("idEvento") idEvento: Int,
    ): Response<JsonElement>

    // ---- Asistencias y encuestas ----
    @GET("api/supabase/asistencias/evento/{id}")
    suspend fun asistenciasPorEvento(
        @Path("id") id: Int,
    ): Response<JsonElement>

    @GET("api/supabase/encuestas/evento/{id}")
    suspend fun encuestasPorEvento(
        @Path("id") id: Int,
    ): Response<JsonElement>
}

data class AsistenciaSyncBody(
    @SerializedName("id_inscripcion") val idInscripcion: Int,
    val latitud: Double?,
    val longitud: Double?,
    @SerializedName("fecha_marcacion") val fechaMarcacion: String,
    @SerializedName("estado_validacion") val estadoValidacion: String,
    @SerializedName("identificador_operacion") val identificadorOperacion: String,
    @SerializedName("registrado_por") val registradoPor: String?,
)

data class EncuestaSyncBody(
    @SerializedName("id_inscripcion") val idInscripcion: Int,
    val calificacion: Int,
    val utilidad: String,
    val comentarios: String?,
    @SerializedName("identificador_operacion") val identificadorOperacion: String,
)
