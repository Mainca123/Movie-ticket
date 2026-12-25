package com.example.myapplication.data.model

data class ComboItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val tag: String = "",
    val iconRes: Int,
    var quantity: Int = 0
)
