package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.example.fyp1225.adapter.StaffMenuAdapter
import com.example.fyp1225.model.MenuItem

class StaffManageMenu : AppCompatActivity() {

    // Views
    private lateinit var toolbar: Toolbar
    private lateinit var btnAddItem: Button
    private lateinit var rvMenuList: RecyclerView
    private lateinit var tvSelectedCategory: TextView

    // Category buttons - ALL BUTTONS FROM XML
    private lateinit var btnAllItems: Button
    private lateinit var btnHotBeverage: Button
    private lateinit var btnColdBeverages: Button
    private lateinit var btnIceBlended: Button
    private lateinit var btnSmoothies: Button
    private lateinit var btnSetNasi: Button
    private lateinit var btnNasiLemak: Button
    private lateinit var btnNoodleSeries: Button
    private lateinit var btnSidesSnacks: Button

    // Lists
    private val fullMenuList = mutableListOf<MenuItem>()  // Semua items
    private val filteredMenuList = mutableListOf<MenuItem>()  // Items yang dah difilter
    private lateinit var menuAdapter: StaffMenuAdapter

    // Firebase
    private val db = FirebaseFirestore.getInstance()

    // Variables
    private var currentCategory = "All Items"
    private val TAG = "StaffManageMenu"

    companion object {
        private const val REQUEST_ADD_EDIT = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_manage_menu)

