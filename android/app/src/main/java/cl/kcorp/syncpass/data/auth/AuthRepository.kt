package cl.kcorp.syncpass.data.auth

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contrato de autenticación para la capa de presentación.
 *
 * Aísla a los ViewModels de AWS Cognito. Hoy la implementación usa el SDK de
 * Cognito; si mañana se cambia a un endpoint REST propio, solo cambia el
 * repositorio.
 */
interface AuthRepository {
    suspend fun login(
        username: String,
        password: String,
        newPassword: String? = null,
        fullName: String? = null,
        phoneNumber: String? = null,
    ): Result<AuthTokens>

    suspend fun restoreSession(): Result<AuthTokens>?

    fun signOut()
}

@Singleton
class DefaultAuthRepository @Inject constructor(
    @ApplicationContext context: Context,
) : AuthRepository {

    private val cognito = CognitoAuthManager(context)

    override suspend fun login(
        username: String,
        password: String,
        newPassword: String?,
        fullName: String?,
        phoneNumber: String?,
    ): Result<AuthTokens> = cognito.login(
        username = username,
        password = password,
        newPassword = newPassword,
        fullName = fullName,
        phoneNumber = phoneNumber,
    )

    override suspend fun restoreSession(): Result<AuthTokens>? = cognito.restoreSession()

    override fun signOut() = cognito.signOut()
}
