package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "Ghe",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["maPhong"],
            childColumns = ["maPhong"]
        )
    ]
)
data class SeatEntity(
    @PrimaryKey
    val maGhe: String,
    val maPhong: String,
    val tenGhe: String?
)