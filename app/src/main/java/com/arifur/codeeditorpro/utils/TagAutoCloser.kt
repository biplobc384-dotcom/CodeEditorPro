package com.arifur.codeeditorpro.utils

import android.util.Log
import io.github.rosemoe.sora.text.ContentListener
import io.github.rosemoe.sora.widget.CodeEditor

object TagAutoCloser {

    private var currentExtension: String = ""
    private var isHandling: Boolean = false

    fun setExtension(ext: String?) {
        currentExtension = ext?.lowercase() ?: ""
        Log.d("TagAutoCloser", "Extension set to: $currentExtension")
    }

    fun attach(editor: CodeEditor) {
        // একাধিকবার লিসেনার অ্যাটাচ হওয়া রোধ করতে আগে রিমুভ করা ভালো, 
        // কিন্তু Sora-র text.addContentListener এর রিমুভ করার সহজ উপায় নেই। 
        // তাই MainActivity-তে একবারই কল করা উচিত।
        editor.text.addContentListener(object : ContentListener {
            override fun beforeReplace(content: io.github.rosemoe.sora.text.Content) {}

            override fun afterInsert(content: io.github.rosemoe.sora.text.Content, startLine: Int, startColumn: Int, endLine: Int, endColumn: Int, inserted: CharSequence) {
                if (isHandling) return
                
                // শুধুমাত্র HTML/XML টাইপ ফাইলের জন্য
                if (currentExtension == "" || currentExtension == "html" || currentExtension == "htm" || currentExtension == "php" || currentExtension == "xml") {
                    if (inserted.length == 1 && inserted[0] == '>') {
                        Log.d("TagAutoCloser", "Detected '>' at line $endLine, column $endColumn")
                        handleTagCloser(editor, endLine, endColumn)
                    }
                }
            }

            override fun afterDelete(content: io.github.rosemoe.sora.text.Content, startLine: Int, startColumn: Int, endLine: Int, endColumn: Int, deleted: CharSequence) {}
        })
    }
    
    private fun handleTagCloser(editor: CodeEditor, line: Int, column: Int) {
        val content = editor.text
        if (line >= content.lineCount) return
        
        val lineText = content.getLineString(line)
        if (column <= 0 || column > lineText.length) return
        
        val prefix = lineText.substring(0, column)
        
        // সবশেষ ওপেনিং ব্র্যাকেট খোঁজা যা ক্লোজিং নয়
        val lastOpen = prefix.lastIndexOf("<")
        if (lastOpen != -1 && lastOpen < column - 1) {
            val potentialTag = prefix.substring(lastOpen + 1, column - 1)
            
            // ক্লোজিং ট্যাগ, কমেন্ট বা ডিক্লারেশন ইগনোর করা
            if (potentialTag.startsWith("/") || potentialTag.startsWith("!") || potentialTag.startsWith("?")) {
                return
            }

            // ট্যাগ নাম আলাদা করা (যেমন: <div class="test"> -> div)
            val tagName = potentialTag.split(Regex("[\\s\\t\\n/>]"))[0]
            
            if (tagName.isNotEmpty()) {
                val voidTags = setOf("br", "hr", "img", "input", "link", "meta", "area", "base", "col", "embed", "param", "source", "track", "wbr")
                
                if (!voidTags.contains(tagName.lowercase())) {
                    val closeTag = "</$tagName>"
                    
                    // চেক করা যে অলরেডি ক্লোজিং ট্যাগ আছে কিনা (অপশনাল কিন্তু ভালো)
                    val suffix = lineText.substring(column)
                    if (suffix.startsWith(closeTag)) return

                    isHandling = true
                    editor.post {
                        try {
                            // কার্সর পজিশন পুনরায় চেক করা
                            if (editor.cursor.leftLine == line && editor.cursor.leftColumn == column) {
                                editor.insertText(closeTag, 0)
                                // কার্সরকে ক্লোজিং ট্যাগের আগে নিয়ে আসা
                                editor.setSelection(line, column)
                            }
                        } catch (e: Exception) {
                            Log.e("TagAutoCloser", "Error inserting close tag", e)
                        } finally {
                            isHandling = false
                        }
                    }
                }
            }
        }
    }
}
