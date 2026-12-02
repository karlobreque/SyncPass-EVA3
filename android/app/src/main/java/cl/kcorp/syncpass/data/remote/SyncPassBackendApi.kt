package cl.kcorp.syncpass.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Contrato Retrofit de la API REST propia (Spring Boot).
 *
 * Las rutas coinciden con el backend compartido con la web y usan los alias
 * `/sync/asistencias` y `/sync/encuestas`, que son idempotentes.
 */
interface SyncPassBackendApi {

    @POST("api/supabase/sync/asistencias")
    suspend fun registrarAsistencia(
        @Body body: AsistenciaSyncBody,
    ): Response<Unit>

    @POST("api/supabase/sync/encuestas")
    suspend fun registrarEncuesta(
        @Body body: EncuestaSyncBody,
    ): Response<Unit>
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
