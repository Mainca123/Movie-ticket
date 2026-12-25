package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.ComboItem

class ComboAdapter(
    private var combos: List<ComboItem>,
    private val onIncrement: (String) -> Unit,
    private val onDecrement: (String) -> Unit
) : RecyclerView.Adapter<ComboAdapter.ComboViewHolder>() {

    class ComboViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivComboIcon)
        val tvName: TextView = view.findViewById(R.id.tvComboName)
        val tvTag: TextView = view.findViewById(R.id.tvComboTag)
        val tvDesc: TextView = view.findViewById(R.id.tvComboDesc)
        val tvPrice: TextView = view.findViewById(R.id.tvComboPrice)
        val tvQuantity: TextView = view.findViewById(R.id.tvComboQuantity)
        val btnMinus: View = view.findViewById(R.id.btnComboMinus)
        val btnPlus: View = view.findViewById(R.id.btnComboPlus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComboViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_combo, parent, false)
        return ComboViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComboViewHolder, position: Int) {
        val combo = combos[position]
        holder.ivIcon.setImageResource(combo.iconRes)
        holder.tvName.text = combo.name
        holder.tvDesc.text = combo.description
        holder.tvPrice.text = "${String.format("%,.0f", combo.price)}đ"
        holder.tvQuantity.text = combo.quantity.toString()

        if (combo.tag.isNotBlank()) {
            holder.tvTag.text = combo.tag
            holder.tvTag.visibility = View.VISIBLE
        } else {
            holder.tvTag.visibility = View.GONE
        }

        holder.btnMinus.alpha = if (combo.quantity > 0) 1.0f else 0.4f
        holder.btnMinus.setOnClickListener {
            if (combo.quantity > 0) onDecrement(combo.id)
        }
        holder.btnPlus.setOnClickListener {
            onIncrement(combo.id)
        }
    }

    override fun getItemCount(): Int = combos.size

    fun updateData(newCombos: List<ComboItem>) {
        combos = newCombos
        notifyDataSetChanged()
    }
}
