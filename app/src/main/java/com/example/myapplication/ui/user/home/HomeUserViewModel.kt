package com.example.myapplication.ui.user.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.repository.MovieRepository
import kotlinx.coroutines.launch

class HomeUserViewModel(private val movieRepository: MovieRepository) : ViewModel() {

    private var nowShowingList: List<Movie> = emptyList()
    private var upcomingList: List<Movie> = emptyList()
    private var earlyShowtimeList: List<Movie> = emptyList()

    private val _selectedTab = MutableLiveData(TAB_NOW_SHOWING)
    val selectedTab: LiveData<Int> = _selectedTab

    private val _displayedMovies = MutableLiveData<List<Movie>>()
    val displayedMovies: LiveData<List<Movie>> = _displayedMovies

    private val _bannerMovies = MutableLiveData<List<Movie>>()
    val bannerMovies: LiveData<List<Movie>> = _bannerMovies

    fun loadHomeData() {
        viewModelScope.launch {
            val allMovies = movieRepository.getAllMovies()
            nowShowingList = allMovies.take(9)
            upcomingList = allMovies.drop(9).take(9)
            earlyShowtimeList = allMovies.filter { it.trailerId.isNotBlank() }.ifEmpty {
                allMovies.take(6)
            }
            _bannerMovies.value = allMovies.take(5)
            selectTab(_selectedTab.value ?: TAB_NOW_SHOWING)
        }
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
        _displayedMovies.value = when (tabIndex) {
            TAB_UPCOMING -> upcomingList
            TAB_EARLY -> earlyShowtimeList
            else -> nowShowingList
        }
    }

    companion object {
        const val TAB_UPCOMING = 0
        const val TAB_NOW_SHOWING = 1
        const val TAB_EARLY = 2
    }
}
