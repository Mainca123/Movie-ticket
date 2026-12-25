package com.example.myapplication.ui.user.ticket

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.ui.adapter.TicketUserAdapter

class TransactionHistoryFragment : Fragment() {

    private val viewModel: MyTicketsViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvHistory: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var historyAdapter: TicketUserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_transaction_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = (requireActivity().application as MovieApplication).sessionManager

        rvHistory = view.findViewById(R.id.rv_transaction_history)
        layoutEmpty = view.findViewById(R.id.layout_empty_history)

        view.findViewById<Toolbar>(R.id.toolbar_history).setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        rvHistory.layoutManager = LinearLayoutManager(requireContext())
        historyAdapter = TicketUserAdapter(emptyList()) { /* detail action if needed */ }
        rvHistory.adapter = historyAdapter

        viewModel.tickets.observe(viewLifecycleOwner) { tickets ->
            if (tickets.isEmpty()) {
                layoutEmpty.visibility = View.VISIBLE
                rvHistory.visibility = View.GONE
            } else {
                layoutEmpty.visibility = View.GONE
                rvHistory.visibility = View.VISIBLE
                historyAdapter.updateData(tickets)
            }
        }

        viewModel.loadUserTickets(sessionManager.userId)
    }
}
