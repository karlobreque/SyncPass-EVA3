package cl.kcorp.syncpass.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cl.kcorp.syncpass.data.remote.BackendConfig
import cl.kcorp.syncpass.data.remote.SupabaseConfig
import cl.kcorp.syncpass.domain.repository.SyncPassRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * WorkManager se ejecuta fuera del grafo de Compose, por lo que obtiene el
 * repositorio mediante un entry point de Hilt.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface SyncWorkerEntryPoint {
    fun repository(): SyncPassRepository
}

/** Reglas puras de reintento, testeables sin Android. */
object SyncPolicy {
    const val MAX_INTENTOS = 5

    fun debeReintentar(
        pendientes: Int,
        remotoConfigurado: Boolean,
        intento: Int,
    ): Boolean = pendientes > 0 && remotoConfigurado && intento < MAX_INTENTOS
}

class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repository = EntryPointAccessors.fromApplication(
            applicationContext,
            SyncWorkerEntryPoint::class.java,
        ).repository()

        return runCatching {
            val sincronizados = repository.syncPending()
            val pendientes = repository.pendingCount()
            sincronizados to pendientes
        }.fold(
            onSuccess = { (sincronizados, pendientes) ->
                SyncNotifications.notifyPending(applicationContext, pendientes)
                if (sincronizados > 0) {
                    SyncNotifications.notifySynced(applicationContext, sincronizados)
                }
                val remotoConfigurado = BackendConfig.isConfigured || SupabaseConfig.isConfigured
                if (SyncPolicy.debeReintentar(pendientes, remotoConfigurado, runAttemptCount)) {
                    Result.retry()
                } else {
                    Result.success()
                }
            },
            onFailure = {
                if (runAttemptCount < SyncPolicy.MAX_INTENTOS) {
                    Result.retry()
                } else {
                    SyncNotifications.notifyError(applicationContext)
                    Result.failure()
                }
            },
        )
    }
}
