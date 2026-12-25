package com.example.myapplication.ui.admin.showtime

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.data.repository.ShowtimeRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class ShowtimeManagerViewModel(
    private val showtimeRepository: ShowtimeRepository,
    private val movieRepository: MovieRepository
) : ViewModel() {

    private var allShowtimes: List<Showtime> = emptyList()
    private var currentQuery: String = ""

    private val _showtimes = MutableLiveData<List<Showtime>>()
    val showtimes: LiveData<List<Showtime>> = _showtimes

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    private val _operationMessage = MutableLiveData<Event<Pair<Boolean, String>>>()
    val operationMessage: LiveData<Event<Pair<Boolean, String>>> = _operationMessage

    fun loadData() {
        viewModelScope.launch {
            _movies.value = movieRepository.getAllMovies()
            allShowtimes = showtimeRepository.getAllShowtimes()
            applySearch()
        }
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim().lowercase()
        applySearch()
    }

    private fun applySearch() {
        _showtimes.value = if (currentQuery.isEmpty()) {
            allShowtimes
        } else {
            allShowtimes.filter {
                it.movieName.lowercase().contains(currentQuery) || it.id.lowercase().contains(currentQuery)
            }
        }
    }

    fun hasConflict(cinemaName: String, roomId: String, date: String, time: String): Boolean {
        return allShowtimes.any {
            it.cinemaName == cinemaName && it.roomId == roomId && it.date == date && it.time == time
        }
    }

    fun addShowtime(showtime: Showtime) {
        viewModelScope.launch {
            val success = showtimeRepository.addShowtime(showtime)
            if (success) {
                loadData()
                _operationMessage.value = Event(true to "Thêm thành công!")
            } else {
                _operationMessage.value = Event(false to "Lỗi: Mã suất chiếu đã tồn tại!")
            }
        }
    }

    fun updateShowtime(showtime: Showtime) {
        viewModelScope.launch {
            val success = showtimeRepository.updateShowtime(showtime)
            if (success) {
                loadData()
                _operationMessage.value = Event(true to "Đã cập nhật!")
            } else {
                _operationMessage.value = Event(false to "Lỗi cập nhật!")
            }
        }
    }

    fun deleteShowtime(showtimeId: String) {
        viewModelScope.launch {
            val result = showtimeRepository.deleteShowtime(showtimeId)
            loadData()
            if (result.first) {
                _operationMessage.value = Event(true to "Đã xóa!")
            } else {
                _operationMessage.value = Event(false to result.second)
            }
        }
    }
}
