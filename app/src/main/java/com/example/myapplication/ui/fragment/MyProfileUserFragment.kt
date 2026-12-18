package com.example.myapplication.ui.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.ui.activity.LoginActivity
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class MyProfileUserFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private var userId: String = ""
    private var isLoggedIn: Boolean = false

    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhoneDob: TextView
    private lateinit var tvPoints: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_my_profile_user, container, false)

        dbHelper = DatabaseHelper(requireContext())
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        userId = sharedPref.getString("USER_ID", "") ?: ""
        isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)

        tvName = view.findViewById(R.id.tv_profile_name)
        tvEmail = view.findViewById(R.id.tv_profile_email)
        tvPhoneDob = view.findViewById(R.id.tv_profile_phone_dob)
        tvPoints = view.findViewById(R.id.tv_loyalty_points)

        updateUIState(view)
        setupRows(view)
        loadUserData()

        return view
    }

    private fun updateUIState(view: View) {
        val layoutUser = view.findViewById<View>(R.id.layout_profile_header)
        val layoutGuest = view.findViewById<View>(R.id.layout_guest_header)
        val cardLoyalty = view.findViewById<View>(R.id.card_loyalty)
        val sectionMembership = view.findViewById<View>(R.id.card_membership_actions)
        val headerMembership = view.findViewById<View>(R.id.header_membership)
        val sectionPersonal = view.findViewById<View>(R.id.card_personal_actions)
        val headerPersonal = view.findViewById<View>(R.id.header_personal)
        val sectionSettings = view.findViewById<View>(R.id.card_settings_actions)
        val headerSettings = view.findViewById<View>(R.id.header_settings)
        val rowLogout = view.findViewById<View>(R.id.row_logout)

        if (isLoggedIn) {
            layoutUser.visibility = View.VISIBLE
            layoutGuest.visibility = View.GONE
            cardLoyalty.visibility = View.VISIBLE
            sectionMembership.visibility = View.VISIBLE
            headerMembership.visibility = View.VISIBLE
            sectionPersonal.visibility = View.VISIBLE
            headerPersonal.visibility = View.VISIBLE
            sectionSettings.visibility = View.VISIBLE
            headerSettings.visibility = View.VISIBLE
            rowLogout.visibility = View.VISIBLE
        } else {
            layoutUser.visibility = View.GONE
            layoutGuest.visibility = View.VISIBLE
            cardLoyalty.visibility = View.GONE
            sectionMembership.visibility = View.GONE
            headerMembership.visibility = View.GONE
            sectionPersonal.visibility = View.GONE
            headerPersonal.visibility = View.GONE
            
            // In Guest mode, we still might want support, but not logout/notifications usually
            // However, the task says hide "System Settings" entirely if no one is signed in
            sectionSettings.visibility = View.GONE
            headerSettings.visibility = View.GONE
            rowLogout.visibility = View.GONE

            view.findViewById<View>(R.id.btn_login_guest).setOnClickListener {
                startActivity(Intent(requireActivity(), com.example.myapplication.ui.activity.LoginActivity::class.java))
            }
        }
    }

    private fun loadUserData() {
        if (!isLoggedIn) return
        val user = dbHelper.getAccountById(userId)
        user?.let {
            tvName.text = it.name
            tvEmail.text = it.email
            tvPhoneDob.text = "${it.phone} | ${it.dob}"
            tvPoints.text = String.format("%,d", it.diemThuong)
        }
    }

    private fun setupRows(view: View) {
        // Membership QR
        val rowMember = view.findViewById<View>(R.id.row_membership_qr)
        rowMember.findViewById<TextView>(R.id.tv_label).text = "Thẻ thành viên QR"
        rowMember.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_menu_gallery)
        rowMember.setOnClickListener { showMembershipQR() }

        // Vouchers
        val rowVoucher = view.findViewById<View>(R.id.row_vouchers)
        rowVoucher.findViewById<TextView>(R.id.tv_label).text = "Ưu đãi & Voucher của tôi"
        rowVoucher.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.star_on)
        rowVoucher.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, VouchersFragment())
                .addToBackStack(null)
                .commit()
        }

        // Transactions
        val rowTrans = view.findViewById<View>(R.id.row_transactions)
        rowTrans.findViewById<TextView>(R.id.tv_label).text = "Lịch sử giao dịch chi tiết"
        rowTrans.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_menu_recent_history)
        rowTrans.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TransactionHistoryFragment())
                .addToBackStack(null)
                .commit()
        }

        // Notifications
        val rowNotif = view.findViewById<View>(R.id.row_notifications)
        rowNotif.findViewById<TextView>(R.id.tv_label).text = "Cài đặt thông báo rạp"
        rowNotif.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_popup_reminder)
        rowNotif.setOnClickListener { showNotificationSettingsDialog() }

        // Edit Profile
        val rowEdit = view.findViewById<View>(R.id.row_edit_profile)
        rowEdit.findViewById<TextView>(R.id.tv_label).text = "Chỉnh sửa thông tin"
        rowEdit.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_menu_edit)
        rowEdit.setOnClickListener { showEditProfileDialog() }

        // Change Password
        val rowPass = view.findViewById<View>(R.id.row_change_password)
        rowPass.findViewById<TextView>(R.id.tv_label).text = "Đổi mật khẩu"
        rowPass.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_lock_idle_lock)
        rowPass.setOnClickListener { showChangePasswordDialog() }

        // Support
        val rowSupport = view.findViewById<View>(R.id.row_support)
        rowSupport.findViewById<TextView>(R.id.tv_label).text = "Trung tâm hỗ trợ"
        rowSupport.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_menu_help)
        rowSupport.setOnClickListener { showSupportCenterDialog() }

        // Logout
        val rowLogout = view.findViewById<View>(R.id.row_logout)
        rowLogout.findViewById<TextView>(R.id.tv_label).text = "Đăng xuất"
        rowLogout.findViewById<TextView>(R.id.tv_label).setTextColor(requireContext().getColor(R.color.accent_orange))
        rowLogout.findViewById<ImageView>(R.id.iv_icon).setImageResource(android.R.drawable.ic_lock_power_off)
        rowLogout.findViewById<ImageView>(R.id.iv_icon).setColorFilter(requireContext().getColor(R.color.accent_orange))
        rowLogout.setOnClickListener { logout() }
    }

    private fun showMembershipQR() {
        val user = dbHelper.getAccountById(userId) ?: return
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_membership_qr, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomDialog).setView(dialogView).create()

        dialogView.findViewById<TextView>(R.id.tv_member_name).text = user.name
        dialogView.findViewById<TextView>(R.id.tv_member_id).text = "Mã KH: ${user.id}"
        dialogView.findViewById<TextView>(R.id.tv_member_points).text = String.format("%,d", user.diemThuong)
        
        // Hạng thẻ dựa trên điểm
        val rank = when {
            user.diemThuong > 5000 -> "KIM CƯƠNG"
            user.diemThuong > 2000 -> "VÀNG"
            else -> "BẠC"
        }
        dialogView.findViewById<TextView>(R.id.tv_member_rank).text = rank

        // Generate QR Code from User ID
        try {
            val bitMatrix = com.google.zxing.MultiFormatWriter().encode(user.id, com.google.zxing.BarcodeFormat.QR_CODE, 500, 500)
            dialogView.findViewById<ImageView>(R.id.iv_member_qr).setImageBitmap(com.journeyapps.barcodescanner.BarcodeEncoder().createBitmap(bitMatrix))
        } catch (e: Exception) { e.printStackTrace() }

        dialogView.findViewById<View>(R.id.btn_close_qr).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showEditProfileDialog() {
        val user = dbHelper.getAccountById(userId) ?: return
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.et_edit_name)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.et_edit_email)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.et_edit_phone)
        val etDob = dialogView.findViewById<TextInputEditText>(R.id.et_edit_dob)
        val spSex = dialogView.findViewById<android.widget.Spinner>(R.id.sp_edit_gender)

        etName.setText(user.name)
        etEmail.setText(user.email)
        etPhone.setText(user.phone)
        etDob.setText(user.dob)
        
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, arrayOf("Nam", "Nữ"))
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spSex.adapter = adapter
        if (user.sex == "Nữ") spSex.setSelection(1)

        AlertDialog.Builder(requireContext())
            .setTitle("Chỉnh sửa thông tin")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val success = dbHelper.updateProfile(
                    userId,
                    etName.text.toString(),
                    etEmail.text.toString(),
                    etPhone.text.toString(),
                    spSex.selectedItem.toString(),
                    etDob.text.toString()
                )
                if (success) {
                    loadUserData()
                    Toast.makeText(context, "Đã cập nhật", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showChangePasswordDialog() {
        val user = dbHelper.getAccountById(userId) ?: return
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null)
        
        val tilCurrent = dialogView.findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.til_current_password)
        val etCurrent = dialogView.findViewById<TextInputEditText>(R.id.et_current_password)
        
        val tilNew = dialogView.findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.til_new_password)
        val etNew = dialogView.findViewById<TextInputEditText>(R.id.et_new_password)
        
        val tilConfirm = dialogView.findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.til_confirm_password)
        val etConfirm = dialogView.findViewById<TextInputEditText>(R.id.et_confirm_password)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Đổi mật khẩu")
            .setView(dialogView)
            .setPositiveButton("Xác nhận", null) // Set null to handle manually
            .setNegativeButton("Hủy", null)
            .create()

        dialog.setOnShowListener {
            val btnPositive = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnPositive.setOnClickListener {
                val currentPass = etCurrent.text.toString()
                val newPass = etNew.text.toString()
                val confirmPass = etConfirm.text.toString()

                // Reset errors
                tilCurrent.error = null
                tilNew.error = null
                tilConfirm.error = null

                var isValid = true

                if (currentPass != user.password) {
                    tilCurrent.error = "Mật khẩu hiện tại không đúng"
                    isValid = false
                }

                if (newPass.length < 6) {
                    tilNew.error = "Mật khẩu mới phải từ 6 ký tự"
                    isValid = false
                }

                if (newPass != confirmPass) {
                    tilConfirm.error = "Mật khẩu xác nhận không khớp"
                    isValid = false
                }

                if (isValid) {
                    if (dbHelper.changePassword(userId, newPass)) {
                        Toast.makeText(context, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(context, "Có lỗi xảy ra, vui lòng thử lại", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showNotificationSettingsDialog() {
        val sharedPref = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE)
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_notification_settings, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomDialog).setView(dialogView).create()

        val switchPromo = dialogView.findViewById<SwitchMaterial>(R.id.switch_promo)
        val switchReminder = dialogView.findViewById<SwitchMaterial>(R.id.switch_reminder)

        switchPromo.isChecked = sharedPref.getBoolean("promo_notifications", true)
        switchReminder.isChecked = sharedPref.getBoolean("reminder_notifications", true)

        switchPromo.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.edit().putBoolean("promo_notifications", isChecked).apply()
        }

        switchReminder.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.edit().putBoolean("reminder_notifications", isChecked).apply()
        }

        dialogView.findViewById<View>(R.id.btn_close_notif).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showSupportCenterDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_support_center, null)
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomDialog).setView(dialogView).create()

        dialogView.findViewById<View>(R.id.btn_call_hotline).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = android.net.Uri.parse("tel:19001234")
            startActivity(intent)
        }

        dialogView.findViewById<View>(R.id.btn_close_support).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun logout() {
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()
        val intent = Intent(requireActivity(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}