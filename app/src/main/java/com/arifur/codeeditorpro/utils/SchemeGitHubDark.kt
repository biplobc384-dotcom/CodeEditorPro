package com.arifur.codeeditorpro.utils

import io.github.rosemoe.sora.widget.schemes.EditorColorScheme

class SchemeGitHubDark : EditorColorScheme(true) {

    override fun applyDefault() {
        super.applyDefault()
        
        // GitHub Dark colors
        setColor(ANNOTATION, 0xffd2a8ff.toInt())
        setColor(FUNCTION_NAME, 0xffd2a8ff.toInt())
        setColor(IDENTIFIER_NAME, 0xffc9d1d9.toInt())
        setColor(IDENTIFIER_VAR, 0xffffa657.toInt())
        setColor(LITERAL, 0xffa5d6ff.toInt())
        setColor(OPERATOR, 0xff79c0ff.toInt())
        setColor(COMMENT, 0xff8b949e.toInt())
        setColor(KEYWORD, 0xffff7b72.toInt())
        
        // Background and UI
        setColor(WHOLE_BACKGROUND, 0xff0d1117.toInt())
        setColor(TEXT_NORMAL, 0xffc9d1d9.toInt())
        setColor(LINE_NUMBER_BACKGROUND, 0xff0d1117.toInt())
        setColor(LINE_NUMBER, 0xff484f58.toInt())
        setColor(LINE_NUMBER_CURRENT, 0xffc9d1d9.toInt())
        setColor(LINE_DIVIDER, 0xff30363d.toInt())
        
        // Selection
        setColor(SELECTED_TEXT_BACKGROUND, 0x6658a6ff.toInt())
        setColor(SELECTION_INSERT, 0xff58a6ff.toInt())
        setColor(SELECTION_HANDLE, 0xff58a6ff.toInt())
        
        // Completion window
        setColor(COMPLETION_WND_BACKGROUND, 0xff161b22.toInt())
        setColor(COMPLETION_WND_TEXT_PRIMARY, 0xffc9d1d9.toInt())
    }
}
