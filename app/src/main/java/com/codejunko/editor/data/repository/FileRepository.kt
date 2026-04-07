// File: data/repository/FileRepository.kt
package com.codejunko.editor.data.repository

import android.content.Context
import com.codejunko.editor.data.local.FileStorage
import com.codejunko.editor.data.model.CodeFile
import com.codejunko.editor.data.model.Language
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository for file operations.
 * Provides a clean API for file CRUD operations and abstracts the data source.
 */
class FileRepository(context: Context) {
    
    private val fileStorage: FileStorage = FileStorage(context)
    
    /**
     * Get all code files from storage
     * Runs on IO dispatcher for performance
     */
    suspend fun getAllFiles(): List<CodeFile> = withContext(Dispatchers.IO) {
        fileStorage.listFiles()
    }
    
    /**
     * Create a new code file
     * @param name File name with extension (e.g., "main.py")
     * @param language Programming language
     * @param initialContent Optional initial content
     * @return Result containing the created file or an error
     */
    suspend fun createFile(
        name: String,
        language: Language,
        initialContent: String = ""
    ): Result<CodeFile> = withContext(Dispatchers.IO) {
        try {
            val file = fileStorage.createFile(name, language, initialContent)
            if (file != null) {
                Result.success(file)
            } else {
                Result.failure(Exception("Failed to create file. Name may be invalid or file already exists."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Save a code file
     * @param file The file to save
     * @return Result indicating success or failure
     */
    suspend fun saveFile(file: CodeFile): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val success = fileStorage.saveFile(file)
            if (success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to save file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Save content to a file path
     * @param path Absolute path to the file
     * @param content Content to save
     * @return Result indicating success or failure
     */
    suspend fun saveFile(path: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val success = fileStorage.saveFile(path, content)
            if (success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to save file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Open and read a file
     * @param path Absolute path to the file
     * @return Result containing the file or an error
     */
    suspend fun openFile(path: String): Result<CodeFile> = withContext(Dispatchers.IO) {
        try {
            val file = fileStorage.openFile(path)
            if (file != null) {
                Result.success(file)
            } else {
                Result.failure(Exception("File not found or cannot be opened"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Read file content as string
     * @param path Absolute path to the file
     * @return Result containing the content or an error
     */
    suspend fun readFileContent(path: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val content = fileStorage.readFile(path)
            val file = java.io.File(path)
            if (content.isNotEmpty() || file.exists()) {
                Result.success(content)
            } else {
                Result.failure(Exception("Failed to read file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete a file
     * @param path Absolute path to the file
     * @return Result indicating success or failure
     */
    suspend fun deleteFile(path: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val success = fileStorage.deleteFile(path)
            if (success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Rename a file
     * @param oldPath Current file path
     * @param newName New file name
     * @return Result containing the renamed file or an error
     */
    suspend fun renameFile(oldPath: String, newName: String): Result<CodeFile> = withContext(Dispatchers.IO) {
        try {
            val file = fileStorage.renameFile(oldPath, newName)
            if (file != null) {
                Result.success(file)
            } else {
                Result.failure(Exception("Failed to rename file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Check if a file exists
     */
    fun fileExists(name: String): Boolean {
        return fileStorage.fileExists(name)
    }
    
    /**
     * Get file by name
     */
    suspend fun getFileByName(name: String): Result<CodeFile> = withContext(Dispatchers.IO) {
        try {
            val file = fileStorage.getFileByName(name)
            if (file != null) {
                Result.success(file)
            } else {
                Result.failure(Exception("File not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get the files directory
     */
    fun getFilesDirectory(): String {
        return fileStorage.getFilesDirectory().absolutePath
    }
    
    /**
     * Get file statistics
     */
    suspend fun getFileStats(): FileStats = withContext(Dispatchers.IO) {
        FileStats(
            fileCount = fileStorage.getFileCount(),
            totalSize = fileStorage.getTotalSize()
        )
    }
    
    /**
     * Data class for file statistics
     */
    data class FileStats(
        val fileCount: Int,
        val totalSize: Long
    )
}