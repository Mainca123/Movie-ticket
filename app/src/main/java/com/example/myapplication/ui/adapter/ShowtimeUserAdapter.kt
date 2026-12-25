package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.ui.user.booking.SeatSelectionViewModel

class ShowtimeUserAdapter(
    private var showtimeList: List<Showtime>,
    private val onClick: (Showtime) -> Unit
) : RecyclerView.Adapter<ShowtimeUserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTime: TextView = view.findViewById(R.id.tvUserSTTime)
        val tvDate: TextView = view.findViewById(R.id.tvUserSTDate)
        val tvRoom: TextView = view.findViewById(R.id.tvUserSTRoom)
        val tvPrice: TextView = view.findViewById(R.id.tvUserSTPrice)
        val tvSeatTypes: TextView = view.findViewById(R.id.tvUserSTSeatTypes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_showtime_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val st = showtimeList[position]
        val shortTime = st.time.take(5).ifEmpty { st.time }
        val vipPrice = st.price + SeatSelectionViewModel.VIP_SURCHARGE
        val couplePrice = vipPrice * 2

        holder.tvTime.text = shortTime
        holder.tvDate.text = "${st.cinemaName} • ${st.date}"
        holder.tvRoom.text = "Phòng ${st.roomId}"
        holder.tvSeatTypes.text = "Thường ${(st.price / 1000).toInt()}k • VIP ${(vipPrice / 1000).toInt()}k • Couple ${(couplePrice / 1000).toInt()}k"
        holder.tvPrice.text = "Từ ${String.format("%,.0f", st.price)}đ"

        holder.itemView.setOnClickListener { onClick(st) }
    }

    override fun getItemCount() = showtimeList.size

    fun updateData(newList: List<Showtime>) {
        showtimeList = newList
        notifyDataSetChanged()
    }
}
