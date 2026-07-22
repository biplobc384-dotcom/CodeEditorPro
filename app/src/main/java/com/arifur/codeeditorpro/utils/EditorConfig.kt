package com.arifur.codeeditorpro.utils

import android.content.Context
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.schemes.*

object EditorConfig {
    
    // এডিটরের প্রাথমিক সেটিংস যুক্ত করার ফাংশন
    fun setupDefault(editor: CodeEditor) {
        val context = editor.context
        val prefs = context.getSharedPreferences("editor_settings", Context.MODE_PRIVATE)
        
        // ফন্ট সাইজ লোড করা
        val fontSize = prefs.getFloat("font_size", 14f)
        editor.setTextSize(fontSize)
        
        // থিম লোড করা
        val theme = prefs.getString("theme", "darcula")
        editor.colorScheme = when (theme) {
            "eclipse" -> SchemeEclipse()
            "github" -> SchemeGitHub()
            "github_dark" -> SchemeGitHubDark()
            "vs2019" -> SchemeVS2019()
            "notepadxx" -> SchemeNotepadXX()
            else -> SchemeDarcula()
        }
        
        // ওয়ার্ড র‍্যাপ লোড করা
        val isWordWrap = prefs.getBoolean("word_wrap", true)
        editor.isWordwrap = isWordWrap
        
        editor.isLineNumberEnabled = true
    }
}
