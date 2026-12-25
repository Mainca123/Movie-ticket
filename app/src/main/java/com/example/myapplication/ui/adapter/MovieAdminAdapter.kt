package com.example.myapplication.ui.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.data.model.Movie
import com.example.myapplication.databinding.ItemMovieAdminBinding
import java.io.File

class MovieAdminAdapter(
    private val onItemClick: (Movie) -> Unit
) : ListAdapter<Movie, MovieAdminAdapter.MovieViewHolder>(MovieDiffCallback()) {

    class MovieViewHolder(private val binding: ItemMovieAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie, onItemClick: (Movie) -> Unit) {
            binding.tvItemMaPhim.text = movie.id
            binding.tvItemTenPhim.text = movie.title
            binding.tvItemTheLoai.text = "${movie.genre} | ${movie.duration} phút"
            binding.tvItemNgayChieu.text = movie.releaseDate

            val rawImage = movie.image
            val context = binding.root.context
            if (rawImage.startsWith("drawable:") || (!rawImage.startsWith("/") && !rawImage.startsWith("http"))) {
                val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
                val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
                Log.d("IMAGE_DEBUG", "AdminAdapter - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")
                Glide.with(context)
                    .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(binding.ivItemMoviePoster)
            } else {
                Glide.with(context)
                    .load(if (rawImage.startsWith("http")) rawImage else File(rawImage))
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(binding.ivItemMoviePoster)
            }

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

    class MovieDiffCallback : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Movie, newItem: Movie): Boolean = oldItem == newItem
    }
}
