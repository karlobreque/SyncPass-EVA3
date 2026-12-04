package cl.kcorp.syncpass.ui.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kcorp.syncpass.data.auth.UserSession
import cl.kcorp.syncpass.data.location.LocationValidator
import cl.kcorp.syncpass.data.model.CambioResponsable
import cl.kcorp.syncpass.data.model.DocenteRef
import cl.kcorp.syncpass.data.model.Evento
import cl.kcorp.syncpass.data.model.EventoInput
import cl.kcorp.syncpass.data.model.MetricasEvento
import cl.kcorp.syncpass.data.model.Proyecto
import cl.kcorp.syncpass.data.model.Usuario
import cl.kcorp.syncpass.data.remote.SupabaseConfig
import cl.kcorp.syncpass.domain.repository.SyncPassRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DocenteUiState(
    val usuario: Usuario? = null,
    val proyectos: List<Proyecto> = emptyList(),
    val docentes: List<DocenteRef> = emptyList(),
    val voluntarios: List<DocenteRef> = emptyList(),
    val selectedProyectoId: Int? = null,
    val eventos: List<Evento> = emptyList(),
    val eventosLoading: Boolean = false,
    val eventosPorProyecto: Map<Int, Int> = emptyMap(),
    val metricas: Map<Int, MetricasEvento> = emptyMap(),
    val loading: Boolean = true,
    val error: String? = null,
    val historialResponsables: List<CambioResponsable> = emptyList(),
    val historialTitulo: String? = null,
)

