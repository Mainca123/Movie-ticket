package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Ve",
    foreignKeys = [
        ForeignKey(
            entity = ShowtimeEntity::class,
            parentColumns = ["MaSuatChieu"],
            childColumns = ["MaSuatChieu"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SeatEntity::class,
            parentColumns = ["MaGhe"],
            childColumns = ["MaGhe"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["Id"],
            childColumns = ["IdTaiKhoan"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["MaSuatChieu", "MaGhe"], unique = true),
        Index(value = ["MaGhe"]),
        Index(value = ["IdTaiKhoan"])
    ]
)
data class TicketEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaVe")
    val maVe: String,
    @ColumnInfo(name = "MaSuatChieu")
    val maSuatChieu: String,
    @ColumnInfo(name = "MaGhe")
    val maGhe: String,
    @ColumnInfo(name = "IdTaiKhoan")
    val idTaiKhoan: String,
    @ColumnInfo(name = "TrangThai")
    val trangThai: String = "Đã đặt",
    @ColumnInfo(name = "ThoiGianDat")
    val thoiGianDat: String = ""
)
