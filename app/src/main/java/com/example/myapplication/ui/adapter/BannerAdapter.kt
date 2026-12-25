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
import java.io.File

class BannerAdapter(
    private var items: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    class BannerViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val iv: ImageView = v.findViewById(R.id.ivBannerImage)
        val tvTitle: TextView = v.findViewById(R.id.tvBannerTitle)
        val tvSubtitle: TextView = v.findViewById(R.id.tvBannerSubtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(v)
    }

    override fun onBindViewHolder(h: BannerViewHolder, position: Int) {
        val m = items[position]
        h.tvTitle.text = m.title

        val subtitleParts = buildList {
            if (m.genre.isNotBlank()) add(m.genre)
            if (m.duration > 0) add("${m.duration} phút")
        }
        if (subtitleParts.isNotEmpty()) {
            h.tvSubtitle.text = subtitleParts.joinToString(" • ")
            h.tvSubtitle.visibility = View.VISIBLE
        } else {
            h.tvSubtitle.visibility = View.GONE
        }

        val rawImage = m.image
        val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
        val context = h.itemView.context
        val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)

        Log.d("IMAGE_DEBUG", "BannerAdapter - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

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
            .into(h.iv)

        h.itemView.setOnClickListener { onClick(m) }
    }

    override fun getItemCount() = items.size

    fun updateData(l: List<Movie>) {
        items = l
        notifyDataSetChanged()
    }
}
