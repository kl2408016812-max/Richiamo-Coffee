package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.OrderItem  // This imports the Parcelable OrderItem

class StaffOrderItemsAdapter(
    private var items: List<OrderItem>
) : RecyclerView.Adapter<StaffOrderItemsAdapter.ItemViewHolder>() {

    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemQuantity: TextView = itemView.findViewById(R.id.tvItemQuantity)
        val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
      //  val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.staff_order_detail, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]

        // Using the fields from your Parcelable OrderItem
        holder.tvItemName.text = item.itemName  // Changed from name to itemName
        holder.tvItemQuantity.text = "x${item.quantity}"
        holder.tvItemPrice.text = String.format("RM %.2f", item.price)

        val subtotal = item.price * item.quantity
       // holder.tvSubtotal.text = String.format("RM %.2f", subtotal)

    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<OrderItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}