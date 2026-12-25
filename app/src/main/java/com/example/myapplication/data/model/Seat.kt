package com.example.myapplication.data.model

enum class SeatType {
    STANDARD, // Hàng A - D (gần màn hình)
    VIP,      // Hàng E - I (khu vực trên)
    COUPLE    // Hàng J (hàng cuối cùng, ghế đôi = 2x VIP)
}

/**
 * status: 0 = Trống, 1 = Đang chọn, 2 = Đã đặt, 3 = Đang giữ
 */
data class Seat(
    val id: String,
    var status: Int = 0,
    val type: SeatType = SeatType.STANDARD,
    val price: Double = 0.0,
    val dbSeatCodes: List<String> = listOf(id)
) {
    val isVip: Boolean get() = type == SeatType.VIP
    val isCouple: Boolean get() = type == SeatType.COUPLE
}
