package cl.kcorp.syncpass.data.remote

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Capa remota de SyncPass. El repositorio depende de esta interfaz y no del
 * cliente HTTP concreto, de modo que se puede sustituir en pruebas.
 */
interface SupabaseDataSource {
    suspend fun select(table: String, query: String = ""): JsonArray

    suspend fun insert(
        table: String,
        body: JsonElement,
        onConflict: String? = null,
        prefer: String = "return=representation",
    ): JsonArray

    suspend fun upsert(table: String, body: JsonElement, onConflict: String): JsonArray

    suspend fun update(table: String, query: String, body: JsonObject): JsonArray

    suspend fun delete(table: String, query: String)
}

@Singleton
class DefaultSupabaseDataSource @Inject constructor(
    private val client: SupabaseClient,
) : SupabaseDataSource {

    override suspend fun select(table: String, query: String): JsonArray =
        client.select(table, query)

    override suspend fun insert(
        table: String,
        body: JsonElement,
        onConflict: String?,
        prefer: String,
    ): JsonArray = client.insert(table, body, onConflict, prefer)

    override suspend fun upsert(table: String, body: JsonElement, onConflict: String): JsonArray =
        client.upsert(table, body, onConflict)

    override suspend fun update(table: String, query: String, body: JsonObject): JsonArray =
        client.update(table, query, body)

    override suspend fun delete(table: String, query: String) = client.delete(table, query)
}
