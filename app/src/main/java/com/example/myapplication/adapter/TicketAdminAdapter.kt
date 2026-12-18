package com.example.myapplication.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Ticket

class TicketAdminAdapter(
    private var ticketList: List<Ticket>,
    private val onItemClick: (Ticket) -> Unit
) : RecyclerView.Adapter<TicketAdminAdapter.TicketViewHolder>() {

    class TicketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvTicketId)
        val chipStatus: com.google.android.material.chip.Chip = view.findViewById(R.id.chipTicketStatus)
        val tvMovie: TextView = view.findViewById(R.id.tvTicketMovie)
        val tvShowtimeSeat: TextView = view.findViewById(R.id.tvTicketShowtimeSeat)
        val tvCustomer: TextView = view.findViewById(R.id.tvTicketCustomer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket_admin, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val ticket = ticketList[position]
        holder.tvId.text = ticket.id
        holder.chipStatus.text = ticket.status
        holder.tvMovie.text = ticket.movieName
        holder.tvShowtimeSeat.text = "${ticket.showtime}  |  Ghế: ${ticket.seatName}"
        holder.tvCustomer.text = "Khách: ${ticket.customerName}"

        // Apply Material 3 logic for Status Chips
        when (ticket.status) {
            "Đã thanh toán" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
            "Đã đặt", "Chờ xác nhận" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
            "Đã hủy" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_red_light)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
            else -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
        }

        holder.itemView.setOnClickListener { onItemClick(ticket) }
    }

    override fun getItemCount() = ticketList.size

    fun updateData(newList: List<Ticket>) {
        ticketList = newList
        notifyDataSetChanged()
    }
}