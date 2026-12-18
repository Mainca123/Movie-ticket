package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "Ve",
    foreignKeys = [
        ForeignKey(entity = ShowtimeEntity::class, parentColumns = ["maSuatChieu"], childColumns = ["maSuatChieu"]),
        ForeignKey(entity = SeatEntity::class, parentColumns = ["maGhe"], childColumns = ["maGhe"]),
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["idTaiKhoan"])
    ],
    indices = [Index(value = ["maSuatChieu", "maGhe"], unique = true)]
)
data class TicketEntity(
    @PrimaryKey
    val maVe: String,
    val maSuatChieu: String,
    val maGhe: String,
    val idTaiKhoan: String,
    val trangThai: String?,
    val thoiGianDat: String? = null
)