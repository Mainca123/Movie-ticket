package com.example.myapplication.ui.admin.invoice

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
import com.example.myapplication.data.model.Invoice
import com.example.myapplication.ui.adapter.InvoiceAdminAdapter

class InvoiceManagerFragment : Fragment() {

    private val viewModel: InvoiceManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvInvoices: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var invoiceAdapter: InvoiceAdminAdapter
    private var activeDialog: AlertDialog? = null

    private val statusList = listOf("Chưa thanh toán", "Đã thanh toán", "Đã hủy")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_invoice_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvInvoices = view.findViewById(R.id.rvAdminInvoices)
        etSearch = view.findViewById(R.id.etSearchInvoice)

        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadInvoices()
    }

    private fun setupRecyclerView() {
        rvInvoices.layoutManager = LinearLayoutManager(requireContext())
        invoiceAdapter = InvoiceAdminAdapter(emptyList()) { selectedInvoice ->
            showInvoiceDialog(selectedInvoice)
        }
        rvInvoices.adapter = invoiceAdapter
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
        viewModel.invoices.observe(viewLifecycleOwner) { invoices ->
            if (invoices.isEmpty() && etSearch.text.isEmpty()) {
                Toast.makeText(requireContext(), "Chưa có hóa đơn nào!", Toast.LENGTH_SHORT).show()
            }
            invoiceAdapter.updateData(invoices)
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

    private fun showInvoiceDialog(invoice: Invoice) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_invoice_detail, null)

        val tvId = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceId)
        val tvCustomer = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceCustomer)
        val tvDate = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceDate)
        val tvNote = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceNote)
        val tvTotal = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceTotal)
        val spnStatus = dialogView.findViewById<Spinner>(R.id.spnDialogInvoiceStatus)
        val btnUpdate = dialogView.findViewById<Button>(R.id.btnDialogInvoiceUpdate)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDialogInvoiceDelete)

        tvId.text = "Mã HĐ: ${invoice.id}"
        tvCustomer.text = "Khách hàng: ${invoice.customerName}"
        tvDate.text = "Ngày lập: ${invoice.date}"
        tvNote.text = if (invoice.note.isNotBlank()) "Chi tiết: ${invoice.note}" else "Chi tiết: Chỉ mua vé xem phim"
        tvTotal.text = "Tổng tiền: ${String.format("%,.0f", invoice.totalAmount)} VNĐ"

        spnStatus.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusList)
        val sIndex = statusList.indexOf(invoice.status)
        if (sIndex >= 0) spnStatus.setSelection(sIndex)

        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()
        activeDialog = dialog

        btnUpdate.setOnClickListener {
            val newStatus = spnStatus.selectedItem.toString()
            AlertDialog.Builder(requireContext())
                .setTitle("Cập nhật")
                .setMessage("Lưu thay đổi trạng thái hóa đơn?")
                .setPositiveButton("Lưu") { _, _ ->
                    viewModel.updateInvoiceStatus(invoice.id, newStatus)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Xóa hóa đơn")
                .setMessage("Bạn có chắc chắn muốn xóa vĩnh viễn hóa đơn này không?")
                .setPositiveButton("Xóa") { _, _ ->
                    viewModel.deleteInvoice(invoice.id)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        dialog.show()
    }
}
