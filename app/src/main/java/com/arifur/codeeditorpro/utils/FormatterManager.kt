package com.arifur.codeeditorpro.utils

import io.beautifier.css.CSSBeautifier
import io.beautifier.css.CSSOptions
import io.beautifier.html.HTMLBeautifier
import io.beautifier.html.HTMLOptions
import io.beautifier.javascript.JavaScriptBeautifier
import io.beautifier.javascript.JavaScriptOptions
import io.github.rosemoe.sora.widget.CodeEditor

object FormatterManager {

    fun formatCode(editor: CodeEditor, extension: String) {
        val originalText = editor.text.toString()
        if (originalText.isEmpty()) return

        val formattedText = when (extension.lowercase()) {
            "html", "htm" -> {
                val options = HTMLOptions.builder()
                    .build()
                HTMLBeautifier(originalText, options).beautify()
            }
            "css" -> {
                val options = CSSOptions.builder()
                    .build()
                CSSBeautifier(originalText, options).beautify()
            }
            "js", "javascript" -> {
                val options = JavaScriptOptions.builder()
                    .build()
                JavaScriptBeautifier(originalText, options).beautify()
            }
            else -> originalText
        }

        if (formattedText != null && formattedText != originalText) {
            editor.setText(formattedText)
        }
    }
}
