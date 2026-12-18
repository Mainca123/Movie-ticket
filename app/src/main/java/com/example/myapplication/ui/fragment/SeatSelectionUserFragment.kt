package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import com.example.myapplication.R
import com.example.myapplication.adapter.Seat
import com.example.myapplication.adapter.SeatAdapter
import com.example.myapplication.database.DatabaseHelper
import android.content.Context
import android.view.ScaleGestureDetector
import android.view.MotionEvent
import android.widget.EditText
import android.graphics.Bitmap
import android.graphics.Color
import android.widget.ImageView
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SeatSelectionUserFragment : Fragment() {

    private lateinit var rvSeats: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var adapter: SeatAdapter
    private lateinit var dbHelper: DatabaseHelper

    private var ticketPrice: Double = 0.0
    private var showtimeId: String = ""
    private var userId: String = ""
    private var baseTotal: Double = 0.0
    private var discount: Double = 0.0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_seat_selection_user, container, false)

        dbHelper = DatabaseHelper(requireContext())
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        userId = sharedPref.getString("USER_ID", "") ?: ""

        rvSeats = view.findViewById(R.id.rvSeats)
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice)

        // Nhận thông tin từ màn hình Suất chiếu truyền sang
        val movieTitle = arguments?.getString("MOVIE_TITLE") ?: ""
        val stTime = arguments?.getString("ST_TIME") ?: ""
        val stRoom = arguments?.getString("ST_ROOM") ?: ""
        ticketPrice = arguments?.getDouble("ST_PRICE") ?: 0.0
        showtimeId = arguments?.getString("ST_ID") ?: ""

        // Hiển thị Header
        view.findViewById<TextView>(R.id.tvSeatMovieTitle).text = movieTitle
        view.findViewById<TextView>(R.id.tvSeatShowtimeInfo).text = "$stTime | Phòng: $stRoom"

        view.findViewById<View>(R.id.btnBackSeat).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        setupSeatGrid()
        setupZoom(view)
        setupPromo(view)

        // Xử lý nút Tiếp tục thanh toán
        view.findViewById<Button>(R.id.btnCheckout).setOnClickListener {
            val selectedSeats = adapter.getSelectedSeats()
            if (selectedSeats.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng chọn ít nhất 1 ghế!", Toast.LENGTH_SHORT).show()
            } else {
                val roomId = arguments?.getString("ST_ROOM") ?: ""
                val seatIds = selectedSeats.map { "${roomId}_${it.id}" }
                val total = (selectedSeats.size * ticketPrice) * (1 - discount)
                val promo = view.findViewById<EditText>(R.id.etPromoCode).text.toString()
                
                AlertDialog.Builder(requireContext())
                    .setTitle("Xác nhận thông tin")
                    .setMessage("Bạn có chắc muốn đặt ${selectedSeats.size} vé với tổng tiền ${String.format("%,.0f", total)} đ?")
                    .setPositiveButton("Thanh toán") { _, _ ->
                        showMockPaymentDialog(total, seatIds, promo)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        }

        return view
    }

    private fun showMockPaymentDialog(total: Double, seatIds: List<String>, promoCode: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mock_payment, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomDialog)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialogView.findViewById<TextView>(R.id.tv_payment_amount).text = "Tổng tiền: ${String.format("%,.0f", total)} đ"
        
        // Dynamic QR Code Generation
        val ivQrCode = dialogView.findViewById<ImageView>(R.id.iv_qr_code)
        val formattedAmount = String.format("%,.0f", total)
        val qrContent = "Ngân hàng: MB\nSTK: 0353795116\nTổng tiền: $formattedAmount đ\nNội dung: Thanh toan ve phim"
        
        val qrBitmap = generateQRCode(qrContent)
        if (qrBitmap != null) {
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

            lifecycleScope.launch {
                delay(2500) // Simulate network/webhook latency
                
                val success = withContext(Dispatchers.IO) {
                    dbHelper.bookTickets(userId, showtimeId, seatIds, total, if(discount > 0) promoCode else null)
                }

                if (success) {
                    dialog.dismiss()
                    showSuccessDialog(total)
                } else {
                    btnSimulate.isEnabled = true
                    btnSimulate.text = "Giả lập: Đã chuyển khoản"
                    pbLoading.visibility = View.GONE
                    btnCancel.visibility = View.VISIBLE
                    Toast.makeText(context, "Lỗi khi xử lý đặt vé!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun setupSeatGrid() {
        val roomId = arguments?.getString("ST_ROOM") ?: ""
        val occupiedSeats = dbHelper.getOccupiedSeatsByShowtime(showtimeId)
        
        // Tạo 80 ghế (10 hàng, mỗi hàng 8 ghế)
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
        val seatList = mutableListOf<Seat>()

        for (row in rows) {
            for (col in 1..8) {
                val seatLabel = "$row$col"
                val internalId = "${roomId}_$seatLabel"
                val status = if (occupiedSeats.contains(internalId)) 2 else 0
                seatList.add(Seat(seatLabel, status))
            }
        }

        // Cấu hình Grid 8 cột
        rvSeats.layoutManager = GridLayoutManager(requireContext(), 8)

        adapter = SeatAdapter(seatList) {
            updateTotalPrice()
        }
        rvSeats.adapter = adapter
    }

    private fun updateTotalPrice() {
        val count = adapter.getSelectedSeats().size
        baseTotal = count * ticketPrice
        val finalTotal = baseTotal * (1 - discount)
        tvTotalPrice.text = "${String.format("%,.0f", finalTotal)} đ"
    }

    private fun setupZoom(view: View) {
        val zoomContainer = view.findViewById<View>(R.id.zoom_container)
        var scaleFactor = 1.0f
        val scaleGestureDetector = ScaleGestureDetector(requireContext(), object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scaleFactor *= detector.scaleFactor
                scaleFactor = scaleFactor.coerceIn(0.5f, 2.0f)
                rvSeats.scaleX = scaleFactor
                rvSeats.scaleY = scaleFactor
                return true
            }
        })

        zoomContainer.setOnTouchListener { v, event ->
            scaleGestureDetector.onTouchEvent(event)
            v.performClick()
            true
        }
    }

    private fun setupPromo(view: View) {
        val btnApply = view.findViewById<Button>(R.id.btnApplyPromo)
        val btnSelect = view.findViewById<Button>(R.id.btnSelectVoucher)
        val etPromo = view.findViewById<EditText>(R.id.etPromoCode)

        btnSelect.setOnClickListener {
            showVoucherBottomSheet(etPromo)
        }

        btnApply.setOnClickListener {
            val code = etPromo.text.toString().uppercase()
            if (code == "BETA20") {
                discount = 0.2
                Toast.makeText(context, "Đã áp dụng mã giảm giá 20%!", Toast.LENGTH_SHORT).show()
                updateTotalPrice()
            } else if (code == "CINEMA10") {
                discount = 0.1
                Toast.makeText(context, "Đã áp dụng mã giảm giá 10%!", Toast.LENGTH_SHORT).show()
                updateTotalPrice()
            } else if (code.isEmpty()) {
                discount = 0.0
                updateTotalPrice()
            } else {
                Toast.makeText(context, "Mã giảm giá không hợp lệ", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showVoucherBottomSheet(etPromo: EditText) {
        val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_vouchers_list, null)
        bottomSheet.setContentView(sheetView)

        val layoutList = sheetView.findViewById<android.widget.LinearLayout>(R.id.layout_vouchers_list)
        
        // Fetch real vouchers from SQLite
        val vouchers = dbHelper.getAvailableVouchers()

        if (vouchers.isEmpty()) {
            val emptyView = TextView(requireContext())
            emptyView.text = "Bạn không có voucher nào khả dụng"
            emptyView.setPadding(32, 32, 32, 32)
            emptyView.gravity = android.view.Gravity.CENTER
            layoutList.addView(emptyView)
        } else {
            for (v in vouchers) {
                val itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_voucher_selectable, layoutList, false)
                itemView.findViewById<TextView>(R.id.tv_voucher_code).text = v.first
                itemView.findViewById<TextView>(R.id.tv_voucher_desc).text = v.second
                itemView.setOnClickListener {
                    etPromo.setText(v.first)
                    bottomSheet.dismiss()
                    // Auto-apply
                    view?.findViewById<Button>(R.id.btnApplyPromo)?.performClick()
                }
                layoutList.addView(itemView)
            }
        }

        bottomSheet.show()
    }

    private fun showSuccessDialog(amount: Double) {
        AlertDialog.Builder(requireContext(), R.style.CustomDialog)
            .setView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_booking_success, null))
            .setCancelable(false)
            .create()
            .apply {
                show()
                findViewById<TextView>(R.id.tv_success_amount)?.text = "${String.format("%,.0f", amount)} đ"
                findViewById<Button>(R.id.btn_back_home)?.setOnClickListener {
                    dismiss()
                    // Quay về HomeUserFragment
                    requireActivity().supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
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
}