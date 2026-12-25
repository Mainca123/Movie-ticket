package com.example.myapplication.ui.admin.account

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
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Account
import com.example.myapplication.databinding.DialogAccountDetailBinding
import com.example.myapplication.databinding.FragmentAccountManagerBinding
import com.example.myapplication.ui.adapter.AccountAdminAdapter

class AccountManagerFragment : Fragment() {

    private var _binding: FragmentAccountManagerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AccountManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var accountAdapter: AccountAdminAdapter
    private var activeDialog: AlertDialog? = null

    private val roleList = listOf(
        "user",
        "Quản lý tất cả",
        "Quản lý phim, Quản lý suất chiếu",
        "Quản lý khách hàng",
        "Quản lý vé, Quản lý hóa đơn"
    )
    private val statusList = listOf("Đang hoạt động", "Khóa", "Không hoạt động")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAccountManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadAllAccounts()

        binding.btnOpenAddAccountDialog.setOnClickListener { showAccountDialog(null) }
    }

    private fun setupRecyclerView() {
        accountAdapter = AccountAdminAdapter(emptyList()) { selectedAccount ->
            showAccountDialog(selectedAccount)
        }
        binding.rvAdminAccounts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = accountAdapter
        }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val account = accountAdapter.getItemAt(position)

                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Tài Khoản")
                    .setMessage("Bạn có chắc chắn muốn xóa tài khoản ${account.username}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteAccount(account.id, isCustomerScreen = false)
                    }
                    .setNegativeButton("Hủy") { _, _ ->
                        accountAdapter.notifyItemChanged(position)
                    }
                    .setOnCancelListener {
                        accountAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminAccounts)
    }

    private fun setupSearch() {
        binding.etSearchAccount.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setAccountSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewModel.accounts.observe(viewLifecycleOwner) { accounts ->
            accountAdapter.updateData(accounts)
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

    private fun showAccountDialog(account: Account?) {
        val dialogBinding = DialogAccountDetailBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()
        activeDialog = dialog

        dialogBinding.spnDialogRole.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, roleList))
        dialogBinding.spnDialogStatus.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, statusList))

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

                viewModel.addAccount(newAccount)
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

                AlertDialog.Builder(requireContext())
                    .setTitle("Xác nhận")
                    .setMessage("Lưu các thay đổi này?")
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
                            trangThai = dialogBinding.spnDialogStatus.text.toString(),
                            diemThuong = account.diemThuong
                        )
                        viewModel.updateAccount(updatedAcc, isCustomerScreen = false)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            dialogBinding.btnDialogAccountDelete.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa tài khoản")
                    .setMessage("Cảnh báo: Nếu tài khoản đã mua vé thì sẽ không xóa được. Vẫn muốn xóa?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteAccount(account.id, isCustomerScreen = false)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        activeDialog = null
        _binding = null
    }
}
