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

class AdminHomeFragment : Fragment() {

    private val viewModel: AdminDashboardViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var tvTotalMovies: TextView
    private lateinit var tvTotalRevenue: TextView
    private lateinit var tvTotalTickets: TextView
    private lateinit var tvTotalUsers: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTotalMovies = view.findViewById(R.id.tvTotalMovies)
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue)
        tvTotalTickets = view.findViewById(R.id.tvTotalTickets)
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers)

        viewModel.stats.observe(viewLifecycleOwner) { stats ->
            tvTotalMovies.text = stats.totalMovies.toString()
            tvTotalRevenue.text = String.format("%,.0fđ", stats.totalRevenue)
            tvTotalTickets.text = stats.totalTickets.toString()
            tvTotalUsers.text = stats.totalUsers.toString()
        }

        viewModel.loadDashboardStats()
    }
}
