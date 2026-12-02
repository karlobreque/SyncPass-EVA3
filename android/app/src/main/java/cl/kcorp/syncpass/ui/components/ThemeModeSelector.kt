package cl.kcorp.syncpass.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.kcorp.syncpass.ui.theme.ThemeMode

/**
 * Selector compacto de tema: Automático (sistema), Claro u Oscuro.
 * Se usa tanto en el login como en la barra superior del dashboard.
 */
@Composable
fun ThemeModeSelector(
    mode: ThemeMode,
    onModeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    val icon = when (mode) {
        ThemeMode.SYSTEM -> "◐"
        ThemeMode.LIGHT -> "☀"
        ThemeMode.DARK -> "☾"
    }

    Box(modifier = modifier) {
        if (showLabel) {
            TextButton(onClick = { expanded = true }) {
                Text(
                    text = icon,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = " ${mode.label}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { expanded = true },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = icon,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            ThemeMode.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = (if (option == mode) "✓ " else "   ") + option.label,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    onClick = {
                        onModeChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
