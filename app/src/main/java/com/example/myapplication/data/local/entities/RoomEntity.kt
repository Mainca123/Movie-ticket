package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "PhongChieu")
data class RoomEntity(
    @PrimaryKey
    val maPhong: String,
    val tenPhong: String?,
    val soGhe: Int?
)