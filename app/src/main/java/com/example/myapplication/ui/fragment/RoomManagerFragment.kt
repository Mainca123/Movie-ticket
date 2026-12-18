package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper

class RoomManagerFragment : Fragment() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_room_manager, container, false)
        dbHelper = DatabaseHelper(requireContext())
        
        val tvRooms = view.findViewById<TextView>(R.id.tvRoomList)
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT TenPhong, SoGhe FROM PhongChieu", null)
        val sb = StringBuilder()
        if (cursor.moveToFirst()) {
            do {
                sb.append("- ${cursor.getString(0)} (${cursor.getInt(1)} ghế)\n")
            } while (cursor.moveToNext())
        }
        tvRooms.text = if (sb.isEmpty()) "Chưa có phòng nào" else sb.toString()
        cursor.close()
        db.close()
        
        return view
    }
}