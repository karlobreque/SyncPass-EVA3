package cl.kcorp.syncpass.ui.panels

import cl.kcorp.syncpass.FakeSyncPassRepository
import cl.kcorp.syncpass.data.auth.AuthTokens
import cl.kcorp.syncpass.data.auth.Role
import cl.kcorp.syncpass.data.auth.UserSession
import cl.kcorp.syncpass.data.model.Evento
import cl.kcorp.syncpass.data.model.Proyecto
import cl.kcorp.syncpass.data.model.Usuario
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DocenteViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val usuarioDocente = Usuario(
        idUsuario = 6,
        idRol = 2,
        nombreUsuario = "docente.real",
        nombreMostrar = "Docente",
        correo = "docente@duocuc.cl",
        estado = "ACTIVO",
    )

    private val proyecto = Proyecto(
        idProyecto = 2,
        idCoordinador = 6,
        titulo = "Proyecto Demo Web EVA3",
        fechaInicio = "2026-12-01",
        fechaTermino = "2026-12-31",
        estado = "ACTIVO",
    )

    private val eventoInicial = Evento(
        idEvento = 2,
        idProyecto = 2,
        nombre = "Evento Demo Web EVA3",
        fechaInicio = "2026-12-15T10:00:00",
        fechaTermino = "2026-12-15T12:00:00",
        cuposMaximos = 20,
        estado = "PROGRAMADO",
    )

    private val eventoCreadoEnLaWeb = Evento(
        idEvento = 7,
        idProyecto = 2,
        nombre = "Evento Web E2E",
        fechaInicio = "2026-12-20T10:00:00",
        fechaTermino = "2026-12-20T12:00:00",
        cuposMaximos = 30,
        estado = "PROGRAMADO",
    )

    private fun session() = UserSession(
        tokens = AuthTokens("id", "access", "refresh", "docente.real"),
        role = Role.DOCENTE,
        email = "docente@duocuc.cl",
        name = "Docente",
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `load carga el proyecto y sus eventos desde el repositorio`() = runTest(dispatcher) {
        val fake = FakeSyncPassRepository(
            usuario = usuarioDocente,
            proyectos = listOf(proyecto),
            eventos = listOf(eventoInicial),
        )
        val viewModel = DocenteViewModel(fake)

        viewModel.load(session())
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.proyectos.size)
        assertEquals(2, viewModel.state.value.selectedProyectoId)
        assertEquals(listOf(eventoInicial), viewModel.state.value.eventos)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `refresh trae los eventos creados en la web sin reiniciar la sesion`() = runTest(dispatcher) {
        val fake = FakeSyncPassRepository(
            usuario = usuarioDocente,
            proyectos = listOf(proyecto),
            eventos = listOf(eventoInicial),
        )
        val viewModel = DocenteViewModel(fake)

        viewModel.load(session())
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.eventos.size)

        // El evento se crea en la web: llega al backend, no a la app.
        fake.eventos = listOf(eventoInicial, eventoCreadoEnLaWeb)

        viewModel.refresh(session())
        advanceUntilIdle()

        assertEquals(2, viewModel.state.value.eventos.size)
        assertTrue(viewModel.state.value.eventos.any { it.nombre == "Evento Web E2E" })
    }

    @Test
    fun `refresh vuelve a leer los proyectos creados en la web`() = runTest(dispatcher) {
        val fake = FakeSyncPassRepository(
            usuario = usuarioDocente,
            proyectos = listOf(proyecto),
            eventos = listOf(eventoInicial),
        )
        val viewModel = DocenteViewModel(fake)

        viewModel.load(session())
        advanceUntilIdle()

        val proyectoWeb = proyecto.copy(idProyecto = 9, titulo = "Proyecto Web E2E")
        fake.proyectos = listOf(proyectoWeb, proyecto)
        fake.eventos = listOf(eventoInicial)

        viewModel.refresh(session())
        advanceUntilIdle()

        assertEquals(2, viewModel.state.value.proyectos.size)
        assertTrue(viewModel.state.value.proyectos.any { it.titulo == "Proyecto Web E2E" })
    }
}
