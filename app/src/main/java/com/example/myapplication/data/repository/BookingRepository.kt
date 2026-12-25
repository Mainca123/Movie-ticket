package com.example.myapplication.data.repository

import androidx.room.withTransaction
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.InvoiceDetailEntity
import com.example.myapplication.data.local.entity.InvoiceEntity
import com.example.myapplication.data.local.entity.TicketEntity
import com.example.myapplication.data.model.DashboardStats
import com.example.myapplication.data.model.Invoice
import com.example.myapplication.data.model.RoomInfo
import com.example.myapplication.data.model.Ticket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingRepository(private val database: AppDatabase) {

    private val bookingDao = database.bookingDao()
    private val movieDao = database.movieDao()
    private val accountDao = database.accountDao()

    private fun nowTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    suspend fun getAvailableVouchers(): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        bookingDao.getAvailableVouchers().map { it.maVoucher to it.noiDung }
    }

    suspend fun getOccupiedSeatsByShowtime(showtimeId: String): List<String> = withContext(Dispatchers.IO) {
        bookingDao.getOccupiedSeatsByShowtime(showtimeId)
    }

    suspend fun getHeldSeatsByShowtime(showtimeId: String): List<String> = withContext(Dispatchers.IO) {
        bookingDao.getHeldSeatsByShowtime(showtimeId)
    }

    suspend fun bookTickets(
        userId: String,
        showtimeId: String,
        seatIds: List<String>,
        total: Double,
        promoCode: String? = null,
        comboNote: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            database.withTransaction {
                val now = nowTimestamp()
                val invoiceId = "HD${System.currentTimeMillis()}"
                val noteParts = buildList {
                    if (!comboNote.isNullOrBlank()) add("Bỏng nước: $comboNote")
                    if (!promoCode.isNullOrBlank()) add("Mã KM: $promoCode")
                }
                bookingDao.insertInvoice(
                    InvoiceEntity(
                        maHD = invoiceId,
                        idTaiKhoan = userId,
                        ngayLap = now,
                        tongTien = total,
                        ghiChu = noteParts.joinToString(" | "),
                        trangThai = "Đã thanh toán"
                    )
                )
                for (seatId in seatIds) {
                    val ticketId = "VE${System.currentTimeMillis()}$seatId"
                    bookingDao.insertTicket(
                        TicketEntity(
                            maVe = ticketId,
                            maSuatChieu = showtimeId,
                            maGhe = seatId,
                            idTaiKhoan = userId,
                            trangThai = "Đã đặt",
                            thoiGianDat = now
                        )
                    )
                    bookingDao.insertInvoiceDetail(
                        InvoiceDetailEntity(
                            maHD = invoiceId,
                            maVe = ticketId
                        )
                    )
                }
                accountDao.addLoyaltyPoints(userId, seatIds.size * 10)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getTicketsByUserId(userId: String): List<Ticket> = withContext(Dispatchers.IO) {
        bookingDao.getTicketsByUserId(userId).map { it.toModel() }
    }

    suspend fun getAllTickets(): List<Ticket> = withContext(Dispatchers.IO) {
        bookingDao.getAllTickets().map { it.toModel() }
    }

    suspend fun updateTicketStatus(ticketId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        bookingDao.updateTicketStatus(ticketId, status) > 0
    }

    suspend fun deleteTicket(ticketId: String): Boolean = withContext(Dispatchers.IO) {
        bookingDao.deleteTicketWithDetails(ticketId)
    }

    suspend fun getAllInvoices(): List<Invoice> = withContext(Dispatchers.IO) {
        bookingDao.getAllInvoices().map { it.toModel() }
    }

    suspend fun updateInvoiceStatus(invoiceId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        bookingDao.updateInvoiceStatus(invoiceId, status) > 0
    }

    suspend fun deleteInvoice(invoiceId: String): Boolean = withContext(Dispatchers.IO) {
        bookingDao.deleteInvoiceWithDetails(invoiceId)
    }

    suspend fun getDashboardStats(): DashboardStats = withContext(Dispatchers.IO) {
        DashboardStats(
            totalMovies = movieDao.countMovies(),
            totalRevenue = bookingDao.getTotalRevenue(),
            totalTickets = bookingDao.countActiveTickets(),
            totalUsers = accountDao.countCustomers()
        )
    }

    suspend fun getActiveRevenue(): Double = withContext(Dispatchers.IO) {
        bookingDao.getActiveRevenue()
    }

    suspend fun getAllRooms(): List<RoomInfo> = withContext(Dispatchers.IO) {
        bookingDao.getAllRooms().map { it.toModel() }
    }
}
