package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.Seat
import com.example.myapplication.data.model.SeatType

class SeatAdapter(
    private val onSeatToggle: (Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var seats: List<Seat> = emptyList()

    fun getSpanSize(position: Int): Int {
        if (position !in seats.indices) return 1
        return if (seats[position].isCouple) 2 else 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (seats[position].isCouple) TYPE_COUPLE else TYPE_SINGLE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_COUPLE) {
            val view = inflater.inflate(R.layout.item_seat_couple, parent, false)
            CoupleSeatViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_seat, parent, false)
            SingleSeatViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val seat = seats[position]
        if (holder is CoupleSeatViewHolder) {
            holder.bind(seat, position)
        } else if (holder is SingleSeatViewHolder) {
            holder.bind(seat, position)
        }
    }

    override fun getItemCount(): Int = seats.size

    fun updateSeats(newSeats: List<Seat>) {
        seats = newSeats
        notifyDataSetChanged()
    }

    inner class SingleSeatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvSeat: TextView = view.findViewById(R.id.tvSeat)

        fun bind(seat: Seat, seatIndex: Int) {
            val ctx = itemView.context
            tvSeat.text = seat.id

            when (seat.status) {
                0 -> {
                    when (seat.type) {
                        SeatType.STANDARD -> {
                            tvSeat.setBackgroundResource(R.drawable.bg_seat_available)
                            tvSeat.setTextColor(ContextCompat.getColor(ctx, R.color.primary_brand))
                        }
                        SeatType.VIP -> {
                            tvSeat.setBackgroundResource(R.drawable.bg_seat_vip)
                            tvSeat.setTextColor(0xFF92400E.toInt())
                        }
                        SeatType.COUPLE -> {
                            tvSeat.setBackgroundResource(R.drawable.bg_seat_couple)
                            tvSeat.setTextColor(0xFFBE185D.toInt())
                        }
                    }
                    tvSeat.alpha = 1.0f
                }
                1 -> {
                    tvSeat.setBackgroundResource(R.drawable.bg_seat_selected)
                    tvSeat.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    tvSeat.alpha = 1.0f
                }
                2 -> {
                    tvSeat.setBackgroundResource(R.drawable.bg_seat_occupied)
                    tvSeat.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                    tvSeat.alpha = 0.78f
                }
                3 -> {
                    tvSeat.setBackgroundResource(R.drawable.bg_seat_held)
                    tvSeat.setTextColor(0xFF6D28D9.toInt())
                    tvSeat.alpha = 1.0f
                }
            }

            itemView.setOnClickListener { onSeatToggle(seatIndex) }
        }
    }

    inner class CoupleSeatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val layoutContainer: LinearLayout = view.findViewById(R.id.layoutCoupleSeat)
        private val tvLeft: TextView = view.findViewById(R.id.tvCoupleLeft)
        private val tvRight: TextView = view.findViewById(R.id.tvCoupleRight)
        private val divider: View = view.findViewById(R.id.dividerCouple)

        fun bind(seat: Seat, seatIndex: Int) {
            val ctx = itemView.context
            val leftCode = seat.dbSeatCodes.getOrElse(0) { seat.id }
            val rightCode = seat.dbSeatCodes.getOrElse(1) { "" }
            tvLeft.text = leftCode
            tvRight.text = rightCode

            when (seat.status) {
                0 -> {
                    layoutContainer.setBackgroundResource(R.drawable.bg_seat_couple)
                    tvLeft.setTextColor(0xFFBE185D.toInt())
                    tvRight.setTextColor(0xFFBE185D.toInt())
                    divider.setBackgroundColor(0xFFF4B4D1.toInt())
                    layoutContainer.alpha = 1.0f
                }
                1 -> {
                    layoutContainer.setBackgroundResource(R.drawable.bg_seat_selected)
                    val white = ContextCompat.getColor(ctx, R.color.white)
                    tvLeft.setTextColor(white)
                    tvRight.setTextColor(white)
                    divider.setBackgroundColor(0x80FFFFFF.toInt())
                    layoutContainer.alpha = 1.0f
                }
                2 -> {
                    layoutContainer.setBackgroundResource(R.drawable.bg_seat_occupied)
                    val white = ContextCompat.getColor(ctx, R.color.white)
                    tvLeft.setTextColor(white)
                    tvRight.setTextColor(white)
                    divider.setBackgroundColor(0x66FFFFFF.toInt())
                    layoutContainer.alpha = 0.78f
                }
                3 -> {
                    layoutContainer.setBackgroundResource(R.drawable.bg_seat_held)
                    tvLeft.setTextColor(0xFF6D28D9.toInt())
                    tvRight.setTextColor(0xFF6D28D9.toInt())
                    divider.setBackgroundColor(0xFFC4B5FD.toInt())
                    layoutContainer.alpha = 1.0f
                }
            }

            itemView.setOnClickListener { onSeatToggle(seatIndex) }
        }
    }

    companion object {
        private const val TYPE_SINGLE = 0
        private const val TYPE_COUPLE = 1
    }
}
