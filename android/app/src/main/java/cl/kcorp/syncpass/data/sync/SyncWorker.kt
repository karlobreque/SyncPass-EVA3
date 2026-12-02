package cl.kcorp.syncpass.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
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
            repository.syncPending()
            repository.pendingCount()
        }.fold(
            onSuccess = { pending ->
                if (pending > 0 && SupabaseConfig.isConfigured && runAttemptCount < 5) {
                    Result.retry()
                } else {
                    Result.success()
                }
            },
            onFailure = {
                if (runAttemptCount < 5) Result.retry() else Result.failure()
            },
        )
    }
}
