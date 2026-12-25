package com.example.myapplication.data.model

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val movies: List<Movie> = emptyList()
)
