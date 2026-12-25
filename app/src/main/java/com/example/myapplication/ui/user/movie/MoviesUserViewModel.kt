package com.example.myapplication.ui.user.movie

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.repository.MovieRepository
import kotlinx.coroutines.launch

class MoviesUserViewModel(private val movieRepository: MovieRepository) : ViewModel() {

    private var allMovies: List<Movie> = emptyList()
    private var currentQuery: String = ""
    private var currentFilter: String = "Tất cả"

    private val _filteredMovies = MutableLiveData<List<Movie>>()
    val filteredMovies: LiveData<List<Movie>> = _filteredMovies

    fun loadMovies() {
        viewModelScope.launch {
            allMovies = movieRepository.getAllMovies()
            applyFilters()
        }
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim()
        applyFilters()
    }

    fun setCategoryFilter(filter: String) {
        currentFilter = filter
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = allMovies

        if (currentQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(currentQuery, ignoreCase = true) ||
                    it.genre.contains(currentQuery, ignoreCase = true)
            }
        }

        if (currentFilter != "Tất cả") {
            filtered = when (currentFilter) {
                "Đang chiếu" -> filtered.take(allMovies.size / 2)
                "Sắp chiếu" -> filtered.drop(allMovies.size / 2)
                else -> filtered.filter { it.genre.contains(currentFilter, ignoreCase = true) }
            }
        }

        _filteredMovies.value = filtered
    }
}
