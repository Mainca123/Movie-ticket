package com.example.myapplication.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class DateUserAdapter(
    private var dates: List<String>,
    private val onDateClick: (String) -> Unit
) : RecyclerView.Adapter<DateUserAdapter.ViewHolder>() {

    var selectedPosition = 0

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cvContainer: CardView = view.findViewById(R.id.cvDateContainer)
        val tvMonth: TextView = view.findViewById(R.id.tvDateMonth)
        val tvDay: TextView = view.findViewById(R.id.tvDateDay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_date_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dateString = dates[position]

        val parts = dateString.split("-")
        if (parts.size == 3) {
            holder.tvMonth.text = "Tháng ${parts[1]}"
            holder.tvDay.text = parts[2]
        } else {
            holder.tvDay.text = dateString
        }

        if (position == selectedPosition) {
            holder.cvContainer.setCardBackgroundColor(Color.parseColor("#E50914"))
            holder.tvMonth.setTextColor(Color.parseColor("#FFDADA"))
            holder.tvDay.setTextColor(Color.parseColor("#FFFFFF"))
        } else {
            holder.cvContainer.setCardBackgroundColor(Color.parseColor("#1E293B"))
            holder.tvMonth.setTextColor(Color.parseColor("#94A3B8"))
            holder.tvDay.setTextColor(Color.parseColor("#E2E8F0"))
        }

        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onDateClick(dateString)
        }
    }

    override fun getItemCount() = dates.size

    fun updateData(newDates: List<String>) {
        dates = newDates
        selectedPosition = 0
        notifyDataSetChanged()
    }
}
