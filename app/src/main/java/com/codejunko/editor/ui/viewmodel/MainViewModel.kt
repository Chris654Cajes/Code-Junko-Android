// File: ui/viewmodel/MainViewModel.kt
package com.codejunko.editor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.codejunko.editor.data.model.CodeFile
import com.codejunko.editor.data.model.Language
import com.codejunko.editor.data.repository.FileRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the MainActivity (File Explorer).
 * Manages file list state and file operations.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: FileRepository = FileRepository(application)
    
    // LiveData for file list
    private val _files = MutableLiveData<List<CodeFile>>()
    val files: LiveData<List<CodeFile>> = _files
    
    // LiveData for loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // LiveData for error messages
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    // LiveData for success messages
    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage
    
    // LiveData for navigation events
    private val _navigateToEditor = MutableLiveData<CodeFile?>()
    val navigateToEditor: LiveData<CodeFile?> = _navigateToEditor
    
    // LiveData for file stats
    private val _fileStats = MutableLiveData<com.codejunko.editor.data.repository.FileRepository.FileStats>()
    val fileStats: LiveData<com.codejunko.editor.data.repository.FileRepository.FileStats> = _fileStats
    
    init {
        loadFiles()
        loadFileStats()
    }
    
    /**
     * Load all files from storage
     */
    fun loadFiles() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val fileList = repository.getAllFiles()
                _files.value = fileList
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load files: ${e.message}"
                _files.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Load file statistics
     */
    fun loadFileStats() {
        viewModelScope.launch {
            try {
                val stats = repository.getFileStats()
                _fileStats.value = stats
            } catch (e: Exception) {
                // Silently fail for stats
            }
        }
    }
    
    /**
     * Create a new file
     * @param name File name with extension
     * @param language Programming language
     */
    fun createFile(name: String, language: Language) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.createFile(name, language)
                result.onSuccess { file ->
                    _successMessage.value = "File '$name' created successfully"
                    loadFiles() // Refresh file list
                    loadFileStats()
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to create file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Open a file for editing (navigates to editor)
     * @param file The file to open
     */
    fun openFile(file: CodeFile) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.openFile(file.path)
                result.onSuccess { openedFile ->
                    _navigateToEditor.value = openedFile
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to open file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Open a file by path
     * @param path Absolute path to the file
     */
    fun openFileByPath(path: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.openFile(path)
                result.onSuccess { file ->
                    _navigateToEditor.value = file
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to open file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Delete a file
     * @param file The file to delete
     */
    fun deleteFile(file: CodeFile) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.deleteFile(file.path)
                result.onSuccess {
                    _successMessage.value = "File '${file.name}' deleted"
                    loadFiles() // Refresh file list
                    loadFileStats()
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to delete file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Rename a file
     * @param file The file to rename
     * @param newName New file name
     */
    fun renameFile(file: CodeFile, newName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.renameFile(file.path, newName)
                result.onSuccess {
                    _successMessage.value = "File renamed to '$newName'"
                    loadFiles() // Refresh file list
                }.onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to rename file"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Check if a file name already exists
     */
    fun fileExists(name: String): Boolean {
        return repository.fileExists(name)
    }
    
    /**
     * Get the files directory path
     */
    fun getFilesDirectory(): String {
        return repository.getFilesDirectory()
    }
    
    /**
     * Clear navigation event (call after navigating)
     */
    fun onNavigateToEditorComplete() {
        _navigateToEditor.value = null
    }
    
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
    
    /**
     * Get supported languages for file creation
     */
    fun getSupportedLanguages(): List<Language> {
        return Language.values().filter { it != Language.UNKNOWN }
    }
    
}