@HiltViewModel
class DocenteViewModel @Inject constructor(
    private val repository: SyncPassRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DocenteUiState())
    val state: StateFlow<DocenteUiState> = _state.asStateFlow()

    private var loadedEmail: String? = null
    private var creador: String = ""
    private var proyectosJob: Job? = null
    private var eventosJob: Job? = null

    fun load(session: UserSession) {
        if (loadedEmail == session.email) return
        loadedEmail = session.email
        cargarDatos(session)
    }

    /**
     * Vuelve a leer proyectos y eventos desde el backend.
     *
     * La app es local-first: Room solo cambia cuando la propia app escribe.
     * Sin este refresco, un evento creado desde la web no aparecia en Android
     * hasta reiniciar la sesion.
     */
    fun refresh(session: UserSession) {
        cargarDatos(session)
    }

    private fun cargarDatos(session: UserSession) {
        creador = session.name.ifBlank { session.email }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val usuario = repository.getOrCreateUsuario(
                session.email,
                session.name,
                session.role,
            )
            val docentes = repository.getDocentes().toMutableList()
            if (usuario != null &&
                usuario.idRol == 2 &&
                docentes.none { it.idDocente == usuario.idUsuario }
            ) {
                docentes.add(
                    0,
                    DocenteRef(
                        usuario.idUsuario,
                        usuario.nombreMostrar,
                        usuario.correo,
                        "DOCENTE",
                    ),
                )
            }
            val voluntarios = repository.getVoluntarios()
            val proyectos = if (usuario != null) {
                repository.getProyectosVisiblesPara(usuario)
            } else {
                emptyList()
            }
            val selected = _state.value.selectedProyectoId
                ?.takeIf { id -> proyectos.any { it.idProyecto == id } }
                ?: proyectos.firstOrNull()?.idProyecto
            val eventosPorProyecto = repository.getEventos()
                .filter { evento -> proyectos.any { it.idProyecto == evento.idProyecto } }
                .groupingBy { it.idProyecto }
                .eachCount()

            _state.update {
                it.copy(
                    usuario = usuario,
                    proyectos = proyectos,
                    docentes = docentes,
                    voluntarios = voluntarios,
                    selectedProyectoId = selected,
                    eventosPorProyecto = eventosPorProyecto,
                    error = if (usuario == null && SupabaseConfig.isConfigured) {
                        "No se pudo cargar el usuario desde Supabase."
                    } else {
                        null
                    },
                )
            }

            if (selected != null) {
                loadEventosInternal(selected)
            } else {
                _state.update {
                    it.copy(
                        eventos = emptyList(),
                        eventosLoading = false,
                        metricas = emptyMap(),
                    )
                }
            }
            if (usuario != null) startProyectosFlow(usuario)
            _state.update { it.copy(loading = false) }
        }
    }

    private fun startProyectosFlow(usuario: Usuario) {
        proyectosJob?.cancel()
        proyectosJob = viewModelScope.launch {
            repository.observarProyectos(usuario).collect { proyectos ->
                val anterior = _state.value.selectedProyectoId
                val selected = anterior
                    ?.takeIf { id -> proyectos.any { it.idProyecto == id } }
                    ?: proyectos.firstOrNull()?.idProyecto
                _state.update {
                    it.copy(
                        proyectos = proyectos,
                        selectedProyectoId = selected,
                    )
                }
                if (selected != null && selected != anterior) {
                    loadEventosInternal(selected)
                }
            }
        }
    }

    fun selectProyecto(idProyecto: Int) {
        _state.update {
            it.copy(
                selectedProyectoId = idProyecto,
                eventos = emptyList(),
                eventosLoading = true,
                metricas = emptyMap(),
            )
        }
        viewModelScope.launch { loadEventosInternal(idProyecto) }
    }

    fun refreshEventos() {
        val idProyecto = _state.value.selectedProyectoId ?: return
        viewModelScope.launch { loadEventosInternal(idProyecto) }
    }

    fun createProyecto(
        titulo: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        docentesIds: List<Int>,
        voluntariosIds: List<Int>,
    ) {
        val usuario = _state.value.usuario ?: return
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val proyecto = repository.createProyecto(
                idCoordinador = usuario.idUsuario,
                titulo = titulo,
                descripcion = descripcion,
                fechaInicio = fechaInicio,
                fechaTermino = fechaTermino,
                docentesIds = docentesIds,
                voluntariosIds = voluntariosIds,
                creadoPor = creador,
                actor = creador,
            )
            if (proyecto != null) {
                _state.update {
                    it.copy(
                        proyectos = listOf(proyecto) + it.proyectos,
                        selectedProyectoId = proyecto.idProyecto,
                    )
                }
                loadEventosInternal(proyecto.idProyecto)
            } else {
                _state.update {
                    it.copy(error = "No se pudo crear el proyecto. Revisa la conexión o las políticas de Supabase.")
                }
            }
        }
    }

    fun updateProyecto(
        proyecto: Proyecto,
        titulo: String,
        descripcion: String?,
        fechaInicio: String,
        fechaTermino: String,
        estado: String,
        docentesIds: List<Int>,
        voluntariosIds: List<Int>,
    ) {
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val updated = repository.updateProyecto(
                idProyecto = proyecto.idProyecto,
                titulo = titulo,
                descripcion = descripcion,
                fechaInicio = fechaInicio,
                fechaTermino = fechaTermino,
                estado = estado,
                docentesIds = docentesIds,
                voluntariosIds = voluntariosIds,
                actor = creador,
            )
            if (updated != null) {
                _state.update {
                    it.copy(
                        proyectos = it.proyectos.map { p ->
                            if (p.idProyecto == updated.idProyecto) updated else p
                        },
                    )
                }
            } else {
                _state.update { it.copy(error = "No se pudo actualizar el proyecto.") }
            }
        }
    }

    fun deleteProyecto(proyecto: Proyecto) {
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val ok = repository.deleteProyecto(proyecto.idProyecto)
            if (ok) {
                val remaining = _state.value.proyectos.filter { it.idProyecto != proyecto.idProyecto }
                val selected = if (_state.value.selectedProyectoId == proyecto.idProyecto) {
                    remaining.firstOrNull()?.idProyecto
                } else {
                    _state.value.selectedProyectoId
                }
                _state.update {
                    it.copy(
                        proyectos = remaining,
                        selectedProyectoId = selected,
                        eventosPorProyecto = it.eventosPorProyecto - proyecto.idProyecto,
                        eventos = if (selected == null) emptyList() else it.eventos,
                        metricas = if (selected == null) emptyMap() else it.metricas,
                    )
                }
                if (selected != null) {
                    loadEventosInternal(selected)
                }
            } else {
                _state.update { it.copy(error = "No se pudo eliminar el proyecto.") }
            }
        }
    }

    fun createEvento(idProyecto: Int, input: EventoInput) {
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val evento = repository.createEvento(
                idProyecto = idProyecto,
                nombre = input.nombre,
                descripcion = input.descripcion,
                fechaInicio = input.fechaInicio,
                fechaTermino = input.fechaTermino,
                cuposMaximos = input.cuposMaximos,
                recinto = input.recinto,
                direccion = input.direccion,
                region = input.region,
                comuna = input.comuna,
                latitud = input.latitud,
                longitud = input.longitud,
                radioValidacionMetros = input.radioValidacionMetros,
                estado = input.estado,
                docentesIds = input.docentesIds,
                voluntariosIds = input.voluntariosIds,
                creadoPor = creador,
                actor = creador,
            )
            if (evento != null) {
                loadEventosInternal(idProyecto)
            } else {
                _state.update { it.copy(error = "No se pudo crear el evento.") }
            }
        }
    }

    fun updateEvento(evento: Evento, input: EventoInput) {
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val updated = repository.updateEvento(
                idEvento = evento.idEvento,
                nombre = input.nombre,
                descripcion = input.descripcion,
                fechaInicio = input.fechaInicio,
                fechaTermino = input.fechaTermino,
                cuposMaximos = input.cuposMaximos,
                recinto = input.recinto,
                direccion = input.direccion,
                region = input.region,
                comuna = input.comuna,
                latitud = input.latitud,
                longitud = input.longitud,
                radioValidacionMetros = input.radioValidacionMetros,
                estado = input.estado,
                docentesIds = input.docentesIds,
                voluntariosIds = input.voluntariosIds,
                actor = creador,
            )
            if (updated != null) {
                _state.update {
                    it.copy(
                        eventos = it.eventos.map { e ->
                            if (e.idEvento == updated.idEvento) updated else e
                        },
                    )
                }
            } else {
                _state.update { it.copy(error = "No se pudo actualizar el evento.") }
            }
        }
    }

    /**
     * Configura o quita el punto GPS del evento sin tocar el resto del formulario.
     * No es obligatorio para crear el evento: si se omite, la asistencia se
     * registra como `SIN_VALIDACION`.
     */
    fun configurarUbicacion(
        evento: Evento,
        latitud: Double?,
        longitud: Double?,
        radioMetros: Int,
    ) {
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val ok = repository.updateEventoUbicacion(
                idEvento = evento.idEvento,
                latitud = latitud,
                longitud = longitud,
                radioValidacionMetros = radioMetros,
            )
            if (ok) {
                val radio = LocationValidator.normalizarRadio(radioMetros)
                _state.update { current ->
                    current.copy(
                        eventos = current.eventos.map { e ->
                            if (e.idEvento == evento.idEvento) {
                                e.copy(
                                    latitud = latitud,
                                    longitud = longitud,
                                    radioValidacionMetros = radio,
                                )
                            } else {
                                e
                            }
                        },
                    )
                }
            } else {
                _state.update { it.copy(error = "No se pudo guardar la ubicación del evento.") }
            }
        }
    }

    fun deleteEvento(evento: Evento) {
        viewModelScope.launch {
            _state.update { it.copy(error = null) }
            val ok = repository.deleteEvento(evento.idEvento)
            if (ok) {
                _state.update {
                    it.copy(
                        eventos = it.eventos.filter { e -> e.idEvento != evento.idEvento },
                        metricas = it.metricas - evento.idEvento,
                        eventosPorProyecto = it.eventosPorProyecto + (
                            evento.idProyecto to (it.eventos.count { e -> e.idEvento != evento.idEvento })
                            ),
                    )
                }
            } else {
                _state.update { it.copy(error = "No se pudo eliminar el evento.") }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun cargarHistorial(tipoEntidad: String, idEntidad: Int, titulo: String) {
        viewModelScope.launch {
            val historial = repository.getHistorialResponsables(tipoEntidad, idEntidad)
            _state.update {
                it.copy(
                    historialResponsables = historial,
                    historialTitulo = titulo,
                )
            }
        }
    }

    fun cerrarHistorial() {
        _state.update {
            it.copy(
                historialResponsables = emptyList(),
                historialTitulo = null,
            )
        }
    }

    private suspend fun loadEventosInternal(idProyecto: Int) {
        val eventos = repository.getEventosByProyecto(idProyecto)
        val metricas = eventos.associate { evento ->
            evento.idEvento to repository.getMetricasEvento(evento.idEvento)
        }
        _state.update {
            it.copy(
                eventos = eventos,
                eventosLoading = false,
                metricas = metricas,
                eventosPorProyecto = it.eventosPorProyecto + (idProyecto to eventos.size),
            )
        }
        startEventosFlow(idProyecto)
    }

    private fun startEventosFlow(idProyecto: Int) {
        eventosJob?.cancel()
        eventosJob = viewModelScope.launch {
            repository.observarEventosByProyecto(idProyecto).collect { eventos ->
                val metricas = eventos.associate { evento ->
                    evento.idEvento to repository.getMetricasEvento(evento.idEvento)
                }
                _state.update {
                    it.copy(
                        eventos = eventos,
                        eventosLoading = false,
                        metricas = metricas,
                        eventosPorProyecto = it.eventosPorProyecto + (idProyecto to eventos.size),
                    )
                }
            }
        }
    }
}
