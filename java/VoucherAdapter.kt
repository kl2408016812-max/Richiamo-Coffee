package com.example.fyp1225.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.Voucher

class VoucherAdapter(
    private val vouchers: List<Voucher>,
    private val onItemClick: (Voucher) -> Unit
) : RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.customers_item_voucher, parent, false)
        return VoucherViewHolder(view)
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        val voucher = vouchers[position]
        holder.bind(voucher)
        holder.itemView.setOnClickListener { onItemClick(voucher) }
    }

    override fun getItemCount(): Int = vouchers.size

    class VoucherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvVoucherName: TextView = itemView.findViewById(R.id.tvVoucherName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvDiscount: TextView = itemView.findViewById(R.id.tvDiscount)
        private val tvExpiry: TextView = itemView.findViewById(R.id.tvExpiry)
        private val tvPointsRedeemed: TextView = itemView.findViewById(R.id.tvPointsRedeemed)

        fun bind(voucher: Voucher) {
            tvVoucherName.text = voucher.name
            tvDescription.text = voucher.description

            val discountText = when (voucher.discountType) {
                "percentage" -> "${voucher.discountValue.toInt()}% OFF"
                else -> "RM ${voucher.discountValue.toInt()} OFF"
            }
            tvDiscount.text = discountText
            tvExpiry.text = "Expires: ${voucher.expiryDate}"
            tvPointsRedeemed.text = "Redeemed with ${voucher.pointsRedeemed} points"
        }
    }
}