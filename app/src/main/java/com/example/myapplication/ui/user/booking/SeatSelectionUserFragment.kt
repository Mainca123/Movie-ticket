package com.example.myapplication.ui.user.booking

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.SeatType
import com.example.myapplication.ui.adapter.ComboAdapter
import com.example.myapplication.ui.adapter.SeatAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class SeatSelectionUserFragment : Fragment() {

    private val viewModel: SeatSelectionViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvSeats: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var tvSelectedSeatsSummary: TextView
    private lateinit var tvHoldTimer: TextView
    private lateinit var tvSelectCombo: TextView
    private lateinit var tvSelectPromo: TextView
    private lateinit var adapter: SeatAdapter
    private var userId: String = ""
    private var activePaymentDialog: AlertDialog? = null
    private var activeComboSheet: BottomSheetDialog? = null
    private var activeComboAdapter: ComboAdapter? = null
    private var activeComboBreakdown: TextView? = null
    private var activeComboGrandTotal: TextView? = null
    private var holdCountDownTimer: CountDownTimer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_seat_selection_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = (requireActivity().application as MovieApplication).sessionManager
        userId = sessionManager.userId

        rvSeats = view.findViewById(R.id.rvSeats)
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice)
        tvSelectedSeatsSummary = view.findViewById(R.id.tvSelectedSeatsSummary)
        tvHoldTimer = view.findViewById(R.id.tvHoldTimer)
        tvSelectCombo = view.findViewById(R.id.tvSelectCombo)
        tvSelectPromo = view.findViewById(R.id.tvSelectPromo)

        val movieTitle = arguments?.getString("MOVIE_TITLE") ?: ""
        val cinemaName = arguments?.getString("CINEMA_NAME") ?: "HAUI Minh Khai"
        val stDate = arguments?.getString("ST_DATE") ?: ""
        val stTime = arguments?.getString("ST_TIME") ?: ""
        val stRoom = arguments?.getString("ST_ROOM") ?: ""
        val ticketPrice = arguments?.getDouble("ST_PRICE") ?: 0.0
        val showtimeId = arguments?.getString("ST_ID") ?: ""

        val shortTime = stTime.take(5).ifEmpty { stTime }
        val vipPrice = ticketPrice + SeatSelectionViewModel.VIP_SURCHARGE
        val couplePrice = vipPrice * 2

        view.findViewById<TextView>(R.id.tvSeatCinemaName).text = cinemaName
        view.findViewById<TextView>(R.id.tvSeatMovieTitle).text = movieTitle
        val dateSegment = if (stDate.isNotBlank()) " | $stDate" else ""
        view.findViewById<TextView>(R.id.tvSeatShowtimeInfo).text =
            "$shortTime$dateSegment | Phòng $stRoom | 2D Phụ đề"

        view.findViewById<TextView>(R.id.tvLegendStandard).text =
            "Ghế thường (${(ticketPrice / 1000).toInt()}k)"
        view.findViewById<TextView>(R.id.tvLegendVip).text =
            "Ghế VIP (${(vipPrice / 1000).toInt()}k)"
        view.findViewById<TextView>(R.id.tvLegendCouple).text =
            "Ghế Couple (${(couplePrice / 1000).toInt()}k)"

        val tvSeatInfoDetail = view.findViewById<TextView>(R.id.tvSeatInfoDetail)
        tvSeatInfoDetail.paintFlags = tvSeatInfoDetail.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        tvSeatInfoDetail.setOnClickListener {
            showSeatInfoDialog(ticketPrice, vipPrice, couplePrice)
        }

        view.findViewById<View>(R.id.btnBackSeat).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
        view.findViewById<View>(R.id.tvChangeShowtime).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
        view.findViewById<View>(R.id.btnSeatHome).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }

        tvSelectCombo.setOnClickListener {
            showComboSelectionBottomSheet(proceedToConfirmAfter = false)
        }
        tvSelectPromo.setOnClickListener {
            showVoucherBottomSheet()
        }

        setupSeatGrid()
        setupZoom(view)
        setupCheckout(view)
        observeViewModel()

        viewModel.initShowtime(showtimeId, stRoom, ticketPrice)
    }

    private fun setupSeatGrid() {
        adapter = SeatAdapter { seatIndex ->
            viewModel.toggleSeat(seatIndex)
        }
        val gridLayoutManager = GridLayoutManager(requireContext(), 8).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return adapter.getSpanSize(position)
                }
            }
        }
        rvSeats.layoutManager = gridLayoutManager
        rvSeats.adapter = adapter
    }

    private fun setupCheckout(view: View) {
        view.findViewById<Button>(R.id.btnCheckout).setOnClickListener {
            val selectedSeats = viewModel.getSelectedSeats()
            if (selectedSeats.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng chọn ít nhất 1 ghế!", Toast.LENGTH_SHORT).show()
            } else {
                showComboSelectionBottomSheet(proceedToConfirmAfter = true)
            }
        }
    }

    private fun showComboSelectionBottomSheet(proceedToConfirmAfter: Boolean) {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_combo_selection, null)
        bottomSheet.setContentView(sheetView)

        val rvComboList = sheetView.findViewById<RecyclerView>(R.id.rvComboList)
        val tvBreakdown = sheetView.findViewById<TextView>(R.id.tvComboBreakdown)
        val tvGrandTotal = sheetView.findViewById<TextView>(R.id.tvComboGrandTotal)
        val tvSkip = sheetView.findViewById<TextView>(R.id.tvSkipCombo)
        val btnProceed = sheetView.findViewById<Button>(R.id.btnComboProceedPayment)

        btnProceed.text = if (proceedToConfirmAfter) "Tiếp tục thanh toán" else "Xác nhận chọn bỏng nước"
        tvSkip.visibility = if (proceedToConfirmAfter) View.VISIBLE else View.GONE

        val comboAdapter = ComboAdapter(
            combos = viewModel.combos.value ?: emptyList(),
            onIncrement = { viewModel.incrementCombo(it) },
            onDecrement = { viewModel.decrementCombo(it) }
        )
        rvComboList.layoutManager = LinearLayoutManager(requireContext())
        rvComboList.adapter = comboAdapter

        activeComboSheet = bottomSheet
        activeComboAdapter = comboAdapter
        activeComboBreakdown = tvBreakdown
        activeComboGrandTotal = tvGrandTotal
        updateComboSheetTotals()

        tvSkip.setOnClickListener {
            viewModel.clearCombos()
            bottomSheet.dismiss()
            showBookingConfirmationDialog()
        }

        btnProceed.setOnClickListener {
            bottomSheet.dismiss()
            if (proceedToConfirmAfter) {
                showBookingConfirmationDialog()
            }
        }

        bottomSheet.setOnDismissListener {
            activeComboSheet = null
            activeComboAdapter = null
            activeComboBreakdown = null
            activeComboGrandTotal = null
        }

        bottomSheet.show()
    }

    private fun updateComboSheetTotals() {
        val ticketVal = viewModel.ticketTotal.value ?: 0.0
        val comboVal = viewModel.comboTotal.value ?: 0.0
        val grandVal = viewModel.totalPrice.value ?: 0.0
        activeComboBreakdown?.text =
            "Tiền vé: ${String.format("%,.0f", ticketVal)}đ • Bỏng nước: ${String.format("%,.0f", comboVal)}đ"
        activeComboGrandTotal?.text = "${String.format("%,.0f", grandVal)}đ"
    }

    private fun showBookingConfirmationDialog() {
        val selectedSeats = viewModel.getSelectedSeats()
        if (selectedSeats.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng chọn ít nhất 1 ghế!", Toast.LENGTH_SHORT).show()
            return
        }
        val total = viewModel.totalPrice.value ?: 0.0
        val ticketVal = viewModel.ticketTotal.value ?: 0.0
        val comboVal = viewModel.comboTotal.value ?: 0.0

        val standardCount = selectedSeats.count { it.type == SeatType.STANDARD }
        val vipCount = selectedSeats.count { it.type == SeatType.VIP }
        val coupleCount = selectedSeats.count { it.type == SeatType.COUPLE }
        val seatDetails = selectedSeats.joinToString(", ") {
            val typeLabel = when (it.type) {
                SeatType.STANDARD -> "Thường"
                SeatType.VIP -> "VIP"
                SeatType.COUPLE -> "Couple"
            }
            "${it.id} ($typeLabel)"
        }
        val breakdown = buildList {
            if (standardCount > 0) add("$standardCount ghế Thường")
            if (vipCount > 0) add("$vipCount ghế VIP")
            if (coupleCount > 0) add("$coupleCount ghế Couple")
        }.joinToString(" + ")

        val comboSummary = viewModel.getComboSummaryText()
        val message = buildString {
            append("Ghế đã chọn: $seatDetails\n")
            append("Loại vé: $breakdown (${String.format("%,.0f", ticketVal)}đ)\n")
            if (comboSummary.isNotBlank()) {
                append("Bỏng & nước: $comboSummary (${String.format("%,.0f", comboVal)}đ)\n")
            }
            append("\nTổng thanh toán: ${String.format("%,.0f", total)}đ")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Xác nhận đặt vé")
            .setMessage(message)
            .setPositiveButton("Thanh toán") { _, _ ->
                showMockPaymentDialog(total)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.seats.observe(viewLifecycleOwner) { seatList ->
            adapter.updateSeats(seatList)
            val selected = seatList.filter { it.status == 1 }
            if (selected.isEmpty()) {
                tvSelectedSeatsSummary.text = "Chưa chọn ghế"
                stopHoldTimer()
            } else {
                val labels = selected.joinToString(", ") {
                    when (it.type) {
                        SeatType.STANDARD -> it.id
                        SeatType.VIP -> "${it.id}★"
                        SeatType.COUPLE -> "${it.id}♥"
                    }
                }
                tvSelectedSeatsSummary.text = "Ghế (${selected.size}): $labels"
                startHoldTimerIfNeeded()
            }
        }

        viewModel.combos.observe(viewLifecycleOwner) { comboList ->
            activeComboAdapter?.updateData(comboList)
            val totalQty = comboList.sumOf { it.quantity }
            tvSelectCombo.text = if (totalQty > 0) "🍿 Bỏng nước ($totalQty)" else "🍿 Bỏng nước"
            updateComboSheetTotals()
        }

        viewModel.totalPrice.observe(viewLifecycleOwner) { total ->
            tvTotalPrice.text = "${String.format("%,.0f", total)}đ"
            updateComboSheetTotals()
        }

        viewModel.promoMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.bookingResult.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { result ->
                when (result) {
                    is SeatSelectionViewModel.BookingResult.Success -> {
                        activePaymentDialog?.dismiss()
                        activePaymentDialog = null
                        showSuccessDialog(result.amount)
                    }
                    is SeatSelectionViewModel.BookingResult.Error -> {
                        activePaymentDialog?.let { dialog ->
                            dialog.findViewById<Button>(R.id.btn_simulate_paid)?.apply {
                                isEnabled = true
                                text = "Giả lập: Đã chuyển khoản"
                            }
                            dialog.findViewById<View>(R.id.pb_payment_loading)?.visibility = View.GONE
                            dialog.findViewById<View>(R.id.btn_cancel_payment)?.visibility = View.VISIBLE
                        }
                        Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showSeatInfoDialog(standardPrice: Double, vipPrice: Double, couplePrice: Double) {
        val message = buildString {
            append("• Ghế Thường (Hàng A - D, gần màn hình): ${String.format("%,.0f", standardPrice)}đ / ghế\n\n")
            append("• Ghế VIP (Hàng E - I, tầm nhìn trung tâm): ${String.format("%,.0f", vipPrice)}đ / ghế\n\n")
            append("• Ghế Couple (Hàng J, cuối rạp - ghế đôi): ${String.format("%,.0f", couplePrice)}đ / cặp (= 2 ghế VIP)\n\n")
            append("• Ghế Đang giữ (viền nét đứt xanh): đang được khách khác giữ chỗ chờ thanh toán.\n")
            append("• Cửa vào nằm ở cuối rạp (trái), Cửa ra ở gần màn hình (phải).")
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Chi tiết loại ghế & giá vé")
            .setMessage(message)
            .setPositiveButton("Đã hiểu", null)
            .show()
    }

    private fun showMockPaymentDialog(total: Double) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mock_payment, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomDialog)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        activePaymentDialog = dialog

        dialogView.findViewById<TextView>(R.id.tv_payment_amount).text = "Tổng tiền: ${String.format("%,.0f", total)} đ"

        val ivQrCode = dialogView.findViewById<ImageView>(R.id.iv_qr_code)
        val formattedAmount = String.format("%,.0f", total)
        val qrContent = "Ngân hàng: MB\nSTK: 0353795116\nTổng tiền: $formattedAmount đ\nNội dung: Thanh toan ve phim"

        generateQRCode(qrContent)?.let { qrBitmap ->
            ivQrCode.setImageBitmap(qrBitmap)
            ivQrCode.setBackgroundColor(Color.TRANSPARENT)
        }

        val btnSimulate = dialogView.findViewById<Button>(R.id.btn_simulate_paid)
        val pbLoading = dialogView.findViewById<View>(R.id.pb_payment_loading)
        val btnCancel = dialogView.findViewById<View>(R.id.btn_cancel_payment)

        btnSimulate.setOnClickListener {
            btnSimulate.isEnabled = false
            btnSimulate.text = "Đang chờ ngân hàng xác nhận..."
            pbLoading.visibility = View.VISIBLE
            btnCancel.visibility = View.GONE
            viewModel.confirmBooking(userId)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
            activePaymentDialog = null
        }
        dialog.show()
    }

    private fun setupZoom(view: View) {
        val zoomContainer = view.findViewById<View>(R.id.zoom_container)
        var scaleFactor = 1.0f
        val scaleGestureDetector = ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    scaleFactor *= detector.scaleFactor
                    scaleFactor = scaleFactor.coerceIn(0.75f, 1.8f)
                    rvSeats.scaleX = scaleFactor
                    rvSeats.scaleY = scaleFactor
                    return true
                }
            }
        )

        zoomContainer.setOnTouchListener { v, event ->
            scaleGestureDetector.onTouchEvent(event)
            v.performClick()
            true
        }
    }

    private fun showVoucherBottomSheet() {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_vouchers_list, null)
        bottomSheet.setContentView(sheetView)

        val layoutList = sheetView.findViewById<LinearLayout>(R.id.layout_vouchers_list)
        val vouchers = viewModel.vouchers.value ?: emptyList()

        // Manual promo input row at top of voucher sheet
        val inputRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }
        val etManualCode = EditText(requireContext()).apply {
            hint = "Nhập mã (VD: BETA20, CINEMA10)"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            isSingleLine = true
        }
        val btnApplyManual = Button(requireContext()).apply {
            text = "Áp dụng"
            setOnClickListener {
                val code = etManualCode.text.toString().trim().uppercase()
                viewModel.applyPromoCode(code)
                if (code == "BETA20" || code == "CINEMA10") {
                    tvSelectPromo.text = "Mã: $code ✓"
                    bottomSheet.dismiss()
                }
            }
        }
        inputRow.addView(etManualCode)
        inputRow.addView(btnApplyManual)
        layoutList.addView(inputRow)

        if (vouchers.isEmpty()) {
            val emptyView = TextView(requireContext()).apply {
                text = "Bạn không có voucher nào khả dụng"
                setPadding(32, 32, 32, 32)
                gravity = Gravity.CENTER
            }
            layoutList.addView(emptyView)
        } else {
            for (v in vouchers) {
                val itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_voucher_selectable, layoutList, false)
                itemView.findViewById<TextView>(R.id.tv_voucher_code).text = v.first
                itemView.findViewById<TextView>(R.id.tv_voucher_desc).text = v.second
                itemView.setOnClickListener {
                    viewModel.applyPromoCode(v.first)
                    tvSelectPromo.text = "Mã: ${v.first} ✓"
                    bottomSheet.dismiss()
                }
                layoutList.addView(itemView)
            }
        }

        bottomSheet.show()
    }

    private fun showSuccessDialog(amount: Double) {
        stopHoldTimer()
        AlertDialog.Builder(requireContext(), R.style.CustomDialog)
            .setView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_booking_success, null))
            .setCancelable(false)
            .create()
            .apply {
                show()
                findViewById<TextView>(R.id.tv_success_amount)?.text = "${String.format("%,.0f", amount)} đ"
                findViewById<Button>(R.id.btn_back_home)?.setOnClickListener {
                    dismiss()
                    requireActivity().supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                }
            }
    }

    private fun generateQRCode(content: String): Bitmap? {
        return try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun startHoldTimerIfNeeded() {
        if (holdCountDownTimer != null) return
        tvHoldTimer.visibility = View.VISIBLE
        holdCountDownTimer = object : CountDownTimer(5 * 60 * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                if (!isAdded) return
                val totalSeconds = millisUntilFinished / 1000
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60
                tvHoldTimer.text = String.format("⏳ %02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                if (!isAdded) return
                stopHoldTimer()
                viewModel.clearSelectedSeats()
                Toast.makeText(
                    requireContext(),
                    "Hết thời gian giữ ghế (5 phút). Vui lòng chọn lại ghế!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.start()
    }

    private fun stopHoldTimer() {
        holdCountDownTimer?.cancel()
        holdCountDownTimer = null
        if (::tvHoldTimer.isInitialized) {
            tvHoldTimer.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        stopHoldTimer()
        activeComboSheet?.dismiss()
        activeComboSheet = null
        activeComboAdapter = null
        activeComboBreakdown = null
        activeComboGrandTotal = null
        activePaymentDialog?.dismiss()
        activePaymentDialog = null
        super.onDestroyView()
    }
}
