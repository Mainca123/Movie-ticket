package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.databinding.ItemShowtimeAdminBinding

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
        val roomLabel = if (st.roomId.startsWith("Phòng")) st.roomId else "Phòng ${st.roomId}"
        holder.binding.tvItemPhong.text = "${st.cinemaName} • $roomLabel"
        holder.binding.tvItemTenPhim.text = st.movieName
        holder.binding.tvItemGiaVe.text = "${String.format("%,.0f", st.price)} đ"
        holder.binding.tvItemThoiGian.text = "${st.date} ${st.time}"

        holder.itemView.setOnClickListener { onItemClick(st) }
    }

    override fun getItemCount() = showtimeList.size

    fun getItemAt(position: Int): Showtime = showtimeList[position]

    fun updateData(newList: List<Showtime>) {
        showtimeList = newList
        notifyDataSetChanged()
    }
}
