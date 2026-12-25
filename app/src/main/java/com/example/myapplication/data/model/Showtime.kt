package com.example.myapplication.data.model

data class Showtime(
    var id: String = "",
    var movieId: String = "",
    var movieName: String = "",
    var roomId: String = "",
    var date: String = "",
    var time: String = "",
    var price: Double = 0.0,
    var status: String = "Đang chiếu",
    var cinemaName: String = "HAUI Minh Khai"
)
