package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.model.Account
import com.example.myapplication.databinding.ItemAccountAdminBinding

class AccountAdminAdapter(
    private var accountList: List<Account>,
    private val onItemClick: (Account) -> Unit
) : RecyclerView.Adapter<AccountAdminAdapter.AccountViewHolder>() {

    class AccountViewHolder(val binding: ItemAccountAdminBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountViewHolder {
        val binding = ItemAccountAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AccountViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AccountViewHolder, position: Int) {
        val account = accountList[position]
        holder.binding.tvAccountId.text = account.id
        holder.binding.tvAccountName.text = if (account.name.isEmpty()) "Chưa cập nhật" else account.name
        holder.binding.tvAccountUsername.text = "@${account.username}"
        holder.binding.tvAccountRole.text = account.role

        val status = if (account.trangThai.isEmpty()) "Đang hoạt động" else account.trangThai
        holder.binding.tvAccountStatus.text = status

        if (status == "Đang hoạt động") {
            holder.binding.containerAccountStatus.setCardBackgroundColor(android.graphics.Color.parseColor("#E8F5E9"))
            holder.binding.tvAccountStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
        } else {
            holder.binding.containerAccountStatus.setCardBackgroundColor(android.graphics.Color.parseColor("#FFEBEE"))
            holder.binding.tvAccountStatus.setTextColor(android.graphics.Color.parseColor("#C62828"))
        }

        holder.itemView.setOnClickListener { onItemClick(account) }
    }

    override fun getItemCount(): Int = accountList.size

    fun getItemAt(position: Int): Account = accountList[position]

    fun updateData(newList: List<Account>) {
        accountList = newList
        notifyDataSetChanged()
    }
}
