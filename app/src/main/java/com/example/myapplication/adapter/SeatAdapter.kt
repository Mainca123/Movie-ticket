package com.example.myapplication.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

// Khai báo cấu trúc 1 cái Ghế (status: 0 = Trống, 1 = Đang chọn, 2 = Đã đặt)
data class Seat(val id: String, var status: Int = 0)

class SeatAdapter(
    private val seatList: List<Seat>,
    private val onSeatSelectedChange: () -> Unit // Báo ra ngoài để tính lại tiền
) : RecyclerView.Adapter<SeatAdapter.SeatViewHolder>() {

    class SeatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSeat: TextView = view.findViewById(R.id.tvSeat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_seat, parent, false)
        return SeatViewHolder(view)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        val seat = seatList[position]
        holder.tvSeat.text = seat.id

        // Tô màu theo trạng thái (Filled backgrounds for clarity)
        when (seat.status) {
            0 -> {
                holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_available)
                holder.tvSeat.setTextColor(holder.itemView.context.getColor(R.color.text_primary))
                holder.tvSeat.alpha = 1.0f
            }
            1 -> {
                holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_selected)
                holder.tvSeat.setTextColor(holder.itemView.context.getColor(R.color.white))
                holder.tvSeat.alpha = 1.0f
            }
            2 -> {
                holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_occupied)
                holder.tvSeat.setTextColor(holder.itemView.context.getColor(R.color.text_muted))
                holder.tvSeat.alpha = 0.6f
            }
        }

        // Xử lý khi khách bấm vào ghế
        holder.itemView.setOnClickListener {
            if (seat.status == 0) {
                seat.status = 1 // Chuyển sang Đang chọn
                notifyItemChanged(position)
                onSeatSelectedChange()
            } else if (seat.status == 1) {
                seat.status = 0 // Bỏ chọn
                notifyItemChanged(position)
                onSeatSelectedChange()
            }
        }
    }

    override fun getItemCount() = seatList.size

    // Hàm hỗ trợ lấy danh sách các ghế đang được chọn
    fun getSelectedSeats(): List<Seat> {
        return seatList.filter { it.status == 1 }
    }
}