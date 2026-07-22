package com.arifur.codeeditorpro.utils

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile
import androidx.recyclerview.widget.RecyclerView
import com.arifur.codeeditorpro.R

class TabAdapter(
    private var tabList: MutableList<DocumentFile>,
    private var activeFileUri: android.net.Uri?,
    private val onTabClick: (DocumentFile) -> Unit,
    private val onTabClose: (DocumentFile) -> Unit
) : RecyclerView.Adapter<TabAdapter.TabViewHolder>() {

    class TabViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val root: LinearLayout = view.findViewById(R.id.layout_tab_root)
        val name: TextView = view.findViewById(R.id.txt_tab_name)
        val btnClose: ImageButton = view.findViewById(R.id.btn_close_tab)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tab, parent, false)
        return TabViewHolder(view)
    }

    override fun onBindViewHolder(holder: TabViewHolder, position: Int) {
        val file = tabList[position]
        holder.name.text = file.name

        if (file.uri == activeFileUri) {
            holder.root.setBackgroundColor(Color.parseColor("#1E1E1E"))
            holder.name.setTextColor(Color.WHITE)
        } else {
            holder.root.setBackgroundColor(Color.parseColor("#2D2D2D"))
            holder.name.setTextColor(Color.parseColor("#888888"))
        }

        holder.itemView.setOnClickListener { onTabClick(file) }
        holder.btnClose.setOnClickListener { onTabClose(file) }
    }

    override fun getItemCount() = tabList.size

    fun updateData(newList: List<DocumentFile>, activeUri: android.net.Uri?) {
        tabList = newList.toMutableList()
        activeFileUri = activeUri
        notifyDataSetChanged()
    }
}
