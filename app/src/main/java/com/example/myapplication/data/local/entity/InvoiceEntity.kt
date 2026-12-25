package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "HoaDon",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["Id"],
            childColumns = ["IdTaiKhoan"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["IdTaiKhoan"])]
)
data class InvoiceEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaHD")
    val maHD: String,
    @ColumnInfo(name = "IdTaiKhoan")
    val idTaiKhoan: String,
    @ColumnInfo(name = "NgayLap")
    val ngayLap: String = "",
    @ColumnInfo(name = "TongTien")
    val tongTien: Double,
    @ColumnInfo(name = "GhiChu")
    val ghiChu: String = "",
    @ColumnInfo(name = "TrangThai")
    val trangThai: String = "Đã thanh toán"
)
