// File: data/model/EditorTheme.kt
package com.codejunko.editor.data.model

import android.graphics.Color

/**
 * Data class representing the editor theme configuration.
 * Contains all customizable colors and editor settings.
 */
data class EditorTheme(
    // Background colors
    val backgroundColor: Int = Color.parseColor("#1E1E1E"),
    val editorBackgroundColor: Int = Color.parseColor("#1E1E1E"),
    val consoleBackgroundColor: Int = Color.parseColor("#252526"),
    
    // Text colors
    val textColor: Int = Color.parseColor("#D4D4D4"),
    val lineNumberColor: Int = Color.parseColor("#858585"),
    val currentLineColor: Int = Color.parseColor("#2D2D30"),
    
    // Syntax highlighting colors
    val keywordColor: Int = Color.parseColor("#569CD6"),
    val stringColor: Int = Color.parseColor("#CE9178"),
    val commentColor: Int = Color.parseColor("#6A9955"),
    val numberColor: Int = Color.parseColor("#B5CEA8"),
    val functionColor: Int = Color.parseColor("#DCDCAA"),
    val annotationColor: Int = Color.parseColor("#C586C0"),
    val operatorColor: Int = Color.parseColor("#D4D4D4"),
    
    // Console colors
    val consoleOutputColor: Int = Color.parseColor("#D4D4D4"),
    val consoleErrorColor: Int = Color.parseColor("#F48771"),
    val consoleSuccessColor: Int = Color.parseColor("#89D185"),
    
    // Editor settings
    val fontSize: Float = 14f,
    val lineHeightMultiplier: Float = 1.3f,
    val tabSize: Int = 4,
    val showLineNumbers: Boolean = true,
    val highlightCurrentLine: Boolean = true,
    val useSoftWrap: Boolean = false,
    
    // UI settings
    val isDarkTheme: Boolean = true
) {
    /**
     * Get a light theme variant
     */
    companion object {
        fun lightTheme(): EditorTheme = EditorTheme(
            backgroundColor = Color.parseColor("#FFFFFF"),
            editorBackgroundColor = Color.parseColor("#FFFFFF"),
            consoleBackgroundColor = Color.parseColor("#F3F3F3"),
            textColor = Color.parseColor("#000000"),
            lineNumberColor = Color.parseColor("#237893"),
            currentLineColor = Color.parseColor("#FFFBDD"),
            keywordColor = Color.parseColor("#0000FF"),
            stringColor = Color.parseColor("#A31515"),
            commentColor = Color.parseColor("#008000"),
            numberColor = Color.parseColor("#098658"),
            functionColor = Color.parseColor("#795E26"),
            annotationColor = Color.parseColor("#C586C0"),
            operatorColor = Color.parseColor("#000000"),
            consoleOutputColor = Color.parseColor("#000000"),
            consoleErrorColor = Color.parseColor("#FF0000"),
            consoleSuccessColor = Color.parseColor("#008000"),
            isDarkTheme = false
        )

        fun darkTheme(): EditorTheme = EditorTheme(
            isDarkTheme = true
        )

        // Default theme (dark)
        fun defaultTheme(): EditorTheme = darkTheme()
    }
}