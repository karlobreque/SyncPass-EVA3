package cl.kcorp.syncpass.ui.panels

import cl.kcorp.syncpass.FakeSyncPassRepository
import cl.kcorp.syncpass.data.auth.AuthTokens
import cl.kcorp.syncpass.data.auth.Role
import cl.kcorp.syncpass.data.auth.UserSession
import cl.kcorp.syncpass.data.model.Rol
import cl.kcorp.syncpass.data.model.Usuario
import cl.kcorp.syncpass.data.model.UsuarioItem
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialize carga usuarios y roles desde el repositorio`() = runTest(dispatcher) {
        val fake = FakeSyncPassRepository(
            usuario = Usuario(
                idUsuario = 1,
                idRol = 1,
                nombreUsuario = "admin",
                nombreMostrar = "Administrador Demo",
                correo = "admin@syncpass.cl",
                estado = "ACTIVO",
            ),
            usuarios = listOf(
                UsuarioItem(
                    idUsuario = 1,
                    nombreUsuario = "admin",
                    nombreMostrar = "Administrador Demo",
                    correo = "admin@syncpass.cl",
                    idRol = 1,
                    rol = "Administrador",
                    estado = "ACTIVO",
                ),
            ),
            roles = listOf(Rol(1, "Administrador", "Acceso total")),
        )
        val viewModel = AdminViewModel(fake)
        val session = UserSession(
            tokens = AuthTokens("id", "access", "refresh", "admin"),
            role = Role.ADMINISTRADOR,
            email = "admin@syncpass.cl",
            name = "Administrador Demo",
        )

        viewModel.initialize(session)
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.usuarios.size)
        assertEquals(1, viewModel.state.value.roles.size)
        assertFalse(viewModel.state.value.loading)
    }
}
