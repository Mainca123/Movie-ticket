package com.example.myapplication.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Invoice

class InvoiceAdminAdapter(
    private var invoiceList: List<Invoice>,
    private val onItemClick: (Invoice) -> Unit
) : RecyclerView.Adapter<InvoiceAdminAdapter.InvoiceViewHolder>() {

    class InvoiceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvInvoiceId)
        val chipStatus: com.google.android.material.chip.Chip = view.findViewById(R.id.chipInvoiceStatus)
        val tvCustomer: TextView = view.findViewById(R.id.tvInvoiceCustomer)
        val tvDate: TextView = view.findViewById(R.id.tvInvoiceDate)
        val tvTotal: TextView = view.findViewById(R.id.tvInvoiceTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_invoice_admin, parent, false)
        return InvoiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: InvoiceViewHolder, position: Int) {
        val inv = invoiceList[position]
        holder.tvId.text = inv.id
        holder.chipStatus.text = inv.status
        holder.tvCustomer.text = "Khách: ${inv.customerName}"
        holder.tvDate.text = "Ngày lập: ${inv.date}"
        holder.tvTotal.text = "${String.format("%,.0f", inv.totalAmount)} VNĐ"

        // Apply Material 3 logic for Status Chips
        when (inv.status) {
            "Đã thanh toán", "Thành công" -> {
                holder.chipStatus.text = "Thành công"
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
            "Chưa thanh toán", "Chờ xử lý" -> {
                holder.chipStatus.text = "Chờ xử lý"
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
            "Đã hủy" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_red_light)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
            else -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray)
                holder.chipStatus.setTextColor(Color.WHITE)
            }
        }

        holder.itemView.setOnClickListener { onItemClick(inv) }
    }

    override fun getItemCount() = invoiceList.size

    fun updateData(newList: List<Invoice>) {
        invoiceList = newList
        notifyDataSetChanged()
    }
}