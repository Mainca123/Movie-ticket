package com.example.myapplication.ui.admin.account

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Account
import com.example.myapplication.ui.adapter.CustomerAdminAdapter
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class CustomerManagerFragment : Fragment() {

    private val viewModel: AccountManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvCustomers: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var customerAdapter: CustomerAdminAdapter
    private var activeDialog: AlertDialog? = null

    private val statusList = listOf("Đang hoạt động", "Khóa", "Không hoạt động")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_customer_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCustomers = view.findViewById(R.id.rvAdminCustomers)
        etSearch = view.findViewById(R.id.etSearchCustomer)

        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadAllCustomers()
    }

    private fun setupRecyclerView() {
        rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        customerAdapter = CustomerAdminAdapter(emptyList()) { selectedCustomer ->
            showCustomerDialog(selectedCustomer)
        }
        rvCustomers.adapter = customerAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setCustomerSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewModel.customers.observe(viewLifecycleOwner) { customers ->
            if (customers.isEmpty() && etSearch.text.isEmpty()) {
                Toast.makeText(requireContext(), "Hệ thống chưa có khách hàng nào!", Toast.LENGTH_SHORT).show()
            }
            customerAdapter.updateData(customers)
        }

        viewModel.operationMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { (success, message) ->
                val duration = if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                Toast.makeText(requireContext(), message, duration).show()
                if (success) {
                    activeDialog?.dismiss()
                    activeDialog = null
                }
            }
        }
    }

    private fun showCustomerDialog(customer: Account) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_customer_detail, null)

        val tvId = dialogView.findViewById<TextView>(R.id.tvDialogCustomerId)
        val etName = dialogView.findViewById<EditText>(R.id.etDialogCustomerName)
        val etEmail = dialogView.findViewById<EditText>(R.id.etDialogCustomerEmail)
        val etPhone = dialogView.findViewById<EditText>(R.id.etDialogCustomerPhone)
        val etPoints = dialogView.findViewById<EditText>(R.id.etDialogCustomerPoints)
        val spnStatus = dialogView.findViewById<MaterialAutoCompleteTextView>(R.id.spnDialogCustomerStatus)
        val btnUpdate = dialogView.findViewById<Button>(R.id.btnDialogCustomerUpdate)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDialogCustomerDelete)

        tvId.text = customer.id
        etName.setText(customer.name)
        etEmail.setText(customer.email)
        etPhone.setText(customer.phone)
        etPoints.setText(customer.diemThuong.toString())

        spnStatus.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusList))
        spnStatus.setText(customer.trangThai, false)

        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()
        activeDialog = dialog

        btnUpdate.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận")
                .setMessage("Lưu các thay đổi này?")
                .setPositiveButton("Lưu") { _, _ ->
                    val updatedCustomer = Account(
                        id = customer.id,
                        username = customer.username,
                        name = etName.text.toString().trim(),
                        email = etEmail.text.toString().trim(),
                        phone = etPhone.text.toString().trim(),
                        password = customer.password,
                        role = customer.role,
                        sex = customer.sex,
                        trangThai = spnStatus.text.toString(),
                        diemThuong = etPoints.text.toString().toIntOrNull() ?: customer.diemThuong
                    )
                    viewModel.updateAccount(updatedCustomer, isCustomerScreen = true)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Xóa khách hàng")
                .setMessage("Cảnh báo: Nếu khách đã mua vé, hệ thống sẽ chặn không cho xóa (khuyên dùng Khóa). Bạn vẫn muốn thử xóa?")
                .setPositiveButton("Xóa") { _, _ ->
                    viewModel.deleteAccount(customer.id, isCustomerScreen = true)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        dialog.show()
    }
}
