// File: util/SyntaxHighlighter.kt
package com.codejunko.editor.util

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.codejunko.editor.data.model.EditorTheme
import com.codejunko.editor.data.model.Language

/**
 * Regex-based syntax highlighter for multiple programming languages.
 * Applies color spans to code text based on language-specific patterns.
 */
object SyntaxHighlighter {

    // Pattern definitions for each language
    private val patterns = mutableMapOf<Language, List<SyntaxPattern>>()

    init {
        initializePatterns()
    }

    private fun initializePatterns() {
        // Java/Kotlin patterns (similar syntax)
        val javaKotlinPatterns = listOf(
            SyntaxPattern(
                regex = Regex("""\b(fun|function|class|interface|object|enum|sealed|data|abstract|final|static|private|protected|public|internal|override|open| lateinit|inline|infix|operator|suspend|val|var|const|import|package|return|if|else|when|for|while|do|try|catch|finally|throw|throws|new|this|super|null|true|false|is|as|in|not|null safety|let|run|with|apply|also|typealias|reified|where|by|get|set)\b"""),
                colorKey = ColorKey.KEYWORD
            ),
            SyntaxPattern(
                regex = Regex("""@[\w.]+"""),
                colorKey = ColorKey.ANNOTATION
            ),
            SyntaxPattern(
                regex = Regex("""//.*$"""),
                colorKey = ColorKey.COMMENT,
                multiline = false
            ),
            SyntaxPattern(
                regex = Regex("""/\*[\s\S]*?\*/"""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""\"(?:[^"\\]|\\.)*\""""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""'(?:[^'\\]|\\.)*'"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+[lL]?\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b0[xX][0-9a-fA-F]+[lL]?\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+\.\d+[fFdD]?\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b(int|long|short|byte|float|double|char|boolean|void|String|Int|Long|Short|Byte|Float|Double|Char|Boolean|Unit|Any|Nothing|Array|List|Map|Set|MutableList|MutableMap|MutableSet)\b"""),
                colorKey = ColorKey.TYPE
            ),
            SyntaxPattern(
                regex = Regex("""\b([a-zA-Z_]\w*)\s*\("""),
                colorKey = ColorKey.FUNCTION
            )
        )

        patterns[Language.JAVA] = javaKotlinPatterns
        patterns[Language.KOTLIN] = javaKotlinPatterns

        // Python patterns
        patterns[Language.PYTHON] = listOf(
            SyntaxPattern(
                regex = Regex("""\b(def|class|import|from|as|return|if|elif|else|for|while|try|except|finally|raise|with|as|pass|break|continue|lambda|yield|global|nonlocal|and|or|not|in|is|None|True|False|async|await|print|self|__init__|__str__|__repr__)\b"""),
                colorKey = ColorKey.KEYWORD
            ),
            SyntaxPattern(
                regex = Regex("""#.*$"""),
                colorKey = ColorKey.COMMENT,
                multiline = false
            ),
            SyntaxPattern(
                regex = Regex("""\"\"\"[\s\S]*?\"\"\""""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""'''[\s\S]*?'''"""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""\"(?:[^"\\]|\\.)*\""""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""'(?:[^'\\]|\\.)*'"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+\.\d+\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b([a-zA-Z_]\w*)\s*\("""),
                colorKey = ColorKey.FUNCTION
            )
        )

        // JavaScript patterns
        patterns[Language.JAVASCRIPT] = listOf(
            SyntaxPattern(
                regex = Regex("""\b(function|const|let|var|return|if|else|for|while|do|switch|case|break|continue|try|catch|finally|throw|new|this|class|extends|import|export|default|from|async|await|yield|typeof|instanceof|in|of|null|undefined|true|false|console|document|window|Promise|then|catch|prototype|constructor|super)\b"""),
                colorKey = ColorKey.KEYWORD
            ),
            SyntaxPattern(
                regex = Regex("""//.*$"""),
                colorKey = ColorKey.COMMENT,
                multiline = false
            ),
            SyntaxPattern(
                regex = Regex("""/\*[\s\S]*?\*/"""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""\"(?:[^"\\]|\\.)*\""""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""'(?:[^'\\]|\\.)*'"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""`(?:[^`\\]|\\.)*`"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+\.\d+\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b([a-zA-Z_]\w*)\s*\("""),
                colorKey = ColorKey.FUNCTION
            )
        )

        // HTML patterns
        patterns[Language.HTML] = listOf(
            SyntaxPattern(
                regex = Regex("""<[/]?[a-zA-Z][a-zA-Z0-9]*"""),
                colorKey = ColorKey.KEYWORD
            ),
            SyntaxPattern(
                regex = Regex("""\s[a-zA-Z-]+(?==)"""),
                colorKey = ColorKey.ANNOTATION
            ),
            SyntaxPattern(
                regex = Regex("""<!--[\s\S]*?-->"""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""\"[^\"]*\""""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""'[^']*'"""),
                colorKey = ColorKey.STRING
            )
        )

        // CSS patterns
        patterns[Language.CSS] = listOf(
            SyntaxPattern(
                regex = Regex("""[.#]?[a-zA-Z][a-zA-Z0-9_-]*\s*\{"""),
                colorKey = ColorKey.KEYWORD
            ),
            SyntaxPattern(
                regex = Regex("""[a-zA-Z-]+\s*:"""),
                colorKey = ColorKey.ANNOTATION
            ),
            SyntaxPattern(
                regex = Regex("""/\*[\s\S]*?\*/"""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""#[0-9a-fA-F]{3,8}\b"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+(px|em|rem|%|vh|vw|deg|s|ms)?\b"""),
                colorKey = ColorKey.NUMBER
            )
        )

        // C++ patterns
        patterns[Language.CPP] = listOf(
            SyntaxPattern(
                regex = Regex("""\b(int|long|short|float|double|char|bool|void|auto|const|static|extern|inline|virtual|explicit|friend|typedef|struct|class|enum|union|namespace|using|template|typename|public|private|protected|return|if|else|for|while|do|switch|case|break|continue|default|try|catch|throw|new|delete|this|nullptr|nullptr|true|false|include|define|ifdef|ifndef|endif|pragma)\b"""),
                colorKey = ColorKey.KEYWORD
            ),
            SyntaxPattern(
                regex = Regex("""//.*$"""),
                colorKey = ColorKey.COMMENT,
                multiline = false
            ),
            SyntaxPattern(
                regex = Regex("""/\*[\s\S]*?\*/"""),
                colorKey = ColorKey.COMMENT,
                multiline = true
            ),
            SyntaxPattern(
                regex = Regex("""#include\s+["<][^">]*[">]"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""\"(?:[^"\\]|\\.)*\""""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""'(?:[^'\\]|\\.)*'"""),
                colorKey = ColorKey.STRING
            ),
            SyntaxPattern(
                regex = Regex("""\b\d+\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b0[xX][0-9a-fA-F]+\b"""),
                colorKey = ColorKey.NUMBER
            ),
            SyntaxPattern(
                regex = Regex("""\b([a-zA-Z_]\w*)\s*\("""),
                colorKey = ColorKey.FUNCTION
            )
        )

        // Unknown/Text - no patterns
        patterns[Language.UNKNOWN] = emptyList()
    }

    /**
     * Apply syntax highlighting to code text
     * @param code The source code text
     * @param language The programming language
     * @param theme The editor theme for colors
     * @return SpannableString with color spans applied
     */
    fun highlight(code: String, language: Language, theme: EditorTheme): SpannableString {
        val spannable = SpannableString(code)
        val languagePatterns = patterns[language] ?: return spannable

        // Apply patterns in order
        for (pattern in languagePatterns) {
            applyPattern(spannable, code, pattern, theme)
        }

        return spannable
    }

    private fun applyPattern(
        spannable: SpannableString,
        code: String,
        pattern: SyntaxPattern,
        theme: EditorTheme
    ) {
        val color = getColorForKey(pattern.colorKey, theme)
        val matches = pattern.regex.findAll(code)

        for (match in matches) {
            val start = match.range.first
            val end = match.range.last + 1

            if (start < end && end <= code.length) {
                spannable.setSpan(
                    ForegroundColorSpan(color),
                    start,
                    end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }

    private fun getColorForKey(key: ColorKey, theme: EditorTheme): Int {
        return when (key) {
            ColorKey.KEYWORD -> theme.keywordColor
            ColorKey.STRING -> theme.stringColor
            ColorKey.COMMENT -> theme.commentColor
            ColorKey.NUMBER -> theme.numberColor
            ColorKey.FUNCTION -> theme.functionColor
            ColorKey.ANNOTATION -> theme.annotationColor
            ColorKey.OPERATOR -> theme.operatorColor
            ColorKey.TYPE -> theme.keywordColor // Use keyword color for types
        }
    }

    /**
     * Color keys for different syntax elements
     */
    enum class ColorKey {
        KEYWORD,
        STRING,
        COMMENT,
        NUMBER,
        FUNCTION,
        ANNOTATION,
        OPERATOR,
        TYPE
    }

    /**
     * Syntax pattern definition
     */
    data class SyntaxPattern(
        val regex: Regex,
        val colorKey: ColorKey,
        val multiline: Boolean = false
    )
}