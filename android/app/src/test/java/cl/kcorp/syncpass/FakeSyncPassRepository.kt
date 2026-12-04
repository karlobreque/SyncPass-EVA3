package cl.kcorp.syncpass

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
import cl.kcorp.syncpass.domain.repository.RemoteStatus
import cl.kcorp.syncpass.domain.repository.SyncPassRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * Doble de prueba del repositorio. Devuelve datos vacíos por defecto y solo
 * configura lo que cada prueba necesita observar.
 */
class FakeSyncPassRepository(
    private val usuario: Usuario? = null,
    private val usuarios: List<UsuarioItem> = emptyList(),
    private val roles: List<Rol> = emptyList(),
    /** Es mutable para simular que el backend recibe datos nuevos (por ejemplo desde la web). */
    var eventos: List<Evento> = emptyList(),
    var proyectos: List<Proyecto> = emptyList(),
    private val inscripciones: List<Inscripcion> = emptyList(),
) : SyncPassRepository {

    override val remoteStatus: StateFlow<RemoteStatus> =
        MutableStateFlow(RemoteStatus.LOCAL_ONLY)

    override suspend fun getOrCreateUsuario(email: String, nombre: String, role: Role): Usuario? = usuario

    override suspend fun getUsuarios(): List<UsuarioItem> = usuarios

    override suspend fun getRoles(): List<Rol> = roles

    override suspend fun getDocentes(): List<DocenteRef> = emptyList()

    override suspend fun getVoluntarios(): List<DocenteRef> = emptyList()

    override suspend fun getHistorialResponsables(
        tipoEntidad: String,
        idEntidad: Int,
    ): List<CambioResponsable> = emptyList()

    override suspend fun createUsuario(
        idRol: Int,
        nombreUsuario: String,
        nombreMostrar: String,
        correo: String,
        estado: String,
        rolNombre: String?,
    ): Boolean = false

    override suspend fun updateUsuario(
        idUsuario: Int,
        idRol: Int,
        nombreUsuario: String,
        nombreMostrar: String,
        correo: String,
        estado: String,
        rolNombre: String?,
    ): Boolean = false

    override suspend fun deleteUsuario(idUsuario: Int): Boolean = false

    override suspend fun getProyectosVisiblesPara(usuario: Usuario): List<Proyecto> = proyectos

    override fun observarProyectos(usuario: Usuario): Flow<List<Proyecto>> = flowOf(proyectos)

    override suspend fun getProyectos(): List<Proyecto> = emptyList()

    override suspend fun getProyectosByCoordinador(idUsuario: Int): List<Proyecto> = emptyList()

    override suspend fun getEventosVisiblesPara(usuario: Usuario): List<Evento> = eventos

    override fun observarEventos(usuario: Usuario): Flow<List<Evento>> = flowOf(eventos)

    override fun observarEventosByProyecto(idProyecto: Int): Flow<List<Evento>> = flowOf(eventos)

    override suspend fun createProyecto(
        idCoordinador: Int,
        titulo: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        estado: String,
        docentesIds: List<Int>,
        voluntariosIds: List<Int>,
        creadoPor: String?,
        actor: String?,
    ): Proyecto? = null

    override suspend fun updateProyecto(
        idProyecto: Int,
        titulo: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        estado: String,
        docentesIds: List<Int>,
        voluntariosIds: List<Int>,
        actor: String?,
    ): Proyecto? = null

    override suspend fun deleteProyecto(idProyecto: Int): Boolean = false

    override suspend fun getEventos(): List<Evento> = eventos

    override suspend fun getEventosByProyecto(idProyecto: Int): List<Evento> = eventos

    override suspend fun createEvento(
        idProyecto: Int,
        nombre: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        cuposMaximos: Int,
        recinto: String?,
        direccion: String?,
        region: String?,
        comuna: String?,
        latitud: Double?,
        longitud: Double?,
        radioValidacionMetros: Int,
        estado: String,
        docentesIds: List<Int>,
        voluntariosIds: List<Int>,
        creadoPor: String?,
        actor: String?,
    ): Evento? = null

    override suspend fun updateEvento(
        idEvento: Int,
        nombre: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        cuposMaximos: Int,
        recinto: String?,
        direccion: String?,
        region: String?,
        comuna: String?,
        latitud: Double?,
        longitud: Double?,
        radioValidacionMetros: Int,
        estado: String,
        docentesIds: List<Int>,
        voluntariosIds: List<Int>,
        actor: String?,
    ): Evento? = null

    override suspend fun updateEventoUbicacion(
        idEvento: Int,
        latitud: Double?,
        longitud: Double?,
        radioValidacionMetros: Int,
    ): Boolean = false

    override suspend fun deleteEvento(idEvento: Int): Boolean = false

    override suspend fun getInscripciones(idUsuario: Int): List<Inscripcion> = inscripciones

    override fun observarInscripciones(idUsuario: Int): Flow<List<Inscripcion>> = flowOf(inscripciones)

    override suspend fun inscribirse(idUsuario: Int, idEvento: Int): Inscripcion? = null

    override suspend fun desinscribirse(idUsuario: Int, idEvento: Int): Boolean = false

    override suspend fun getInscritosByEvento(idEvento: Int): List<Inscrito> = emptyList()

    override fun observarInscritosByEvento(idEvento: Int): Flow<List<Inscrito>> = flowOf(emptyList())

    override suspend fun registrarAsistencia(
        idInscripcion: Int,
        latitud: Double?,
        longitud: Double?,
        estadoValidacion: String,
        registradoPor: String?,
    ): Result<Boolean> = Result.success(false)

    override suspend fun registrarEncuesta(
        idInscripcion: Int,
        calificacion: Int,
        utilidad: String,
        comentarios: String?,
    ): Result<Boolean> = Result.success(false)

    override suspend fun syncPending(): Int = 0

    override suspend fun pendingCount(): Int = 0

    override suspend fun getMetricasEvento(idEvento: Int): MetricasEvento = MetricasEvento()
}
