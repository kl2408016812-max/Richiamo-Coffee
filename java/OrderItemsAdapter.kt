package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp1225.R
import com.example.fyp1225.model.OrderItem

class OrderItemsAdapter(
    private val items: List<OrderItem>
) : RecyclerView.Adapter<OrderItemsAdapter.ItemViewHolder>() {

    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // ✅ Semua ID mesti sama dengan XML
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemQuantity: TextView = itemView.findViewById(R.id.tvItemQuantity)
        val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val tvItemSubtotal: TextView = itemView.findViewById(R.id.tvItemSubtotal)  // ✅ TAMBAH INI
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.staff_item_order_detail, parent, false)  // ✅ NAMA FILE BETUL
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]

        android.util.Log.d("OrderItemsAdapter", "Binding item $position: ${item.name}, qty: ${item.quantity}, price: ${item.price}")

        holder.tvItemName.text = item.name.ifEmpty { "Item" }
        holder.tvItemQuantity.text = "x${item.quantity}"
        holder.tvItemPrice.text = String.format("RM %.2f", item.price)

        // ✅ Kira dan set subtotal
        val subtotal = item.price * item.quantity
        holder.tvItemSubtotal.text = String.format("RM %.2f", subtotal)
    }

    override fun getItemCount(): Int = items.size
}