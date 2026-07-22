package com.arifur.codeeditorpro.utils

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.BufferedReader
import java.io.InputStreamReader

object FileManager {
    
    // ফোল্ডারের ভেতরের সব ফাইল ও ফোল্ডারের তালিকা পড়ার ফাংশন
    fun getFilesFromFolder(context: Context, folderUri: Uri): List<DocumentFile> {
        val rootTree = if (folderUri.scheme == "file") {
            DocumentFile.fromFile(java.io.File(folderUri.path!!))
        } else {
            DocumentFile.fromTreeUri(context, folderUri)
        }
        val fileList = mutableListOf<DocumentFile>()
        
        // ফোল্ডারের ভেতরের সবকিছু লিস্টে যুক্ত করা
        rootTree?.listFiles()?.forEach { file ->
            fileList.add(file)
        }
        
        // ফাইলগুলোকে সাজিয়ে রিটার্ন করা (প্রথমে ফোল্ডার, তারপর ফাইল)
        return fileList.sortedWith(compareBy({ !it.isDirectory }, { it.name?.lowercase() }))
    }

    // নতুন ফাংশন ১: ফোল্ডারের ভেতরে নতুন ফাইল তৈরি করা
    fun createNewFile(context: android.content.Context, folderUri: android.net.Uri, fileName: String, extension: String): android.net.Uri? {
        val rootTree = if (folderUri.scheme == "file") {
            DocumentFile.fromFile(java.io.File(folderUri.path!!))
        } else {
            DocumentFile.fromTreeUri(context, folderUri)
        }
        
        // এক্সটেনশন অনুযায়ী সঠিক MIME type খুঁজে বের করা
        val mimeType = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "application/octet-stream"
        
        val actualName = if (fileName.endsWith(".$extension", ignoreCase = true)) {
            fileName
        } else {
            "$fileName.$extension"
        }
        
        // ফাইলটি তৈরি করা (নাম এবং এক্সটেনশন চেক করে)
        val newFile = rootTree?.createFile(mimeType, actualName)
        return newFile?.uri
    }

    // নতুন ফাংশন: ফোল্ডারের ভেতরে নতুন ফোল্ডার তৈরি করা
    fun createNewFolder(context: android.content.Context, parentFolderUri: android.net.Uri, folderName: String): android.net.Uri? {
        val parent = if (parentFolderUri.scheme == "file") {
            DocumentFile.fromFile(java.io.File(parentFolderUri.path!!))
        } else {
            DocumentFile.fromTreeUri(context, parentFolderUri)
        }
        val newDir = parent?.createDirectory(folderName)
        return newDir?.uri
    }

    // নতুন ফাংশন ২: ফাইলে টেক্সট (কোড) রাইট/সেভ করা
    fun saveFileContent(context: android.content.Context, fileUri: android.net.Uri, content: String): Boolean {
        return try {
            if (fileUri.scheme == "file") {
                java.io.File(fileUri.path!!).writeText(content)
                true
            } else {
                context.contentResolver.openOutputStream(fileUri, "w")?.use { outputStream ->
                    outputStream.write(content.toByteArray())
                }
                true // সেভ সফল হলে true রিটার্ন করবে
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false // সেভ ব্যর্থ হলে false রিটার্ন করবে
        }
    }

    // ফাইলের ভেতরের টেক্সট বা কোড পড়া
    fun readFileContent(context: Context, uri: Uri): String {
        val stringBuilder = StringBuilder()
        try {
            if (uri.scheme == "file") {
                return java.io.File(uri.path!!).readText()
            }
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    var line: String? = reader.readLine()
                    while (line != null) {
                        stringBuilder.append(line)
                        line = reader.readLine()
                        if (line != null) stringBuilder.append("\n")
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
        return stringBuilder.toString()
    }

    // ফাইল রিনেম করার ফাংশন
    fun renameFile(context: Context, fileUri: Uri, newName: String): Boolean {
        return try {
            val file = DocumentFile.fromSingleUri(context, fileUri)
            file?.renameTo(newName) ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ফাইল ডিলিট করার ফাংশন
    fun deleteFile(context: Context, fileUri: Uri): Boolean {
        return try {
            val file = DocumentFile.fromSingleUri(context, fileUri)
            file?.delete() ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
