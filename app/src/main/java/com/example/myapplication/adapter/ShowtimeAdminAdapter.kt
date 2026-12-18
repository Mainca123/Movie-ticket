package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.databinding.ItemShowtimeAdminBinding
import com.example.myapplication.model.Showtime

class ShowtimeAdminAdapter(
    private var showtimeList: List<Showtime>,
    private val onItemClick: (Showtime) -> Unit
) : RecyclerView.Adapter<ShowtimeAdminAdapter.ShowtimeViewHolder>() {

    class ShowtimeViewHolder(val binding: ItemShowtimeAdminBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShowtimeViewHolder {
        val binding = ItemShowtimeAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ShowtimeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ShowtimeViewHolder, position: Int) {
        val st = showtimeList[position]
        holder.binding.tvItemMaSuatChieu.text = st.id
        holder.binding.tvItemPhong.text = if (st.roomId.startsWith("Phòng")) st.roomId else "Phòng ${st.roomId}"
        holder.binding.tvItemTenPhim.text = st.movieName
        holder.binding.tvItemGiaVe.text = "${String.format("%,.0f", st.price)} đ"
        holder.binding.tvItemThoiGian.text = "${st.date} ${st.time}"
        
        holder.itemView.setOnClickListener { onItemClick(st) }
    }

    override fun getItemCount() = showtimeList.size

    fun updateData(newList: List<Showtime>) {
        showtimeList = newList
        notifyDataSetChanged()
    }
}