package com.arifur.codeeditorpro.utils

import android.content.Context
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import com.arifur.codeeditorpro.R

object DialogManager {

    // সেভ ডায়ালগ দেখানোর ফাংশন
    fun showSaveDialog(context: Context, defaultName: String, defaultExt: String, onSaveListener: (String, String) -> Unit) {
        
        // কাস্টম লেআউট ইনফ্লেট করা
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_save_file, null)
        
        // ডায়ালগ তৈরি করা
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()
            
        // ডায়ালগের ব্যাকগ্রাউন্ড ট্রান্সপারেন্ট করা (যাতে চারপাশের কোণাগুলো সুন্দর দেখায়)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // আইডিগুলো খুঁজে বের করা
        val etFileName = dialogView.findViewById<EditText>(R.id.et_file_name)
        val etFileExt = dialogView.findViewById<EditText>(R.id.et_file_extension)
        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btn_save)

        // ডিফল্ট নাম এবং এক্সটেনশন সেট করা
        etFileName.setText(defaultName)
        etFileExt.setText(defaultExt)

        // ক্যানসেল বাটনের কাজ
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // সেভ বাটনের কাজ
        btnSave.setOnClickListener {
            val fileName = etFileName.text.toString().trim()
            val extension = etFileExt.text.toString().trim()
            
            if (fileName.isNotEmpty() && extension.isNotEmpty()) {
                // মেইন অ্যাক্টিভিটিতে নাম এবং এক্সটেনশন পাঠিয়ে দেওয়া
                onSaveListener(fileName, extension)
                dialog.dismiss()
            } else {
                etFileName.error = "Name cannot be empty"
            }
        }

        dialog.show()
    }
}
