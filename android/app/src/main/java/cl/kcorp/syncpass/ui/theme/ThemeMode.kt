package cl.kcorp.syncpass.ui.theme

import android.content.Context

/** Preferencia de tema elegida por el usuario. */
enum class ThemeMode(val label: String) {
    SYSTEM("Automático"),
    LIGHT("Claro"),
    DARK("Oscuro"),
}

/**
 * Persistencia simple del tema con SharedPreferences para que la elección
 * sobreviva al cierre de la app sin agregar dependencias.
 */
object ThemePreferences {
    private const val PREFS = "syncpass_settings"
    private const val KEY_THEME = "theme_mode"

    fun read(context: Context): ThemeMode {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, ThemeMode.SYSTEM.name)
        return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    fun write(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, mode.name)
            .apply()
    }
}
