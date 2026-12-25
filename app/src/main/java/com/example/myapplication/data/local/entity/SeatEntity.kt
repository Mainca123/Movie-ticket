package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Ghe",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["MaPhong"],
            childColumns = ["MaPhong"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["MaPhong"])]
)
data class SeatEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaGhe")
    val maGhe: String,
    @ColumnInfo(name = "MaPhong")
    val maPhong: String,
    @ColumnInfo(name = "TenGhe")
    val tenGhe: String
)
