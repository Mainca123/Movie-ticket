package com.example.myapplication.ui.main

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.ui.admin.account.AccountManagerFragment
import com.example.myapplication.ui.admin.account.CustomerManagerFragment
import com.example.myapplication.ui.admin.combo.ComboManagerFragment
import com.example.myapplication.ui.admin.dashboard.AdminHomeFragment
import com.example.myapplication.ui.admin.invoice.InvoiceManagerFragment
import com.example.myapplication.ui.admin.movie.MovieManagerFragment
import com.example.myapplication.ui.admin.showtime.ShowtimeManagerFragment
import com.example.myapplication.ui.admin.ticket.TicketManagerFragment
import com.example.myapplication.ui.auth.LoginActivity
import com.google.android.material.navigation.NavigationView

class AdminActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val toolbar = findViewById<Toolbar>(R.id.toolbar_admin)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        val navView = findViewById<NavigationView>(R.id.nav_view_admin)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.app_name, R.string.app_name
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        toggle.drawerArrowDrawable.color = Color.WHITE

        if (savedInstanceState == null) {
            handleNavigation(R.id.nav_home)
        }

        val sessionManager = (application as MovieApplication).sessionManager
        val adminName = sessionManager.fullName.ifEmpty { "Admin" }
        val role = sessionManager.userRole

        val headerView = navView.getHeaderView(0)
        val tvAdminGreeting = headerView.findViewById<TextView>(R.id.tvAdminGreeting)
        tvAdminGreeting.text = "Xin chào, $adminName!"

        val menu = navView.menu
        if (role != "Quản lý tất cả") {
            menu.findItem(R.id.nav_movie)?.isVisible = false
            menu.findItem(R.id.nav_showtime)?.isVisible = false
            menu.findItem(R.id.nav_combo)?.isVisible = false
            menu.findItem(R.id.nav_account)?.isVisible = false
            menu.findItem(R.id.nav_ticket)?.isVisible = false
            menu.findItem(R.id.nav_invoice)?.isVisible = false
            menu.findItem(R.id.nav_customer)?.isVisible = false

            if (role.contains("Quản lý phim", ignoreCase = true)) {
                menu.findItem(R.id.nav_movie)?.isVisible = true
            }
            if (role.contains("Quản lý suất chiếu", ignoreCase = true)) {
                menu.findItem(R.id.nav_showtime)?.isVisible = true
            }
            if (role.contains("Quản lý tài khoản", ignoreCase = true)) {
                menu.findItem(R.id.nav_account)?.isVisible = true
            }
            if (role.contains("Quản lý vé", ignoreCase = true)) {
                menu.findItem(R.id.nav_ticket)?.isVisible = true
            }
            if (role.contains("Quản lý hóa đơn", ignoreCase = true)) {
                menu.findItem(R.id.nav_invoice)?.isVisible = true
                menu.findItem(R.id.nav_combo)?.isVisible = true
            }
            if (role.contains("Quản lý khách hàng", ignoreCase = true)) {
                menu.findItem(R.id.nav_customer)?.isVisible = true
            }
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            handleNavigation(menuItem.itemId)
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    finish()
                }
            }
        })
    }

    private fun handleNavigation(id: Int) {
        val fragment: Fragment = when (id) {
            R.id.nav_home -> {
                supportActionBar?.title = "Bảng điều khiển"
                AdminHomeFragment()
            }
            R.id.nav_movie -> {
                supportActionBar?.title = "Quản Lý Phim"
                MovieManagerFragment()
            }
            R.id.nav_showtime -> {
                supportActionBar?.title = "Quản Lý Suất Chiếu"
                ShowtimeManagerFragment()
            }
            R.id.nav_combo -> {
                supportActionBar?.title = "Quản Lý Bỏng & Nước"
                ComboManagerFragment()
            }
            R.id.nav_account -> {
                supportActionBar?.title = "Quản Lý Tài Khoản"
                AccountManagerFragment()
            }
            R.id.nav_ticket -> {
                supportActionBar?.title = "Quản Lý Vé Đặt"
                TicketManagerFragment()
            }
            R.id.nav_invoice -> {
                supportActionBar?.title = "Quản Lý Hóa Đơn"
                InvoiceManagerFragment()
            }
            R.id.nav_customer -> {
                supportActionBar?.title = "Quản Lý Khách Hàng"
                CustomerManagerFragment()
            }
            R.id.nav_logout -> {
                (application as MovieApplication).sessionManager.clearAllSessions()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                return
            }
            else -> AdminHomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container_admin, fragment)
            .commit()
    }
}
