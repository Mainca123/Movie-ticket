package com.example.myapplication.model

data class Invoice(
    var id: String = "",
    var customerName: String = "",
    var date: String = "",
    var totalAmount: Double = 0.0,
    var status: String = "Đã thanh toán"
)