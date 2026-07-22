package com.arifur.codeeditorpro.utils

import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import io.github.rosemoe.sora.widget.CodeEditor

object ToolbarManager {
    
    // যে চিহ্নগুলো আমরা টুলবারে দেখাতে চাই তার তালিকা
    private val symbols = listOf("{", "}", "(", ")", "[", "]", "<", ">", "/", "=", ";", "\"", "'", ":", "+", "-", "TAB")

    // টুলবার সেটআপ করার ফাংশন
    fun setupToolbar(context: Context, toolbarLayout: LinearLayout, editor: CodeEditor) {
        
        // প্রতিটি চিহ্নের জন্য একটি করে বাটন তৈরি করা
        for (symbol in symbols) {
            val button = Button(context).apply {
                text = symbol
                textSize = 15f
                minWidth = 0
                minimumWidth = 0
                setTextColor(android.graphics.Color.WHITE)
                setPadding(28, 0, 28, 0) // বাটনের ভেতরে ফাঁকা জায়গা বাড়ানো হলো
                
                // বাটনে ক্লিক ইভেন্ট যুক্ত করা
                setOnClickListener {
                    if (symbol == "TAB") {
                        // TAB-এর জন্য স্পেশাল হ্যান্ডলিং (সাধারণত ৪টি স্পেস)
                        editor.insertText("    ", 4)
                    } else {
                        // এডিটরে বর্তমান কার্সরের জায়গায় চিহ্নটি ইনপুট করবে
                        editor.insertText(symbol, 1) 
                    }
                }
            }
            
            // তৈরি করা বাটনটি টুলবার লেআউটে যুক্ত করে দেওয়া
            toolbarLayout.addView(button)
        }
    }
}
