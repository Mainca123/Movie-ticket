package com.example.myapplication.ui.user.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.ui.adapter.VoucherAdapter

class VouchersFragment : Fragment() {

    private val viewModel: VouchersViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvVouchers: RecyclerView
    private lateinit var voucherAdapter: VoucherAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_vouchers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvVouchers = view.findViewById(R.id.rv_vouchers)
        view.findViewById<Toolbar>(R.id.toolbar_vouchers).setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        rvVouchers.layoutManager = LinearLayoutManager(requireContext())
        voucherAdapter = VoucherAdapter(emptyList()) { code ->
            Toast.makeText(context, "Sử dụng mã $code khi đặt vé", Toast.LENGTH_LONG).show()
            requireActivity().supportFragmentManager.popBackStack()
        }
        rvVouchers.adapter = voucherAdapter

        viewModel.vouchers.observe(viewLifecycleOwner) { vouchers ->
            if (vouchers.isEmpty()) {
                Toast.makeText(context, "Không có voucher nào", Toast.LENGTH_SHORT).show()
            }
            voucherAdapter.updateData(vouchers)
        }

        viewModel.loadVouchers()
    }
}
