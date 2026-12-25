package com.example.myapplication.ui.auth

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.MovieApplication
import com.example.myapplication.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val viewModel: RegisterViewModel by viewModels {
        (application as MovieApplication).viewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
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
            viewModel.register(
                username = binding.etUsername.text.toString().trim(),
                email = binding.etEmail.text.toString().trim(),
                phone = binding.etPhone.text.toString().trim(),
                fullName = binding.etFullName.text.toString().trim(),
                password = binding.etPassword.text.toString().trim(),
                confirmPassword = binding.etConfirmPassword.text.toString().trim(),
                gender = binding.spGender.selectedItem.toString()
            )
        }
    }

    private fun observeViewModel() {
        viewModel.registerResult.observe(this) { event ->
            event.getContentIfNotHandled()?.let { result ->
                when (result) {
                    is RegisterViewModel.RegisterResult.Success -> {
                        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    is RegisterViewModel.RegisterResult.Error -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
