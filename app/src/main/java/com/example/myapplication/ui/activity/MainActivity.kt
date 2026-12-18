package com.example.myapplication.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("UserSession", MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)
        val role = sharedPref.getString("USER_ROLE", "")

        if (isLoggedIn && role == "Quản lý tất cả") {
            startActivity(Intent(this, AdminActivity::class.java))
        } else {
            // Mặc định vào trang chủ của khách/user
            startActivity(Intent(this, HomeActivity::class.java))
        }

        finish()
    }
}