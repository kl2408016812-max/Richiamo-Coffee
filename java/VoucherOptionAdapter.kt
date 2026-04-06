package com.example.fyp1225.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.VoucherOption

class VoucherOptionAdapter(
    private val vouchers: List<VoucherOption>,
    private var currentPoints: Int,
    private val onRedeemClick: (VoucherOption) -> Unit
) : RecyclerView.Adapter<VoucherOptionAdapter.VoucherOptionViewHolder>() {

    // Method to update points without recreating adapter
    fun updatePoints(newPoints: Int) {
        currentPoints = newPoints
        notifyDataSetChanged()  // This refreshes all items
    }

    // Method to get current points
    fun getCurrentPoints(): Int = currentPoints

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherOptionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_voucher_option, parent, false)
        return VoucherOptionViewHolder(view)
    }

    override fun onBindViewHolder(holder: VoucherOptionViewHolder, position: Int) {
        val voucher = vouchers[position]
        val isAvailable = currentPoints >= voucher.points
        holder.bind(voucher, isAvailable, currentPoints)

        // Set click listener with availability check
        holder.btnRedeem.setOnClickListener {
            if (isAvailable) {
                onRedeemClick(voucher)
            } else {
                // Optional: Show toast when clicking unavailable button
                // Toast.makeText(holder.itemView.context, "Need ${voucher.points - currentPoints} more points", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = vouchers.size

    class VoucherOptionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvVoucherName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvDiscount: TextView = itemView.findViewById(R.id.tvDiscount)
        private val tvPoints: TextView = itemView.findViewById(R.id.tvPoints)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnRedeem: Button = itemView.findViewById(R.id.btnRedeem)

        fun bind(voucher: VoucherOption, isAvailable: Boolean, currentPoints: Int) {
            tvName.text = voucher.name
            tvDescription.text = voucher.description
            tvDiscount.text = voucher.discountDisplay
            tvPoints.text = "${voucher.points} points"

            if (isAvailable) {
                tvStatus.text = "✅ Available"
                tvStatus.setTextColor(Color.parseColor("#4CAF50"))
                btnRedeem.isEnabled = true
                btnRedeem.text = "Redeem"
                btnRedeem.setBackgroundColor(Color.parseColor("#4A2E1F"))
            } else {
                val pointsNeeded = voucher.points - currentPoints
                tvStatus.text = "❌ Need $pointsNeeded more points"
                tvStatus.setTextColor(Color.parseColor("#F44336"))
                btnRedeem.isEnabled = false
                btnRedeem.text = "Unavailable"
                btnRedeem.setBackgroundColor(Color.parseColor("#CCCCCC"))
            }
        }
    }
}