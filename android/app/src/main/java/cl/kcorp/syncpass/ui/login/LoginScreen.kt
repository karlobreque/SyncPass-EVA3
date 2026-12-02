package cl.kcorp.syncpass.ui.login

import android.content.ClipData
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.kcorp.syncpass.data.auth.AuthTokens
import cl.kcorp.syncpass.data.auth.DemoAuth
import cl.kcorp.syncpass.data.auth.Role
import cl.kcorp.syncpass.data.remote.SupabaseConfig
import cl.kcorp.syncpass.ui.components.ThemeModeSelector
import cl.kcorp.syncpass.ui.theme.BrandPrimary
import cl.kcorp.syncpass.ui.theme.BrandPrimaryDark
import cl.kcorp.syncpass.ui.theme.LocalDarkTheme
import cl.kcorp.syncpass.ui.theme.SuccessSoftLight
import cl.kcorp.syncpass.ui.theme.ThemeMode
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: (AuthTokens) -> Unit = {},
    onDemoAccess: (DemoAuth.DemoAccount) -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    LaunchedEffect(state.authTokens) {
        state.authTokens?.let { tokens ->
            viewModel.consumeAuthTokens()
            onLoginSuccess(tokens)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 30.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                ThemeModeSelector(
                    mode = themeMode,
                    onModeChange = onThemeModeChange,
                    showLabel = true,
                )
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFFF7A70), BrandPrimary, BrandPrimaryDark),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "S",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "SyncPass",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 14.dp),
            )
            Text(
                text = "GESTIÓN COMUNITARIA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )

            Spacer(modifier = Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    val tokens = state.authTokens
                    if (tokens != null) {
                        AuthSuccessContent(
                            tokens = tokens,
                            wasPasswordChangedSuccessfully = state.wasPasswordChangedSuccessfully,
                            onCopyAccessToken = {
                                coroutineScope.launch {
                                    clipboard.setClipEntry(
                                        ClipEntry(ClipData.newPlainText("Access Token", tokens.accessToken)),
                                    )
                                }
                            },
                            onContinue = {
                                viewModel.consumeAuthTokens()
                                onLoginSuccess(tokens)
                            },
                            onLogout = viewModel::reset,
                        )
                    } else {
                        Text(
                            text = state.titulo,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.subtitulo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp),
                        )

                        OutlinedTextField(
                            value = state.username,
                            onValueChange = viewModel::onUsernameChange,
                            label = { Text("Usuario o email") },
                            singleLine = true,
                            enabled = !state.isNewPasswordRequired && !state.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = state.password,
                            onValueChange = viewModel::onPasswordChange,
                            label = {
                                Text(
                                    if (state.isNewPasswordRequired) {
                                        "Contraseña actual (temporal)"
                                    } else {
                                        "Contraseña"
                                    },
                                )
                            },
                            singleLine = true,
                            enabled = !state.isNewPasswordRequired && !state.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = if (state.passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = if (state.isNewPasswordRequired) ImeAction.Next else ImeAction.Done,
                            ),
                            trailingIcon = {
                                IconButton(onClick = viewModel::togglePasswordVisibility) {
                                    Text(if (state.passwordVisible) "Ocultar" else "Ver", fontSize = 10.sp)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (state.isNewPasswordRequired) {
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = state.newPassword,
                                onValueChange = viewModel::onNewPasswordChange,
                                label = { Text("Nueva contraseña permanente") },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (state.newPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = if (state.isNameRequired || state.isPhoneRequired) {
                                        ImeAction.Next
                                    } else {
                                        ImeAction.Done
                                    },
                                ),
                                trailingIcon = {
                                    IconButton(onClick = viewModel::toggleNewPasswordVisibility) {
                                        Text(if (state.newPasswordVisible) "Ocultar" else "Ver", fontSize = 10.sp)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )

                            if (state.isNameRequired) {
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = state.fullName,
                                    onValueChange = viewModel::onFullNameChange,
                                    label = { Text("Nombre completo") },
                                    singleLine = true,
                                    enabled = !state.isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = if (state.isPhoneRequired) ImeAction.Next else ImeAction.Done,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            if (state.isPhoneRequired) {
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = state.phoneNumber,
                                    onValueChange = viewModel::onPhoneNumberChange,
                                    label = { Text("Teléfono (+569...)") },
                                    singleLine = true,
                                    enabled = !state.isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        state.errorMessage?.let { mensaje ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp),
                                color = if (state.isNewPasswordRequired) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                },
                                contentColor = if (state.isNewPasswordRequired) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                shape = RoundedCornerShape(11.dp),
                            ) {
                                Text(
                                    text = mensaje,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = viewModel::submit,
                            enabled = !state.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    text = state.textoBoton,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            if (!SupabaseConfig.isConfigured) {
                Spacer(modifier = Modifier.height(18.dp))
                DemoAccessCard(onDemoAccess = onDemoAccess)
            }

            Text(
                text = "Acceso seguro mediante AWS Cognito",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                text = "Desarrollado por Duoc UC",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun AuthSuccessContent(
    tokens: AuthTokens,
    wasPasswordChangedSuccessfully: Boolean,
    onCopyAccessToken: () -> Unit,
    onContinue: () -> Unit,
    onLogout: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (dark) Color(0xFF123B2A) else SuccessSoftLight),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "✓",
                color = if (dark) Color(0xFF6EE7B7) else Color(0xFF159A63),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = if (wasPasswordChangedSuccessfully) {
                "Contraseña actualizada"
            } else {
                "Sesión iniciada"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            text = "Bienvenido, ${tokens.username}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 3.dp),
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text(
            text = "Access token",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = tokens.accessToken,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 3,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
        )
        TextButton(onClick = onCopyAccessToken, modifier = Modifier.align(Alignment.Start)) {
            Text("Copiar token", style = MaterialTheme.typography.labelMedium)
        }

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Continuar", style = MaterialTheme.typography.labelLarge)
        }
        TextButton(onClick = onLogout) {
            Text("Cerrar sesión", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun DemoAccessCard(onDemoAccess: (DemoAuth.DemoAccount) -> Unit) {
    var selectedRole by remember { mutableStateOf(Role.ADMINISTRADOR) }
    val roles = Role.entries.filter { it != Role.DESCONOCIDO }
    val cuentas = DemoAuth.accountsFor(selectedRole)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Acceso rápido de demostración",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Elige un rol y luego un perfil ficticio para probar sus permisos sin depender de Supabase ni EC2.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(roles) { role ->
                    if (role == selectedRole) {
                        Button(
                            onClick = { selectedRole = role },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(role.label)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { selectedRole = role },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(role.label)
                        }
                    }
                }
            }

            Text(
                text = if (cuentas.size == 1) {
                    "1 perfil disponible para ${selectedRole.label}"
                } else {
                    "${cuentas.size} perfiles disponibles para ${selectedRole.label}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
            )

            cuentas.forEach { account ->
                OutlinedButton(
                    onClick = { onDemoAccess(account) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = account.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = account.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = account.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
