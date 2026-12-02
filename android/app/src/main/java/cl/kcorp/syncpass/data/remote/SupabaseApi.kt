package cl.kcorp.syncpass.data.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Contrato Retrofit mínimo para PostgREST.
 *
 * Se usa `@Url` porque las consultas de PostgREST son dinámicas
 * (`select`, filtros `eq`, `in`, orden, etc.). Los encabezados de
 * autenticación los agrega el interceptor de `NetworkModule`.
 */
interface SupabaseApi {

    @GET
    suspend fun select(@Url url: String): Response<List<JsonElement>>

    @POST
    suspend fun insert(
        @Url url: String,
        @Body body: JsonElement,
        @Header("Prefer") prefer: String = "return=representation",
    ): Response<List<JsonElement>>

    @PATCH
    suspend fun update(
        @Url url: String,
        @Body body: JsonObject,
        @Header("Prefer") prefer: String = "return=representation",
    ): Response<List<JsonElement>>

    @DELETE
    suspend fun delete(@Url url: String): Response<ResponseBody>
}
