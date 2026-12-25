package com.example.myapplication.ui.admin.movie

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.model.YouTubeVideo
import com.example.myapplication.data.remote.YouTubeApiService
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.launch

class MovieManagerViewModel(
    private val movieRepository: MovieRepository,
    private val youtubeApiService: YouTubeApiService
) : ViewModel() {

    private var allMovies: List<Movie> = emptyList()
    private var currentQuery: String = ""

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    private val _operationMessage = MutableLiveData<Event<Pair<Boolean, String>>>()
    val operationMessage: LiveData<Event<Pair<Boolean, String>>> = _operationMessage

    private val _youtubeVideos = MutableLiveData<List<YouTubeVideo>>(emptyList())
    val youtubeVideos: LiveData<List<YouTubeVideo>> = _youtubeVideos

    private val _isSearchingYouTube = MutableLiveData<Boolean>(false)
    val isSearchingYouTube: LiveData<Boolean> = _isSearchingYouTube

    private val _youtubeError = MutableLiveData<Event<String>>()
    val youtubeError: LiveData<Event<String>> = _youtubeError

    fun loadMovies() {
        viewModelScope.launch {
            allMovies = movieRepository.getAllMovies()
            applySearch()
        }
    }

    fun setSearchQuery(query: String) {
        currentQuery = query.trim().lowercase()
        applySearch()
    }

    private fun applySearch() {
        _movies.value = if (currentQuery.isEmpty()) {
            allMovies
        } else {
            allMovies.filter {
                it.title.lowercase().contains(currentQuery) || it.id.lowercase().contains(currentQuery)
            }
        }
    }

    fun addMovie(movie: Movie) {
        viewModelScope.launch {
            val success = movieRepository.addMovie(movie)
            if (success) {
                loadMovies()
                _operationMessage.value = Event(true to "Thêm phim thành công!")
            } else {
                _operationMessage.value = Event(false to "Mã phim đã tồn tại hoặc có lỗi xảy ra!")
            }
        }
    }

    fun updateMovie(movie: Movie) {
        viewModelScope.launch {
            val success = movieRepository.updateMovie(movie)
            if (success) {
                loadMovies()
                _operationMessage.value = Event(true to "Đã cập nhật!")
            } else {
                _operationMessage.value = Event(false to "Cập nhật thất bại!")
            }
        }
    }

    fun deleteMovie(movieId: String) {
        viewModelScope.launch {
            val result = movieRepository.deleteMovie(movieId)
            if (result.first) {
                loadMovies()
                _operationMessage.value = Event(true to "Đã xóa!")
            } else {
                loadMovies()
                _operationMessage.value = Event(false to result.second)
            }
        }
    }

    fun searchYouTubeTrailers(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _youtubeError.value = Event("Vui lòng nhập tên phim hoặc từ khóa tìm kiếm.")
            return
        }

        viewModelScope.launch {
            _isSearchingYouTube.value = true
            try {
                val results = youtubeApiService.searchVideos(trimmed)
                _youtubeVideos.value = results
                if (results.isEmpty()) {
                    _youtubeError.value = Event("Không tìm thấy video phù hợp trên YouTube.")
                }
            } catch (e: Exception) {
                _youtubeVideos.value = emptyList()
                _youtubeError.value = Event(e.message ?: "Lỗi kết nối YouTube API.")
            } finally {
                _isSearchingYouTube.value = false
            }
        }
    }
}
