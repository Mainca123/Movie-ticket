package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.adapter.AccountAdminAdapter
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.databinding.DialogAccountDetailBinding
import com.example.myapplication.databinding.FragmentAccountManagerBinding
import com.example.myapplication.model.Account

class AccountManagerFragment : Fragment() {

    private var _binding: FragmentAccountManagerBinding? = null
    private val binding get() = _binding!!

    private lateinit var accountAdapter: AccountAdminAdapter
    private var allAccounts: List<Account> = listOf()
    private lateinit var dbHelper: DatabaseHelper

    private val roleList = listOf("user", "Quản lý tất cả", "Quản lý phim, Quản lý suất chiếu", "Quản lý khách hàng", "Quản lý vé, Quản lý hóa đơn")
    private val statusList = listOf("Đang hoạt động", "Khóa", "Không hoạt động")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAccountManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
        
        setupRecyclerView()
        setupSearch()
        loadData()

        binding.btnOpenAddAccountDialog.setOnClickListener { showAccountDialog(null) }
    }

    private fun setupRecyclerView() {
        accountAdapter = AccountAdminAdapter(listOf()) { selectedAccount ->
            showAccountDialog(selectedAccount)
        }
        binding.rvAdminAccounts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = accountAdapter
        }

        // SWIPE TO DELETE
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val account = allAccounts[position]
                
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Tài Khoản")
                    .setMessage("Bạn có chắc chắn muốn xóa tài khoản ${account.username}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        val res = dbHelper.deleteAccount(account.id)
                        if (res.first) {
                            Toast.makeText(requireContext(), "Đã xóa thành công!", Toast.LENGTH_SHORT).show()
                            loadData()
                        } else {
                            Toast.makeText(requireContext(), res.second, Toast.LENGTH_LONG).show()
                            accountAdapter.notifyItemChanged(position)
                        }
                    }
                    .setNegativeButton("Hủy") { _, _ ->
                        accountAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminAccounts)
    }

    private fun setupSearch() {
        binding.etSearchAccount.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = allAccounts.filter {
                    it.name.lowercase().contains(query) ||
                            it.username.lowercase().contains(query) ||
                            it.id.lowercase().contains(query)
                }
                accountAdapter.updateData(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadData() {
        allAccounts = dbHelper.getAllAccounts()
        accountAdapter.updateData(allAccounts)
    }

    private fun showAccountDialog(account: Account?) {
        val dialogBinding = DialogAccountDetailBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()

        // Setup Dropdowns
        val roleAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, roleList)
        dialogBinding.spnDialogRole.setAdapter(roleAdapter)

        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, statusList)
        dialogBinding.spnDialogStatus.setAdapter(statusAdapter)

        if (account == null) {
            dialogBinding.tvDialogAccountTitle.text = "Thêm Tài Khoản Mới"
            dialogBinding.layoutAccountEditDelete.visibility = View.GONE
            dialogBinding.btnDialogAccountAdd.visibility = View.VISIBLE
            dialogBinding.etDialogUsername.isEnabled = true
            dialogBinding.etDialogAccountId.setText("Tự động cấp")

            dialogBinding.btnDialogAccountAdd.setOnClickListener {
                val user = dialogBinding.etDialogUsername.text.toString().trim()
                val name = dialogBinding.etDialogName.text.toString().trim()
                val pass = dialogBinding.etDialogPassword.text.toString().trim()

                if (user.isEmpty() || name.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(requireContext(), "Nhập đủ Username, Họ Tên và Mật khẩu!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val newAccount = Account(
                    id = "TK" + (1000..9999).random(),
                    username = user,
                    name = name,
                    email = dialogBinding.etDialogEmail.text.toString().trim(),
                    phone = dialogBinding.etDialogPhone.text.toString().trim(),
                    password = pass,
                    role = dialogBinding.spnDialogRole.text.toString(),
                    trangThai = dialogBinding.spnDialogStatus.text.toString()
                )

                if (dbHelper.registerUser(newAccount)) {
                    Toast.makeText(requireContext(), "Thêm thành công!", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                    loadData()
                } else {
                    Toast.makeText(requireContext(), "Username này đã tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            dialogBinding.tvDialogAccountTitle.text = "Chi Tiết Tài Khoản"
            dialogBinding.layoutAccountEditDelete.visibility = View.VISIBLE
            dialogBinding.btnDialogAccountAdd.visibility = View.GONE

            dialogBinding.etDialogAccountId.setText(account.id)
            dialogBinding.etDialogUsername.setText(account.username)
            dialogBinding.etDialogUsername.isEnabled = false
            dialogBinding.etDialogPassword.setText(account.password)
            dialogBinding.etDialogName.setText(account.name)
            dialogBinding.etDialogEmail.setText(account.email)
            dialogBinding.etDialogPhone.setText(account.phone)

            dialogBinding.spnDialogRole.setText(account.role, false)
            dialogBinding.spnDialogStatus.setText(account.trangThai, false)

            dialogBinding.btnDialogAccountEdit.setOnClickListener {
                val name = dialogBinding.etDialogName.text.toString().trim()
                val pass = dialogBinding.etDialogPassword.text.toString().trim()
                
                if (name.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(requireContext(), "Tên và Mật khẩu không được để trống!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                AlertDialog.Builder(requireContext()).setTitle("Xác nhận").setMessage("Lưu các thay đổi này?")
                    .setPositiveButton("Lưu") { _, _ ->
                        val updatedAcc = Account(
                            id = account.id,
                            username = account.username,
                            name = name,
                            email = dialogBinding.etDialogEmail.text.toString().trim(),
                            phone = dialogBinding.etDialogPhone.text.toString().trim(),
                            password = pass,
                            role = dialogBinding.spnDialogRole.text.toString(),
                            sex = account.sex,
                            trangThai = dialogBinding.spnDialogStatus.text.toString()
                        )

                        if (dbHelper.updateAccountAdmin(updatedAcc)) {
                            Toast.makeText(requireContext(), "Đã cập nhật!", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                            loadData()
                        }
                    }.setNegativeButton("Hủy", null).show()
            }

            dialogBinding.btnDialogAccountDelete.setOnClickListener {
                AlertDialog.Builder(requireContext()).setTitle("Xóa tài khoản")
                    .setMessage("Cảnh báo: Nếu tài khoản đã mua vé thì sẽ không xóa được. Vẫn muốn xóa?")
                    .setPositiveButton("Xóa") { _, _ ->
                        val res = dbHelper.deleteAccount(account.id)
                        if (res.first) {
                            Toast.makeText(requireContext(), "Đã xóa thành công!", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                            loadData()
                        } else {
                            Toast.makeText(requireContext(), res.second, Toast.LENGTH_LONG).show()
                        }
                    }.setNegativeButton("Hủy", null).show()
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}