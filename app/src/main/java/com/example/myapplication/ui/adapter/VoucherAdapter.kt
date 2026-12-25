package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class VoucherAdapter(
    private var vouchers: List<Pair<String, String>>,
    private val onUseClick: (String) -> Unit
) : RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder>() {

    class VoucherViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCode: TextView = view.findViewById(R.id.tv_voucher_code)
        val tvDesc: TextView = view.findViewById(R.id.tv_voucher_desc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_voucher_selectable, parent, false)
        return VoucherViewHolder(view)
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        val v = vouchers[position]
        holder.tvCode.text = v.first
        holder.tvDesc.text = v.second
        holder.itemView.setOnClickListener { onUseClick(v.first) }
    }

    override fun getItemCount() = vouchers.size

    fun updateData(newVouchers: List<Pair<String, String>>) {
        vouchers = newVouchers
        notifyDataSetChanged()
    }
}
