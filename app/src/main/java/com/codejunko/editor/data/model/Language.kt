// File: data/model/Language.kt
package com.codejunko.editor.data.model

/**
 * Represents supported programming languages with their configurations.
 * Each language has an extension, display name, and syntax highlighting patterns.
 */
enum class Language(
    val extension: String,
    val displayName: String,
    val singleLineComment: String,
    val multiLineCommentStart: String,
    val multiLineCommentEnd: String
) {
    JAVA(
        extension = ".java",
        displayName = "Java",
        singleLineComment = "//",
        multiLineCommentStart = "/*",
        multiLineCommentEnd = "*/"
    ),
    KOTLIN(
        extension = ".kt",
        displayName = "Kotlin",
        singleLineComment = "//",
        multiLineCommentStart = "/*",
        multiLineCommentEnd = "*/"
    ),
    PYTHON(
        extension = ".py",
        displayName = "Python",
        singleLineComment = "#",
        multiLineCommentStart = "\"\"\"",
        multiLineCommentEnd = "\"\"\""
    ),
    JAVASCRIPT(
        extension = ".js",
        displayName = "JavaScript",
        singleLineComment = "//",
        multiLineCommentStart = "/*",
        multiLineCommentEnd = "*/"
    ),
    HTML(
        extension = ".html",
        displayName = "HTML",
        singleLineComment = "<!--",
        multiLineCommentStart = "<!--",
        multiLineCommentEnd = "-->"
    ),
    CSS(
        extension = ".css",
        displayName = "CSS",
        singleLineComment = "/*",
        multiLineCommentStart = "/*",
        multiLineCommentEnd = "*/"
    ),
    CPP(
        extension = ".cpp",
        displayName = "C++",
        singleLineComment = "//",
        multiLineCommentStart = "/*",
        multiLineCommentEnd = "*/"
    ),
    UNKNOWN(
        extension = ".txt",
        displayName = "Text",
        singleLineComment = "",
        multiLineCommentStart = "",
        multiLineCommentEnd = ""
    );

    companion object {
        /**
         * Get language from file extension
         */
        fun fromExtension(extension: String): Language {
            return values().find { it.extension.equals(extension, ignoreCase = true) } ?: UNKNOWN
        }

        /**
         * Get language from filename
         */
        fun fromFilename(filename: String): Language {
            val ext = filename.substringAfterLast('.', "")
            return if (ext.isNotEmpty()) fromExtension(".$ext") else UNKNOWN
        }

        /**
         * Get all supported extensions for file creation
         */
        fun getSupportedExtensions(): List<String> = values()
            .filter { it != UNKNOWN }
            .map { it.extension }
    }
}

/**
 * Check if this language supports execution
 */
fun Language.supportsExecution(): Boolean = this == Language.PYTHON
