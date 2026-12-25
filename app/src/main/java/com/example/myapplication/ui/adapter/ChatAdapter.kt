package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.ChatMessage

class ChatAdapter(
    private var messages: List<ChatMessage>,
    private val movieClickListener: SuggestionMovieAdapter.OnMovieClickListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_BOT = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_BOT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_user, parent, false)
            UserViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_bot, parent, false)
            BotViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        if (holder is UserViewHolder) {
            holder.tvUserText.text = msg.text
        } else if (holder is BotViewHolder) {
            holder.tvBotText.text = msg.text

            if (msg.movies.isNotEmpty()) {
                holder.rvMovieSuggestions.visibility = View.VISIBLE
                val suggestionAdapter = SuggestionMovieAdapter(msg.movies, movieClickListener)
                holder.rvMovieSuggestions.layoutManager = LinearLayoutManager(
                    holder.itemView.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                holder.rvMovieSuggestions.adapter = suggestionAdapter
            } else {
                holder.rvMovieSuggestions.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = messages.size

    fun updateMessages(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserText: TextView = itemView.findViewById(R.id.tvUserText)
    }

    class BotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvBotText: TextView = itemView.findViewById(R.id.tvBotText)
        val rvMovieSuggestions: RecyclerView = itemView.findViewById(R.id.rvMovieSuggestions)
    }
}
