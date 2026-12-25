package com.example.myapplication.data.model

data class Account(
    var id: String = "",
    var username: String = "",
    var email: String = "",
    var phone: String = "",
    var password: String = "",
    var role: String = "user",
    var name: String = "",
    var sex: String = "",
    var dob: String = "",
    var trangThai: String = "Đang hoạt động",
    var diemThuong: Int = 0
)
