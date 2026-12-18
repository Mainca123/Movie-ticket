package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.MovieDao
import com.example.myapplication.data.local.entities.MovieEntity
import kotlinx.coroutines.flow.Flow

class MovieRepository(private val movieDao: MovieDao) {

    fun getAllMovies(): Flow<List<MovieEntity>> = movieDao.getAllMovies()

    suspend fun insertMovie(movie: MovieEntity): Boolean {
        return movieDao.insertMovie(movie) != -1L
    }

    suspend fun updateMovie(movie: MovieEntity): Boolean {
        return movieDao.updateMovie(movie) > 0
    }

    suspend fun deleteMovie(movie: MovieEntity): Boolean {
        return movieDao.deleteMovie(movie) > 0
    }
}