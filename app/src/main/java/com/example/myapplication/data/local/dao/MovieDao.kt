package com.example.myapplication.data.local.dao

import androidx.room.*
import com.example.myapplication.data.local.entities.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM Phim")
    fun getAllMovies(): Flow<List<MovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: MovieEntity): Long

    @Update
    suspend fun updateMovie(movie: MovieEntity): Int

    @Delete
    suspend fun deleteMovie(movie: MovieEntity): Int

    @Query("SELECT * FROM Phim WHERE maPhim = :id")
    suspend fun getMovieById(id: String): MovieEntity?
}