package com.example.myapplication.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Account

class CustomerAdminAdapter(
    private var customerList: List<Account>,
    private val onItemClick: (Account) -> Unit
) : RecyclerView.Adapter<CustomerAdminAdapter.CustomerViewHolder>() {

    class CustomerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvCustomerId)
        val tvName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvContact: TextView = view.findViewById(R.id.tvCustomerContact)
        val chipStatus: com.google.android.material.chip.Chip = view.findViewById(R.id.chipCustomerStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_customer_admin, parent, false)
        return CustomerViewHolder(view)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        val customer = customerList[position]
        holder.tvId.text = customer.id
        holder.tvName.text = if (customer.name.isEmpty()) "Chưa cập nhật" else customer.name
        holder.tvContact.text = "${customer.phone} • ${customer.email}"
        holder.chipStatus.text = customer.trangThai

        // Apply Material 3 logic for Status Chips
        if (customer.trangThai == "Khóa" || customer.trangThai == "Không hoạt động") {
            holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_red_light)
            holder.chipStatus.setTextColor(Color.WHITE)
        } else {
            holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
            holder.chipStatus.setTextColor(Color.WHITE)
        }

        holder.itemView.setOnClickListener { onItemClick(customer) }
    }

    override fun getItemCount(): Int = customerList.size

    fun updateData(newList: List<Account>) {
        customerList = newList
        notifyDataSetChanged()
    }
}