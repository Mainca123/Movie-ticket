package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.local.entity.ShowtimeEntity
import com.example.myapplication.data.model.Showtime

data class ShowtimeWithMovieRow(
    @ColumnInfo(name = "MaSuatChieu") val maSuatChieu: String,
    @ColumnInfo(name = "MaPhim") val maPhim: String,
    @ColumnInfo(name = "TenPhim") val tenPhim: String,
    @ColumnInfo(name = "MaPhong") val maPhong: String,
    @ColumnInfo(name = "GioChieu") val gioChieu: String,
    @ColumnInfo(name = "GiaVe") val giaVe: Double,
    @ColumnInfo(name = "TrangThai") val trangThai: String,
    @ColumnInfo(name = "RapChieu") val rapChieu: String
) {
    fun toModel(): Showtime {
        val parts = gioChieu.split(" ")
        return Showtime(
            id = maSuatChieu,
            movieId = maPhim,
            movieName = tenPhim,
            roomId = maPhong,
            date = parts.getOrElse(0) { "" },
            time = parts.getOrElse(1) { "" },
            price = giaVe,
            status = trangThai,
            cinemaName = rapChieu
        )
    }
}

@Dao
interface ShowtimeDao {

    @Query(
        """
        SELECT s.MaSuatChieu, s.MaPhim, COALESCE(p.TenPhim, 'Phim ẩn') AS TenPhim,
               s.MaPhong, s.GioChieu, s.GiaVe, s.TrangThai, s.RapChieu
        FROM SuatChieu s
        LEFT JOIN Phim p ON s.MaPhim = p.MaPhim
        """
    )
    suspend fun getAllShowtimesWithMovie(): List<ShowtimeWithMovieRow>

    @Query(
        """
        SELECT s.MaSuatChieu, s.MaPhim, COALESCE(p.TenPhim, 'Phim ẩn') AS TenPhim,
               s.MaPhong, s.GioChieu, s.GiaVe, s.TrangThai, s.RapChieu
        FROM SuatChieu s
        LEFT JOIN Phim p ON s.MaPhim = p.MaPhim
        WHERE s.MaPhim = :movieId
        """
    )
    suspend fun getShowtimesByMovieId(movieId: String): List<ShowtimeWithMovieRow>

    @Query("SELECT COUNT(*) FROM SuatChieu WHERE MaPhim = :movieId")
    suspend fun countShowtimesByMovieId(movieId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertShowtime(showtime: ShowtimeEntity): Long

    @Query(
        """
        UPDATE SuatChieu
        SET MaPhim = :movieId, MaPhong = :roomId, GioChieu = :gioChieu, GiaVe = :giaVe, RapChieu = :rapChieu
        WHERE MaSuatChieu = :id
        """
    )
    suspend fun updateShowtime(
        id: String,
        movieId: String,
        roomId: String,
        gioChieu: String,
        giaVe: Double,
        rapChieu: String
    ): Int

    @Query("DELETE FROM SuatChieu WHERE MaSuatChieu = :id")
    suspend fun deleteShowtimeById(id: String): Int
}
