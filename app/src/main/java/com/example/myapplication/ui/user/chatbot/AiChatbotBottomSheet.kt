package com.example.myapplication.ui.user.chatbot

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie
import com.example.myapplication.ui.adapter.ChatAdapter
import com.example.myapplication.ui.adapter.SuggestionMovieAdapter
import com.example.myapplication.ui.user.movie.MovieDetailUserFragment
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AiChatbotBottomSheet : BottomSheetDialogFragment(), SuggestionMovieAdapter.OnMovieClickListener {

    private val viewModel: ChatViewModel by activityViewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvChat: RecyclerView
    private lateinit var etChatInput: EditText
    private lateinit var btnSendChat: ImageButton
    private lateinit var chatAdapter: ChatAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_chatbot, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvChat = view.findViewById(R.id.rvChat)
        etChatInput = view.findViewById(R.id.etChatInput)
        btnSendChat = view.findViewById(R.id.btnSendChat)

        view.findViewById<Toolbar>(R.id.toolbarChat).setNavigationOnClickListener {
            dismiss()
        }

        chatAdapter = ChatAdapter(emptyList(), this)
        rvChat.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        rvChat.adapter = chatAdapter

        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            chatAdapter.updateMessages(messages)
            if (messages.isNotEmpty()) {
                rvChat.scrollToPosition(messages.size - 1)
            }
        }

        btnSendChat.setOnClickListener {
            val query = etChatInput.text.toString().trim()
            if (query.isNotEmpty()) {
                etChatInput.text.clear()
                viewModel.sendMessage(query)
            }
        }
    }

    override fun onMovieClick(movie: Movie) {
        dismiss()

        val fragment = MovieDetailUserFragment().apply {
            arguments = Bundle().apply {
                putString("MOVIE_ID", movie.id)
            }
        }

        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
