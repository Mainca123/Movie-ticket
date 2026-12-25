package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.data.local.entity.MovieEntity

@Dao
interface MovieDao {

    @Query("SELECT * FROM Phim")
    suspend fun getAllMovies(): List<MovieEntity>

    @Query("SELECT * FROM Phim WHERE MaPhim = :id LIMIT 1")
    suspend fun getMovieById(id: String): MovieEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMovie(movie: MovieEntity): Long

    @Update
    suspend fun updateMovie(movie: MovieEntity): Int

    @Query("DELETE FROM Phim WHERE MaPhim = :id")
    suspend fun deleteMovieById(id: String): Int

    @Query("SELECT * FROM Phim WHERE TenPhim LIKE '%' || :query || '%' OR TheLoai LIKE '%' || :query || '%'")
    suspend fun searchMovies(query: String): List<MovieEntity>

    @Query("SELECT DISTINCT p.* FROM Phim p INNER JOIN SuatChieu s ON p.MaPhim = s.MaPhim WHERE s.GiaVe <= :maxPrice")
    suspend fun getMoviesByMaxPrice(maxPrice: Double): List<MovieEntity>

    @Query("SELECT COUNT(*) FROM Phim")
    suspend fun countMovies(): Int
}
