package cl.kcorp.syncpass.ui.login

import cl.kcorp.syncpass.data.auth.AuthRepository
import cl.kcorp.syncpass.data.auth.AuthTokens
import cl.kcorp.syncpass.data.auth.NewPasswordRequiredException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val tokens = AuthTokens("id", "access", "refresh", "docente@duocuc.cl")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submit sin credenciales muestra error y no llama al repositorio`() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val viewModel = LoginViewModel(repo)

        viewModel.submit()
        advanceUntilIdle()

        assertEquals("Por favor ingresa usuario y contraseña", viewModel.uiState.value.errorMessage)
        assertEquals(0, repo.llamadas)
    }

    @Test
    fun `login exitoso expone tokens y termina la carga`() = runTest(dispatcher) {
        val repo = FakeAuthRepository(resultado = Result.success(tokens))
        val viewModel = LoginViewModel(repo)

        viewModel.onUsernameChange("docente@duocuc.cl")
        viewModel.onPasswordChange("Seafight1499.")
        viewModel.submit()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals(tokens, estado.authTokens)
        assertFalse(estado.isLoading)
        assertNull(estado.errorMessage)
        assertEquals(1, repo.llamadas)
    }

    @Test
    fun `desafio de nueva contrasena activa los campos requeridos`() = runTest(dispatcher) {
        val repo = FakeAuthRepository(
            resultado = Result.failure(
                NewPasswordRequiredException(
                    message = "Cambia la contraseña",
                    requiredAttributes = listOf("name", "phone_number"),
                ),
            ),
        )
        val viewModel = LoginViewModel(repo)

        viewModel.onUsernameChange("nuevo@duocuc.cl")
        viewModel.onPasswordChange("Temporal123.")
        viewModel.submit()
        advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado.isNewPasswordRequired)
        assertTrue(estado.isNameRequired)
        assertTrue(estado.isPhoneRequired)
        assertEquals("Cambia la contraseña", estado.errorMessage)
        assertNull(estado.authTokens)
    }

    @Test
    fun `volver a escribir limpia el error anterior`() {
        val viewModel = LoginViewModel(FakeAuthRepository())

        viewModel.submit()
        viewModel.onUsernameChange("docente@duocuc.cl")

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("docente@duocuc.cl", viewModel.uiState.value.username)
    }

    @Test
    fun `reset vuelve al estado inicial`() {
        val viewModel = LoginViewModel(FakeAuthRepository())
        viewModel.onUsernameChange("docente@duocuc.cl")

        viewModel.reset()

        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    private class FakeAuthRepository(
        private var resultado: Result<AuthTokens> = Result.success(
            AuthTokens("id", "access", "refresh", "demo"),
        ),
    ) : AuthRepository {
        var llamadas: Int = 0
            private set

        override suspend fun login(
            username: String,
            password: String,
            newPassword: String?,
            fullName: String?,
            phoneNumber: String?,
        ): Result<AuthTokens> {
            llamadas++
            return resultado
        }

        override suspend fun restoreSession(): Result<AuthTokens>? = null

        override fun signOut() = Unit
    }
}
