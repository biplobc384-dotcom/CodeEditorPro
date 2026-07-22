package com.arifur.codeeditorpro.utils

import android.os.Bundle
import io.github.rosemoe.sora.lang.EmptyLanguage
import io.github.rosemoe.sora.lang.completion.CompletionPublisher
import io.github.rosemoe.sora.lang.completion.SimpleCompletionItem
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandleResult
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler
import io.github.rosemoe.sora.text.CharPosition
import io.github.rosemoe.sora.text.Content
import io.github.rosemoe.sora.text.ContentReference
import io.github.rosemoe.sora.lang.styling.Styles
import io.github.rosemoe.sora.widget.SymbolPairMatch
import io.github.rosemoe.sora.widget.SymbolPairMatch.SymbolPair

object Keywords {
    val HTML = arrayOf(
        "html", "head", "title", "body", "div", "span", "h1", "h2", "h3", "h4", "h5", "h6",
        "p", "br", "hr", "a", "img", "ul", "ol", "li", "table", "tr", "td", "th", "form",
        "input", "button", "select", "option", "textarea", "label", "link", "script", "style",
        "meta", "header", "footer", "main", "section", "article", "aside", "nav"
    )

    val CSS = arrayOf(
        "color", "background", "background-color", "width", "height", "margin", "padding",
        "border", "display", "position", "top", "bottom", "left", "right", "float", "clear",
        "font-family", "font-size", "font-weight", "text-align", "text-decoration",
        "flex", "grid", "opacity", "z-index", "overflow", "cursor", "transition", "animation"
    )

    val JS = arrayOf(
        "var", "let", "const", "function", "if", "else", "for", "while", "do", "switch",
        "case", "break", "continue", "return", "try", "catch", "finally", "throw",
        "class", "extends", "import", "export", "default", "new", "this", "super",
        "typeof", "instanceof", "void", "delete", "async", "await", "yield", "console", "log", "document", "window"
    )
}

open class BaseCustomLanguage(private val keywords: Array<String>, private val type: String) : EmptyLanguage() {
    
    override fun requireAutoComplete(
        content: ContentReference,
        position: CharPosition,
        publisher: CompletionPublisher,
        extra: Bundle
    ) {
        val line = content.getLine(position.line)
        val column = position.column
        
        if (column == 0) return
        
        val lastChar = line[column - 1]
        
        // যদি কার্সরের আগে স্পেস থাকে বা এটি ক্লোজিং ট্যাগ শেষ হওয়ার চিহ্ন (>) হয়, তবে সাজেশন দেখাবো না
        if (lastChar.isWhitespace() || lastChar == '>') return

        val prefix = computePrefix(content, position)
        
        // প্রিফিক্স খালি হলে সাজেশন দেখানোর দরকার নেই, 
        // তবে যদি সর্বশেষ ক্যারেক্টার '<' হয় তবে আমরা সব ট্যাগ দেখাবো
        if (prefix.isEmpty() && lastChar != '<') return

        for (keyword in keywords) {
            if (keyword.startsWith(prefix, ignoreCase = true)) {
                publisher.addItem(SimpleCompletionItem(keyword, type, prefix.length, keyword))
            }
        }
    }

    override fun getNewlineHandlers(): Array<NewlineHandler> {
        return arrayOf(IndentHandler(), BraceHandler())
    }

    override fun getSymbolPairs(): SymbolPairMatch {
        return SymbolPairMatch().apply {
            putPair('{', SymbolPair("{", "}"))
            putPair('(', SymbolPair("(", ")"))
            putPair('[', SymbolPair("[", "]"))
            putPair('"', SymbolPair("\"", "\""))
            putPair('\'', SymbolPair("'", "'"))
        }
    }

    private fun computePrefix(content: ContentReference, position: CharPosition): String {
        val line = content.getLine(position.line)
        val column = position.column
        var start = column
        while (start > 0 && isIdentifierPart(line[start - 1])) {
            start--
        }
        return line.substring(start, column)
    }

    private fun isIdentifierPart(c: Char): Boolean {
        return Character.isJavaIdentifierPart(c) || c == '-'
    }
}

class HtmlLanguage : BaseCustomLanguage(Keywords.HTML, "HTML Tag") {
    override fun getNewlineHandlers(): Array<NewlineHandler> {
        return arrayOf(TagHandler(), IndentHandler(), BraceHandler())
    }
}

class CssLanguage : BaseCustomLanguage(Keywords.CSS, "CSS Property")
class JsLanguage : BaseCustomLanguage(Keywords.JS, "JS Keyword")

/**
 * Basic indentation: Keeps the same indent level as the previous line
 */
class IndentHandler : NewlineHandler {
    override fun matchesRequirement(text: Content, position: CharPosition, style: Styles?): Boolean {
        return true
    }

    override fun handleNewline(text: Content, position: CharPosition, style: Styles?, tabSize: Int): NewlineHandleResult {
        val line = text.getLineString(position.line)
        val currentIndent = getIndentOfLine(line)
        return NewlineHandleResult("\n$currentIndent", 0)
    }
}

/**
 * Handles auto-indentation when pressing Enter between {}
 */
class BraceHandler : NewlineHandler {
    override fun matchesRequirement(text: Content, position: CharPosition, style: Styles?): Boolean {
        val line = text.getLineString(position.line)
        return position.column > 0 && position.column < line.length && 
               line[position.column - 1] == '{' && line[position.column] == '}'
    }

    override fun handleNewline(text: Content, position: CharPosition, style: Styles?, tabSize: Int): NewlineHandleResult {
        val line = text.getLineString(position.line)
        val currentIndent = getIndentOfLine(line)
        val indentUnit = " ".repeat(tabSize)
        val resultText = "\n$currentIndent$indentUnit\n$currentIndent"
        return NewlineHandleResult(resultText, currentIndent.length)
    }
}

/**
 * Handles auto-indentation when pressing Enter between HTML tags
 */
class TagHandler : NewlineHandler {
    override fun matchesRequirement(text: Content, position: CharPosition, style: Styles?): Boolean {
        val line = text.getLineString(position.line)
        return position.column > 0 && position.column < line.length && 
               line[position.column - 1] == '>' && line[position.column] == '<'
    }

    override fun handleNewline(text: Content, position: CharPosition, style: Styles?, tabSize: Int): NewlineHandleResult {
        val line = text.getLineString(position.line)
        val currentIndent = getIndentOfLine(line)
        val indentUnit = " ".repeat(tabSize)
        val resultText = "\n$currentIndent$indentUnit\n$currentIndent"
        return NewlineHandleResult(resultText, currentIndent.length)
    }
}

private fun getIndentOfLine(line: String): String {
    val sb = StringBuilder()
    for (c in line) {
        if (c == ' ' || c == '\t') sb.append(c) else break
    }
    return sb.toString()
}
