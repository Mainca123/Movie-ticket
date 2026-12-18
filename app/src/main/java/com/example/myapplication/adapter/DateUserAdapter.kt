package com.example.myapplication.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class DateUserAdapter(
    private val dates: List<String>,
    private val onDateClick: (String) -> Unit
) : RecyclerView.Adapter<DateUserAdapter.ViewHolder>() {

    // Biến lưu vị trí ngày đang được chọn (Mặc định chọn ngày đầu tiên: index = 0)
    var selectedPosition = 0

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cvContainer: CardView = view.findViewById(R.id.cvDateContainer)
        val tvMonth: TextView = view.findViewById(R.id.tvDateMonth)
        val tvDay: TextView = view.findViewById(R.id.tvDateDay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_date_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dateString = dates[position] // Ví dụ: "2025-06-15"

        // Tách chuỗi để lấy Ngày và Tháng cho đẹp
        val parts = dateString.split("-")
        if (parts.size == 3) {
            holder.tvMonth.text = "Tháng ${parts[1]}"
            holder.tvDay.text = parts[2]
        } else {
            holder.tvDay.text = dateString
        }

        // ĐỔI MÀU: Nếu thẻ này đang được chọn -> Đỏ. Nếu không -> Xanh đen.
        if (position == selectedPosition) {
            holder.cvContainer.setCardBackgroundColor(Color.parseColor("#E50914")) // Đỏ Netflix
            holder.tvMonth.setTextColor(Color.parseColor("#FFDADA"))
            holder.tvDay.setTextColor(Color.parseColor("#FFFFFF"))
        } else {
            holder.cvContainer.setCardBackgroundColor(Color.parseColor("#1E293B")) // Xanh đen
            holder.tvMonth.setTextColor(Color.parseColor("#94A3B8"))
            holder.tvDay.setTextColor(Color.parseColor("#E2E8F0"))
        }

        // Sự kiện khi khách bấm vào 1 ngày
        holder.itemView.setOnClickListener {
            // Cập nhật lại vị trí được chọn và báo Adapter vẽ lại màu
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)

            // Gửi ngày mới ra ngoài để lọc Suất chiếu
            onDateClick(dateString)
        }
    }

    override fun getItemCount() = dates.size
}