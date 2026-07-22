package com.arifur.codeeditorpro.utils

import io.github.rosemoe.sora.widget.CodeEditor

object LanguageManager {
    
    fun applyLanguage(editor: CodeEditor, extension: String) {
        when (extension.lowercase()) {
            "html", "htm" -> {
                editor.setEditorLanguage(HtmlLanguage())
            }
            "css" -> {
                editor.setEditorLanguage(CssLanguage())
            }
            "js", "javascript" -> {
                editor.setEditorLanguage(JsLanguage())
            }
            "java", "kt", "kotlin", "py", "python" -> {
                editor.setEditorLanguage(JsLanguage())
            }
            else -> {
                editor.setEditorLanguage(BaseCustomLanguage(emptyArray(), ""))
            }
        }
    }
}
