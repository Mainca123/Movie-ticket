package com.example.myapplication.ui.admin.ticket

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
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
import com.example.myapplication.ui.adapter.TicketAdminAdapter

class TicketManagerFragment : Fragment() {

    private val viewModel: TicketManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvTickets: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var ticketAdapter: TicketAdminAdapter
    private var activeDialog: AlertDialog? = null

    private val statusList = listOf("Đang giữ", "Đã đặt", "Đã thanh toán", "Đã hủy")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_ticket_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvTickets = view.findViewById(R.id.rvAdminTickets)
        etSearch = view.findViewById(R.id.etSearchTicket)

        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadTickets()
    }

    private fun setupRecyclerView() {
        rvTickets.layoutManager = LinearLayoutManager(requireContext())
        ticketAdapter = TicketAdminAdapter(emptyList()) { selectedTicket ->
            showTicketDialog(selectedTicket)
        }
        rvTickets.adapter = ticketAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewModel.tickets.observe(viewLifecycleOwner) { tickets ->
            if (tickets.isEmpty() && etSearch.text.isEmpty()) {
                Toast.makeText(requireContext(), "Chưa có vé nào được đặt!", Toast.LENGTH_SHORT).show()
            }
            ticketAdapter.updateData(tickets)
        }

        viewModel.operationMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { (success, message) ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                if (success) {
                    activeDialog?.dismiss()
                    activeDialog = null
                }
            }
        }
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
        activeDialog = dialog

        btnUpdate.setOnClickListener {
            val newStatus = spnStatus.selectedItem.toString()
            AlertDialog.Builder(requireContext())
                .setTitle("Cập nhật")
                .setMessage("Đổi trạng thái vé thành '$newStatus'?")
                .setPositiveButton("Lưu") { _, _ ->
                    viewModel.updateTicketStatus(ticket.id, newStatus)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Xóa vé")
                .setMessage("Bạn có chắc chắn muốn hủy và xóa vé này khỏi hệ thống không?")
                .setPositiveButton("Xóa") { _, _ ->
                    viewModel.deleteTicket(ticket.id)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        dialog.show()
    }
}
