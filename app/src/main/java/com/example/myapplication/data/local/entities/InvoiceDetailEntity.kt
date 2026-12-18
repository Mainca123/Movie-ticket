package com.example.myapplication.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "ChiTietHoaDon",
    primaryKeys = ["maHD", "maVe"],
    foreignKeys = [
        ForeignKey(entity = InvoiceEntity::class, parentColumns = ["maHD"], childColumns = ["maHD"]),
        ForeignKey(entity = TicketEntity::class, parentColumns = ["maVe"], childColumns = ["maVe"])
    ]
)
data class InvoiceDetailEntity(
    val maHD: String,
    val maVe: String
)