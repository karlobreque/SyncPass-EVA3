package cl.kcorp.syncpass

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import cl.kcorp.syncpass.data.auth.AuthRepository
import cl.kcorp.syncpass.data.auth.DemoAuth
import cl.kcorp.syncpass.data.auth.JwtUtils
import cl.kcorp.syncpass.data.auth.SessionTokenStore
import cl.kcorp.syncpass.data.auth.UserSession
import cl.kcorp.syncpass.ui.dashboard.DashboardScreen
import cl.kcorp.syncpass.ui.login.LoginScreen
import cl.kcorp.syncpass.ui.theme.SyncPassTheme
import cl.kcorp.syncpass.ui.theme.ThemeMode
import cl.kcorp.syncpass.ui.theme.ThemePreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Si se rechaza, la app sigue funcionando sin notificaciones. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        solicitarPermisoNotificaciones()
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(ThemePreferences.read(this@MainActivity)) }
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val updateTheme: (ThemeMode) -> Unit = { mode ->
                themeMode = mode
                ThemePreferences.write(this@MainActivity, mode)
            }

            LaunchedEffect(darkTheme) {
                WindowCompat.getInsetsController(
                    this@MainActivity.window,
                    this@MainActivity.window.decorView,
                ).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            SyncPassTheme(darkTheme = darkTheme) {
                var session by remember { mutableStateOf<UserSession?>(null) }
                var restoringSession by remember { mutableStateOf(true) }

                LaunchedEffect(session) {
                    SessionTokenStore.set(session?.tokens?.accessToken)
                }

                LaunchedEffect(authRepository) {
                    val restored = withTimeoutOrNull(5_000) {
                        authRepository.restoreSession()?.getOrNull()
                    }
                    session = restored?.let { JwtUtils.session(it) }
                    restoringSession = false
                }

                val current = session
                when {
                    restoringSession -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }

                    current == null -> LoginScreen(
                        onLoginSuccess = { tokens ->
                            session = JwtUtils.session(tokens)
                        },
                        onDemoAccess = { account ->
                            session = DemoAuth.session(account)
                        },
                        themeMode = themeMode,
                        onThemeModeChange = updateTheme,
                    )

                    else -> DashboardScreen(
                        session = current,
                        onLogout = {
                            authRepository.signOut()
                            session = null
                            viewModelStore.clear()
                        },
                        themeMode = themeMode,
                        onThemeModeChange = updateTheme,
                    )
                }
            }
        }
    }

    private fun solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val concedido = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!concedido) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
