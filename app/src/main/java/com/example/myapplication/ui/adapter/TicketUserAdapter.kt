package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.Ticket
import java.text.DecimalFormat

class TicketUserAdapter(
    private var tickets: List<Ticket>,
    private val onItemClick: (Ticket) -> Unit
) : RecyclerView.Adapter<TicketUserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMovie: TextView = view.findViewById(R.id.tv_movie_title)
        val tvShowtime: TextView = view.findViewById(R.id.tv_showtime)
        val tvRoom: TextView = view.findViewById(R.id.tv_room)
        val tvSeats: TextView = view.findViewById(R.id.tv_seats)
        val tvId: TextView = view.findViewById(R.id.tv_ticket_id)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
        val tvTotal: TextView = view.findViewById(R.id.tv_total_price)
        val indicator: View = view.findViewById(R.id.status_indicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ticket = tickets[position]
        holder.tvMovie.text = ticket.movieName
        holder.tvShowtime.text = ticket.showtime
        holder.tvRoom.text = "Phòng: ${ticket.roomName}"
        holder.tvSeats.text = ticket.seatName
        holder.tvId.text = "Mã vé: ${ticket.id}"

        val formatter = DecimalFormat("#,### đ")
        holder.tvTotal.text = formatter.format(ticket.totalAmount)

        holder.tvStatus.text = ticket.status
        when (ticket.status) {
            "Đã thanh toán" -> {
                holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_blue_dark))
                holder.tvStatus.backgroundTintList = holder.itemView.context.getColorStateList(R.color.bg_surface_variant)
                holder.indicator.setBackgroundColor(holder.itemView.context.getColor(R.color.primary_brand))
            }
            "Đã hủy" -> {
                holder.tvStatus.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
                holder.indicator.setBackgroundColor(holder.itemView.context.getColor(R.color.text_muted))
            }
            else -> {
                holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.accent_orange))
                holder.indicator.setBackgroundColor(holder.itemView.context.getColor(R.color.accent_orange))
            }
        }

        holder.itemView.setOnClickListener { onItemClick(ticket) }
    }

    override fun getItemCount() = tickets.size

    fun updateData(newTickets: List<Ticket>) {
        tickets = newTickets
        notifyDataSetChanged()
    }
}
