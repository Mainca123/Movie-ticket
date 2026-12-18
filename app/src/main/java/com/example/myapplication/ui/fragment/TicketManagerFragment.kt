package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Ticket
import com.example.myapplication.adapter.TicketAdminAdapter

class TicketManagerFragment : Fragment() {

    private lateinit var rvTickets: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var ticketAdapter: TicketAdminAdapter
    private var allTickets: List<Ticket> = listOf()
    private lateinit var dbHelper: DatabaseHelper

    private val statusList = listOf("Đã đặt", "Đã thanh toán", "Đã hủy")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_ticket_manager, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvTickets = view.findViewById(R.id.rvAdminTickets)
        etSearch = view.findViewById(R.id.etSearchTicket)

        setupRecyclerView()
        setupSearch()
        loadData()

        return view
    }

    private fun setupRecyclerView() {
        rvTickets.layoutManager = LinearLayoutManager(requireContext())
        ticketAdapter = TicketAdminAdapter(listOf()) { selectedTicket ->
            showTicketDialog(selectedTicket)
        }
        rvTickets.adapter = ticketAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    ticketAdapter.updateData(allTickets)
                } else {
                    val filtered = allTickets.filter {
                        it.id.contains(query, ignoreCase = true) ||
                                it.customerName.contains(query, ignoreCase = true) ||
                                it.movieName.contains(query, ignoreCase = true)
                    }
                    ticketAdapter.updateData(filtered)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadData() {
        allTickets = dbHelper.getAllTickets()
        if (allTickets.isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có vé nào được đặt!", Toast.LENGTH_SHORT).show()
        }
        ticketAdapter.updateData(allTickets)
    }

    private fun showTicketDialog(ticket: Ticket) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_ticket_detail, null)

        val tvId = dialogView.findViewById<TextView>(R.id.tvDialogTicketId)
        val tvMovie = dialogView.findViewById<TextView>(R.id.tvDialogTicketMovie)
        val tvShowtime = dialogView.findViewById<TextView>(R.id.tvDialogTicketShowtime)
        val tvSeat = dialogView.findViewById<TextView>(R.id.tvDialogTicketSeat)
        val tvCustomer = dialogView.findViewById<TextView>(R.id.tvDialogTicketCustomer)
        val tvTime = dialogView.findViewById<TextView>(R.id.tvDialogTicketTime)
        val spnStatus = dialogView.findViewById<Spinner>(R.id.spnDialogTicketStatus)
        val btnUpdate = dialogView.findViewById<Button>(R.id.btnDialogTicketUpdate)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDialogTicketDelete)

        tvId.text = "Mã vé: ${ticket.id}"
        tvMovie.text = "Phim: ${ticket.movieName}"
        tvShowtime.text = "Thời gian chiếu: ${ticket.showtime}"
        tvSeat.text = "Ghế: ${ticket.seatName}"
        tvCustomer.text = "Khách hàng: ${ticket.customerName}"
        tvTime.text = "Lúc đặt: ${ticket.bookingTime}"

        spnStatus.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusList)
        val sIndex = statusList.indexOf(ticket.status)
        if (sIndex >= 0) spnStatus.setSelection(sIndex)

        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()

        btnUpdate.setOnClickListener {
            val newStatus = spnStatus.selectedItem.toString()
            AlertDialog.Builder(requireContext()).setTitle("Cập nhật").setMessage("Đổi trạng thái vé thành '$newStatus'?")
                .setPositiveButton("Lưu") { _, _ ->
                    if (dbHelper.updateTicketStatus(ticket.id, newStatus)) {
                        Toast.makeText(requireContext(), "Đã cập nhật vé!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    } else {
                        Toast.makeText(requireContext(), "Lỗi cập nhật!", Toast.LENGTH_SHORT).show()
                    }
                }.setNegativeButton("Hủy", null).show()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("Xóa vé")
                .setMessage("Bạn có chắc chắn muốn hủy và xóa vé này khỏi hệ thống không?")
                .setPositiveButton("Xóa") { _, _ ->
                    if (dbHelper.deleteTicket(ticket.id)) {
                        Toast.makeText(requireContext(), "Đã xóa vé!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    } else {
                        Toast.makeText(requireContext(), "Lỗi khi xóa vé!", Toast.LENGTH_SHORT).show()
                    }
                }.setNegativeButton("Hủy", null).show()
        }

        dialog.show()
    }
}