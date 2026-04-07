// File: ui/viewmodel/EditorViewModel.kt
package com.codejunko.editor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.codejunko.editor.data.model.CodeFile
import com.codejunko.editor.data.model.EditorTheme
import com.codejunko.editor.data.model.Language
import com.codejunko.editor.data.repository.FileRepository
import com.codejunko.editor.util.CodeExecutor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel for the EditorActivity.
 * Manages editor state, file saving, and syntax highlighting.
 */
class EditorViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: FileRepository = FileRepository(application)
    
    // Current file state
    private val _currentFile = MutableLiveData<CodeFile?>()
    val currentFile: LiveData<CodeFile?> = _currentFile
    
    // Editor content
    private val _content = MutableLiveData<String>()
    val content: LiveData<String> = _content
    
    // Loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // Save state (true if there are unsaved changes)
    private val _hasUnsavedChanges = MutableLiveData<Boolean>()
    val hasUnsavedChanges: LiveData<Boolean> = _hasUnsavedChanges
    
    // Error messages
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    // Success messages
    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage
    
    // Console output
    private val _consoleOutput = MutableLiveData<List<ConsoleLine>>()
    val consoleOutput: LiveData<List<ConsoleLine>> = _consoleOutput
    
    // Current theme
    private val _theme = MutableLiveData(EditorTheme.defaultTheme())
    val theme: LiveData<EditorTheme> = _theme
    
    // Auto-save job
    private var autoSaveJob: Job? = null
    
    // Original content for change detection
    private var originalContent: String = ""
    
    /**
     * Load a file for editing
     */
    fun loadFile(filePath: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.openFile(filePath)
                result.onSuccess { file ->
                    _currentFile.value = file
                    _content.value = file.content
                    originalContent = file.content
                    _hasUnsavedChanges.value = false
                    clearConsole()
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to load file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Load theme from repository (will be implemented in SettingsRepository)
     */
    fun loadTheme() {
        // For now, use default theme. Will be updated when SettingsRepository is implemented
        _theme.value = EditorTheme.defaultTheme()
    }
    
    /**
     * Update editor content
     */
    fun updateContent(newContent: String) {
        _content.value = newContent
        _hasUnsavedChanges.value = newContent != originalContent
        
        // Schedule auto-save
        scheduleAutoSave()
    }
    
    /**
     * Save the current file
     */
    fun saveFile() {
        val file = _currentFile.value ?: return
        val content = _content.value ?: return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val updatedFile = file.copy(content = content)
                val result = repository.saveFile(updatedFile)
                result.onSuccess {
                    _currentFile.value = updatedFile
                    originalContent = content
                    _hasUnsavedChanges.value = false
                    _successMessage.value = "File saved"
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to save file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Schedule auto-save after a delay
     */
    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DELAY_MS)
            if (_hasUnsavedChanges.value == true) {
                saveFile()
            }
        }
    }
    
    /**
     * Execute code (for supported languages)
     */
    fun executeCode() {
        val file = _currentFile.value ?: return
        val content = _content.value ?: return
        
        viewModelScope.launch {
            _isLoading.value = true
            clearConsole()
            addConsoleLine("Running ${file.language.displayName}...", ConsoleType.INFO)
            
            try {
                // Save before running
                val updatedFile = file.copy(content = content)
                repository.saveFile(updatedFile)
                
                // Execute using CodeExecutor
                val result = CodeExecutor.execute(content, file.language, repository.getFilesDirectory().let { java.io.File(it).parentFile })
                
                // Display results
                withContext(Dispatchers.Main) {
                    if (result.output.isNotEmpty()) {
                        result.output.lines().forEach { line ->
                            addConsoleLine(line, ConsoleType.OUTPUT)
                        }
                    }
                    if (result.error.isNotEmpty()) {
                        addConsoleLine(result.error, ConsoleType.ERROR)
                    }
                    addConsoleLine(
                        "Process finished with exit code ${result.exitCode} (${result.executionTime}ms)",
                        if (result.isSuccess) ConsoleType.INFO else ConsoleType.ERROR
                    )
                }
            } catch (e: Exception) {
                addConsoleLine("Error: ${e.message}", ConsoleType.ERROR)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Add a line to the console output
     */
    fun addConsoleLine(text: String, type: ConsoleType = ConsoleType.OUTPUT) {
        val currentOutput = _consoleOutput.value?.toMutableList() ?: mutableListOf()
        currentOutput.add(ConsoleLine(text, type, System.currentTimeMillis()))
        _consoleOutput.value = currentOutput
    }
    
    /**
     * Clear console output
     */
    fun clearConsole() {
        _consoleOutput.value = emptyList()
    }
    
    /**
     * Set the editor theme
     */
    fun setTheme(newTheme: EditorTheme) {
        _theme.value = newTheme
    }
    
    /**
     * Check if file can be executed
     */
    fun canExecute(): Boolean {
        return _currentFile.value?.language?.let { CodeExecutor.supportsExecution(it) } == true
    }
    
    /**
     * Get current file path
     */
    fun getFilePath(): String? = _currentFile.value?.path
    
    /**
     * Get current language
     */
    fun getCurrentLanguage(): Language? = _currentFile.value?.language
    
    /**
     * Clear error message
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Clear success message
     */
    fun clearSuccess() {
        _successMessage.value = null
    }
    
    override fun onCleared() {
        super.onCleared()
        autoSaveJob?.cancel()
    }
    
    companion object {
        private const val AUTO_SAVE_DELAY_MS = 2000L
    }
    
    /**
     * Console line data class
     */
    data class ConsoleLine(
        val text: String,
        val type: ConsoleType,
        val timestamp: Long
    )
    
    /**
     * Console output type
     */
    enum class ConsoleType {
        OUTPUT,
        ERROR,
        INFO
    }
}