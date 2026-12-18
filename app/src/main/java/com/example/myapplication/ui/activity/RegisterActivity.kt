package com.example.myapplication.ui.activity

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityRegisterBinding
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Account

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        setupUI()
    }

    private fun setupUI() {
        val genders = arrayOf("Nam", "Nữ")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spGender.adapter = adapter

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnRegisterSubmit.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val fullName = binding.etFullName.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            val gender = binding.spGender.selectedItem.toString()

            if (username.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                fullName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()
            ) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // EMAIL VALIDATION
            val emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$"
            if (!email.matches(emailPattern.toRegex())) {
                Toast.makeText(this, "Định dạng Email không hợp lệ!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // PHONE VALIDATION (Vietnam: 10 digits, starts with 03, 05, 07, 08, 09)
            val phonePattern = "^(03|05|07|08|09|01[2|6|8|9])([0-9]{8})\$"
            if (!phone.matches(phonePattern.toRegex())) {
                Toast.makeText(this, "Số điện thoại không hợp lệ (phải 10 số, bắt đầu bằng 03, 05, 07, 08, 09)!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Mật khẩu phải từ 6 ký tự trở lên!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Mật khẩu nhập lại không khớp!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newAccount = Account(
                id = "KH" + (100000..999999).random(),
                username = username,
                email = email,
                phone = phone,
                password = password,
                role = "user",
                name = fullName,
                sex = gender,
                trangThai = "Đang hoạt động"
            )

            val isSuccess = dbHelper.registerUser(newAccount)
            if (isSuccess) {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Tên đăng nhập đã tồn tại!", Toast.LENGTH_LONG).show()
            }
        }
    }
}
