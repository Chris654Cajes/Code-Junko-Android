// File: data/model/CodeFile.kt
package com.codejunko.editor.data.model

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data class representing a code file in the editor.
 * Contains file metadata and content.
 */
data class CodeFile(
    val name: String,
    val path: String,
    val language: Language,
    val content: String = "",
    val lastModified: Long = System.currentTimeMillis(),
    val size: Long = 0L
) {
    /**
     * Get file extension including the dot
     */
    fun getExtension(): String {
        return name.substringAfterLast('.', "")
            .takeIf { it.isNotEmpty() }
            ?.let { ".$it" }
            ?: language.extension
    }

    /**
     * Get formatted last modified date
     */
    fun getFormattedDate(): String {
        val format = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return format.format(Date(lastModified))
    }

    /**
     * Get human-readable file size
     */
    fun getFormattedSize(): String {
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${size / 1024} KB"
            else -> "${size / (1024 * 1024)} MB"
        }
    }

    companion object {
        /**
         * Create a CodeFile from a File object
         */
        fun fromFile(file: File): CodeFile {
            val language = Language.fromFilename(file.name)
            return CodeFile(
                name = file.name,
                path = file.absolutePath,
                language = language,
                content = file.readText(),
                lastModified = file.lastModified(),
                size = file.length()
            )
        }

        /**
         * Create a new empty CodeFile
         */
        fun createNew(name: String, language: Language, directory: File): CodeFile {
            val file = File(directory, name)
            return CodeFile(
                name = name,
                path = file.absolutePath,
                language = language,
                content = "",
                lastModified = System.currentTimeMillis(),
                size = 0L
            )
        }
    }
}