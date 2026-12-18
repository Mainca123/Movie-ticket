package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "SuatChieu",
    foreignKeys = [
        ForeignKey(entity = MovieEntity::class, parentColumns = ["maPhim"], childColumns = ["maPhim"]),
        ForeignKey(entity = RoomEntity::class, parentColumns = ["maPhong"], childColumns = ["maPhong"])
    ]
)
data class ShowtimeEntity(
    @PrimaryKey
    val maSuatChieu: String,
    val maPhim: String,
    val maPhong: String,
    val gioChieu: String?,
    val giaVe: Double?,
    val trangThai: String?
)