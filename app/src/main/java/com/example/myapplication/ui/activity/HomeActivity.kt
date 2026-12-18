package com.example.myapplication.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.myapplication.ui.fragment.HomeUserFragment
import com.example.myapplication.ui.fragment.MoviesUserFragment
import com.example.myapplication.ui.fragment.MyTicketsUserFragment
import com.example.myapplication.ui.fragment.MyProfileUserFragment

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private var userId: String = ""
    private var userName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val sharedPref = getSharedPreferences("UserSession", MODE_PRIVATE)
        userId = sharedPref.getString("USER_ID", "") ?: ""
        userName = sharedPref.getString("FULLNAME", "Khách hàng") ?: "Khách hàng"
        val isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        // Nạp fragment đầu tiên
        if (savedInstanceState == null) {
            loadFragment(HomeUserFragment())
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeUserFragment()) // Nạp giao diện Home xịn xò
                    true
                }
                R.id.nav_movies -> { // BÁC SỬA CHỖ NÀY
                    loadFragment(MoviesUserFragment())
                    true
                }
                R.id.nav_tickets -> {
                    loadFragment(MyTicketsUserFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(MyProfileUserFragment())
                    true
                }
                else -> false
            }
        }

        // Mặc định khi vừa vào màn hình, nạp tab Trang chủ
        if (savedInstanceState == null) {
            bottomNavigationView.selectedItemId = R.id.nav_home
        }
    }

    // Hàm hỗ trợ nạp Fragment vào container
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}