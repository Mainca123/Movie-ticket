package com.example.myapplication.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myapplication.data.local.entity.InvoiceDetailEntity
import com.example.myapplication.data.local.entity.InvoiceEntity
import com.example.myapplication.data.local.entity.RoomEntity
import com.example.myapplication.data.local.entity.TicketEntity
import com.example.myapplication.data.local.entity.VoucherEntity
import com.example.myapplication.data.model.Invoice
import com.example.myapplication.data.model.Ticket

data class UserTicketRow(
    @ColumnInfo(name = "MaHD") val maHD: String,
    @ColumnInfo(name = "TenPhim") val tenPhim: String,
    @ColumnInfo(name = "GioChieu") val gioChieu: String,
    @ColumnInfo(name = "Seats") val seats: String,
    @ColumnInfo(name = "CustomerName") val customerName: String,
    @ColumnInfo(name = "TrangThai") val trangThai: String,
    @ColumnInfo(name = "NgayLap") val ngayLap: String,
    @ColumnInfo(name = "HinhAnh") val hinhAnh: String,
    @ColumnInfo(name = "MaPhong") val maPhong: String,
    @ColumnInfo(name = "TongTien") val tongTien: Double
) {
    fun toModel(): Ticket = Ticket(
        id = maHD,
        movieName = tenPhim,
        showtime = gioChieu,
        seatName = seats,
        customerName = customerName,
        status = trangThai,
        bookingTime = ngayLap,
        movieImage = hinhAnh,
        roomName = maPhong,
        totalAmount = tongTien
    )
}

data class AdminTicketRow(
    @ColumnInfo(name = "MaVe") val maVe: String,
    @ColumnInfo(name = "TenPhim") val tenPhim: String,
    @ColumnInfo(name = "GioChieu") val gioChieu: String,
    @ColumnInfo(name = "TenGhe") val tenGhe: String,
    @ColumnInfo(name = "CustomerName") val customerName: String,
    @ColumnInfo(name = "TrangThai") val trangThai: String,
    @ColumnInfo(name = "ThoiGianDat") val thoiGianDat: String
) {
    fun toModel(): Ticket = Ticket(
        id = maVe,
        movieName = tenPhim,
        showtime = gioChieu,
        seatName = tenGhe,
        customerName = customerName,
        status = trangThai,
        bookingTime = thoiGianDat
    )
}

data class AdminInvoiceRow(
    @ColumnInfo(name = "MaHD") val maHD: String,
    @ColumnInfo(name = "CustomerName") val customerName: String,
    @ColumnInfo(name = "NgayLap") val ngayLap: String,
    @ColumnInfo(name = "TongTien") val tongTien: Double,
    @ColumnInfo(name = "TrangThai") val trangThai: String,
    @ColumnInfo(name = "GhiChu") val ghiChu: String
) {
    fun toModel(): Invoice = Invoice(
        id = maHD,
        customerName = customerName,
        date = ngayLap,
        totalAmount = tongTien,
        status = trangThai,
        note = ghiChu
    )
}

@Dao
interface BookingDao {

    // --- VOUCHERS ---

    @Query("SELECT * FROM Voucher WHERE TrangThai = 'Chưa dùng'")
    suspend fun getAvailableVouchers(): List<VoucherEntity>

    // --- ROOMS & SEATS ---

    @Query("SELECT * FROM PhongChieu")
    suspend fun getAllRooms(): List<RoomEntity>

    @Query("SELECT MaGhe FROM Ve WHERE MaSuatChieu = :showtimeId AND TrangThai != 'Đã hủy' AND TrangThai != 'Đang giữ'")
    suspend fun getOccupiedSeatsByShowtime(showtimeId: String): List<String>

    @Query("SELECT MaGhe FROM Ve WHERE MaSuatChieu = :showtimeId AND TrangThai = 'Đang giữ'")
    suspend fun getHeldSeatsByShowtime(showtimeId: String): List<String>

    // --- CONSTRAINT CHECK COUNTS ---

    @Query("SELECT COUNT(*) FROM Ve WHERE IdTaiKhoan = :accountId")
    suspend fun countTicketsByAccountId(accountId: String): Int

    @Query("SELECT COUNT(*) FROM HoaDon WHERE IdTaiKhoan = :accountId")
    suspend fun countInvoicesByAccountId(accountId: String): Int

    @Query("SELECT COUNT(*) FROM Ve WHERE MaSuatChieu = :showtimeId")
    suspend fun countTicketsByShowtimeId(showtimeId: String): Int

