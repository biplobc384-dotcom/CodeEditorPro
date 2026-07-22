package com.arifur.codeeditorpro.utils

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile
import androidx.recyclerview.widget.RecyclerView
import com.arifur.codeeditorpro.R

class FileAdapter(
    private var fileList: List<DocumentFile>,
    private val onItemClick: (DocumentFile) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

    class FileViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.img_icon)
        val fileName: TextView = view.findViewById(R.id.txt_file_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = fileList[position]
        holder.fileName.text = file.name

        // ফাইল টাইপ অনুযায়ী আইকন সেট করা
        val extension = file.name?.substringAfterLast('.', "")?.lowercase() ?: ""
        
        when {
            file.isDirectory -> {
                holder.icon.setImageResource(android.R.drawable.ic_menu_sort_by_size)
                holder.icon.setColorFilter(0xFFEBCB8B.toInt()) // Folder yellowish color
            }
            extension == "html" || extension == "htm" -> {
                holder.icon.setImageResource(android.R.drawable.ic_menu_agenda)
                holder.icon.setColorFilter(0xFFE44D26.toInt()) // HTML Orange
            }
            extension == "css" -> {
                holder.icon.setImageResource(android.R.drawable.ic_menu_manage)
                holder.icon.setColorFilter(0xFF264DE4.toInt()) // CSS Blue
            }
            extension == "js" -> {
                holder.icon.setImageResource(android.R.drawable.ic_menu_edit)
                holder.icon.setColorFilter(0xFFF7DF1E.toInt()) // JS Yellow
            }
            extension == "java" -> {
                holder.icon.setImageResource(android.R.drawable.ic_menu_preferences)
                holder.icon.setColorFilter(0xFF007396.toInt()) // Java Blue
            }
            else -> {
                holder.icon.setImageResource(android.R.drawable.ic_menu_info_details)
                holder.icon.setColorFilter(0xFFCCCCCC.toInt()) // Default Gray
            }
        }

        holder.itemView.setOnClickListener {
            onItemClick(file)
        }

        holder.itemView.setOnLongClickListener {
            showFileOptions(holder.itemView, file)
            true
        }
    }

    private fun showFileOptions(view: View, file: DocumentFile) {
        val popup = android.widget.PopupMenu(view.context, view)
        popup.menu.add("Rename")
        popup.menu.add("Delete")
        
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Rename" -> {
                    onRenameRequested(file)
                    true
                }
                "Delete" -> {
                    onDeleteRequested(file)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    var onRenameRequested: (DocumentFile) -> Unit = {}
    var onDeleteRequested: (DocumentFile) -> Unit = {}

    override fun getItemCount(): Int {
        return fileList.size
    }

    fun updateData(newFiles: List<DocumentFile>) {
        // ফোল্ডারগুলো আগে এবং ফাইলগুলো পরে দেখানোর জন্য সর্ট করা
        fileList = newFiles.sortedWith(compareBy({ !it.isDirectory }, { it.name?.lowercase() }))
        notifyDataSetChanged()
    }
}
