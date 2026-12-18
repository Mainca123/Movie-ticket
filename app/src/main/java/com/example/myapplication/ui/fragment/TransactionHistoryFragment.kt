package com.example.myapplication.ui.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import android.widget.LinearLayout
import androidx.appcompat.widget.Toolbar

class TransactionHistoryFragment : Fragment() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var dbHelper: DatabaseHelper
    private var userId: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_transaction_history, container, false)

        dbHelper = DatabaseHelper(requireContext())
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        userId = sharedPref.getString("USER_ID", "") ?: ""

        rvHistory = view.findViewById(R.id.rv_transaction_history)
        layoutEmpty = view.findViewById(R.id.layout_empty_history)

        view.findViewById<Toolbar>(R.id.toolbar_history).setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        rvHistory.layoutManager = LinearLayoutManager(requireContext())
        loadHistory()

        return view
    }

    private fun loadHistory() {
        val tickets = dbHelper.getTicketsByUserId(userId)
        if (tickets.isEmpty()) {
            layoutEmpty.visibility = View.VISIBLE
            rvHistory.visibility = View.GONE
        } else {
            layoutEmpty.visibility = View.GONE
            rvHistory.visibility = View.VISIBLE
            rvHistory.adapter = TicketUserAdapter(tickets) { /* detail action if needed */ }
        }
    }
}