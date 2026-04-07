// File: data/local/FileStorage.kt
package com.codejunko.editor.data.local

import android.content.Context
import com.codejunko.editor.data.model.CodeFile
import com.codejunko.editor.data.model.Language
import java.io.File

/**
 * Handles file storage operations in the app's internal storage directory.
 * Provides CRUD operations for code files.
 */
class FileStorage(context: Context) {
    
    // App-specific files directory for storing code files
    private val filesDir: File = context.filesDir
    
    // Subdirectory for code files
    private val codeFilesDir: File = File(filesDir, "code_files").apply {
        if (!exists()) mkdirs()
    }
    
    /**
     * Get the directory where code files are stored
     */
    fun getFilesDirectory(): File = codeFilesDir
    
    /**
     * List all code files in the storage directory
     */
    fun listFiles(): List<CodeFile> {
        return codeFilesDir.listFiles()
            ?.filter { it.isFile }
            ?.map { CodeFile.fromFile(it) }
            ?.sortedByDescending { it.lastModified }
            ?: emptyList()
    }
    
    /**
     * Create a new file
     * @param name File name (e.g., "main.py")
     * @param language Programming language
     * @param initialContent Optional initial content
     * @return The created CodeFile, or null if file already exists
     */
    fun createFile(name: String, language: Language, initialContent: String = ""): CodeFile? {
        // Validate file name
        if (!isValidFileName(name)) return null
        
        // Check if file already exists
        val file = File(codeFilesDir, name)
        if (file.exists()) return null
        
        // Create the file
        return try {
            file.createNewFile()
            if (initialContent.isNotEmpty()) {
                file.writeText(initialContent)
            }
            CodeFile.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Save file content
     * @param file The CodeFile to save
     * @return true if save was successful
     */
    fun saveFile(file: CodeFile): Boolean {
        return try {
            val targetFile = File(file.path)
            targetFile.writeText(file.content)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Save content to a specific file path
     * @param path Absolute path to the file
     * @param content Content to save
     * @return true if save was successful
     */
    fun saveFile(path: String, content: String): Boolean {
        return try {
            val file = File(path)
            // Ensure file is within our allowed directory
            if (!file.absolutePath.startsWith(codeFilesDir.absolutePath)) {
                return false
            }
            file.writeText(content)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Read file content
     * @param path Absolute path to the file
     * @return File content as string, or empty string if read fails
     */
    fun readFile(path: String): String {
        return try {
            val file = File(path)
            // Ensure file is within our allowed directory
            if (!file.absolutePath.startsWith(codeFilesDir.absolutePath)) {
                return ""
            }
            file.readText()
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
    
    /**
     * Open a file (read and return as CodeFile)
     * @param path Absolute path to the file
     * @return CodeFile object, or null if file doesn't exist
     */
    fun openFile(path: String): CodeFile? {
        return try {
            val file = File(path)
            // Ensure file is within our allowed directory
            if (!file.absolutePath.startsWith(codeFilesDir.absolutePath)) {
                return null
            }
            if (!file.exists()) return null
            CodeFile.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Delete a file
     * @param path Absolute path to the file
     * @return true if deletion was successful
     */
    fun deleteFile(path: String): Boolean {
        return try {
            val file = File(path)
            // Ensure file is within our allowed directory
            if (!file.absolutePath.startsWith(codeFilesDir.absolutePath)) {
                return false
            }
            file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Rename a file
     * @param oldPath Current file path
     * @param newName New file name
     * @return The renamed CodeFile, or null if rename fails
     */
    fun renameFile(oldPath: String, newName: String): CodeFile? {
        return try {
            if (!isValidFileName(newName)) return null
            
            val oldFile = File(oldPath)
            if (!oldFile.exists() || !oldFile.absolutePath.startsWith(codeFilesDir.absolutePath)) {
                return null
            }
            
            val newFile = File(codeFilesDir, newName)
            if (newFile.exists()) return null
            
            oldFile.renameTo(newFile)
            CodeFile.fromFile(newFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Check if a file exists
     */
    fun fileExists(name: String): Boolean {
        return File(codeFilesDir, name).exists()
    }
    
    /**
     * Get file by name
     */
    fun getFileByName(name: String): CodeFile? {
        val file = File(codeFilesDir, name)
        return if (file.exists()) CodeFile.fromFile(file) else null
    }
    
    /**
     * Validate file name
     * Only allows alphanumeric characters, dots, hyphens, and underscores
     */
    private fun isValidFileName(name: String): Boolean {
        if (name.isBlank() || name.length > 100) return false
        
        // Must have a valid extension
        val extension = name.substringAfterLast('.', "")
        if (extension.isEmpty() || !Language.getSupportedExtensions().contains(".$extension")) {
            return false
        }
        
        // Check for invalid characters
        val validPattern = Regex("^[a-zA-Z0-9._-]+$")
        return validPattern.matches(name)
    }
    
    /**
     * Get total size of all code files
     */
    fun getTotalSize(): Long {
        return codeFilesDir.listFiles()
            ?.sumOf { it.length() }
            ?: 0L
    }
    
    /**
     * Get count of code files
     */
    fun getFileCount(): Int {
        return codeFilesDir.listFiles()?.size ?: 0
    }
}