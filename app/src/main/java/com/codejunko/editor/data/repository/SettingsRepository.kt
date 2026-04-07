// File: data/repository/SettingsRepository.kt
package com.codejunko.editor.data.repository

import android.content.Context
import android.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.codejunko.editor.data.model.EditorTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore instance
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Repository for managing app settings with DataStore persistence.
 */
class SettingsRepository(private val context: Context) {

    // Preference keys
    companion object {
        val THEME_MODE = intPreferencesKey("theme_mode")
        val BACKGROUND_COLOR = intPreferencesKey("background_color")
        val EDITOR_BACKGROUND_COLOR = intPreferencesKey("editor_background_color")
        val CONSOLE_BACKGROUND_COLOR = intPreferencesKey("console_background_color")
        val TEXT_COLOR = intPreferencesKey("text_color")
        val LINE_NUMBER_COLOR = intPreferencesKey("line_number_color")
        val CURRENT_LINE_COLOR = intPreferencesKey("current_line_color")
        val KEYWORD_COLOR = intPreferencesKey("keyword_color")
        val STRING_COLOR = intPreferencesKey("string_color")
        val COMMENT_COLOR = intPreferencesKey("comment_color")
        val NUMBER_COLOR = intPreferencesKey("number_color")
        val FUNCTION_COLOR = intPreferencesKey("function_color")
        val ANNOTATION_COLOR = intPreferencesKey("annotation_color")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val LINE_HEIGHT_MULTIPLIER = floatPreferencesKey("line_height_multiplier")
        val TAB_SIZE = intPreferencesKey("tab_size")
        val SHOW_LINE_NUMBERS = booleanPreferencesKey("show_line_numbers")
        val HIGHLIGHT_CURRENT_LINE = booleanPreferencesKey("highlight_current_line")
        val USE_SOFT_WRAP = booleanPreferencesKey("use_soft_wrap")
    }

    /**
     * Get current theme as Flow
     */
    val themeFlow: Flow<EditorTheme> = context.dataStore.data.map { preferences ->
        EditorTheme(
            backgroundColor = preferences[BACKGROUND_COLOR] ?: Color.parseColor("#1E1E1E"),
            editorBackgroundColor = preferences[EDITOR_BACKGROUND_COLOR] ?: Color.parseColor("#1E1E1E"),
            consoleBackgroundColor = preferences[CONSOLE_BACKGROUND_COLOR] ?: Color.parseColor("#252526"),
            textColor = preferences[TEXT_COLOR] ?: Color.parseColor("#D4D4D4"),
            lineNumberColor = preferences[LINE_NUMBER_COLOR] ?: Color.parseColor("#858585"),
            currentLineColor = preferences[CURRENT_LINE_COLOR] ?: Color.parseColor("#2D2D30"),
            keywordColor = preferences[KEYWORD_COLOR] ?: Color.parseColor("#569CD6"),
            stringColor = preferences[STRING_COLOR] ?: Color.parseColor("#CE9178"),
            commentColor = preferences[COMMENT_COLOR] ?: Color.parseColor("#6A9955"),
            numberColor = preferences[NUMBER_COLOR] ?: Color.parseColor("#B5CEA8"),
            functionColor = preferences[FUNCTION_COLOR] ?: Color.parseColor("#DCDCAA"),
            annotationColor = preferences[ANNOTATION_COLOR] ?: Color.parseColor("#C586C0"),
            fontSize = preferences[FONT_SIZE] ?: 14f,
            lineHeightMultiplier = preferences[LINE_HEIGHT_MULTIPLIER] ?: 1.3f,
            tabSize = preferences[TAB_SIZE] ?: 4,
            showLineNumbers = preferences[SHOW_LINE_NUMBERS] ?: true,
            highlightCurrentLine = preferences[HIGHLIGHT_CURRENT_LINE] ?: true,
            useSoftWrap = preferences[USE_SOFT_WRAP] ?: false,
            isDarkTheme = (preferences[THEME_MODE] ?: 0) == 0
        )
    }

    /**
     * Save theme settings
     */
    suspend fun saveTheme(theme: EditorTheme, themeMode: Int) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = themeMode
            preferences[BACKGROUND_COLOR] = theme.backgroundColor
            preferences[EDITOR_BACKGROUND_COLOR] = theme.editorBackgroundColor
            preferences[CONSOLE_BACKGROUND_COLOR] = theme.consoleBackgroundColor
            preferences[TEXT_COLOR] = theme.textColor
            preferences[LINE_NUMBER_COLOR] = theme.lineNumberColor
            preferences[CURRENT_LINE_COLOR] = theme.currentLineColor
            preferences[KEYWORD_COLOR] = theme.keywordColor
            preferences[STRING_COLOR] = theme.stringColor
            preferences[COMMENT_COLOR] = theme.commentColor
            preferences[NUMBER_COLOR] = theme.numberColor
            preferences[FUNCTION_COLOR] = theme.functionColor
            preferences[ANNOTATION_COLOR] = theme.annotationColor
            preferences[FONT_SIZE] = theme.fontSize
            preferences[LINE_HEIGHT_MULTIPLIER] = theme.lineHeightMultiplier
            preferences[TAB_SIZE] = theme.tabSize
            preferences[SHOW_LINE_NUMBERS] = theme.showLineNumbers
            preferences[HIGHLIGHT_CURRENT_LINE] = theme.highlightCurrentLine
            preferences[USE_SOFT_WRAP] = theme.useSoftWrap
        }
    }

    /**
     * Reset to default theme
     */
    suspend fun resetToDefault() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    /**
     * Get theme mode (0=dark, 1=light, 2=system)
     */
    val themeModeFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[THEME_MODE] ?: 0
    }

    /**
     * Save theme mode
     */
    suspend fun saveThemeMode(mode: Int) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }

    /**
     * Get a single preference value
     */
    suspend fun <T> getPreference(key: Preferences.Key<T>, defaultValue: T): T {
        val preferences = context.dataStore.data.first()
        return preferences[key] ?: defaultValue
    }

    /**
     * Save a single preference value
     */
    suspend fun <T> savePreference(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { preferences ->
            preferences[key] = value
        }
    }
}