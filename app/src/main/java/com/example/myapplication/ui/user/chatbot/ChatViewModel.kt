package com.example.myapplication.ui.user.chatbot

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.ChatMessage
import com.example.myapplication.data.repository.ChatRepository
import kotlinx.coroutines.launch

class ChatViewModel(private val chatRepository: ChatRepository) : ViewModel() {

    private val messageList = mutableListOf<ChatMessage>()

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> = _messages

    init {
        messageList.add(ChatMessage("Chào bạn, tôi là trợ lý rạp phim HAUI Cinemas. Bạn muốn tìm phim gì?", false))
        _messages.value = messageList.toList()
    }

    fun sendMessage(userQuery: String) {
        val trimmed = userQuery.trim()
        if (trimmed.isEmpty()) return

        messageList.add(ChatMessage(trimmed, true))
        val loadingIndex = messageList.size
        messageList.add(ChatMessage("Đang gõ...", false))
        _messages.value = messageList.toList()

        viewModelScope.launch {
            val (responseText, suggestedMovies) = chatRepository.askAiAssistant(trimmed)
            if (loadingIndex in messageList.indices) {
                messageList[loadingIndex] = ChatMessage(responseText, false, suggestedMovies)
            } else {
                messageList.add(ChatMessage(responseText, false, suggestedMovies))
            }
            _messages.value = messageList.toList()
        }
    }
}
