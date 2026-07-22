package com.arifur.codeeditorpro.utils

import android.util.Log
import io.github.rosemoe.sora.text.Content
import io.github.rosemoe.sora.text.ContentListener
import io.github.rosemoe.sora.widget.CodeEditor
import java.util.WeakHashMap

object TagAutoCloser {

    private var currentExtension: String = ""
    private var isHandling: Boolean = false
    
    // কনটেন্টগুলোর লিস্ট রাখা হচ্ছে যাতে ডুপ্লিকেট লিসেনার যোগ না হয়
    private val attachedContents = WeakHashMap<Content, Boolean>()

    fun setExtension(ext: String?) {
        currentExtension = ext?.lowercase() ?: ""
        Log.d("TagAutoCloser", "Extension set to: $currentExtension")
    }

    fun attach(editor: CodeEditor) {
        val content = editor.text
        if (attachedContents.containsKey(content)) return
        
        content.addContentListener(object : ContentListener {
            override fun beforeReplace(content: Content) {}

            override fun afterInsert(content: Content, startLine: Int, startColumn: Int, endLine: Int, endColumn: Int, inserted: CharSequence) {
                if (isHandling) return
                
                // শুধুমাত্র HTML/XML টাইপ ফাইলের জন্য এবং '>' টাইপ করলে
                if (currentExtension == "" || currentExtension == "html" || currentExtension == "htm" || currentExtension == "php" || currentExtension == "xml") {
                    if (inserted.length == 1 && inserted[0] == '>') {
                        handleTagCloser(editor, endLine, endColumn)
                    }
                }
            }

            override fun afterDelete(content: Content, startLine: Int, startColumn: Int, endLine: Int, endColumn: Int, deleted: CharSequence) {}
        })
        
        attachedContents[content] = true
    }
    
    private fun handleTagCloser(editor: CodeEditor, line: Int, column: Int) {
        val content = editor.text
        if (line >= content.lineCount) return
        
        val lineText = content.getLineString(line)
        if (column <= 0 || column > lineText.length) return
        
        val prefix = lineText.substring(0, column)
        val lastOpen = prefix.lastIndexOf("<")
        
        if (lastOpen != -1 && lastOpen < column - 1) {
            val potentialTag = prefix.substring(lastOpen + 1, column - 1)
            
            if (potentialTag.startsWith("/") || potentialTag.startsWith("!") || potentialTag.startsWith("?")) {
                return
            }

            val tagName = potentialTag.split(Regex("[\\s\\t\\n/>]"))[0]
            
            if (tagName.isNotEmpty()) {
                val voidTags = setOf("br", "hr", "img", "input", "link", "meta", "area", "base", "col", "embed", "param", "source", "track", "wbr")
                
                if (!voidTags.contains(tagName.lowercase())) {
                    val closeTag = "</$tagName>"
                    
                    val suffix = lineText.substring(column)
                    if (suffix.startsWith(closeTag)) return

                    isHandling = true
                    editor.post {
                        try {
                            if (editor.cursor.leftLine == line && editor.cursor.leftColumn == column) {
                                editor.insertText(closeTag, 0)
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
