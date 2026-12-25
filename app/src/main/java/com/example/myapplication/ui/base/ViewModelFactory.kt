package com.example.myapplication.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.remote.YouTubeApiService
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.data.repository.BookingRepository
import com.example.myapplication.data.repository.ChatRepository
import com.example.myapplication.data.repository.ComboRepository
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.data.repository.ShowtimeRepository
import com.example.myapplication.ui.admin.account.AccountManagerViewModel
import com.example.myapplication.ui.admin.combo.ComboManagerViewModel
import com.example.myapplication.ui.admin.dashboard.AdminDashboardViewModel
import com.example.myapplication.ui.admin.invoice.InvoiceManagerViewModel
import com.example.myapplication.ui.admin.movie.MovieManagerViewModel
import com.example.myapplication.ui.admin.showtime.ShowtimeManagerViewModel
import com.example.myapplication.ui.admin.ticket.TicketManagerViewModel
import com.example.myapplication.ui.auth.LoginViewModel
import com.example.myapplication.ui.auth.RegisterViewModel
import com.example.myapplication.ui.user.booking.SeatSelectionViewModel
import com.example.myapplication.ui.user.booking.ShowtimeUserViewModel
import com.example.myapplication.ui.user.chatbot.ChatViewModel
import com.example.myapplication.ui.user.home.HomeUserViewModel
import com.example.myapplication.ui.user.movie.MovieDetailViewModel
import com.example.myapplication.ui.user.movie.MoviesUserViewModel
import com.example.myapplication.ui.user.profile.MyProfileViewModel
import com.example.myapplication.ui.user.profile.VouchersViewModel
import com.example.myapplication.ui.user.ticket.MyTicketsViewModel

class ViewModelFactory(
    private val accountRepository: AccountRepository,
    private val movieRepository: MovieRepository,
    private val showtimeRepository: ShowtimeRepository,
    private val bookingRepository: BookingRepository,
    private val comboRepository: ComboRepository,
    private val chatRepository: ChatRepository,
    private val youtubeApiService: YouTubeApiService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(accountRepository) as T
            modelClass.isAssignableFrom(RegisterViewModel::class.java) ->
                RegisterViewModel(accountRepository) as T
            modelClass.isAssignableFrom(HomeUserViewModel::class.java) ->
                HomeUserViewModel(movieRepository) as T
            modelClass.isAssignableFrom(MoviesUserViewModel::class.java) ->
                MoviesUserViewModel(movieRepository) as T
            modelClass.isAssignableFrom(MovieDetailViewModel::class.java) ->
                MovieDetailViewModel(movieRepository) as T
            modelClass.isAssignableFrom(ShowtimeUserViewModel::class.java) ->
                ShowtimeUserViewModel(showtimeRepository) as T
            modelClass.isAssignableFrom(SeatSelectionViewModel::class.java) ->
                SeatSelectionViewModel(bookingRepository, comboRepository) as T
            modelClass.isAssignableFrom(MyTicketsViewModel::class.java) ->
                MyTicketsViewModel(bookingRepository) as T
            modelClass.isAssignableFrom(MyProfileViewModel::class.java) ->
                MyProfileViewModel(accountRepository) as T
            modelClass.isAssignableFrom(VouchersViewModel::class.java) ->
                VouchersViewModel(bookingRepository) as T
            modelClass.isAssignableFrom(ChatViewModel::class.java) ->
                ChatViewModel(chatRepository) as T
            modelClass.isAssignableFrom(AdminDashboardViewModel::class.java) ->
                AdminDashboardViewModel(bookingRepository) as T
            modelClass.isAssignableFrom(MovieManagerViewModel::class.java) ->
                MovieManagerViewModel(movieRepository, youtubeApiService) as T
            modelClass.isAssignableFrom(ShowtimeManagerViewModel::class.java) ->
                ShowtimeManagerViewModel(showtimeRepository, movieRepository) as T
            modelClass.isAssignableFrom(AccountManagerViewModel::class.java) ->
                AccountManagerViewModel(accountRepository) as T
            modelClass.isAssignableFrom(TicketManagerViewModel::class.java) ->
                TicketManagerViewModel(bookingRepository) as T
            modelClass.isAssignableFrom(InvoiceManagerViewModel::class.java) ->
                InvoiceManagerViewModel(bookingRepository) as T
            modelClass.isAssignableFrom(ComboManagerViewModel::class.java) ->
                ComboManagerViewModel(comboRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
