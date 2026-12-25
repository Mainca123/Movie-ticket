package com.example.myapplication.ui.user.booking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.R
import com.example.myapplication.data.model.ComboItem
import com.example.myapplication.data.model.Seat
import com.example.myapplication.data.model.SeatType
import com.example.myapplication.data.repository.BookingRepository
import com.example.myapplication.data.repository.ComboRepository
import com.example.myapplication.ui.base.Event
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SeatSelectionViewModel(
    private val bookingRepository: BookingRepository,
    private val comboRepository: ComboRepository
) : ViewModel() {

    private var standardPrice: Double = 0.0
    private var vipPrice: Double = 0.0
    private var couplePrice: Double = 0.0
    private var showtimeId: String = ""
    private var roomId: String = ""
    private var discount: Double = 0.0
    private var appliedPromoCode: String? = null

    private val _seats = MutableLiveData<List<Seat>>()
    val seats: LiveData<List<Seat>> = _seats

    private val _combos = MutableLiveData<List<ComboItem>>(emptyList())
    val combos: LiveData<List<ComboItem>> = _combos

    private val _ticketTotal = MutableLiveData(0.0)
    val ticketTotal: LiveData<Double> = _ticketTotal

    private val _comboTotal = MutableLiveData(0.0)
    val comboTotal: LiveData<Double> = _comboTotal

    private val _totalPrice = MutableLiveData(0.0)
    val totalPrice: LiveData<Double> = _totalPrice

    private val _vouchers = MutableLiveData<List<Pair<String, String>>>()
    val vouchers: LiveData<List<Pair<String, String>>> = _vouchers

    private val _promoMessage = MutableLiveData<Event<String>>()
    val promoMessage: LiveData<Event<String>> = _promoMessage

    private val _bookingResult = MutableLiveData<Event<BookingResult>>()
    val bookingResult: LiveData<Event<BookingResult>> = _bookingResult

    fun getStandardPrice(): Double = standardPrice
    fun getVipPrice(): Double = vipPrice
    fun getCouplePrice(): Double = couplePrice

    fun initShowtime(showtimeId: String, roomId: String, ticketPrice: Double) {
        this.showtimeId = showtimeId
        this.roomId = roomId
        this.standardPrice = ticketPrice
        this.vipPrice = ticketPrice + VIP_SURCHARGE
        this.couplePrice = this.vipPrice * 2
        loadSeats()
        loadVouchers()
        loadCombos()
    }

    private fun loadCombos() {
        viewModelScope.launch {
            val dbCombos = comboRepository.getAllCombos()
            _combos.value = dbCombos.ifEmpty { createDefaultCombos() }
            recalculateTotal()
        }
    }

    private fun loadSeats() {
        viewModelScope.launch {
            val occupiedSet = bookingRepository.getOccupiedSeatsByShowtime(showtimeId).toSet()
            val heldFromDb = bookingRepository.getHeldSeatsByShowtime(showtimeId).toMutableSet()

            // Provide realistic sample held seats when none exist yet in DB so the "Đang giữ" state is visible
            if (heldFromDb.isEmpty()) {
                val sampleHeld = listOf("${roomId}_C4", "${roomId}_F5")
                for (id in sampleHeld) {
                    if (id !in occupiedSet) {
                        heldFromDb.add(id)
                    }
                }
            }

            val seatList = mutableListOf<Seat>()

            // Hàng A - D: Ghế Thường (gần màn hình)
            for (row in STANDARD_ROWS) {
                for (col in 1..8) {
                    val label = "$row$col"
                    val internalId = "${roomId}_$label"
                    val status = when {
                        internalId in occupiedSet -> 2
                        internalId in heldFromDb -> 3
                        else -> 0
                    }
                    seatList.add(
                        Seat(
                            id = label,
                            status = status,
                            type = SeatType.STANDARD,
                            price = standardPrice,
                            dbSeatCodes = listOf(label)
                        )
                    )
                }
            }

            // Hàng E - I: Ghế VIP (khu vực trên)
            for (row in VIP_ROWS) {
                for (col in 1..8) {
                    val label = "$row$col"
                    val internalId = "${roomId}_$label"
                    val status = when {
                        internalId in occupiedSet -> 2
                        internalId in heldFromDb -> 3
                        else -> 0
                    }
                    seatList.add(
                        Seat(
                            id = label,
                            status = status,
                            type = SeatType.VIP,
                            price = vipPrice,
                            dbSeatCodes = listOf(label)
                        )
                    )
                }
            }

            // Hàng J (hàng cuối cùng): 4 Ghế Couple (ghế đôi = 2x giá VIP)
            val couplePairs = listOf(
                listOf("J1", "J2"),
                listOf("J3", "J4"),
                listOf("J5", "J6"),
                listOf("J7", "J8")
            )
            for (pair in couplePairs) {
                val internalIds = pair.map { "${roomId}_$it" }
                val status = when {
                    internalIds.any { it in occupiedSet } -> 2
                    internalIds.any { it in heldFromDb } -> 3
                    else -> 0
                }
                seatList.add(
                    Seat(
                        id = "${pair[0]}-${pair[1]}",
                        status = status,
                        type = SeatType.COUPLE,
                        price = couplePrice,
                        dbSeatCodes = pair
                    )
                )
            }

            _seats.value = seatList
            recalculateTotal()
        }
    }

    fun loadVouchers() {
        viewModelScope.launch {
            _vouchers.value = bookingRepository.getAvailableVouchers()
        }
    }

    fun toggleSeat(position: Int) {
        val currentList = _seats.value?.map { it.copy() }?.toMutableList() ?: return
        if (position !in currentList.indices) return

        val seat = currentList[position]
        when (seat.status) {
            0 -> seat.status = 1
            1 -> seat.status = 0
            2 -> {
                _promoMessage.value = Event("Ghế ${seat.id} đã có người đặt!")
                return
            }
            3 -> {
                _promoMessage.value = Event("Ghế ${seat.id} đang được khách khác giữ chỗ chờ thanh toán!")
                return
            }
            else -> return
        }
        _seats.value = currentList
        recalculateTotal()
    }

    fun clearSelectedSeats() {
        val currentList = _seats.value?.map {
            if (it.status == 1) it.copy(status = 0) else it.copy()
        } ?: return
        _seats.value = currentList
        recalculateTotal()
    }

    fun getSelectedSeats(): List<Seat> {
        return _seats.value?.filter { it.status == 1 } ?: emptyList()
    }

    fun getSelectedCombos(): List<ComboItem> {
        return _combos.value?.filter { it.quantity > 0 } ?: emptyList()
    }

    fun getComboSummaryText(): String {
        return getSelectedCombos().joinToString(", ") { "${it.quantity}x ${it.name}" }
    }

    fun incrementCombo(comboId: String) {
        val updated = _combos.value?.map {
            if (it.id == comboId && it.quantity < 10) it.copy(quantity = it.quantity + 1) else it.copy()
        } ?: return
        _combos.value = updated
        recalculateTotal()
    }

    fun decrementCombo(comboId: String) {
        val updated = _combos.value?.map {
            if (it.id == comboId && it.quantity > 0) it.copy(quantity = it.quantity - 1) else it.copy()
        } ?: return
        _combos.value = updated
        recalculateTotal()
    }

    fun clearCombos() {
        val updated = _combos.value?.map { it.copy(quantity = 0) } ?: return
        _combos.value = updated
        recalculateTotal()
    }

    fun applyPromoCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        when (code) {
            "BETA20" -> {
                discount = 0.2
                appliedPromoCode = code
                _promoMessage.value = Event("Đã áp dụng mã giảm giá 20%!")
            }
            "CINEMA10" -> {
                discount = 0.1
                appliedPromoCode = code
                _promoMessage.value = Event("Đã áp dụng mã giảm giá 10%!")
            }
            "" -> {
                discount = 0.0
                appliedPromoCode = null
            }
            else -> {
                _promoMessage.value = Event("Mã giảm giá không hợp lệ")
                return
            }
        }
        recalculateTotal()
    }

    private fun recalculateTotal() {
        val ticketBase = getSelectedSeats().sumOf { it.price }
        val comboBase = getSelectedCombos().sumOf { it.price * it.quantity }
        _ticketTotal.value = ticketBase
        _comboTotal.value = comboBase
        _totalPrice.value = (ticketBase + comboBase) * (1 - discount)
    }

    fun confirmBooking(userId: String) {
        val selected = getSelectedSeats()
        // Couple seats reserve both underlying seat codes (e.g. P01_J1 & P01_J2)
        val seatIds = selected.flatMap { seat ->
            seat.dbSeatCodes.map { code -> "${roomId}_$code" }
        }
        val total = _totalPrice.value ?: 0.0
        val promo = if (discount > 0) appliedPromoCode else null
        val comboNote = getComboSummaryText().ifBlank { null }

        viewModelScope.launch {
            delay(2500) // Simulate payment gateway latency
            val success = bookingRepository.bookTickets(userId, showtimeId, seatIds, total, promo, comboNote)
            if (success) {
                _bookingResult.value = Event(BookingResult.Success(total))
            } else {
                _bookingResult.value = Event(BookingResult.Error("Lỗi khi xử lý đặt vé!"))
            }
        }
    }

    private fun createDefaultCombos(): List<ComboItem> = listOf(
        ComboItem(
            id = "CB01",
            name = "HAUI Combo 1",
            description = "1 Bắp rang bơ lớn (vị ngọt/phô mai) + 1 Nước ngọt size L",
            price = 79000.0,
            tag = "BÁN CHẠY",
            iconRes = R.drawable.ic_combo_set
        ),
        ComboItem(
            id = "CB02",
            name = "Couple Combo",
            description = "1 Bắp rang bơ lớn + 2 Nước ngọt size L cho cặp đôi",
            price = 109000.0,
            tag = "TIẾT KIỆM",
            iconRes = R.drawable.ic_combo_set
        ),
        ComboItem(
            id = "CB03",
            name = "Family Combo",
            description = "2 Bắp rang bơ lớn + 4 Nước ngọt size L dành cho nhóm bạn",
            price = 189000.0,
            tag = "NHÓM BẠN",
            iconRes = R.drawable.ic_combo_set
        ),
        ComboItem(
            id = "CB04",
            name = "Bắp Rang Bơ Lớn",
            description = "Bắp rang bơ nóng giòn size L (Ngọt / Phô mai / Caramel)",
            price = 55000.0,
            iconRes = R.drawable.ic_combo_popcorn
        ),
        ComboItem(
            id = "CB05",
            name = "Nước Ngọt Tươi (Size L)",
            description = "Coca-Cola / Pepsi / Sprite / Fanta mát lạnh ly lớn",
            price = 35000.0,
            iconRes = R.drawable.ic_combo_drink
        ),
        ComboItem(
            id = "CB06",
            name = "Trà Đào Cam Sả / Nước Suối",
            description = "Thức uống giải khát thanh mát không gas",
            price = 25000.0,
            iconRes = R.drawable.ic_combo_drink
        )
    )

    sealed class BookingResult {
        data class Success(val amount: Double) : BookingResult()
        data class Error(val message: String) : BookingResult()
    }

    companion object {
        const val VIP_SURCHARGE = 20000.0
        val STANDARD_ROWS = listOf("A", "B", "C", "D")
        val VIP_ROWS = listOf("E", "F", "G", "H", "I")
    }
}
