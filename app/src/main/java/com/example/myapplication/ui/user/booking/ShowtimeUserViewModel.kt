package com.example.myapplication.ui.user.booking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.CinemaOption
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.data.repository.ShowtimeRepository
import kotlinx.coroutines.launch

class ShowtimeUserViewModel(private val showtimeRepository: ShowtimeRepository) : ViewModel() {

    private var movieShowtimes: List<Showtime> = emptyList()
    private var currentCinema: String? = null

    private val _availableCinemas = MutableLiveData<List<CinemaOption>>()
    val availableCinemas: LiveData<List<CinemaOption>> = _availableCinemas

    private val _selectedCinema = MutableLiveData<String?>(null)
    val selectedCinema: LiveData<String?> = _selectedCinema

    private val _availableDates = MutableLiveData<List<String>>()
    val availableDates: LiveData<List<String>> = _availableDates

    private val _filteredShowtimes = MutableLiveData<List<Showtime>>()
    val filteredShowtimes: LiveData<List<Showtime>> = _filteredShowtimes

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty

    fun loadShowtimes(movieId: String) {
        viewModelScope.launch {
            movieShowtimes = showtimeRepository.getShowtimesByMovieId(movieId)
            currentCinema = null
            _selectedCinema.value = null

            if (movieShowtimes.isEmpty()) {
                _isEmpty.value = true
                _availableCinemas.value = emptyList()
                _availableDates.value = emptyList()
                _filteredShowtimes.value = emptyList()
            } else {
                _isEmpty.value = false
                val groupedByCinema = movieShowtimes.groupBy {
                    it.cinemaName.ifBlank { "HAUI Minh Khai" }
                }
                val cinemaOptions = groupedByCinema.map { (name, list) ->
                    CinemaOption(
                        name = name,
                        address = addressForCinema(name),
                        showtimeCount = list.size
                    )
                }
                _availableCinemas.value = cinemaOptions
                _availableDates.value = emptyList()
                _filteredShowtimes.value = emptyList()
            }
        }
    }

    fun selectCinema(cinemaName: String) {
        currentCinema = cinemaName
        _selectedCinema.value = cinemaName

        val cinemaShowtimes = movieShowtimes.filter {
            it.cinemaName.ifBlank { "HAUI Minh Khai" } == cinemaName
        }
        val uniqueDates = cinemaShowtimes.map { it.date }.distinct().sorted()
        _availableDates.value = uniqueDates
        if (uniqueDates.isNotEmpty()) {
            selectDate(uniqueDates[0])
        } else {
            _filteredShowtimes.value = emptyList()
        }
    }

    fun selectDate(date: String) {
        val cinema = currentCinema ?: return
        _filteredShowtimes.value = movieShowtimes
            .filter {
                it.cinemaName.ifBlank { "HAUI Minh Khai" } == cinema && it.date == date
            }
            .sortedBy { it.time }
    }

    private fun addressForCinema(name: String): String = when (name) {
        "HAUI Minh Khai" -> "Số 298 Cầu Diễn, Minh Khai, Bắc Từ Liêm, Hà Nội"
        "HAUI Mỹ Đình" -> "Golden Palace, Mễ Trì, Nam Từ Liêm, Hà Nội"
        "HAUI Thanh Xuân" -> "Golden West, Lê Văn Thiêm, Thanh Xuân, Hà Nội"
        else -> "Hệ thống rạp HAUI Cinemas"
    }
}
