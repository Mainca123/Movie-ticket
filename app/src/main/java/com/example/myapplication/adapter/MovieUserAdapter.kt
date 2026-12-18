package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Movie

import android.util.Log

class MovieUserAdapter(
    private var movieList: List<Movie>,
    private val onBookClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieUserAdapter.MovieUserViewHolder>() {

    class MovieUserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvUserMovieTitle)
        val tvGenre: TextView = view.findViewById(R.id.tvUserMovieGenre)
        val btnBook: Button = view.findViewById(R.id.btnUserBookTicket)
        // Ánh xạ ImageView của Poster
        val ivPoster: ImageView = view.findViewById(R.id.ivUserMoviePoster)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieUserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie_user, parent, false)
        return MovieUserViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieUserViewHolder, position: Int) {
        val movie = movieList[position]
        holder.tvTitle.text = movie.title
        holder.tvGenre.text = "${movie.genre} | ${movie.duration} phút"

        // === ROBUST IMAGE LOADING WITH GLIDE (Prevents Hangs) ===
        val rawImage = movie.image ?: ""
        val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
        
        Log.d("IMAGE_DEBUG", "UserAdapter - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

        com.bumptech.glide.Glide.with(context)
            .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.ivPoster)

        // Bắt sự kiện đặt vé
        holder.btnBook.setOnClickListener {
            onBookClick(movie)
        }
        holder.itemView.setOnClickListener {
            onBookClick(movie)
        }
    }

    override fun getItemCount() = movieList.size

    fun updateData(newList: List<Movie>) {
        movieList = newList
        notifyDataSetChanged()
    }
}