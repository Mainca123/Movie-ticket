package com.example.myapplication.ui.admin.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myapplication.MovieApplication
import com.example.myapplication.R

class RevenueManagerFragment : Fragment() {

    private val viewModel: AdminDashboardViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_revenue_manager, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvTotal = view.findViewById<TextView>(R.id.tvTotalRevenue)
        viewModel.activeRevenue.observe(viewLifecycleOwner) { total ->
            tvTotal.text = String.format("%,.0f đ", total)
        }
        viewModel.loadActiveRevenue()
    }
}
