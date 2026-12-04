package cl.kcorp.syncpass.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kcorp.syncpass.data.auth.AuthRepository
import cl.kcorp.syncpass.data.auth.NewPasswordRequiredException
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    companion object {
        /**
         * Tiempo que se mantiene visible el aviso "Sesión iniciada" antes de
         * navegar al panel. Antes se borraba en el mismo fotograma y el
         * usuario no alcanzaba a leerlo.
         */
        const val AVISO_SESION_MS = 6_000L
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { it.copy(newPassword = value, errorMessage = null) }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onPhoneNumberChange(value: String) {
        _uiState.update { it.copy(phoneNumber = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(newPasswordVisible = !it.newPasswordVisible) }
    }

    fun submit() {
        val actual = _uiState.value
        if (actual.isLoading) return

        val username = actual.username.trim()
        val password = actual.password.trim()

        when {
            username.isBlank() || password.isBlank() -> {
                _uiState.update {
                    it.copy(errorMessage = "Por favor ingresa usuario y contraseña")
                }
                return
            }

            actual.isNewPasswordRequired && actual.newPassword.isBlank() -> {
                _uiState.update {
                    it.copy(errorMessage = "Ingresa tu nueva contraseña para actualizar la cuenta")
                }
                return
            }
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val resultado = authRepository.login(
                username = username,
                password = password,
                newPassword = actual.newPassword.trim().takeIf { actual.isNewPasswordRequired },
                fullName = actual.fullName.trim().takeIf { actual.isNameRequired },
                phoneNumber = actual.phoneNumber.trim().takeIf { actual.isPhoneRequired },
            )

            resultado.fold(
                onSuccess = { tokens ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authTokens = tokens,
                            wasPasswordChangedSuccessfully = it.isNewPasswordRequired,
                            isNewPasswordRequired = false,
                            isNameRequired = false,
                            isPhoneRequired = false,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    if (error is NewPasswordRequiredException) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isNewPasswordRequired = true,
                                isNameRequired = error.requiredAttributes.contains("name"),
                                isPhoneRequired = error.requiredAttributes.contains("phone_number"),
                                errorMessage = error.message,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.localizedMessage
                                    ?: "Error al iniciar sesión en Cognito",
                            )
                        }
                    }
                },
            )
        }
    }

    /** Consume los tokens después de navegar para no relanzar la navegación. */
    fun consumeAuthTokens() {
        _uiState.update { it.copy(authTokens = null) }
    }

    /** Vuelve al formulario tras cerrar la sesión desde la tarjeta de éxito. */
    fun reset() {
        _uiState.value = LoginUiState()
    }
}
