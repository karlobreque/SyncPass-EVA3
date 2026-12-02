package cl.kcorp.syncpass.data.auth

/**
 * Último access token de Cognito de la sesión activa.
 *
 * Lo escribe MainActivity al iniciar/cerrar sesión y lo lee el interceptor de
 * la API REST para enviar `Authorization: Bearer ...` cuando el backend está
 * detrás de API Gateway o tiene Cognito habilitado.
 */
object SessionTokenStore {

    @Volatile
    var accessToken: String? = null

    fun set(token: String?) {
        accessToken = token?.takeIf { it.isNotBlank() }
    }

    fun clear() {
        accessToken = null
    }
}
