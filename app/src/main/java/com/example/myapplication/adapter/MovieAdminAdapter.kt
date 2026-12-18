package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.local.entities.MovieEntity
import com.example.myapplication.databinding.ItemMovieAdminBinding

import android.util.Log

class MovieAdminAdapter(
    private val onItemClick: (MovieEntity) -> Unit
) : ListAdapter<MovieEntity, MovieAdminAdapter.MovieViewHolder>(MovieDiffCallback()) {

    class MovieViewHolder(private val binding: ItemMovieAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: MovieEntity, onItemClick: (MovieEntity) -> Unit) {
            binding.tvItemMaPhim.text = movie.maPhim
            binding.tvItemTenPhim.text = movie.tenPhim
            binding.tvItemTheLoai.text = "${movie.theLoai} | ${movie.thoiLuong} phút"
            binding.tvItemNgayChieu.text = movie.ngayKhoiChieu
            
            // === ROBUST IMAGE LOADING WITH GLIDE (Prevents Hangs) ===
            val rawImage = movie.hinhAnh ?: ""
            val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
            val context = binding.root.context
            val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
            
            Log.d("IMAGE_DEBUG", "AdminAdapter - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

            com.bumptech.glide.Glide.with(context)
                .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(binding.ivItemMoviePoster)

            binding.root.setOnClickListener { onItemClick(movie) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }

    class MovieDiffCallback : DiffUtil.ItemCallback<MovieEntity>() {
        override fun areItemsTheSame(oldItem: MovieEntity, newItem: MovieEntity): Boolean {
            return oldItem.maPhim == newItem.maPhim
        }

        override fun areContentsTheSame(oldItem: MovieEntity, newItem: MovieEntity): Boolean {
            return oldItem == newItem
        }
    }
}