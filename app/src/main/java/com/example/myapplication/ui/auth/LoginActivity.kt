package com.example.myapplication.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.MovieApplication
import com.example.myapplication.databinding.ActivityLoginBinding
import com.example.myapplication.ui.main.AdminActivity
import com.example.myapplication.ui.main.HomeActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val viewModel: LoginViewModel by viewModels {
        (application as MovieApplication).viewModelFactory
    }

    private var lastLoginUsername: String = ""
    private var lastLoginPassword: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        val sessionManager = (application as MovieApplication).sessionManager
        if (sessionManager.isRememberMeEnabled()) {
            binding.etUsername.setText(sessionManager.getRememberedUsername())
            binding.etPassword.setText(sessionManager.getRememberedPassword())
            binding.cbRememberMe.isChecked = true
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            lastLoginUsername = username
            lastLoginPassword = password
            viewModel.login(username, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun observeViewModel() {
        val sessionManager = (application as MovieApplication).sessionManager

        viewModel.loginResult.observe(this) { event ->
            event.getContentIfNotHandled()?.let { result ->
                when (result) {
                    is LoginViewModel.LoginResult.Success -> {
                        val account = result.account
                        sessionManager.saveRememberMe(
                            binding.cbRememberMe.isChecked,
                            lastLoginUsername,
                            lastLoginPassword
                        )
                        sessionManager.saveUserSession(account)

                        Toast.makeText(this, "Xin chào ${account.name}!", Toast.LENGTH_SHORT).show()

                        if (account.role == "user" || account.role.contains("user", ignoreCase = true)) {
                            startActivity(Intent(this, HomeActivity::class.java))
                        } else {
                            startActivity(Intent(this, AdminActivity::class.java))
                        }
                        finish()
                    }
                    is LoginViewModel.LoginResult.Error -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        viewModel.emailVerifyResult.observe(this) { event ->
            event.getContentIfNotHandled()?.let { result ->
                when (result) {
                    is LoginViewModel.EmailVerifyResult.Found -> {
                        Toast.makeText(this, "Xác nhận thành công. Vui lòng nhập mật khẩu mới.", Toast.LENGTH_SHORT).show()
                        showNewPasswordDialog(result.email)
                    }
                    is LoginViewModel.EmailVerifyResult.NotFound -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        viewModel.passwordResetResult.observe(this) { event ->
            event.getContentIfNotHandled()?.let { result ->
                when (result) {
                    is LoginViewModel.PasswordResetResult.Success -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                    is LoginViewModel.PasswordResetResult.Error -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showForgotPasswordDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Khôi phục mật khẩu (Bước 1/2)")

        val input = EditText(this).apply {
            hint = "Nhập Email đã đăng ký"
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(60, 20, 60, 0)
            input.layoutParams = lp
            addView(input)
        }
        builder.setView(container)

        builder.setPositiveButton("Xác thực") { _, _ ->
            val email = input.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Email!", Toast.LENGTH_SHORT).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Định dạng Email không hợp lệ!", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.verifyEmailForReset(email)
            }
        }
        builder.setNegativeButton("Hủy") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun showNewPasswordDialog(email: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Đặt mật khẩu mới (Bước 2/2)")
        builder.setCancelable(false)

        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(60, 20, 60, 0) }

        val etNewPass = EditText(this).apply {
            hint = "Mật khẩu mới (tối thiểu 6 ký tự)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            layoutParams = lp
        }

        val etConfirmPass = EditText(this).apply {
            hint = "Xác nhận mật khẩu mới"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            layoutParams = lp
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(etNewPass)
            addView(etConfirmPass)
        }
        builder.setView(layout)

        builder.setPositiveButton("Cập nhật") { _, _ ->
            val newPass = etNewPass.text.toString().trim()
            val confirmPass = etConfirmPass.text.toString().trim()

            if (newPass.length < 6) {
                Toast.makeText(this, "Mật khẩu quá ngắn!", Toast.LENGTH_SHORT).show()
                showNewPasswordDialog(email)
            } else if (newPass != confirmPass) {
                Toast.makeText(this, "Mật khẩu không khớp!", Toast.LENGTH_SHORT).show()
                showNewPasswordDialog(email)
            } else {
                viewModel.resetPassword(email, newPass)
            }
        }
        builder.setNegativeButton("Quay lại") { _, _ -> showForgotPasswordDialog() }
        builder.show()
    }
}
