package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.BookingDao
import com.example.myapplication.data.local.dao.ShowtimeDao
import com.example.myapplication.data.local.entity.ShowtimeEntity
import com.example.myapplication.data.model.Showtime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ShowtimeRepository(
    private val showtimeDao: ShowtimeDao,
    private val bookingDao: BookingDao
) {

    suspend fun getAllShowtimes(): List<Showtime> = withContext(Dispatchers.IO) {
        showtimeDao.getAllShowtimesWithMovie().map { it.toModel() }
    }

    suspend fun getShowtimesByMovieId(movieId: String): List<Showtime> = withContext(Dispatchers.IO) {
        showtimeDao.getShowtimesByMovieId(movieId).map { it.toModel() }
    }

    suspend fun addShowtime(showtime: Showtime): Boolean = withContext(Dispatchers.IO) {
        val entity = ShowtimeEntity(
            maSuatChieu = showtime.id,
            maPhim = showtime.movieId,
            maPhong = showtime.roomId,
            gioChieu = "${showtime.date} ${showtime.time}",
            giaVe = showtime.price,
            trangThai = showtime.status,
            rapChieu = showtime.cinemaName.ifBlank { "HAUI Minh Khai" }
        )
        showtimeDao.insertShowtime(entity) != -1L
    }

    suspend fun updateShowtime(showtime: Showtime): Boolean = withContext(Dispatchers.IO) {
        showtimeDao.updateShowtime(
            id = showtime.id,
            movieId = showtime.movieId,
            roomId = showtime.roomId,
            gioChieu = "${showtime.date} ${showtime.time}",
            giaVe = showtime.price,
            rapChieu = showtime.cinemaName.ifBlank { "HAUI Minh Khai" }
        ) > 0
    }

    suspend fun deleteShowtime(id: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (bookingDao.countTicketsByShowtimeId(id) > 0) {
            return@withContext false to "Không thể xóa vì đã có khách đặt vé"
        }
        (showtimeDao.deleteShowtimeById(id) > 0) to "Đã xóa"
    }
}
