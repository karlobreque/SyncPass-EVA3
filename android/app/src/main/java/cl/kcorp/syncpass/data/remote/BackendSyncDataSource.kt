package cl.kcorp.syncpass.data.remote

import javax.inject.Inject
import javax.inject.Singleton
import retrofit2.Response

class BackendException(
    val status: Int,
    message: String,
) : Exception(message)

/** Adaptador entre la cola offline y la API REST de Spring Boot. */
interface BackendSyncDataSource {
    suspend fun registrarAsistencia(body: AsistenciaSyncBody)
    suspend fun registrarEncuesta(body: EncuestaSyncBody)
}

@Singleton
class DefaultBackendSyncDataSource @Inject constructor(
    private val api: SyncPassBackendApi,
) : BackendSyncDataSource {

    override suspend fun registrarAsistencia(body: AsistenciaSyncBody) {
        verificar(api.registrarAsistencia(body))
    }

    override suspend fun registrarEncuesta(body: EncuestaSyncBody) {
        verificar(api.registrarEncuesta(body))
    }

    private fun verificar(response: Response<Unit>) {
        if (!response.isSuccessful) {
            throw BackendException(
                status = response.code(),
                message = "La API respondió HTTP ${response.code()}",
            )
        }
    }
}
