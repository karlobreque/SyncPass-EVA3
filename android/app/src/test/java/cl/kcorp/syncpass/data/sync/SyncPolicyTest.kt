package cl.kcorp.syncpass.data.sync

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncPolicyTest {

    @Test
    fun `reintenta si hay pendientes y la API esta configurada`() {
        assertTrue(SyncPolicy.debeReintentar(pendientes = 3, remotoConfigurado = true, intento = 0))
    }

    @Test
    fun `no reintenta sin remoto configurado`() {
        assertFalse(SyncPolicy.debeReintentar(pendientes = 3, remotoConfigurado = false, intento = 0))
    }

    @Test
    fun `no reintenta si ya no hay pendientes`() {
        assertFalse(SyncPolicy.debeReintentar(pendientes = 0, remotoConfigurado = true, intento = 0))
    }

    @Test
    fun `respeta el maximo de intentos`() {
        assertFalse(
            SyncPolicy.debeReintentar(
                pendientes = 3,
                remotoConfigurado = true,
                intento = SyncPolicy.MAX_INTENTOS,
            ),
        )
    }
}
