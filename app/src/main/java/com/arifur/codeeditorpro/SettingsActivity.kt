package com.arifur.codeeditorpro

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.arifur.codeeditorpro.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupFontSize()
        setupThemeSelection()
        setupWordWrap()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarSettings)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarSettings.setNavigationOnClickListener { finish() }
    }

    private fun setupFontSize() {
        val prefs = getSharedPreferences("editor_settings", Context.MODE_PRIVATE)
        val currentFontSize = prefs.getFloat("font_size", 14f)
        binding.sliderFontSize.value = currentFontSize
        binding.tvFontSizeVal.text = "${currentFontSize.toInt()}sp"

        binding.sliderFontSize.addOnChangeListener { _, value, _ ->
            binding.tvFontSizeVal.text = "${value.toInt()}sp"
            prefs.edit().putFloat("font_size", value).apply()
        }
    }

    private fun setupThemeSelection() {
        val prefs = getSharedPreferences("editor_settings", Context.MODE_PRIVATE)
        val themes = arrayOf("Darcula (Dark)", "Eclipse (Light)", "GitHub (Light)", "GitHub (Dark)", "VS2019 (Dark)", "NotepadXX (Light)")
        val themeKeys = arrayOf("darcula", "eclipse", "github", "github_dark", "vs2019", "notepadxx")
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, themes)
        binding.autoCompleteTheme.setAdapter(adapter)

        val currentThemeKey = prefs.getString("theme", "darcula")
        val currentIndex = themeKeys.indexOf(currentThemeKey)
        if (currentIndex != -1) {
            binding.autoCompleteTheme.setText(themes[currentIndex], false)
        }

        binding.autoCompleteTheme.setOnItemClickListener { _, _, position, _ ->
            prefs.edit().putString("theme", themeKeys[position]).apply()
        }
    }

    private fun setupWordWrap() {
        val prefs = getSharedPreferences("editor_settings", Context.MODE_PRIVATE)
        binding.switchWordWrap.isChecked = prefs.getBoolean("word_wrap", true)
        binding.switchWordWrap.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("word_wrap", isChecked).apply()
        }
    }
}
