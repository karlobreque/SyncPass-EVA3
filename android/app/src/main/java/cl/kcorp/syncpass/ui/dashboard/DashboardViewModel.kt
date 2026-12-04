package cl.kcorp.syncpass.ui.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kcorp.syncpass.data.remote.BackendConfig
import cl.kcorp.syncpass.data.remote.SupabaseConfig
import cl.kcorp.syncpass.data.sync.SyncScheduler
import cl.kcorp.syncpass.domain.repository.RemoteStatus
import cl.kcorp.syncpass.domain.repository.SyncPassRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val pendingSync: Int = 0,
    val syncing: Boolean = false,
    val syncMessage: String? = null,
    val remoteStatus: RemoteStatus = RemoteStatus.LOCAL_ONLY,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val repository: SyncPassRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.remoteStatus.collect { status ->
                _state.update { it.copy(remoteStatus = status) }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                syncNowInternal()
                delay(30_000)
            }
        }
    }

    /** Sincronización manual solicitada desde la barra superior. */
    fun syncNow() {
        if (_state.value.syncing) return
        SyncScheduler.syncNow(context)
        viewModelScope.launch {
            _state.update { it.copy(syncing = true, syncMessage = null) }
            val sincronizados = runCatching { repository.syncPending() }.getOrDefault(0)
            val pendientes = runCatching { repository.pendingCount() }
                .getOrDefault(_state.value.pendingSync)
            val remotoConfigurado = BackendConfig.isConfigured || SupabaseConfig.isConfigured
            val mensaje = when {
                !remotoConfigurado ->
                    "Modo local: los datos quedan en el dispositivo hasta configurar la API o Supabase."

                sincronizados > 0 -> "$sincronizados registro(s) sincronizado(s)."
                pendientes > 0 -> "No se pudo sincronizar. Revisa la conexión."
                else -> "No hay registros pendientes."
            }
            _state.update {
                it.copy(
                    syncing = false,
                    pendingSync = pendientes,
                    syncMessage = mensaje,
                )
            }
        }
    }

    private suspend fun syncNowInternal() {
        runCatching { repository.syncPending() }
        val pending = runCatching { repository.pendingCount() }
            .getOrDefault(_state.value.pendingSync)
        _state.update { it.copy(pendingSync = pending) }
    }
}
