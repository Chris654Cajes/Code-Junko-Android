// File: util/CodeExecutor.kt
package com.codejunko.editor.util

import com.codejunko.editor.data.model.Language
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Code execution engine for running code in supported languages.
 * Provides execution capabilities for Python (local) and placeholder
 * for other languages via API.
 */
object CodeExecutor {

    /**
     * Execute code based on language
     * @param code The source code to execute
     * @param language The programming language
     * @param workingDir Optional working directory for file I/O
     * @return ExecutionResult with output, errors, and exit code
     */
    suspend fun execute(
        code: String,
        language: Language,
        workingDir: File? = null
    ): ExecutionResult = withContext(Dispatchers.IO) {
        return@withContext when (language) {
            Language.PYTHON -> executePython(code, workingDir)
            else -> ExecutionResult(
                output = "",
                error = "Execution not supported for ${language.displayName}",
                exitCode = -1,
                executionTime = 0
            )
        }
    }

    /**
     * Execute Python code
     * Note: This is a placeholder implementation. For actual Python execution,
     * you would need to integrate Chaquopy or use an API-based solution.
     */
    private fun executePython(code: String, workingDir: File?): ExecutionResult {
        val startTime = System.currentTimeMillis()
        
        // Check for basic Python syntax patterns
        val syntaxIssues = checkPythonSyntax(code)
        if (syntaxIssues.isNotEmpty()) {
            return ExecutionResult(
                output = "",
                error = syntaxIssues.joinToString("\n"),
                exitCode = 1,
                executionTime = System.currentTimeMillis() - startTime
            )
        }

        // Placeholder: In a real implementation, this would:
        // 1. Use Chaquopy for embedded Python execution
        // 2. Or send code to a backend API (like Judge0, Piston, etc.)
        // 3. Or use a local Python interpreter via ProcessBuilder
        
        return ExecutionResult(
            output = buildString {
                appendLine("Python execution requires additional setup.")
                appendLine("")
                appendLine("Options for Python execution:")
                appendLine("1. Integrate Chaquopy for embedded Python")
                appendLine("2. Use an API-based execution service")
                appendLine("3. Set up a local Python interpreter")
                appendLine("")
                appendLine("Code preview (first 100 chars):")
                appendLine(code.take(100).trim())
                if (code.length > 100) {
                    appendLine("... (${code.length} characters total)")
                }
            },
            error = "",
            exitCode = 0,
            executionTime = System.currentTimeMillis() - startTime
        )
    }

    /**
     * Basic Python syntax checking
     */
    private fun checkPythonSyntax(code: String): List<String> {
        val issues = mutableListOf<String>()
        
        // Check for unmatched quotes
        val singleQuotes = code.count { it == '\'' }
        val doubleQuotes = code.count { it == '"' }
        val tripleSingleQuotes = code.split("'''").size - 1
        val tripleDoubleQuotes = code.split("\"\"\"").size - 1
        
        // Simple check - not perfect but catches obvious issues
        if (singleQuotes % 2 != 0 && tripleSingleQuotes % 2 == 0) {
            issues.add("Warning: Possible unmatched single quote")
        }
        if (doubleQuotes % 2 != 0 && tripleDoubleQuotes % 2 == 0) {
            issues.add("Warning: Possible unmatched double quote")
        }
        
        // Check for unmatched parentheses
        var parenCount = 0
        var bracketCount = 0
        var braceCount = 0
        var inString = false
        var stringChar = '"'
        
        for (char in code) {
            if (inString) {
                if (char == stringChar) {
                    inString = false
                }
                continue
            }
            
            if (char == '"' || char == '\'') {
                inString = true
                stringChar = char
                continue
            }
            
            when (char) {
                '(' -> parenCount++
                ')' -> parenCount--
                '[' -> bracketCount++
                ']' -> bracketCount--
                '{' -> braceCount++
                '}' -> braceCount--
            }
            
            if (parenCount < 0 || bracketCount < 0 || braceCount < 0) {
                issues.add("Warning: Unmatched closing bracket detected")
                break
            }
        }
        
        if (parenCount > 0) {
            issues.add("Warning: Unclosed parenthesis")
        }
        if (bracketCount > 0) {
            issues.add("Warning: Unclosed bracket")
        }
        if (braceCount > 0) {
            issues.add("Warning: Unclosed brace")
        }
        
        return issues
    }

    /**
     * Check if a language supports execution
     */
    fun supportsExecution(language: Language): Boolean {
        return language == Language.PYTHON
    }

    /**
     * Get list of supported languages for execution
     */
    fun getSupportedLanguages(): List<Language> {
        return Language.values().filter { it == Language.PYTHON }
    }

    /**
     * Execution result data class
     */
    data class ExecutionResult(
        val output: String,
        val error: String,
        val exitCode: Int,
        val executionTime: Long
    ) {
        val isSuccess: Boolean
            get() = exitCode == 0

        val hasOutput: Boolean
            get() = output.isNotEmpty()

        val hasError: Boolean
            get() = error.isNotEmpty()

        fun getFormattedOutput(): String {
            return buildString {
                if (output.isNotEmpty()) {
                    appendLine("=== Output ===")
                    appendLine(output)
                }
                if (error.isNotEmpty()) {
                    appendLine("=== Errors ===")
                    appendLine(error)
                }
                appendLine("=== Process finished with exit code $exitCode (${executionTime}ms) ===")
            }
        }
    }
}