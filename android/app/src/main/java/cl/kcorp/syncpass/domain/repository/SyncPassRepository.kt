package cl.kcorp.syncpass.domain.repository

import cl.kcorp.syncpass.data.auth.Role
import cl.kcorp.syncpass.data.model.CambioResponsable
import cl.kcorp.syncpass.data.model.DocenteRef
import cl.kcorp.syncpass.data.model.Evento
import cl.kcorp.syncpass.data.model.Inscripcion
import cl.kcorp.syncpass.data.model.Inscrito
import cl.kcorp.syncpass.data.model.MetricasEvento
import cl.kcorp.syncpass.data.model.Proyecto
import cl.kcorp.syncpass.data.model.Rol
import cl.kcorp.syncpass.data.model.Usuario
import cl.kcorp.syncpass.data.model.UsuarioItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de datos de SyncPass.
 *
 * Los ViewModels dependen de esta interfaz y no de la implementación concreta.
 * Así se pueden sustituir Room/Supabase por un repositorio falso en pruebas.
 */
interface SyncPassRepository {

    /** Estado de la fuente remota; permite avisar en la UI que se usa Room. */
    val remoteStatus: StateFlow<RemoteStatus>

    suspend fun getOrCreateUsuario(email: String, nombre: String, role: Role): Usuario?

    suspend fun getUsuarios(): List<UsuarioItem>

    suspend fun getRoles(): List<Rol>

    suspend fun getDocentes(): List<DocenteRef>

    suspend fun getVoluntarios(): List<DocenteRef>

    suspend fun getHistorialResponsables(
        tipoEntidad: String,
        idEntidad: Int,
    ): List<CambioResponsable>

    suspend fun createUsuario(
        idRol: Int,
        nombreUsuario: String,
        nombreMostrar: String,
        correo: String,
        estado: String = "ACTIVO",
        rolNombre: String? = null,
    ): Boolean

    suspend fun updateUsuario(
        idUsuario: Int,
        idRol: Int,
        nombreUsuario: String,
        nombreMostrar: String,
        correo: String,
        estado: String,
        rolNombre: String? = null,
    ): Boolean

    suspend fun deleteUsuario(idUsuario: Int): Boolean

    suspend fun getProyectosVisiblesPara(usuario: Usuario): List<Proyecto>

    fun observarProyectos(usuario: Usuario): Flow<List<Proyecto>>

    suspend fun getProyectos(): List<Proyecto>

    suspend fun getProyectosByCoordinador(idUsuario: Int): List<Proyecto>

    suspend fun getEventosVisiblesPara(usuario: Usuario): List<Evento>

    fun observarEventos(usuario: Usuario): Flow<List<Evento>>

    fun observarEventosByProyecto(idProyecto: Int): Flow<List<Evento>>

    suspend fun createProyecto(
        idCoordinador: Int,
        titulo: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        estado: String = "PLANIFICADO",
        docentesIds: List<Int> = emptyList(),
        voluntariosIds: List<Int> = emptyList(),
        creadoPor: String? = null,
        actor: String? = null,
    ): Proyecto?

    suspend fun updateProyecto(
        idProyecto: Int,
        titulo: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        estado: String,
        docentesIds: List<Int> = emptyList(),
        voluntariosIds: List<Int> = emptyList(),
        actor: String? = null,
    ): Proyecto?

    suspend fun deleteProyecto(idProyecto: Int): Boolean

    suspend fun getEventos(): List<Evento>

    suspend fun getEventosByProyecto(idProyecto: Int): List<Evento>

    suspend fun createEvento(
        idProyecto: Int,
        nombre: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        cuposMaximos: Int,
        recinto: String?,
        direccion: String? = null,
        region: String? = null,
        comuna: String? = null,
        latitud: Double? = null,
        longitud: Double? = null,
        radioValidacionMetros: Int = 100,
        estado: String = "PROGRAMADO",
        docentesIds: List<Int> = emptyList(),
        voluntariosIds: List<Int> = emptyList(),
        creadoPor: String? = null,
        actor: String? = null,
    ): Evento?

    suspend fun updateEvento(
        idEvento: Int,
        nombre: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        cuposMaximos: Int,
        recinto: String?,
        direccion: String? = null,
        region: String? = null,
        comuna: String? = null,
        latitud: Double? = null,
        longitud: Double? = null,
        radioValidacionMetros: Int = 100,
        estado: String,
        docentesIds: List<Int> = emptyList(),
        voluntariosIds: List<Int> = emptyList(),
        actor: String? = null,
    ): Evento?

    suspend fun updateEventoUbicacion(
        idEvento: Int,
        latitud: Double?,
        longitud: Double?,
        radioValidacionMetros: Int,
    ): Boolean

    suspend fun deleteEvento(idEvento: Int): Boolean

    suspend fun getInscripciones(idUsuario: Int): List<Inscripcion>

    fun observarInscripciones(idUsuario: Int): Flow<List<Inscripcion>>

    suspend fun inscribirse(idUsuario: Int, idEvento: Int): Inscripcion?

    suspend fun desinscribirse(idUsuario: Int, idEvento: Int): Boolean

    suspend fun getInscritosByEvento(idEvento: Int): List<Inscrito>

    fun observarInscritosByEvento(idEvento: Int): Flow<List<Inscrito>>

    suspend fun registrarAsistencia(
        idInscripcion: Int,
        latitud: Double? = null,
        longitud: Double? = null,
        estadoValidacion: String = "VALIDADA",
        registradoPor: String? = null,
    ): Result<Boolean>

    suspend fun registrarEncuesta(
        idInscripcion: Int,
        calificacion: Int,
        utilidad: String = "MUY_UTIL",
        comentarios: String? = null,
    ): Result<Boolean>

    suspend fun syncPending(): Int

    suspend fun pendingCount(): Int

    suspend fun getMetricasEvento(idEvento: Int): MetricasEvento
}
