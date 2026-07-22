package com.arifur.codeeditorpro.utils

import android.content.Context
import com.skydoves.colorpickerview.ColorPickerDialog
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import io.github.rosemoe.sora.widget.CodeEditor

object ColorPickerManager {

    fun showColorPicker(context: Context, editor: CodeEditor) {
        ColorPickerDialog.Builder(context)
            .setTitle("Select Color")
            .setPositiveButton("Insert", ColorEnvelopeListener { envelope, _ ->
                val hexCode = "#" + envelope.hexCode
                editor.insertText(hexCode, hexCode.length)
            })
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .attachAlphaSlideBar(true)
            .attachBrightnessSlideBar(true)
            .show()
    }
}
