// File: util/CodeEditorView.kt
package com.codejunko.editor.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Editable
import android.text.Layout
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.codejunko.editor.R
import com.codejunko.editor.data.model.EditorTheme
import com.codejunko.editor.data.model.Language

/**
 * Custom code editor view with line numbers, syntax highlighting, and auto-indentation.
 */
class CodeEditorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : androidx.appcompat.widget.AppCompatEditText(context, attrs, defStyleAttr) {

    // Theme configuration
    private var theme: EditorTheme = EditorTheme.defaultTheme()
    
    // Line number painting
    private val lineNumberPaint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.RIGHT
    }
    
    // Current line highlight
    private val currentLinePaint = Paint().apply {
        isAntiAlias = true
    }
    
    // Line number bounds
    private val lineNumberBounds = Rect()
    
    // Line height
    private var lineHeight: Float = 0f
    
    // Line number width
    private var lineNumberWidth: Float = 0f
    
    // Current cursor line
    private var currentLine: Int = 0
    
    // Total lines
    private var totalLines: Int = 1
    
    // Callback for syntax highlighting
    var onContentChanged: ((String) -> Unit)? = null
    
    // Language for syntax highlighting
    var language: Language = Language.UNKNOWN
        set(value) {
            field = value
            applySyntaxHighlighting()
        }
    
    init {
        setupEditor()
    }
    
    private fun setupEditor() {
        // Set monospace font
        setTypeface(Typeface.MONOSPACE)
        
        // Configure text input
        inputType = EditorInfo.TYPE_CLASS_TEXT or
                    EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE or
                    EditorInfo.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        
        // Disable spell check - isSuggestionsEnabled is a val, so we skip this
        
        // Set background
        setBackgroundColor(theme.editorBackgroundColor)
        
        // Set text color
        setTextColor(theme.textColor)
        
        // Set line height
        lineHeight = theme.fontSize * theme.lineHeightMultiplier
        setLineSpacing(lineHeight - textSize, 1f)
        
        // Configure paint for line numbers
        lineNumberPaint.textSize = theme.fontSize * 0.8f
        lineNumberPaint.color = theme.lineNumberColor
        
        // Configure paint for current line highlight
        currentLinePaint.color = theme.currentLineColor
        
        // Set padding for line numbers
        val lineNumberPadding = resources.getDimension(R.dimen.line_number_padding)
        setPadding(
            (lineNumberPadding * 3).toInt(), // Left padding for line numbers
            resources.getDimension(R.dimen.editor_padding_top).toInt(),
            resources.getDimension(R.dimen.editor_padding_right).toInt(),
            resources.getDimension(R.dimen.editor_padding_bottom).toInt()
        )
        
        // Add text watcher for line tracking and auto-indentation
        addTextChangedListener(editorTextWatcher)
    }
    
    // Flag to prevent TextWatcher callbacks during programmatic text changes
    private var isSettingContent = false
    
    private val editorTextWatcher = object : TextWatcher {
        private var isUpdating = false
        
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            // Skip callbacks when setting content programmatically
            if (isSettingContent) return
        }
        
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            if (isUpdating || isSettingContent) return
            
            // Auto-indentation on new line
            if (count > 0 && before > 0 && s != null && start > 0) {
                val charBefore = s[start - 1]
                if (charBefore == '\n') {
                    isUpdating = true
                    val lineStart = s.lastIndexOf('\n', start - 2) + 1
                    val currentLineText = s.substring(lineStart, start - 1)
                    val indent = getIndentation(currentLineText)
                    
                    // Check if previous line ends with { or (
                    val trimmedLine = currentLineText.trimEnd()
                    if (trimmedLine.endsWith("{") || trimmedLine.endsWith("(")) {
                        val newIndent = indent + getIndentString()
                        text?.insert(start, newIndent)
                        setSelection(start + newIndent.length)
                    } else if (indent.isNotEmpty()) {
                        text?.insert(start, indent)
                        setSelection(start + indent.length)
                    }
                    isUpdating = false
                }
            }
            
            // Update line count and current line
            updateLineInfo()
            
            // Trigger syntax highlighting
            applySyntaxHighlighting()
            
            // Notify content change
            onContentChanged?.invoke(text.toString())
        }
        
        override fun afterTextChanged(s: Editable?) {}
    }
    
    private fun updateLineInfo() {
        totalLines = text?.toString()?.split('\n')?.size ?: 1
        currentLine = text?.toString()?.substring(0, selectionStart)?.split('\n')?.size ?: 1
        invalidate()
    }
    
    private fun getIndentation(line: String): String {
        val match = Regex("^\\s+").find(line)
        return match?.value ?: ""
    }
    
    private fun getIndentString(): String {
        return " ".repeat(theme.tabSize)
    }
    
    override fun onDraw(canvas: Canvas) {
        // Draw current line highlight
        if (theme.highlightCurrentLine) {
            drawCurrentLineHighlight(canvas)
        }
        
        // Draw line numbers
        drawLineNumbers(canvas)
        
        // Draw text (super draws the actual text)
        super.onDraw(canvas)
    }
    
    private fun drawCurrentLineHighlight(canvas: Canvas) {
        val lineTop = (currentLine - 1) * lineHeight + totalPaddingTop
        val lineBottom = lineTop + lineHeight
        
        if (lineTop >= 0 && lineTop < height) {
            canvas.drawRect(
                lineNumberWidth + paddingLeft,
                lineTop,
                width.toFloat(),
                lineBottom,
                currentLinePaint
            )
        }
    }
    
    private fun drawLineNumbers(canvas: Canvas) {
        val text = text ?: return
        
        // Calculate line number width
        val maxLineNumber = totalLines
        val lineNumberText = maxLineNumber.toString()
        lineNumberPaint.getTextBounds(lineNumberText, 0, lineNumberText.length, lineNumberBounds)
        lineNumberWidth = lineNumberBounds.width() + resources.getDimension(R.dimen.line_number_padding) * 2
        
        // Draw line numbers
        var y = lineHeight + totalPaddingTop - (lineHeight - textSize) / 2
        for (i in 1..totalLines) {
            val isCurrentLine = i == currentLine
            lineNumberPaint.color = if (isCurrentLine) theme.textColor else theme.lineNumberColor
            lineNumberPaint.alpha = if (isCurrentLine) 255 else 180
            
            canvas.drawText(
                i.toString(),
                lineNumberWidth - resources.getDimension(R.dimen.line_number_padding),
                y,
                lineNumberPaint
            )
            y += lineHeight
        }
    }
    
    /**
     * Apply syntax highlighting to the text
     */
    fun applySyntaxHighlighting() {
        val codeText = text?.toString() ?: return
        if (codeText.isEmpty()) return
        
        // Use SyntaxHighlighter to create highlighted text
        val highlighted = SyntaxHighlighter.highlight(codeText, language, theme)
        
        // Only update if the highlighted text is different
        if (highlighted.toString() == codeText) return
        
        // Apply the highlighted text while preserving cursor position
        val selection = selectionStart
        
        // Remove TextWatcher, update text, add TextWatcher back
        removeTextChangedListener(editorTextWatcher)
        setTextKeepState(highlighted)
        addTextChangedListener(editorTextWatcher)
        
        // Restore selection if needed
        if (selection >= 0 && selection <= highlighted.length) {
            setSelection(selection)
        }
        
        onContentChanged?.invoke(codeText)
    }
    
    /**
     * Set the editor theme
     */
    fun setTheme(newTheme: EditorTheme) {
        theme = newTheme
        
        // Update colors
        setBackgroundColor(theme.editorBackgroundColor)
        setTextColor(theme.textColor)
        lineNumberPaint.color = theme.lineNumberColor
        currentLinePaint.color = theme.currentLineColor
        
        // Update text size
        textSize = theme.fontSize
        lineHeight = theme.fontSize * theme.lineHeightMultiplier
        setLineSpacing(lineHeight - textSize, 1f)
        lineNumberPaint.textSize = theme.fontSize * 0.8f
        
        invalidate()
    }
    
    /**
     * Get the current theme
     */
    fun getTheme(): EditorTheme = theme
    
    /**
     * Get the current content
     */
    fun getContent(): String = text?.toString() ?: ""
    
    /**
     * Set content
     */
    fun setContent(content: String) {
        // Use Editable to set text without triggering TextWatcher
        val editable = text ?: return
        removeTextChangedListener(editorTextWatcher)
        editable.replace(0, editable.length, content)
        setSelection(0)
        updateLineInfo()
        addTextChangedListener(editorTextWatcher)
    }
    
    /**
     * Get current line number
     */
    fun getCurrentLineNumber(): Int = currentLine
    
    /**
     * Get total line count (custom method, not overriding TextView.getLineCount)
     */
    fun getTotalLineCount(): Int = totalLines
    
    /**
     * Go to specific line
     */
    fun goToLine(lineNumber: Int) {
        if (lineNumber < 1 || lineNumber > totalLines) return
        
        var charCount = 0
        val text = text?.toString() ?: return
        
        for (i in 1 until lineNumber) {
            val newlineIndex = text.indexOf('\n', charCount)
            if (newlineIndex == -1) break
            charCount = newlineIndex + 1
        }
        
        setSelection(charCount)
    }
    
    override fun onKeyPreIme(keyCode: Int, event: KeyEvent?): Boolean {
        // Handle backspace for auto-indent cleanup
        if (keyCode == KeyEvent.KEYCODE_DEL && event?.action == KeyEvent.ACTION_UP) {
            handleBackspace()
        }
        return super.onKeyPreIme(keyCode, event)
    }
    
    private fun handleBackspace() {
        val selection = selectionStart
        if (selection > 0) {
            val editableText: Editable? = text
            if (editableText == null) return
            val textStr = editableText.toString()
            val charBefore = textStr[selection - 1]
            
            // If we're at the start of a line with only whitespace
            if (charBefore == '\n' || selection == 0) {
                val lineStart = textStr.lastIndexOf('\n', selection - 1) + 1
                val currentLineText = textStr.substring(lineStart, selection)
                
                // If current line is all whitespace, delete one tab's worth
                if (currentLineText.isBlank() && currentLineText.isNotEmpty()) {
                    val deleteCount = minOf(theme.tabSize, currentLineText.length)
                    editableText.replace(selection - deleteCount, selection, "")
                    return
                }
            }
        }
    }
}