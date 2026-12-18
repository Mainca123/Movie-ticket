package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import androidx.appcompat.widget.Toolbar

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.adapter.VoucherAdapter
import android.widget.Toast

class VouchersFragment : Fragment() {

    private lateinit var rvVouchers: RecyclerView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_vouchers, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvVouchers = view.findViewById(R.id.rv_vouchers)

        view.findViewById<Toolbar>(R.id.toolbar_vouchers).setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        rvVouchers.layoutManager = LinearLayoutManager(requireContext())
        loadVouchers()

        return view
    }

    private fun loadVouchers() {
        val vouchers = dbHelper.getAvailableVouchers()
        if (vouchers.isEmpty()) {
            Toast.makeText(context, "Không có voucher nào", Toast.LENGTH_SHORT).show()
        }
        rvVouchers.adapter = VoucherAdapter(vouchers) { code ->
            Toast.makeText(context, "Sử dụng mã $code khi đặt vé", Toast.LENGTH_LONG).show()
            requireActivity().supportFragmentManager.popBackStack()
        }
    }
}