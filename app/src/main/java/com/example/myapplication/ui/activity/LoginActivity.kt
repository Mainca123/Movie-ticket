package com.example.myapplication.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityLoginBinding
import com.example.myapplication.database.DatabaseHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        dbHelper = DatabaseHelper(this)

        setupUI()
    }

    private fun setupUI() {
        // Kiểm tra xem trước đó có lưu mật khẩu không
        val sharedPref = getSharedPreferences("LoginPrefs", MODE_PRIVATE)
        if (sharedPref.getBoolean("REMEMBER", false)) {
            binding.etUsername.setText(sharedPref.getString("USER", ""))
            binding.etPassword.setText(sharedPref.getString("PASS", ""))
            binding.cbRememberMe.isChecked = true
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performLogin(username, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun showForgotPasswordDialog() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Khôi phục mật khẩu (Bước 1/2)")
        
        val input = android.widget.EditText(this)
        input.hint = "Nhập Email đã đăng ký"
        input.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        
        val container = android.widget.LinearLayout(this)
        container.orientation = android.widget.LinearLayout.VERTICAL
        val lp = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(60, 20, 60, 0)
        input.layoutParams = lp
        container.addView(input)
        builder.setView(container)

        builder.setPositiveButton("Xác thực") { dialog, _ ->
            val email = input.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Email!", Toast.LENGTH_SHORT).show()
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Định dạng Email không hợp lệ!", Toast.LENGTH_SHORT).show()
            } else {
                // Mock verification
                val account = dbHelper.getAccountByEmail(email)
                if (account != null) {
                    Toast.makeText(this, "Xác nhận thành công. Vui lòng nhập mật khẩu mới.", Toast.LENGTH_SHORT).show()
                    showNewPasswordDialog(email)
                } else {
                    Toast.makeText(this, "Email này không tồn tại trong hệ thống!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        builder.setNegativeButton("Hủy") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun showNewPasswordDialog(email: String) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Đặt mật khẩu mới (Bước 2/2)")
        builder.setCancelable(false)

        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        val lp = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(60, 20, 60, 0)

        val etNewPass = android.widget.EditText(this)
        etNewPass.hint = "Mật khẩu mới (tối thiểu 6 ký tự)"
        etNewPass.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        etNewPass.layoutParams = lp

        val etConfirmPass = android.widget.EditText(this)
        etConfirmPass.hint = "Xác nhận mật khẩu mới"
        etConfirmPass.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        etConfirmPass.layoutParams = lp

        layout.addView(etNewPass)
        layout.addView(etConfirmPass)
        builder.setView(layout)

        builder.setPositiveButton("Cập nhật") { dialog, _ ->
            val newPass = etNewPass.text.toString().trim()
            val confirmPass = etConfirmPass.text.toString().trim()

            if (newPass.length < 6) {
                Toast.makeText(this, "Mật khẩu quá ngắn!", Toast.LENGTH_SHORT).show()
                showNewPasswordDialog(email) // Re-open
            } else if (newPass != confirmPass) {
                Toast.makeText(this, "Mật khẩu không khớp!", Toast.LENGTH_SHORT).show()
                showNewPasswordDialog(email) // Re-open
            } else {
                if (dbHelper.updatePasswordByEmail(email, newPass)) {
                    Toast.makeText(this, "Đổi mật khẩu thành công! Hãy đăng nhập lại.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Có lỗi xảy ra, vui lòng thử lại.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        builder.setNegativeButton("Quay lại") { dialog, _ -> showForgotPasswordDialog() }
        builder.show()
    }

    private fun performLogin(username: String, pass: String) {
        val account = dbHelper.checkLogin(username, pass)
        if (account != null) {
            if (account.trangThai == "Khóa" || account.trangThai == "Không hoạt động") {
                Toast.makeText(this, "Tài khoản của bạn đã bị khóa!", Toast.LENGTH_LONG).show()
                return
            }

            // Xử lý Ghi nhớ mật khẩu
            val sharedPref = getSharedPreferences("LoginPrefs", MODE_PRIVATE)
            if (binding.cbRememberMe.isChecked) {
                sharedPref.edit().putBoolean("REMEMBER", true).putString("USER", username).putString("PASS", pass).apply()
            } else {
                sharedPref.edit().clear().apply()
            }

            // LƯU SESSION
            val userSession = getSharedPreferences("UserSession", MODE_PRIVATE)
            userSession.edit()
                .putString("USER_ID", account.id)
                .putString("USERNAME", account.username)
                .putString("FULLNAME", account.name)
                .putString("USER_ROLE", account.role)
                .putBoolean("IS_LOGGED_IN", true)
                .apply()

            Toast.makeText(this, "Xin chào ${account.name}!", Toast.LENGTH_SHORT).show()

            if (account.role == "user" || account.role.contains("user", ignoreCase = true)) {
                startActivity(Intent(this, HomeActivity::class.java))
            } else {
                startActivity(Intent(this, AdminActivity::class.java))
            }
            finish()
        } else {
            Toast.makeText(this, "Sai tên đăng nhập hoặc mật khẩu!", Toast.LENGTH_LONG).show()
        }
    }
}
