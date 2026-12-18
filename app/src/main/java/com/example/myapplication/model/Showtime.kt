package com.example.myapplication.model

data class Showtime(
    var id: String = "",
    var movieId: String = "",
    var movieName: String = "",
    var roomId: String = "",
    var date: String = "",
    var time: String = "",
    var price: Double = 0.0,
    var status: String = "Đang chiếu"
)