package cl.kcorp.syncpass.ui.login

import cl.kcorp.syncpass.data.auth.AuthTokens

/**
 * Estado único e inmutable de la pantalla de login.
 *
 * La UI solo lo observa y envía eventos al ViewModel; no muta campos desde
 * Composables.
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val newPassword: String = "",
    val fullName: String = "",
    val phoneNumber: String = "+56912345678",
    val passwordVisible: Boolean = false,
    val newPasswordVisible: Boolean = false,
    val isNewPasswordRequired: Boolean = false,
    val wasPasswordChangedSuccessfully: Boolean = false,
    val isNameRequired: Boolean = false,
    val isPhoneRequired: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val authTokens: AuthTokens? = null,
) {
    val titulo: String
        get() = if (isNewPasswordRequired) "Actualiza tu contraseña" else "Bienvenido de nuevo"

    val subtitulo: String
        get() = if (isNewPasswordRequired) {
            "Tu cuenta requiere una contraseña permanente para continuar."
        } else {
            "Ingresa con tu cuenta institucional para continuar."
        }

    val textoBoton: String
        get() = if (isNewPasswordRequired) "Establecer nueva contraseña" else "Iniciar sesión"
}
