package com.example.myapplication.ui.user.ticket

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Ticket
import com.example.myapplication.ui.adapter.TicketUserAdapter
import com.example.myapplication.ui.auth.LoginActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

class MyTicketsUserFragment : Fragment() {

    private val viewModel: MyTicketsViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvTickets: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var ticketAdapter: TicketUserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_my_tickets_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = (requireActivity().application as MovieApplication).sessionManager
        if (!sessionManager.isLoggedIn) {
            Toast.makeText(requireContext(), "Vui lòng đăng nhập để xem vé!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(requireActivity(), LoginActivity::class.java))
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation).selectedItemId = R.id.nav_home
            return
        }

        rvTickets = view.findViewById(R.id.rv_my_tickets)
        layoutEmpty = view.findViewById(R.id.layout_empty)

        rvTickets.layoutManager = LinearLayoutManager(requireContext())
        ticketAdapter = TicketUserAdapter(emptyList()) { ticket ->
            showTicketDetail(ticket)
        }
        rvTickets.adapter = ticketAdapter

        viewModel.tickets.observe(viewLifecycleOwner) { tickets ->
            if (tickets.isEmpty()) {
                layoutEmpty.visibility = View.VISIBLE
                rvTickets.visibility = View.GONE
            } else {
                layoutEmpty.visibility = View.GONE
                rvTickets.visibility = View.VISIBLE
                ticketAdapter.updateData(tickets)
            }
        }

        viewModel.loadUserTickets(sessionManager.userId)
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

        try {
            val bitMatrix = MultiFormatWriter().encode(ticket.id, BarcodeFormat.QR_CODE, 500, 500)
            val bitmap: Bitmap = BarcodeEncoder().createBitmap(bitMatrix)
            dialogView.findViewById<ImageView>(R.id.iv_qr_code).setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        dialogView.findViewById<View>(R.id.btn_close).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}
