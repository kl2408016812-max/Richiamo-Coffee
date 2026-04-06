package com.example.fyp1225.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button  // <-- PASTIKAN IMPORT NI
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageButton  // <-- IMPORT NI JUGA
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fyp1225.R
import com.example.fyp1225.model.MenuItem

class StaffMenuAdapter(
    private val menuList: List<MenuItem>,
    private val onEditClick: (MenuItem) -> Unit,
    private val onDeleteClick: (MenuItem) -> Unit
) : RecyclerView.Adapter<StaffMenuAdapter.StaffMenuViewHolder>() {

    class StaffMenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivMenuItem: ImageView = itemView.findViewById(R.id.ivMenuItem)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val tvItemCategory: TextView = itemView.findViewById(R.id.tvItemCategory)

        // TUKAR NI - guna AppCompatImageButton instead of Button
        val btnEdit: AppCompatImageButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: AppCompatImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StaffMenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.staff_item_menu, parent, false)
        return StaffMenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: StaffMenuViewHolder, position: Int) {
        try {
            val item = menuList[position]

            holder.tvItemName.text = item.name
            holder.tvItemPrice.text = String.format("RM %.2f", item.price)
            holder.tvItemCategory.text = item.category

            if (item.imageUrl.isNotEmpty()) {
                Glide.with(holder.itemView.context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.coffee)
                    .error(R.drawable.coffee)
                    .into(holder.ivMenuItem)
            } else {
                holder.ivMenuItem.setImageResource(R.drawable.coffee)
            }

            holder.btnEdit.setOnClickListener {
                try {
                    onEditClick(item)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            holder.btnDelete.setOnClickListener {
                try {
                    onDeleteClick(item)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int = menuList.size
}