package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.data.model.RoomInfo

@Entity(tableName = "PhongChieu")
data class RoomEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaPhong")
    val maPhong: String,
    @ColumnInfo(name = "TenPhong")
    val tenPhong: String,
    @ColumnInfo(name = "SoGhe")
    val soGhe: Int
) {
    fun toModel(): RoomInfo = RoomInfo(
        id = maPhong,
        name = tenPhong,
        seatCount = soGhe
    )
}
