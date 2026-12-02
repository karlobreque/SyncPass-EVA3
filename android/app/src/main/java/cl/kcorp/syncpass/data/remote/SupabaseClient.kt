package cl.kcorp.syncpass.data.remote

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

class SupabaseException(
    val status: Int,
    val code: String?,
    message: String,
) : Exception(message)

/**
 * Cliente PostgREST/Supabase sobre Retrofit.
 *
 * Las consultas de PostgREST son dinámicas, por eso `SupabaseApi` recibe la
 * URL completa. La autenticación y los timeouts viven en `NetworkModule`.
 */
@Singleton
class SupabaseClient @Inject constructor(
    private val api: SupabaseApi,
) {

    private fun baseUrl(): String {
        if (!SupabaseConfig.isConfigured) {
            throw IllegalStateException(
                "Supabase no está configurado. Agrega SUPABASE_URL y SUPABASE_ANON_KEY en local.properties.",
            )
        }
        return SupabaseConfig.url.trimEnd('/')
    }

    private fun url(table: String, query: String): String {
        val suffix = if (query.isBlank()) "" else "?$query"
        return "${baseUrl()}/rest/v1/$table$suffix"
    }

    private fun handle(response: Response<List<JsonElement>>): JsonArray {
        if (!response.isSuccessful) {
            throw error(response.code(), response.errorBody()?.string().orEmpty())
        }
        return JsonArray().apply {
            response.body().orEmpty().forEach { add(it) }
        }
    }

    private fun handleDelete(response: Response<ResponseBody>) {
        if (!response.isSuccessful) {
            throw error(response.code(), response.errorBody()?.string().orEmpty())
        }
    }

    private fun error(status: Int, text: String): SupabaseException {
        val parsed = runCatching { JsonParser.parseString(text).asJsonObject }.getOrNull()
        val code = parsed?.get("code")?.takeIf { !it.isJsonNull }?.asString
        val message = parsed?.get("message")?.takeIf { !it.isJsonNull }?.asString
            ?: parsed?.get("hint")?.takeIf { !it.isJsonNull }?.asString
            ?: "HTTP $status"
        return SupabaseException(status, code, message)
    }

    suspend fun select(table: String, query: String = ""): JsonArray =
        handle(api.select(url(table, query)))

    suspend fun insert(
        table: String,
        body: JsonElement,
        onConflict: String? = null,
        prefer: String = "return=representation",
    ): JsonArray {
        val query = if (onConflict.isNullOrBlank()) "" else "on_conflict=$onConflict"
        return handle(api.insert(url(table, query), body, prefer))
    }

    suspend fun upsert(table: String, body: JsonElement, onConflict: String): JsonArray =
        insert(
            table = table,
            body = body,
            onConflict = onConflict,
            prefer = "resolution=merge-duplicates,return=representation",
        )

    suspend fun update(table: String, query: String, body: JsonObject): JsonArray =
        handle(api.update(url(table, query), body))

    suspend fun delete(table: String, query: String) {
        handleDelete(api.delete(url(table, query)))
    }
}
