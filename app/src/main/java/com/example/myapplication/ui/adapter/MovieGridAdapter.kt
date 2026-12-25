package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie
import java.io.File

class MovieGridAdapter(
    private var movies: List<Movie>,
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieGridAdapter.GridViewHolder>() {

    class GridViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPoster: ImageView = view.findViewById(R.id.ivGridMoviePoster)
        val tvAgeRating: TextView = view.findViewById(R.id.tvGridAgeRating)
        val tvHotBadge: TextView = view.findViewById(R.id.tvGridHotBadge)
        val tvTitle: TextView = view.findViewById(R.id.tvGridMovieTitle)
        val tvDuration: TextView = view.findViewById(R.id.tvGridMovieDuration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GridViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie_grid, parent, false)
        return GridViewHolder(view)
    }

    override fun onBindViewHolder(holder: GridViewHolder, position: Int) {
        val movie = movies[position]
        val context = holder.itemView.context

        holder.tvTitle.text = movie.title
        holder.tvDuration.text = "${movie.duration} phút"

        // Age rating badge inferred from genre
        val genreLower = movie.genre.lowercase()
        val (ratingText, ratingBg) = when {
            genreLower.contains("kinh dị") || genreLower.contains("tội phạm") -> "T18" to R.drawable.bg_rating_t18
            genreLower.contains("hoạt hình") || genreLower.contains("gia đình") -> "K" to R.drawable.bg_rating_k
            genreLower.contains("chiến tranh") || genreLower.contains("tiểu sử") || genreLower.contains("lịch sử") -> "T16" to R.drawable.bg_rating_t16
            else -> "T13" to R.drawable.bg_rating_t13
        }
        holder.tvAgeRating.text = ratingText
        holder.tvAgeRating.setBackgroundResource(ratingBg)

        // Show HOT ribbon on the top 2 movies in the grid
        holder.tvHotBadge.visibility = if (position < 2) View.VISIBLE else View.GONE

        val rawImage = movie.image
        val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
        val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)

        val imageModel: Any = when {
            resId != 0 -> resId
            rawImage.startsWith("http") -> rawImage
            rawImage.isNotBlank() && File(rawImage).exists() -> File(rawImage)
            else -> android.R.drawable.ic_menu_gallery
        }

        Glide.with(context)
            .load(imageModel)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.ivPoster)

        holder.itemView.setOnClickListener { onMovieClick(movie) }
    }

    override fun getItemCount(): Int = movies.size

    fun updateData(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }
}
