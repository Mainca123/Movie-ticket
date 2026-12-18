package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Showtime

class ShowtimeUserAdapter(
    private var showtimeList: List<Showtime>,
    private val onClick: (Showtime) -> Unit
) : RecyclerView.Adapter<ShowtimeUserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTime: TextView = view.findViewById(R.id.tvUserSTTime)
        val tvDate: TextView = view.findViewById(R.id.tvUserSTDate)
        val tvRoom: TextView = view.findViewById(R.id.tvUserSTRoom)
        val tvPrice: TextView = view.findViewById(R.id.tvUserSTPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_showtime_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val st = showtimeList[position]
        holder.tvTime.text = st.time
        holder.tvDate.text = "Ngày: ${st.date}"
        holder.tvRoom.text = "Phòng chiếu: ${st.roomId}"
        holder.tvPrice.text = "${String.format("%,.0f", st.price)} đ"

        // Bấm vào cả cái thẻ để chọn suất
        holder.itemView.setOnClickListener { onClick(st) }
    }

    override fun getItemCount() = showtimeList.size

    fun updateData(newList: List<Showtime>) {
        showtimeList = newList
        notifyDataSetChanged()
    }
}