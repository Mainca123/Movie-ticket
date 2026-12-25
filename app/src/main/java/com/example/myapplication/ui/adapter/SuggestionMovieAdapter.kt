package com.example.myapplication.ui.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie

class SuggestionMovieAdapter(
    private val movies: List<Movie>,
    private val listener: OnMovieClickListener
) : RecyclerView.Adapter<SuggestionMovieAdapter.ViewHolder>() {

    interface OnMovieClickListener {
        fun onMovieClick(movie: Movie)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivMovieImg: ImageView = itemView.findViewById(R.id.ivMovieImg)
        val tvMovieTitle: TextView = itemView.findViewById(R.id.tvMovieTitle)
        val tvMovieGenre: TextView = itemView.findViewById(R.id.tvMovieGenre)
        val btnDetails: TextView = itemView.findViewById(R.id.btnDetails)
        val card: View = itemView.findViewById(R.id.cardMovieSuggestion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie_suggestion, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val movie = movies[position]
        holder.tvMovieTitle.text = movie.title
        holder.tvMovieGenre.text = movie.genre

        val rawImage = movie.image
        val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)

        Log.d("IMAGE_DEBUG", "SuggestionAdapter - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

        Glide.with(context)
            .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.ivMovieImg)

        val clickListener = View.OnClickListener {
            listener.onMovieClick(movie)
        }

        holder.card.setOnClickListener(clickListener)
        holder.btnDetails.setOnClickListener(clickListener)
    }

    override fun getItemCount(): Int = movies.size
}
