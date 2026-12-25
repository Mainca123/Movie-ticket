package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "SuatChieu",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["MaPhim"],
            childColumns = ["MaPhim"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["MaPhong"],
            childColumns = ["MaPhong"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["MaPhim"]),
        Index(value = ["MaPhong"])
    ]
)
data class ShowtimeEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaSuatChieu")
    val maSuatChieu: String,
    @ColumnInfo(name = "MaPhim")
    val maPhim: String,
    @ColumnInfo(name = "MaPhong")
    val maPhong: String,
    @ColumnInfo(name = "GioChieu")
    val gioChieu: String,
    @ColumnInfo(name = "GiaVe")
    val giaVe: Double,
    @ColumnInfo(name = "TrangThai")
    val trangThai: String = "Đang chiếu",
    @ColumnInfo(name = "RapChieu")
    val rapChieu: String = "HAUI Minh Khai"
)
