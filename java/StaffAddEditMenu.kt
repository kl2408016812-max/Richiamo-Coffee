package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.firestore.FirebaseFirestore

class StaffAddEditMenu : AppCompatActivity() {

    // Views
    private lateinit var toolbar: Toolbar
    private lateinit var etName: EditText
    private lateinit var etPrice: EditText
    private lateinit var etImageUrl: EditText
    private lateinit var cbAvailable: CheckBox
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var spinnerCategory: Spinner

    // Categories
    private val categories = arrayOf(
        "Hot Beverages",
        "Cold Beverages",
        "Ice Blended",
        "Smoothies",
        "Set Nasi",
        "Nasi Lemak",
        "Noodle Series",
        "Sides & Snacks"
    )

    private val db = FirebaseFirestore.getInstance()
    private var menuId: String? = null
    private var mode: String = "add"
    private val TAG = "StaffAddEditMenu"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_add_edit_menu)

        try {
            initViews()
            setupToolbar()
            setupSpinner()
            getIntentData()

            if (mode == "edit" && menuId != null) {
                loadMenuItemData()
            }

            setupClickListeners()

        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        etName = findViewById(R.id.etName)
        etPrice = findViewById(R.id.etPrice)
        etImageUrl = findViewById(R.id.etImageUrl)
        cbAvailable = findViewById(R.id.cbAvailable)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        spinnerCategory = findViewById(R.id.spinnerCategory)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter
    }

    private fun getIntentData() {
        mode = intent.getStringExtra("mode") ?: "add"
        menuId = intent.getStringExtra("menuItemId") ?: intent.getStringExtra("menuItem")

        supportActionBar?.title = if (mode == "add") "Add Menu Item" else "Edit Menu Item"
        Log.d(TAG, "Mode: $mode, menuId: $menuId")
    }

    private fun loadMenuItemData() {
        menuId?.let { id ->
            db.collection("menu").document(id).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        etName.setText(document.getString("name") ?: "")

                        val price = document.getDouble("price") ?: 0.0
                        etPrice.setText(if (price > 0) price.toString() else "")

                        // Set spinner to correct category
                        val category = document.getString("category") ?: "Hot Beverages"
                        val spinnerPosition = categories.indexOf(category)
                        if (spinnerPosition >= 0) {
                            spinnerCategory.setSelection(spinnerPosition)
                        }

                        etImageUrl.setText(document.getString("imageUrl") ?: "")
                        cbAvailable.isChecked = document.getBoolean("available") ?: true
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to load: ${e.message}")
                    Toast.makeText(this, "Failed to load item", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveMenuItem()
        }

        btnCancel.setOnClickListener {
            onBackPressed()
        }
    }

    private fun saveMenuItem() {
        // Get values
        val name = etName.text.toString().trim()
        val priceStr = etPrice.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()
        val imageUrl = etImageUrl.text.toString().trim()
        val available = cbAvailable.isChecked

        // Validate
        if (name.isEmpty()) {
            etName.error = "Name required"
            etName.requestFocus()
            return
        }

        if (priceStr.isEmpty()) {
            etPrice.error = "Price required"
            etPrice.requestFocus()
            return
        }

        val price = priceStr.toDoubleOrNull()
        if (price == null || price <= 0) {
            etPrice.error = "Invalid price"
            etPrice.requestFocus()
            return
        }

        Log.d(TAG, "Saving item - Name: $name, Category: $category, Price: $price")

        // Create menu item (NO DESCRIPTION)
        val menuItem = hashMapOf(
            "name" to name,
            "price" to price,
            "category" to category,
            "imageUrl" to imageUrl,
            "available" to available
        )

        btnSave.isEnabled = false

        if (menuId != null && mode == "edit") {
            // Update
            db.collection("menu").document(menuId!!)
                .update(menuItem as Map<String, Any>)
                .addOnSuccessListener {
                    Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
                .addOnFailureListener { e ->
                    btnSave.isEnabled = true
                    Log.e(TAG, "Update failed: ${e.message}")
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
                }
        } else {
            // Add new
            db.collection("menu")
                .add(menuItem)
                .addOnSuccessListener {
                    Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
                .addOnFailureListener { e ->
                    btnSave.isEnabled = true
                    Log.e(TAG, "Add failed: ${e.message}")
                    Toast.makeText(this, "Add failed", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun onBackPressed() {
        AlertDialog.Builder(this)
            .setTitle("Discard Changes?")
            .setMessage("Are you sure you want to go back?")
            .setPositiveButton("Discard") { _, _ ->
                setResult(RESULT_CANCELED)
                super.onBackPressed()
            }
            .setNegativeButton("Stay", null)
            .show()
    }
}