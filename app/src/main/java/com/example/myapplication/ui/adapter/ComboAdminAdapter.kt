package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.ComboItem

class ComboAdminAdapter(
    private var combos: List<ComboItem>,
    private val onItemClick: (ComboItem) -> Unit
) : RecyclerView.Adapter<ComboAdminAdapter.AdminComboViewHolder>() {

    class AdminComboViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivAdminComboIcon)
        val tvName: TextView = view.findViewById(R.id.tvAdminComboName)
        val tvId: TextView = view.findViewById(R.id.tvAdminComboId)
        val tvDesc: TextView = view.findViewById(R.id.tvAdminComboDesc)
        val tvPrice: TextView = view.findViewById(R.id.tvAdminComboPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminComboViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_combo_admin, parent, false)
        return AdminComboViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminComboViewHolder, position: Int) {
        val item = combos[position]
        holder.ivIcon.setImageResource(item.iconRes)
        holder.tvName.text = item.name
        holder.tvId.text = item.id
        holder.tvDesc.text = item.description
        holder.tvPrice.text = "${String.format("%,.0f", item.price)} đ"
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = combos.size

    fun getItemAt(position: Int): ComboItem = combos[position]

    fun updateData(newList: List<ComboItem>) {
        combos = newList
        notifyDataSetChanged()
    }
}
