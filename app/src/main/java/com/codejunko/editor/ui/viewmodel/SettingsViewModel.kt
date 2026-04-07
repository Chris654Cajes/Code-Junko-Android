package com.codejunko.editor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.codejunko.editor.data.model.EditorTheme
import com.codejunko.editor.data.repository.SettingsRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)

    private val _theme = MutableLiveData(EditorTheme.defaultTheme())
    val theme: LiveData<EditorTheme> = _theme

    private val _themeMode = MutableLiveData(0)
    val themeMode: LiveData<Int> = _themeMode

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage

    private val _fontSize = MutableLiveData(14f)
    val fontSize: LiveData<Float> = _fontSize

    private val _tabSize = MutableLiveData(4)
    val tabSize: LiveData<Int> = _tabSize

    private val _showLineNumbers = MutableLiveData(true)
    val showLineNumbers: LiveData<Boolean> = _showLineNumbers

    private val _highlightCurrentLine = MutableLiveData(true)
    val highlightCurrentLine: LiveData<Boolean> = _highlightCurrentLine

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.themeFlow.collectLatest { theme ->
                    _theme.value = theme
                    _fontSize.value = theme.fontSize
                    _tabSize.value = theme.tabSize
                    _showLineNumbers.value = theme.showLineNumbers
                    _highlightCurrentLine.value = theme.highlightCurrentLine
                }
                repository.themeModeFlow.collectLatest { mode ->
                    _themeMode.value = mode
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateThemeMode(mode: Int) {
        _themeMode.value = mode
        _theme.value = _theme.value?.copy(isDarkTheme = mode == 0)
    }

    fun updateBackgroundColor(color: Int) {
        _theme.value = _theme.value?.copy(backgroundColor = color, editorBackgroundColor = color)
    }

    fun updateTextColor(color: Int) {
        _theme.value = _theme.value?.copy(textColor = color)
    }

    fun updateKeywordColor(color: Int) {
        _theme.value = _theme.value?.copy(keywordColor = color)
    }

    fun updateStringColor(color: Int) {
        _theme.value = _theme.value?.copy(stringColor = color)
    }

    fun updateCommentColor(color: Int) {
        _theme.value = _theme.value?.copy(commentColor = color)
    }

    fun updateFontSize(size: Float) {
        _fontSize.value = size.coerceIn(10f, 32f)
    }

    fun updateTabSize(size: Int) {
        _tabSize.value = size
    }

    fun toggleShowLineNumbers(show: Boolean) {
        _showLineNumbers.value = show
    }

    fun toggleHighlightCurrentLine(highlight: Boolean) {
        _highlightCurrentLine.value = highlight
    }

    fun saveSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentTheme = _theme.value ?: EditorTheme.defaultTheme()
                val currentMode = _themeMode.value ?: 0
                val updatedTheme = currentTheme.copy(
                    fontSize = _fontSize.value ?: 14f,
                    tabSize = _tabSize.value ?: 4,
                    showLineNumbers = _showLineNumbers.value ?: true,
                    highlightCurrentLine = _highlightCurrentLine.value ?: true
                )
                repository.saveTheme(updatedTheme, currentMode)
                _successMessage.value = "Settings saved"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetToDefault() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.resetToDefault()
                _theme.value = EditorTheme.defaultTheme()
                _themeMode.value = 0
                _fontSize.value = 14f
                _tabSize.value = 4
                _showLineNumbers.value = true
                _highlightCurrentLine.value = true
                _successMessage.value = "Settings reset to default"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearSuccess() {
        _successMessage.value = null
    }

    fun getCurrentTheme(): EditorTheme {
        return _theme.value ?: EditorTheme.defaultTheme()
    }
}