        try {
            initViews()
            setupToolbar()
            setupCategoryButtons()
            setupRecyclerView()
            loadMenuItems()
            setupClickListeners()
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        btnAddItem = findViewById(R.id.btnAddItem)
        rvMenuList = findViewById(R.id.rvMenuList)
        tvSelectedCategory = findViewById(R.id.tvSelectedCategory)

        // Category buttons - ALL BUTTONS FROM XML
        btnAllItems = findViewById(R.id.btnAllItems)
        btnHotBeverage = findViewById(R.id.btnHotBeverage)
        btnColdBeverages = findViewById(R.id.btnColdBeverages)
        btnIceBlended = findViewById(R.id.btnIceBlended)
        btnSmoothies = findViewById(R.id.btnSmoothies)
        btnSetNasi = findViewById(R.id.btnSetNasi)
        btnNasiLemak = findViewById(R.id.btnNasiLemak)
        btnNoodleSeries = findViewById(R.id.btnNoodleSeries)
        btnSidesSnacks = findViewById(R.id.btnSidesSnacks)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Manage Menu"
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupCategoryButtons() {
        // Set click listeners untuk setiap category button
        btnAllItems.setOnClickListener { filterByCategory("All Items") }
        btnHotBeverage.setOnClickListener { filterByCategory("Hot Beverages") }
        btnColdBeverages.setOnClickListener { filterByCategory("Cold Beverages") }
        btnIceBlended.setOnClickListener { filterByCategory("Ice Blended") }
        btnSmoothies.setOnClickListener { filterByCategory("Smoothies") }
        btnSetNasi.setOnClickListener { filterByCategory("Set Nasi") }
        btnNasiLemak.setOnClickListener { filterByCategory("Nasi Lemak") }
        btnNoodleSeries.setOnClickListener { filterByCategory("Noodle Series") }
        btnSidesSnacks.setOnClickListener { filterByCategory("Sides & Snacks") }
    }

    private fun setupRecyclerView() {
        menuAdapter = StaffMenuAdapter(
            menuList = filteredMenuList,
            onEditClick = { menuItem ->
                val intent = Intent(this, StaffAddEditMenu::class.java).apply {
                    putExtra("mode", "edit")
                    putExtra("menuItemId", menuItem.id)
                    putExtra("menuItemName", menuItem.name)
                    putExtra("menuItemPrice", menuItem.price)
                    putExtra("menuItemCategory", menuItem.category)
                    putExtra("menuItemDescription", menuItem.description)
                    putExtra("menuItemImageUrl", menuItem.imageUrl)
                    putExtra("menuItemAvailable", menuItem.available)
                }
                startActivityForResult(intent, REQUEST_ADD_EDIT)
            },
            onDeleteClick = { menuItem ->
                deleteMenuItem(menuItem)
            }
        )

        rvMenuList.layoutManager = LinearLayoutManager(this)
        rvMenuList.adapter = menuAdapter
    }

    private fun loadMenuItems() {
        db.collection("menu")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error loading menu: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    fullMenuList.clear()

                    for (document in snapshot.documents) {
                        try {
                            val menuItem = MenuItem(
                                id = document.id,
                                name = document.getString("name") ?: "",
                                price = document.getDouble("price") ?: 0.0,
                                category = document.getString("category") ?: "",
                                description = document.getString("description") ?: "",
                                imageUrl = document.getString("imageUrl") ?: "",
                                available = document.getBoolean("available") ?: true
                            )
                            fullMenuList.add(menuItem)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing item: ${e.message}")
                        }
                    }

                    // Show all unique categories
                    val categories = fullMenuList.map { it.category }.distinct()
                    Log.d(TAG, "Available categories: $categories")

                    // Apply current filter
                    filterByCategory(currentCategory)
                }
            }
    }

    private fun filterByCategory(category: String) {
        Log.d(TAG, "Filtering by category: $category")

        currentCategory = category
        tvSelectedCategory.text = category
        updateButtonColors(category)

        filteredMenuList.clear()

        when (category) {
            "All Items" -> {
                filteredMenuList.addAll(fullMenuList)
                Log.d(TAG, "Showing all items: ${filteredMenuList.size}")
            }
            else -> {
                val filtered = fullMenuList.filter { it.category == category }
                filteredMenuList.addAll(filtered)
                Log.d(TAG, "Showing $category: ${filteredMenuList.size} items")
            }
        }

        menuAdapter.notifyDataSetChanged()

        if (filteredMenuList.isEmpty()) {
            Toast.makeText(this, "No items in $category", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateButtonColors(selectedCategory: String) {
        // Reset semua buttons
        val buttons = listOf(
            btnAllItems, btnHotBeverage, btnColdBeverages, btnIceBlended, btnSmoothies,
            btnSetNasi, btnNasiLemak, btnNoodleSeries, btnSidesSnacks
        )

        buttons.forEach {
            it.backgroundTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#808080")
            )
            it.setTextColor(android.graphics.Color.BLACK)
        }

        // Set button yang dipilih
        val selectedButton = when (selectedCategory) {
            "All Items" -> btnAllItems
            "Hot Beverages" -> btnHotBeverage
            "Cold Beverages" -> btnColdBeverages
            "Ice Blended" -> btnIceBlended
            "Smoothies" -> btnSmoothies
            "Set Nasi" -> btnSetNasi
            "Nasi Lemak" -> btnNasiLemak
            "Noodle Series" -> btnNoodleSeries
            "Sides & Snacks" -> btnSidesSnacks
            else -> btnAllItems
        }

        selectedButton.backgroundTintList = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor("#000000")
        )
        selectedButton.setTextColor(android.graphics.Color.WHITE)
    }

    private fun setupClickListeners() {
        btnAddItem.setOnClickListener {
            Log.d(TAG, "Add Item clicked")
            try {
                val intent = Intent(this, StaffAddEditMenu::class.java).apply {
                    putExtra("mode", "add")
                }
                startActivityForResult(intent, REQUEST_ADD_EDIT)
            } catch (e: Exception) {
                Log.e(TAG, "Error opening add menu: ${e.message}")
                e.printStackTrace()
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteMenuItem(menuItem: MenuItem) {
        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete ${menuItem.name}?")
            .setPositiveButton("Delete") { _, _ ->
                db.collection("menu").document(menuItem.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
                        Log.d(TAG, "Item deleted: ${menuItem.name}")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to delete: ${e.message}")
                        Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_ADD_EDIT) {
            when (resultCode) {
                RESULT_OK -> {
                    val message = data?.getStringExtra("result_message") ?: "Operation successful"
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Add/Edit successful")
                }
                RESULT_CANCELED -> {
                    Log.d(TAG, "Add/Edit cancelled")
                }
            }
        }
    }
}