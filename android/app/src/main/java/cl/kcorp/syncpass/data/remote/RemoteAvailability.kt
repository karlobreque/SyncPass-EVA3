package cl.kcorp.syncpass.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import cl.kcorp.syncpass.domain.repository.RemoteStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

interface RemoteAvailability {
    /** Estado observable para que la UI muestre si se está usando Room. */
    val status: StateFlow<RemoteStatus>

    /**
     * Indica si se puede usar la fuente remota. Incluye una comprobación real
     * del backend (no solo de la red): así, con wifi/5G activo pero la API
     * caída, la app cambia a Room sin esperar los timeouts de cada consulta.
     */
    suspend fun isAvailable(): Boolean

    /** Marca el backend como caído tras un error de conectividad real. */
    fun markUnreachable()
}

@Singleton
class DefaultRemoteAvailability @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: SyncPassBackendApi,
) : RemoteAvailability {

    private val _status = MutableStateFlow(
        if (BackendConfig.isConfigured || SupabaseConfig.isConfigured) {
            RemoteStatus.ONLINE
        } else {
            RemoteStatus.LOCAL_ONLY
        },
    )
    override val status: StateFlow<RemoteStatus> = _status.asStateFlow()

    private val mutex = Mutex()
    private var lastCheckAt = 0L
    private var lastResult = false

    override suspend fun isAvailable(): Boolean {
        if (!BackendConfig.isConfigured && !SupabaseConfig.isConfigured) {
            _status.value = RemoteStatus.LOCAL_ONLY
            return false
        }
        if (!isOnline()) {
            _status.value = RemoteStatus.OFFLINE
            return false
        }

        // Supabase no expone un health propio: la red disponible es la señal.
        if (!BackendConfig.isConfigured) {
            return checkWithoutProbe()
        }

        return mutex.withLock {
            val ahora = System.currentTimeMillis()
            if (lastCheckAt > 0 && ahora - lastCheckAt < CHECK_INTERVAL_MS) {
                return@withLock lastResult
            }

            val alcanzable = withTimeoutOrNull(HEALTH_TIMEOUT_MS) {
                sondeaAlcance()
            } ?: false

            lastCheckAt = ahora
            lastResult = alcanzable
            _status.value = if (alcanzable) RemoteStatus.ONLINE else RemoteStatus.OFFLINE
            alcanzable
        }
    }

    /**
     * Comprueba que el backend responde.
     *
     * No basta con mirar `/actuator/health`: en el despliegue con Cognito y
     * API Gateway ese endpoint puede no estar expuesto (404/500) o exigir
     * token (401/403). En ambos casos el backend **sí** está vivo, así que se
     * cae a un endpoint de datos que existe en todos los entornos. Solo un 5xx
     * en la sonda de datos (o un fallo de red) se considera caída real.
     */
    private suspend fun sondeaAlcance(): Boolean {
        val salud = runCatching { api.health() }.getOrNull() ?: return false
        if (salud.isSuccessful) return true
        // El backend responde pero exige token: está arriba.
        if (salud.code() == 401 || salud.code() == 403) return true
        // El actuator no está expuesto en este despliegue: se prueba con datos.
        if (salud.code() == 404 || salud.code() == 500) return sondeaConDatos()
        return false
    }

    private suspend fun sondeaConDatos(): Boolean {
        val datos = runCatching { api.roles() }.getOrNull() ?: return false
        return datos.isSuccessful || datos.code() == 401 || datos.code() == 403
    }

    override fun markUnreachable() {
        if (!BackendConfig.isConfigured && !SupabaseConfig.isConfigured) {
            _status.value = RemoteStatus.LOCAL_ONLY
            return
        }
        lastCheckAt = System.currentTimeMillis()
        lastResult = false
        _status.value = RemoteStatus.OFFLINE
    }

    /**
     * Para Supabase solo se puede inferir: si no hay red se marca OFFLINE y,
     * tras un error de escritura/lectura, se respeta el enfriamiento antes de
     * volver a intentar.
     */
    private fun checkWithoutProbe(): Boolean {
        val ahora = System.currentTimeMillis()
        if (lastCheckAt > 0 && ahora - lastCheckAt < CHECK_INTERVAL_MS && !lastResult) {
            _status.value = RemoteStatus.OFFLINE
            return false
        }
        lastCheckAt = ahora
        lastResult = true
        _status.value = RemoteStatus.ONLINE
        return true
    }

    private fun isOnline(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return true
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private companion object {
        /** Se reutiliza la última comprobación para no golpear el health. */
        const val CHECK_INTERVAL_MS = 10_000L

        /** El health debe responder rápido; si no, se asume caído. */
        const val HEALTH_TIMEOUT_MS = 5_000L
    }
}
