package cl.kcorp.syncpass.data.remote

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import java.net.URLDecoder
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import retrofit2.Response

/**
 * Adaptador entre el repositorio Android y la API Spring Boot que ya consume
 * la web.
 *
 * El repositorio sigue trabajando con el contrato tipo PostgREST de
 * [SupabaseDataSource]; este adaptador traduce las tablas y filtros que usa el
 * proyecto a los endpoints reales `/api/supabase/...` del backend compartido.
 *
 * Con esto Android funciona online contra el mismo backend que la web y Room
 * queda como respaldo cuando no hay red o no hay backend configurado.
 */
@Singleton
class SpringBackendDataSource @Inject constructor(
    private val api: SyncPassBackendApi,
) : SupabaseDataSource {

    override suspend fun select(table: String, query: String): JsonArray = when (table) {
        "usuario" -> selectUsuario(query)
        "rol" -> selectRol(query)
        "proyecto" -> selectProyecto(query)
        "evento" -> selectEvento(query)
        "inscripcion" -> selectInscripcion(query)
        else -> JsonArray()
    }

    override suspend fun insert(
        table: String,
        body: JsonElement,
        onConflict: String?,
        prefer: String,
    ): JsonArray {
        val obj = body.asJsonObject
        return when (table) {
            "usuario" -> api.crearUsuario(obj).dataArray()
            "proyecto" -> {
                val idCoordinador = obj.intOrNull("id_coordinador") ?: 0
                val payload = obj.deepCopy().apply { remove("id_coordinador") }
                api.crearProyecto(idCoordinador, payload).dataArray()
            }

            "evento" -> api.crearEvento(normalizarEvento(obj)).dataArray()
            "inscripcion" -> api.crearInscripcion(obj).dataArray()
            "asistencia" -> {
                registrarAsistencia(obj)
                JsonArray()
            }

            "encuesta" -> {
                registrarEncuesta(obj)
                JsonArray()
            }

            else -> JsonArray()
        }
    }

    override suspend fun upsert(table: String, body: JsonElement, onConflict: String): JsonArray =
        when (table) {
            "inscripcion" -> api.crearInscripcion(body.asJsonObject).dataArray()
            "encuesta" -> {
                registrarEncuesta(body.asJsonObject)
                JsonArray()
            }

            else -> insert(table, body, onConflict, "return=representation")
        }

    override suspend fun update(table: String, query: String, body: JsonObject): JsonArray =
        when (table) {
            "usuario" -> {
                val id = eqId(query, "id_usuario") ?: return JsonArray()
                api.actualizarUsuario(id, body).dataArray()
            }

            "proyecto" -> {
                val id = eqId(query, "id_proyecto") ?: return JsonArray()
                val payload = body.deepCopy().apply { remove("id_coordinador") }
                api.actualizarProyecto(id, payload).dataArray()
            }

            "evento" -> {
                val id = eqId(query, "id_evento") ?: return JsonArray()
                api.actualizarEvento(id, normalizarEvento(body)).dataArray()
            }

            "inscripcion" -> {
                val idUsuario = eqId(query, "id_usuario")
                val idEvento = eqId(query, "id_evento")
                if (idUsuario != null && idEvento != null) {
                    api.eliminarInscripcion(idUsuario, idEvento)
                }
                JsonArray()
            }

            else -> JsonArray()
        }

    override suspend fun delete(table: String, query: String) {
        when (table) {
            "usuario" -> eqId(query, "id_usuario")?.let { api.eliminarUsuario(it) }
            "proyecto" -> eqId(query, "id_proyecto")?.let { api.eliminarProyecto(it) }
            "evento" -> {
                // El backend elimina en cascada los eventos al borrar el
                // proyecto; si viene un id_evento puntual, se borra directo.
                eqId(query, "id_evento")?.let { api.eliminarEvento(it) }
            }
        }
    }

    // ---- Lecturas con el mismo contrato que la web ----

    private suspend fun selectUsuario(query: String): JsonArray {
        val correo = eqFilter(query, "correo")
        if (correo != null) {
            return runCatching {
                api.usuarioPorCorreo(decode(correo)).dataArray()
            }.getOrElse { JsonArray() }
        }
        return api.usuarios().dataArray().mapObjects(::usuarioConRol)
    }

    private suspend fun selectRol(query: String): JsonArray {
        val nombre = eqFilter(query, "nombre")
        val roles = api.roles().dataArray()
        if (nombre == null) return roles
        val buscado = decode(nombre)
        return JsonArray().apply {
            roles.forEach { element ->
                val obj = element.asJsonObject
                if (obj.stringOrNull("nombre") == buscado) add(obj)
            }
        }
    }

    private suspend fun selectProyecto(query: String): JsonArray {
        val idCoordinador = eqId(query, "id_coordinador")
        val data = if (idCoordinador != null) {
            api.proyectosPorCoordinador(idCoordinador).dataArray()
        } else {
            api.proyectos().dataArray()
        }
        return data.mapObjects(::proyectoConResponsables)
    }

    private suspend fun selectEvento(query: String): JsonArray {
        val idProyecto = eqId(query, "id_proyecto")
        val data = if (idProyecto != null) {
            api.eventosPorProyecto(idProyecto).dataArray()
        } else {
            api.eventos().dataArray()
        }
        return data.mapObjects(::eventoConResponsables)
    }

    private suspend fun selectInscripcion(query: String): JsonArray {
        val idUsuario = eqId(query, "id_usuario")
        val idEvento = eqId(query, "id_evento")
        return when {
            idUsuario != null -> api.inscripcionesPorUsuario(idUsuario).dataArray()
            idEvento != null -> api.inscripcionesPorEvento(idEvento).dataArray()
            else -> JsonArray()
        }
    }

    /** Métricas calculadas con los mismos endpoints que usa la web. */
    suspend fun inscripcionesPorEvento(idEvento: Int): List<JsonObject> =
        api.inscripcionesPorEvento(idEvento).dataArray().objects()

    suspend fun asistenciasPorEvento(idEvento: Int): List<JsonObject> =
        api.asistenciasPorEvento(idEvento).dataArray().objects()

    suspend fun encuestasPorEvento(idEvento: Int): List<JsonObject> =
        api.encuestasPorEvento(idEvento).dataArray().objects()

    // ---- Transformaciones para que Gson produzca los modelos Android ----

    private fun usuarioConRol(element: JsonElement): JsonElement {
        val obj = element.asJsonObject
        val rol = obj.stringOrNull("rol_nombre").orEmpty()
        obj.add("rol", JsonObject().apply { addProperty("nombre", rol) })
        return obj
    }

    private fun proyectoConResponsables(element: JsonElement): JsonElement {
        val obj = element.asJsonObject
        completarIdDocente(obj, "docentes")
        completarIdDocente(obj, "voluntarios")
        return obj
    }

    private fun eventoConResponsables(element: JsonElement): JsonElement {
        completarIdDocente(element.asJsonObject, "responsables")
        return element
    }

    private fun completarIdDocente(obj: JsonObject, lista: String) {
        obj.getAsJsonArray(lista)?.forEach { item ->
            val responsable = item.asJsonObject
            if (!responsable.has("id_docente")) {
                responsable.addProperty(
                    "id_docente",
                    responsable.intOrNull("id_usuario") ?: 0,
                )
            }
        }
    }

    private fun normalizarEvento(body: JsonObject): JsonObject {
        val copia = body.deepCopy()
        listOf("fecha_inicio", "fecha_termino").forEach { campo ->
            val valor = copia.stringOrNull(campo)
            if (valor != null && valor.length == 16 && valor[10] == 'T') {
                copia.addProperty(campo, "$valor:00")
            }
        }
        return copia
    }

    private suspend fun registrarAsistencia(obj: JsonObject) {
        api.registrarAsistencia(
            AsistenciaSyncBody(
                idInscripcion = obj.intOrNull("id_inscripcion") ?: 0,
                latitud = obj.doubleOrNull("latitud"),
                longitud = obj.doubleOrNull("longitud"),
                fechaMarcacion = obj.stringOrNull("fecha_marcacion").orEmpty(),
                estadoValidacion = obj.stringOrNull("estado_validacion") ?: "VALIDADA",
                identificadorOperacion = obj.stringOrNull("identificador_operacion")
                    ?: UUID.randomUUID().toString(),
                registradoPor = obj.stringOrNull("registrado_por"),
            ),
        )
    }

    private suspend fun registrarEncuesta(obj: JsonObject) {
        api.registrarEncuesta(
            EncuestaSyncBody(
                idInscripcion = obj.intOrNull("id_inscripcion") ?: 0,
                calificacion = obj.intOrNull("calificacion") ?: 0,
                utilidad = obj.stringOrNull("utilidad") ?: "MUY_UTIL",
                comentarios = obj.stringOrNull("comentarios"),
                identificadorOperacion = obj.stringOrNull("identificador_operacion")
                    ?: UUID.randomUUID().toString(),
            ),
        )
    }

    // ---- Utilidades de respuesta y filtros tipo PostgREST ----

    private fun Response<JsonElement>.dataArray(): JsonArray {
        if (!isSuccessful) {
            throw BackendException(
                status = code(),
                message = "La API respondió HTTP ${code()}",
            )
        }
        val root = body() ?: return JsonArray()
        val data = if (root.isJsonObject && root.asJsonObject.has("data")) {
            root.asJsonObject.get("data")
        } else {
            root
        }
        return when {
            data == null || data.isJsonNull -> JsonArray()
            data.isJsonArray -> data.asJsonArray
            else -> JsonArray().apply { add(data) }
        }
    }

    private fun JsonArray.objects(): List<JsonObject> =
        mapNotNull { it as? JsonObject }

    private fun JsonArray.mapObjects(transform: (JsonElement) -> JsonElement): JsonArray {
        val resultado = JsonArray()
        forEach { elemento -> resultado.add(transform(elemento)) }
        return resultado
    }

    private fun eqFilter(query: String, name: String): String? =
        query.split("&")
            .firstOrNull { it.startsWith("$name=eq.") }
            ?.substringAfter("$name=eq.")

    private fun eqId(query: String, name: String): Int? =
        eqFilter(query, name)?.toIntOrNull()

    private fun decode(value: String): String =
        runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)

    private fun JsonObject.stringOrNull(name: String): String? =
        get(name)?.takeIf { !it.isJsonNull }?.asString

    private fun JsonObject.intOrNull(name: String): Int? =
        get(name)?.takeIf { !it.isJsonNull }?.asInt

    private fun JsonObject.doubleOrNull(name: String): Double? =
        get(name)?.takeIf { !it.isJsonNull }?.asDouble
}
