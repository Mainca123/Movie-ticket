package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper

class RevenueManagerFragment : Fragment() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_revenue_manager, container, false)
        dbHelper = DatabaseHelper(requireContext())
        
        val tvTotal = view.findViewById<TextView>(R.id.tvTotalRevenue)
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT SUM(TongTien) FROM HoaDon WHERE TrangThai != 'Đã hủy'", null)
        if (cursor.moveToFirst()) {
            val total = cursor.getDouble(0)
            tvTotal.text = String.format("%,.0f đ", total)
        }
        cursor.close()
        db.close()
        
        return view
    }
}