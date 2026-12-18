package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Movie

import android.util.Log

class BannerAdapter(
    private var items: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    class BannerViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val iv: ImageView = v.findViewById(R.id.ivBannerImage)
        val tv: TextView = v.findViewById(R.id.tvBannerTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(v)
    }

    override fun onBindViewHolder(h: BannerViewHolder, position: Int) {
        val m = items[position]
        h.tv.text = m.title
        
        // === ROBUST IMAGE LOADING WITH GLIDE (Prevents Hangs) ===
        val rawImage = m.image ?: ""
        val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
        val context = h.itemView.context
        val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
        
        Log.d("IMAGE_DEBUG", "BannerAdapter - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

        com.bumptech.glide.Glide.with(context)
            .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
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