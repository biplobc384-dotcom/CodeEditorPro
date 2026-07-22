package com.arifur.codeeditorpro.utils

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import com.arifur.codeeditorpro.R
import com.arifur.codeeditorpro.SettingsActivity
import io.github.rosemoe.sora.widget.CodeEditor

object MenuManager {

    // ফোল্ডার মেনু দেখানোর ফাংশন
    fun showFolderMenu(context: Context, anchorView: View, editor: CodeEditor) {
        val popupMenu = PopupMenu(context, anchorView)
        popupMenu.menuInflater.inflate(R.menu.menu_folder, popupMenu.menu)

        // মেনু আইটেমে ক্লিক লিসেনার
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_new -> {
                    editor.setText("") // এডিটর ফাঁকা করে নতুন ফাইল তৈরি
                    Toast.makeText(context, "New File Created", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.menu_save -> {
                    Toast.makeText(context, "Save Clicked", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.menu_save_as -> {
                    // কাস্টম সেভ ডায়ালগটি কল করা হচ্ছে
                    DialogManager.showSaveDialog(context, "untitled", "txt") { fileName, ext ->
                        val fullFileName = "$fileName.$ext"
                        Toast.makeText(context, "Saving: $fullFileName", Toast.LENGTH_SHORT).show()
                        
                        // পরবর্তীতে এখানে ফাইল স্টোরেজে সেভ করার কোড যুক্ত হবে
                    }
                    true
                }
                R.id.menu_close -> {
                    editor.setText("")
                    true
                }
                else -> false
            }
        }
        
        // কিছু অ্যান্ড্রয়েড ভার্সনে মেনুতে আইকন দেখানোর জন্য এই ট্রিকটি ব্যবহার করা হয়
        try {
            val field = popupMenu.javaClass.getDeclaredField("mPopup")
            field.isAccessible = true
            val menuPopupHelper = field.get(popupMenu)
            val classPopupHelper = Class.forName(menuPopupHelper.javaClass.name)
            val setForceIcons = classPopupHelper.getMethod("setForceShowIcon", Boolean::class.javaPrimitiveType)
            setForceIcons.invoke(menuPopupHelper, true)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        popupMenu.show()
    }

    // এডিট মেনু দেখানোর ফাংশন
    fun showEditMenu(context: Context, anchorView: View, editor: CodeEditor) {
        val popupMenu = PopupMenu(context, anchorView)
        popupMenu.menuInflater.inflate(R.menu.menu_edit, popupMenu.menu)

        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_undo -> {
                    if (editor.canUndo()) editor.undo()
                    true
                }
                R.id.menu_redo -> {
                    if (editor.canRedo()) editor.redo()
                    true
                }
                R.id.menu_select_all -> {
                    editor.selectAll()
                    true
                }
                R.id.menu_insert_color -> {
                    ColorPickerManager.showColorPicker(context, editor)
                    true
                }
                R.id.menu_format -> {
                    val fileName = (context as? com.arifur.codeeditorpro.MainActivity)?.getCurrentFileName() ?: ""
                    val extension = fileName.substringAfterLast('.', "")
                    FormatterManager.formatCode(editor, extension)
                    Toast.makeText(context, "Code Formatted", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.menu_settings -> {
                    context.startActivity(Intent(context, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }
}
