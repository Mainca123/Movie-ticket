package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.CinemaOption
import com.google.android.material.card.MaterialCardView

class CinemaUserAdapter(
    private var cinemas: List<CinemaOption>,
    private val onCinemaSelected: (CinemaOption) -> Unit
) : RecyclerView.Adapter<CinemaUserAdapter.CinemaViewHolder>() {

    private var selectedCinemaName: String? = null

    class CinemaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardCinemaItem)
        val tvName: TextView = view.findViewById(R.id.tvCinemaName)
        val tvAddress: TextView = view.findViewById(R.id.tvCinemaAddress)
        val tvCount: TextView = view.findViewById(R.id.tvCinemaShowtimeCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CinemaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cinema_user, parent, false)
        return CinemaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CinemaViewHolder, position: Int) {
        val item = cinemas[position]
        val context = holder.itemView.context
        val isSelected = item.name == selectedCinemaName

        holder.tvName.text = item.name
        holder.tvAddress.text = item.address
        holder.tvCount.text = "${item.showtimeCount} suất chiếu"

        if (isSelected) {
            holder.card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.primary_brand))
            holder.card.strokeColor = ContextCompat.getColor(context, R.color.accent_orange)
            holder.card.strokeWidth = (2 * context.resources.displayMetrics.density).toInt()
            holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.white))
            holder.tvAddress.setTextColor(0xFFCBD5E1.toInt())
            holder.tvCount.backgroundTintList =
                android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_orange))
            holder.tvCount.setTextColor(ContextCompat.getColor(context, R.color.white))
        } else {
            holder.card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
            holder.card.strokeColor = 0xFFE2E8F0.toInt()
            holder.card.strokeWidth = (1.5f * context.resources.displayMetrics.density).toInt()
            holder.tvName.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            holder.tvAddress.setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            holder.tvCount.backgroundTintList =
                android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_surface_variant))
            holder.tvCount.setTextColor(ContextCompat.getColor(context, R.color.primary_brand))
        }

        holder.itemView.setOnClickListener {
            selectedCinemaName = item.name
            notifyDataSetChanged()
            onCinemaSelected(item)
        }
    }

    override fun getItemCount(): Int = cinemas.size

    fun updateData(newCinemas: List<CinemaOption>) {
        cinemas = newCinemas
        notifyDataSetChanged()
    }
}
