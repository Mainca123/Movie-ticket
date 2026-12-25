package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "ChiTietHoaDon",
    primaryKeys = ["MaHD", "MaVe"],
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["MaHD"],
            childColumns = ["MaHD"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TicketEntity::class,
            parentColumns = ["MaVe"],
            childColumns = ["MaVe"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["MaHD"]),
        Index(value = ["MaVe"])
    ]
)
data class InvoiceDetailEntity(
    @ColumnInfo(name = "MaHD")
    val maHD: String,
    @ColumnInfo(name = "MaVe")
    val maVe: String
)
