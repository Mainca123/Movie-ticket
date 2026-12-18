package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Ticket
import android.view.ViewGroup.LayoutParams
import android.widget.TextView
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import android.graphics.Bitmap
import android.widget.ImageView
import android.widget.Toast
import com.example.myapplication.ui.activity.LoginActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

class MyTicketsUserFragment : Fragment() {

    private lateinit var rvTickets: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var dbHelper: DatabaseHelper
    private var userId: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_my_tickets_user, container, false)

        dbHelper = DatabaseHelper(requireContext())
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        userId = sharedPref.getString("USER_ID", "") ?: ""
        val isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)

        if (!isLoggedIn) {
            Toast.makeText(requireContext(), "Vui lòng đăng nhập để xem vé!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(requireActivity(), LoginActivity::class.java))
            // Chuyển tab về Home để tránh màn hình trống
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation).selectedItemId = R.id.nav_home
            return view
        }

        rvTickets = view.findViewById(R.id.rv_my_tickets)
        layoutEmpty = view.findViewById(R.id.layout_empty)

        rvTickets.layoutManager = LinearLayoutManager(requireContext())
        loadTickets()

        return view
    }

    private fun loadTickets() {
        val tickets = dbHelper.getTicketsByUserId(userId)
        if (tickets.isEmpty()) {
            layoutEmpty.visibility = View.VISIBLE
            rvTickets.visibility = View.GONE
        } else {
            layoutEmpty.visibility = View.GONE
            rvTickets.visibility = View.VISIBLE
            rvTickets.adapter = TicketUserAdapter(tickets) { ticket ->
                showTicketDetail(ticket)
            }
        }
    }

    private fun showTicketDetail(ticket: Ticket) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_ticket_detail_user, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomDialog)
            .setView(dialogView)
            .create()

        dialogView.findViewById<TextView>(R.id.tv_detail_movie).text = ticket.movieName
        dialogView.findViewById<TextView>(R.id.tv_detail_showtime).text = ticket.showtime
        dialogView.findViewById<TextView>(R.id.tv_detail_room).text = "Phòng: ${ticket.roomName}"
        dialogView.findViewById<TextView>(R.id.tv_detail_seats).text = "Ghế: ${ticket.seatName}"
        dialogView.findViewById<TextView>(R.id.tv_detail_id).text = "Mã vé: ${ticket.id}"

        // Generate QR Code
        try {
            val multiFormatWriter = MultiFormatWriter()
            val bitMatrix = multiFormatWriter.encode(ticket.id, BarcodeFormat.QR_CODE, 500, 500)
            val barcodeEncoder = BarcodeEncoder()
            val bitmap: Bitmap = barcodeEncoder.createBitmap(bitMatrix)
            dialogView.findViewById<ImageView>(R.id.iv_qr_code).setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        dialogView.findViewById<View>(R.id.btn_close).setOnClickListener { dialog.dismiss() }
        dialog.show()
        }
        }