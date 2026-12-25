package com.example.myapplication.data.model

data class Ticket(
    var id: String = "",
    var movieName: String = "",
    var showtime: String = "",
    var seatName: String = "",
    var customerName: String = "",
    var status: String = "",
    var bookingTime: String = "",
    var movieImage: String = "",
    var roomName: String = "",
    var totalAmount: Double = 0.0
)
