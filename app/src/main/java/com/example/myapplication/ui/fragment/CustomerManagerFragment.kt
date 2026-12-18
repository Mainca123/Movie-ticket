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
import com.example.myapplication.model.Account
import com.example.myapplication.adapter.CustomerAdminAdapter

class CustomerManagerFragment : Fragment() {

    private lateinit var rvCustomers: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var customerAdapter: CustomerAdminAdapter
    private var allCustomers: List<Account> = listOf()
    private lateinit var dbHelper: DatabaseHelper

    private val statusList = listOf("Đang hoạt động", "Khóa", "Không hoạt động")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_customer_manager, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvCustomers = view.findViewById(R.id.rvAdminCustomers)
        etSearch = view.findViewById(R.id.etSearchCustomer)
        
        setupRecyclerView()
        setupSearch()
        loadData()

        return view
    }

    private fun setupRecyclerView() {
        rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        customerAdapter = CustomerAdminAdapter(listOf()) { selectedCustomer ->
            showCustomerDialog(selectedCustomer)
        }
        rvCustomers.adapter = customerAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    customerAdapter.updateData(allCustomers)
                } else {
                    val filtered = allCustomers.filter {
                        it.name.contains(query, ignoreCase = true) ||
                                it.phone.contains(query, ignoreCase = true) ||
                                it.id.contains(query, ignoreCase = true)
                    }
                    customerAdapter.updateData(filtered)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadData() {
        allCustomers = dbHelper.getAllCustomers()
        if (allCustomers.isEmpty()) {
            Toast.makeText(requireContext(), "Hệ thống chưa có khách hàng nào!", Toast.LENGTH_SHORT).show()
        }
        customerAdapter.updateData(allCustomers)
    }

    private fun showCustomerDialog(customer: Account) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_customer_detail, null)

        val tvId = dialogView.findViewById<TextView>(R.id.tvDialogCustomerId)
        val etName = dialogView.findViewById<EditText>(R.id.etDialogCustomerName)
        val etEmail = dialogView.findViewById<EditText>(R.id.etDialogCustomerEmail)
        val etPhone = dialogView.findViewById<EditText>(R.id.etDialogCustomerPhone)
        val etPoints = dialogView.findViewById<EditText>(R.id.etDialogCustomerPoints)
        val spnStatus = dialogView.findViewById<com.google.android.material.textfield.MaterialAutoCompleteTextView>(R.id.spnDialogCustomerStatus)
        val btnUpdate = dialogView.findViewById<Button>(R.id.btnDialogCustomerUpdate)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDialogCustomerDelete)

        // Đổ dữ liệu cũ lên form
        tvId.text = customer.id
        etName.setText(customer.name)
        etEmail.setText(customer.email)
        etPhone.setText(customer.phone)
        etPoints.setText(customer.diemThuong.toString())

        spnStatus.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusList))
        spnStatus.setText(customer.trangThai, false)

        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()

        // Xử lý Cập nhật
        btnUpdate.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("Xác nhận").setMessage("Lưu các thay đổi này?")
                .setPositiveButton("Lưu") { _, _ ->
                    val updatedCustomer = Account(
                        id = customer.id,
                        username = customer.username,
                        name = etName.text.toString().trim(),
                        email = etEmail.text.toString().trim(),
                        phone = etPhone.text.toString().trim(),
                        password = customer.password,
                        role = customer.role, // Giữ nguyên role 'user'
                        sex = customer.sex,
                        trangThai = spnStatus.text.toString(),
                        diemThuong = etPoints.text.toString().toIntOrNull() ?: customer.diemThuong
                    )

                    if (dbHelper.updateAccountAdmin(updatedCustomer)) {
                        Toast.makeText(requireContext(), "Đã cập nhật thông tin khách!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData() // Tải lại danh sách
                    } else {
                        Toast.makeText(requireContext(), "Lỗi khi cập nhật!", Toast.LENGTH_SHORT).show()
                    }
                }.setNegativeButton("Hủy", null).show()
        }

        // Xử lý Xóa
        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("Xóa khách hàng")
                .setMessage("Cảnh báo: Nếu khách đã mua vé, hệ thống sẽ chặn không cho xóa (khuyên dùng Khóa). Bạn vẫn muốn thử xóa?")
                .setPositiveButton("Xóa") { _, _ ->
                    val res = dbHelper.deleteAccount(customer.id)
                    if (res.first) {
                        Toast.makeText(requireContext(), "Đã xóa khách hàng!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    } else {
                        // Nếu khách đã mua vé, hiện câu thông báo chặn của DatabaseHelper
                        Toast.makeText(requireContext(), res.second, Toast.LENGTH_LONG).show()
                    }
                }.setNegativeButton("Hủy", null).show()
        }

        dialog.show()
    }
}