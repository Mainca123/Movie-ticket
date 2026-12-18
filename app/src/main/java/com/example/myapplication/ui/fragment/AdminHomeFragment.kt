package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper

class AdminHomeFragment : Fragment() {

    private lateinit var tvTotalMovies: TextView
    private lateinit var tvTotalRevenue: TextView
    private lateinit var tvTotalTickets: TextView
    private lateinit var tvTotalUsers: TextView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_home, container, false)

        dbHelper = DatabaseHelper(requireContext())

        tvTotalMovies = view.findViewById(R.id.tvTotalMovies)
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue)
        tvTotalTickets = view.findViewById(R.id.tvTotalTickets)
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers)

        loadStatistics()

        return view
    }

    private fun loadStatistics() {
        val db = dbHelper.readableDatabase
        
        val cursorMovies = db.rawQuery("SELECT COUNT(*) FROM Phim", null)
        if (cursorMovies.moveToFirst()) tvTotalMovies.text = cursorMovies.getInt(0).toString()
        cursorMovies.close()

        val cursorRevenue = db.rawQuery("SELECT SUM(TongTien) FROM HoaDon", null)
        if (cursorRevenue.moveToFirst()) {
            val revenue = cursorRevenue.getDouble(0)
            tvTotalRevenue.text = String.format("%,.0fđ", revenue)
        }
        cursorRevenue.close()

        val cursorTickets = db.rawQuery("SELECT COUNT(*) FROM Ve WHERE TrangThai != 'Đã hủy'", null)
        if (cursorTickets.moveToFirst()) tvTotalTickets.text = cursorTickets.getInt(0).toString()
        cursorTickets.close()

        val cursorUsers = db.rawQuery("SELECT COUNT(*) FROM TaiKhoan WHERE Role = 'user'", null)
        if (cursorUsers.moveToFirst()) tvTotalUsers.text = cursorUsers.getInt(0).toString()
        cursorUsers.close()
        
        db.close()
    }
}