package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.SessionManager
import com.example.myapplication.data.remote.GeminiApiService
import com.example.myapplication.data.remote.YouTubeApiService
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.data.repository.BookingRepository
import com.example.myapplication.data.repository.ChatRepository
import com.example.myapplication.data.repository.ComboRepository
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.data.repository.ShowtimeRepository
import com.example.myapplication.ui.base.ViewModelFactory

class MovieApplication : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val sessionManager by lazy { SessionManager(this) }
    private val geminiApiService by lazy { GeminiApiService() }
    private val youtubeApiService by lazy { YouTubeApiService() }

    val accountRepository by lazy {
        AccountRepository(database.accountDao(), database.bookingDao())
    }
    val movieRepository by lazy {
        MovieRepository(database.movieDao(), database.showtimeDao())
    }
    val showtimeRepository by lazy {
        ShowtimeRepository(database.showtimeDao(), database.bookingDao())
    }
    val bookingRepository by lazy {
        BookingRepository(database)
    }
    val comboRepository by lazy {
        ComboRepository(database.comboDao())
    }
    val chatRepository by lazy { ChatRepository(movieRepository, geminiApiService) }

    val viewModelFactory by lazy {
        ViewModelFactory(
            accountRepository = accountRepository,
            movieRepository = movieRepository,
            showtimeRepository = showtimeRepository,
            bookingRepository = bookingRepository,
            comboRepository = comboRepository,
            chatRepository = chatRepository,
            youtubeApiService = youtubeApiService
        )
    }
}