    // --- BOOKING INSERTS ---

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTicket(ticket: TicketEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInvoiceDetail(detail: InvoiceDetailEntity): Long

    // --- TICKET QUERIES ---

    @Query(
        """
        SELECT h.MaHD, p.TenPhim, s.GioChieu, GROUP_CONCAT(g.TenGhe, ', ') AS Seats,
               tk.Name AS CustomerName, h.TrangThai, h.NgayLap, p.HinhAnh, s.MaPhong, h.TongTien
        FROM HoaDon h
        INNER JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD
        INNER JOIN Ve v ON ct.MaVe = v.MaVe
        INNER JOIN SuatChieu s ON v.MaSuatChieu = s.MaSuatChieu
        INNER JOIN Phim p ON s.MaPhim = p.MaPhim
        INNER JOIN Ghe g ON v.MaGhe = g.MaGhe
        INNER JOIN TaiKhoan tk ON h.IdTaiKhoan = tk.Id
        WHERE h.IdTaiKhoan = :userId
        GROUP BY h.MaHD
        ORDER BY h.NgayLap DESC
        """
    )
    suspend fun getTicketsByUserId(userId: String): List<UserTicketRow>

    @Query(
        """
        SELECT v.MaVe, COALESCE(p.TenPhim, 'Phim ẩn') AS TenPhim, s.GioChieu, g.TenGhe,
               COALESCE(tk.Name, 'Khách') AS CustomerName, v.TrangThai, v.ThoiGianDat
        FROM Ve v
        INNER JOIN SuatChieu s ON v.MaSuatChieu = s.MaSuatChieu
        INNER JOIN Phim p ON s.MaPhim = p.MaPhim
        INNER JOIN Ghe g ON v.MaGhe = g.MaGhe
        INNER JOIN TaiKhoan tk ON v.IdTaiKhoan = tk.Id
        ORDER BY v.ThoiGianDat DESC
        """
    )
    suspend fun getAllTickets(): List<AdminTicketRow>

    @Query("UPDATE Ve SET TrangThai = :status WHERE MaVe = :ticketId")
    suspend fun updateTicketStatus(ticketId: String, status: String): Int

    @Query("DELETE FROM ChiTietHoaDon WHERE MaVe = :ticketId")
    suspend fun deleteInvoiceDetailsByTicketId(ticketId: String): Int

    @Query("DELETE FROM Ve WHERE MaVe = :ticketId")
    suspend fun deleteTicketById(ticketId: String): Int

    @Transaction
    suspend fun deleteTicketWithDetails(ticketId: String): Boolean {
        deleteInvoiceDetailsByTicketId(ticketId)
        return deleteTicketById(ticketId) > 0
    }

    // --- INVOICE QUERIES ---

    @Query(
        """
        SELECT h.MaHD, COALESCE(tk.Name, 'Khách vãng lai') AS CustomerName,
               h.NgayLap, h.TongTien, h.TrangThai, COALESCE(h.GhiChu, '') AS GhiChu
        FROM HoaDon h
        LEFT JOIN TaiKhoan tk ON h.IdTaiKhoan = tk.Id
        ORDER BY h.NgayLap DESC
        """
    )
    suspend fun getAllInvoices(): List<AdminInvoiceRow>

    @Query("UPDATE HoaDon SET TrangThai = :status WHERE MaHD = :invoiceId")
    suspend fun updateInvoiceStatus(invoiceId: String, status: String): Int

    @Query("DELETE FROM ChiTietHoaDon WHERE MaHD = :invoiceId")
    suspend fun deleteInvoiceDetailsByInvoiceId(invoiceId: String): Int

    @Query("DELETE FROM HoaDon WHERE MaHD = :invoiceId")
    suspend fun deleteInvoiceById(invoiceId: String): Int

    @Transaction
    suspend fun deleteInvoiceWithDetails(invoiceId: String): Boolean {
        deleteInvoiceDetailsByInvoiceId(invoiceId)
        return deleteInvoiceById(invoiceId) > 0
    }

    // --- DASHBOARD STATS ---

    @Query("SELECT COALESCE(SUM(TongTien), 0.0) FROM HoaDon")
    suspend fun getTotalRevenue(): Double

    @Query("SELECT COALESCE(SUM(TongTien), 0.0) FROM HoaDon WHERE TrangThai != 'Đã hủy'")
    suspend fun getActiveRevenue(): Double

    @Query("SELECT COUNT(*) FROM Ve WHERE TrangThai != 'Đã hủy'")
    suspend fun countActiveTickets(): Int
}
