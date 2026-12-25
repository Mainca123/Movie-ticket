package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.MovieDao
import com.example.myapplication.data.local.dao.ShowtimeDao
import com.example.myapplication.data.local.entity.MovieEntity
import com.example.myapplication.data.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MovieRepository(
    private val movieDao: MovieDao,
    private val showtimeDao: ShowtimeDao
) {

    suspend fun getAllMovies(): List<Movie> = withContext(Dispatchers.IO) {
        movieDao.getAllMovies().map { it.toModel() }
    }

    suspend fun getMovieById(id: String): Movie? = withContext(Dispatchers.IO) {
        movieDao.getMovieById(id)?.toModel()
    }

    suspend fun addMovie(movie: Movie): Boolean = withContext(Dispatchers.IO) {
        movieDao.insertMovie(MovieEntity.fromModel(movie)) != -1L
    }

    suspend fun updateMovie(movie: Movie): Boolean = withContext(Dispatchers.IO) {
        movieDao.updateMovie(MovieEntity.fromModel(movie)) > 0
    }

    suspend fun deleteMovie(id: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (showtimeDao.countShowtimesByMovieId(id) > 0) {
            return@withContext false to "Không thể xóa vì còn suất chiếu"
        }
        (movieDao.deleteMovieById(id) > 0) to "Đã xóa"
    }

    suspend fun searchMovies(query: String): List<Movie> = withContext(Dispatchers.IO) {
        movieDao.searchMovies(query).map { it.toModel() }
    }

    suspend fun getMoviesByMaxPrice(maxPrice: Double): List<Movie> = withContext(Dispatchers.IO) {
        movieDao.getMoviesByMaxPrice(maxPrice).map { it.toModel() }
    }
}
