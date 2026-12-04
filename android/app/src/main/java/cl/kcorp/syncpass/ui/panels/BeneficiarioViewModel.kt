package cl.kcorp.syncpass.ui.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kcorp.syncpass.data.auth.UserSession
import cl.kcorp.syncpass.data.model.Encuesta
import cl.kcorp.syncpass.data.model.Evento
import cl.kcorp.syncpass.data.model.Inscripcion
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class BeneficiarioUiState(
    val tab: Int = 0,
    val usuario: Usuario? = null,
    val eventos: List<Evento> = emptyList(),
    val inscripciones: List<Inscripcion> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val notice: String? = null,
    val qrEvento: Int? = null,
    val encuestaEvento: Int? = null,
    val calificacion: Int = 4,
    val comentarios: String = "",
)

@HiltViewModel
class BeneficiarioViewModel @Inject constructor(
    private val repository: SyncPassRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BeneficiarioUiState())
    val state: StateFlow<BeneficiarioUiState> = _state.asStateFlow()

    private var loadedEmail: String? = null
    private var eventosJob: Job? = null
    private var inscripcionesJob: Job? = null

    fun load(session: UserSession) {
        if (loadedEmail == session.email) return
        loadedEmail = session.email
        cargarDatos(session)
    }

    /**
     * Relee eventos e inscripciones. Sin esto, un evento creado desde la web
     * no aparecia hasta reiniciar la sesion de la app.
     */
    fun refresh(session: UserSession) {
        cargarDatos(session)
    }

    private fun cargarDatos(session: UserSession) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val usuario = repository.getOrCreateUsuario(
                session.email,
                session.name,
                session.role,
            )
            val eventos = repository.getEventos()
            val inscripciones = if (usuario != null) {
                repository.getInscripciones(usuario.idUsuario)
            } else {
                emptyList()
            }
            _state.update {
                it.copy(
                    usuario = usuario,
                    eventos = eventos,
                    inscripciones = inscripciones,
                    loading = false,
                    error = if (usuario == null && SupabaseConfig.isConfigured) {
                        "No se pudo cargar tu usuario desde Supabase."
                    } else {
                        null
                    },
                )
            }
            if (usuario != null) {
                observarEventos(usuario)
                observarInscripciones(usuario.idUsuario)
            }
        }
    }

    private fun observarEventos(usuario: Usuario) {
        eventosJob?.cancel()
        eventosJob = viewModelScope.launch {
            repository.observarEventos(usuario).collect { eventos ->
                _state.update { it.copy(eventos = eventos) }
            }
        }
    }

    private fun observarInscripciones(idUsuario: Int) {
        inscripcionesJob?.cancel()
        inscripcionesJob = viewModelScope.launch {
            repository.observarInscripciones(idUsuario).collect { inscripciones ->
                _state.update { it.copy(inscripciones = inscripciones) }
            }
        }
    }

    fun selectTab(index: Int) {
        _state.update { it.copy(tab = index) }
    }

    fun inscribirse(evento: Evento) {
        val usuario = _state.value.usuario ?: return
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (evento.fechaInicio.take(10) < hoy) {
            _state.update { it.copy(error = "El evento ya finalizó; no es posible inscribirse.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(error = null, notice = null) }
            val inscripcion = repository.inscribirse(usuario.idUsuario, evento.idEvento)
            if (inscripcion != null) {
                _state.update {
                    it.copy(
                        inscripciones = it.inscripciones.filterNot { i ->
                            i.idEvento == evento.idEvento
                        } + inscripcion,
                        qrEvento = evento.idEvento,
                        tab = 2,
                    )
                }
            } else {
                _state.update { it.copy(error = "No se pudo completar la inscripción.") }
            }
        }
    }

    fun desinscribirse(evento: Evento) {
        val usuario = _state.value.usuario ?: return
        viewModelScope.launch {
            _state.update { it.copy(error = null, notice = null) }
            val ok = repository.desinscribirse(usuario.idUsuario, evento.idEvento)
            if (ok) {
                _state.update {
                    it.copy(
                        inscripciones = it.inscripciones.map { inscripcion ->
                            if (inscripcion.idEvento == evento.idEvento) {
                                inscripcion.copy(estado = "CANCELADO")
                            } else {
                                inscripcion
                            }
                        },
                    )
                }
            } else {
                _state.update { it.copy(error = "No se pudo anular la inscripción.") }
            }
        }
    }

    fun verQr(evento: Evento) {
        _state.update { it.copy(qrEvento = evento.idEvento, tab = 2) }
    }

    fun toggleEncuesta(idEvento: Int) {
        _state.update {
            it.copy(
                encuestaEvento = if (it.encuestaEvento == idEvento) null else idEvento,
            )
        }
    }

    fun setCalificacion(valor: Int) {
        _state.update { it.copy(calificacion = valor) }
    }

    fun setComentarios(valor: String) {
        _state.update { it.copy(comentarios = valor) }
    }

    fun enviarEncuesta(evento: Evento) {
        val state = _state.value
        val inscripcion = state.inscripciones.firstOrNull { it.idEvento == evento.idEvento }
            ?: return
        viewModelScope.launch {
            _state.update { it.copy(error = null, notice = null) }
            val resultado = repository.registrarEncuesta(
                idInscripcion = inscripcion.idInscripcion,
                calificacion = state.calificacion,
                comentarios = state.comentarios,
            )
            if (resultado.isSuccess) {
                _state.update {
                    it.copy(
                        inscripciones = it.inscripciones.map { item ->
                            if (item.idEvento == evento.idEvento) {
                                item.copy(
                                    encuesta = Encuesta(
                                        calificacion = state.calificacion,
                                        utilidad = "MUY_UTIL",
                                        comentarios = state.comentarios.ifBlank { null },
                                    ),
                                )
                            } else {
                                item
                            }
                        },
                        encuestaEvento = null,
                        comentarios = "",
                        calificacion = 4,
                        error = null,
                        notice = if (resultado.getOrNull() == true) {
                            "Encuesta enviada correctamente."
                        } else {
                            "Encuesta guardada localmente. Se enviará al recuperar conexión."
                        },
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        notice = null,
                        error = "No se pudo enviar la encuesta.",
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun clearNotice() {
        _state.update { it.copy(notice = null) }
    }
}
