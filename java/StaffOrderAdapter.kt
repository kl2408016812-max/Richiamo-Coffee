package com.example.fyp1225.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.Order

class StaffOrderAdapter(
    private val orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<StaffOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardOrder: CardView = itemView.findViewById(R.id.cardOrder)
        val txtOrderNumber: TextView = itemView.findViewById(R.id.txtOrderNumber)
        val txtCustomerName: TextView = itemView.findViewById(R.id.txtCustomerName)
        val txtCustomerPhone: TextView = itemView.findViewById(R.id.txtCustomerPhone)
        val tvOrderItems: TextView = itemView.findViewById(R.id.tvOrderItems)
        val tvTotalPrice: TextView = itemView.findViewById(R.id.tvTotalPrice)
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        val btnViewDetail: Button = itemView.findViewById(R.id.btnViewDetail)

        // Payment Status
        val tvPaymentStatus: TextView = itemView.findViewById(R.id.tvPaymentStatus)

        // Hidden fields (optional)
        val txtOrderId: TextView = itemView.findViewById(R.id.txtOrderId)
        val txtOrderTime: TextView = itemView.findViewById(R.id.txtOrderTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.staff_item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        // Order number
        val displayId = order.easyOrderId?.takeLast(8) ?: order.orderId?.takeLast(8) ?: "Unknown"
        holder.txtOrderNumber.text = "Order #$displayId"

        // Customer info
        holder.txtCustomerName.text = order.customerName ?: "Guest"
        holder.txtCustomerPhone.text = order.customerPhone ?: "No phone"

        // Items preview
        val itemsPreview = order.items?.joinToString(limit = 3) { item ->
            "${item.quantity}x ${item.name}"
        } ?: "No items"

        holder.tvOrderItems.text = itemsPreview + if ((order.items?.size ?: 0) > 3) "..." else ""

        // Total price
        holder.tvTotalPrice.text = String.format("RM %.2f", order.totalAmount ?: 0.0)

        // ========== PAYMENT STATUS (with colors) ==========
        when (order.paymentStatus) {
            "paid" -> {
                holder.tvPaymentStatus.text = "✓ PAID"
                holder.tvPaymentStatus.setTextColor(Color.parseColor("#2E7D32"))  // Dark Green
                holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))  // Light Green
            }
            "unpaid" -> {
                holder.tvPaymentStatus.text = "⚠ UNPAID"
                holder.tvPaymentStatus.setTextColor(Color.parseColor("#C62828"))  // Dark Red
                holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))  // Light Red
            }
            "failed" -> {
                holder.tvPaymentStatus.text = "✗ FAILED"
                holder.tvPaymentStatus.setTextColor(Color.parseColor("#C62828"))
                holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))
            }
            "refunded" -> {
                holder.tvPaymentStatus.text = "↺ REFUNDED"
                holder.tvPaymentStatus.setTextColor(Color.parseColor("#1565C0"))  // Dark Blue
                holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#E3F2FD"))  // Light Blue
            }
            else -> {
                holder.tvPaymentStatus.text = "⏳ PENDING"
                holder.tvPaymentStatus.setTextColor(Color.parseColor("#F57C00"))  // Orange
                holder.tvPaymentStatus.setBackgroundColor(Color.parseColor("#FFF3E0"))  // Light Orange
            }
        }
        // ========== END PAYMENT STATUS ==========

        // Order Status (top right corner)
        holder.txtStatus.text = order.status?.uppercase() ?: "PENDING"
        setStatusStyle(holder.txtStatus, order.status ?: "pending")

        // Hidden fields (for reference)
        holder.txtOrderId.text = order.id ?: order.orderId ?: order.easyOrderId ?: ""
        holder.txtOrderTime.text = "${order.orderDate ?: ""} ${order.orderTime ?: ""}".trim()

        // Button click
        holder.btnViewDetail.setOnClickListener {
            onItemClick(order)
        }

        holder.cardOrder.setOnClickListener {
            onItemClick(order)
        }
    }

    private fun setStatusStyle(textView: TextView, status: String) {
        val (bgColor, textColor) = when (status.lowercase()) {
            "pending" -> Pair("#FFF3E0", "#FF9800")
            "confirmed", "accepted" -> Pair("#E3F2FD", "#2196F3")
            "preparing" -> Pair("#E8F5E9", "#4CAF50")
            "ready" -> Pair("#F1F8E9", "#8BC34A")
            "completed" -> Pair("#F3E5F5", "#9C27B0")
            "cancelled" -> Pair("#FFEBEE", "#F44336")
            else -> Pair("#F5F5F5", "#757575")
        }

        textView.setBackgroundColor(android.graphics.Color.parseColor(bgColor))
        textView.setTextColor(android.graphics.Color.parseColor(textColor))
    }

    override fun getItemCount() = orders.size
}