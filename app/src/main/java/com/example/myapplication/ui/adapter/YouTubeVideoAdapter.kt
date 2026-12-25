package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.R
import com.example.myapplication.data.model.YouTubeVideo

class YouTubeVideoAdapter(
    private val onVideoSelected: (YouTubeVideo) -> Unit
) : RecyclerView.Adapter<YouTubeVideoAdapter.VideoViewHolder>() {

    private var videos: List<YouTubeVideo> = emptyList()

    fun submitList(newVideos: List<YouTubeVideo>) {
        videos = newVideos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_youtube_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(videos[position])
    }

    override fun getItemCount(): Int = videos.size

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivThumb: ImageView = itemView.findViewById(R.id.ivYoutubeThumb)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvYoutubeTitle)
        private val tvChannel: TextView = itemView.findViewById(R.id.tvYoutubeChannel)
        private val tvVideoId: TextView = itemView.findViewById(R.id.tvYoutubeVideoId)

        fun bind(video: YouTubeVideo) {
            tvTitle.text = video.title
            tvChannel.text = video.channelTitle
            tvVideoId.text = "Video ID: ${video.videoId}"

            Glide.with(itemView.context)
                .load(video.thumbnailUrl)
                .placeholder(android.R.drawable.ic_media_play)
                .error(android.R.drawable.ic_media_play)
                .centerCrop()
                .into(ivThumb)

            itemView.setOnClickListener {
                onVideoSelected(video)
            }
        }
    }
}
