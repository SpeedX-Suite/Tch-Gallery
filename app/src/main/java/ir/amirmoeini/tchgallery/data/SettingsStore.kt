package ir.amirmoeini.tchgallery.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val gridColumns: Int = 3,
    val showHidden: Boolean = false
)

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setGridColumns(columns: Int) = update { it.copy(gridColumns = columns.coerceIn(2, 5)) }
    fun setShowHidden(show: Boolean) = update { it.copy(showHidden = show) }

    private fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putString(KEY_THEME, updated.themeMode.name)
            .putInt(KEY_COLUMNS, updated.gridColumns)
            .putBoolean(KEY_HIDDEN, updated.showHidden)
            .apply()
    }

    private fun read(): AppSettings {
        val theme = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
        return AppSettings(
            themeMode = theme,
            gridColumns = prefs.getInt(KEY_COLUMNS, 3).coerceIn(2, 5),
            showHidden = prefs.getBoolean(KEY_HIDDEN, false)
        )
    }

    private companion object {
        const val PREFS_NAME = "tch_gallery_prefs"
        const val KEY_THEME = "theme_mode"
        const val KEY_COLUMNS = "grid_columns"
        const val KEY_HIDDEN = "show_hidden"
    }
}
