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
import com.example.myapplication.model.Invoice
import com.example.myapplication.adapter.InvoiceAdminAdapter

class InvoiceManagerFragment : Fragment() {

    private lateinit var rvInvoices: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var invoiceAdapter: InvoiceAdminAdapter
    private var allInvoices: List<Invoice> = listOf()
    private lateinit var dbHelper: DatabaseHelper

    private val statusList = listOf("Chưa thanh toán", "Đã thanh toán", "Đã hủy")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_invoice_manager, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvInvoices = view.findViewById(R.id.rvAdminInvoices)
        etSearch = view.findViewById(R.id.etSearchInvoice)

        setupRecyclerView()
        setupSearch()
        loadData()

        return view
    }

    private fun setupRecyclerView() {
        rvInvoices.layoutManager = LinearLayoutManager(requireContext())
        invoiceAdapter = InvoiceAdminAdapter(listOf()) { selectedInvoice ->
            showInvoiceDialog(selectedInvoice)
        }
        rvInvoices.adapter = invoiceAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    invoiceAdapter.updateData(allInvoices)
                } else {
                    val filtered = allInvoices.filter {
                        it.id.contains(query, ignoreCase = true) ||
                                it.customerName.contains(query, ignoreCase = true)
                    }
                    invoiceAdapter.updateData(filtered)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadData() {
        allInvoices = dbHelper.getAllInvoices()
        if (allInvoices.isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có hóa đơn nào!", Toast.LENGTH_SHORT).show()
        }
        invoiceAdapter.updateData(allInvoices)
    }

    private fun showInvoiceDialog(invoice: Invoice) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_invoice_detail, null)

        val tvId = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceId)
        val tvCustomer = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceCustomer)
        val tvDate = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceDate)
        val tvTotal = dialogView.findViewById<TextView>(R.id.tvDialogInvoiceTotal)
        val spnStatus = dialogView.findViewById<Spinner>(R.id.spnDialogInvoiceStatus)
        val btnUpdate = dialogView.findViewById<Button>(R.id.btnDialogInvoiceUpdate)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDialogInvoiceDelete)

        tvId.text = "Mã HĐ: ${invoice.id}"
        tvCustomer.text = "Khách hàng: ${invoice.customerName}"
        tvDate.text = "Ngày lập: ${invoice.date}"
        tvTotal.text = "Tổng tiền: ${String.format("%,.0f", invoice.totalAmount)} VNĐ"

        spnStatus.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusList)
        val sIndex = statusList.indexOf(invoice.status)
        if (sIndex >= 0) spnStatus.setSelection(sIndex)

        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()

        btnUpdate.setOnClickListener {
            val newStatus = spnStatus.selectedItem.toString()
            AlertDialog.Builder(requireContext()).setTitle("Cập nhật").setMessage("Lưu thay đổi trạng thái hóa đơn?")
                .setPositiveButton("Lưu") { _, _ ->
                    if (dbHelper.updateInvoiceStatus(invoice.id, newStatus)) {
                        Toast.makeText(requireContext(), "Đã cập nhật!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    } else Toast.makeText(requireContext(), "Lỗi cập nhật!", Toast.LENGTH_SHORT).show()
                }.setNegativeButton("Hủy", null).show()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("Xóa hóa đơn")
                .setMessage("Bạn có chắc chắn muốn xóa vĩnh viễn hóa đơn này không?")
                .setPositiveButton("Xóa") { _, _ ->
                    if (dbHelper.deleteInvoice(invoice.id)) {
                        Toast.makeText(requireContext(), "Đã xóa hóa đơn!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    } else Toast.makeText(requireContext(), "Lỗi khi xóa!", Toast.LENGTH_SHORT).show()
                }.setNegativeButton("Hủy", null).show()
        }

        dialog.show()
    }
}