package com.example.fyp1225

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StaffDashboard : AppCompatActivity() {

    // Views
    private var toolbar: Toolbar? = null
    private lateinit var tvWelcome: TextView
    private lateinit var cvManageMenu: CardView
    private lateinit var cvOrderHistory: CardView
    private lateinit var cvViewOrders: CardView
    private lateinit var btnLogout: MaterialButton

    // Firebase & SharedPreferences
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var sharedPreferences: SharedPreferences

    private val TAG = "StaffDashboard"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.staff_dashboard)

        Log.d(TAG, "onCreate started")

        try {
            // Initialize Firebase
            auth = FirebaseAuth.getInstance()
            db = FirebaseFirestore.getInstance()

            // Initialize SharedPreferences
            sharedPreferences = getSharedPreferences("StaffPref", MODE_PRIVATE)
            Log.d(TAG, "SharedPreferences initialized")

            // Initialize views
            initViews()

            // Setup toolbar
            setupToolbar()

            // Check login status
            if (!checkLoginStatus()) {
                return
            }

            // Load staff information
            loadStaffInfo()

            // Setup click listeners
            setupClickListeners()

            Log.d(TAG, "onCreate completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews() {
        Log.d(TAG, "Initializing views")

        try {
            toolbar = findViewById(R.id.toolbar)
            tvWelcome = findViewById(R.id.tvWelcome)
            cvManageMenu = findViewById(R.id.cvManageMenu)
            cvOrderHistory = findViewById(R.id.cvOrderHistory)
            cvViewOrders = findViewById(R.id.cvViewOrders)
            btnLogout = findViewById(R.id.btnLogout)

            Log.d(TAG, "toolbar: ${if (toolbar != null) "found" else "NULL"}")
        } catch (e: Exception) {
            Log.e(TAG, "Error in initViews: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun setupToolbar() {
        try {
            if (toolbar != null) {
                Log.d(TAG, "Setting up toolbar")
                setSupportActionBar(toolbar)
                supportActionBar?.let { actionBar ->
                    actionBar.title = "Staff Dashboard"
                    actionBar.setDisplayHomeAsUpEnabled(false)
                    actionBar.setDisplayShowHomeEnabled(true)
                }
                Log.d(TAG, "Toolbar setup successful")
            } else {
                Log.e(TAG, "Toolbar is null, cannot setup")
                supportActionBar?.hide()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up toolbar: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun checkLoginStatus(): Boolean {
        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)
        Log.d(TAG, "isLoggedIn from SharedPreferences: $isLoggedIn")

        if (!isLoggedIn) {
            Log.d(TAG, "No login session in SharedPreferences, redirecting to login")
            navigateToLogin()
            return false
        }

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Log.d(TAG, "No Firebase user, but continuing with SharedPreferences login")
        } else {
            Log.d(TAG, "Firebase user: ${currentUser.email}")
        }

        return true
    }

    private fun loadStaffInfo() {
        try {
            val staffEmail = sharedPreferences.getString("staffEmail", "Staff")
            Log.d(TAG, "Staff email: $staffEmail")

            val displayName = staffEmail?.substringBefore("@")?.replace(".", " ")?.capitalize() ?: "Staff"
            tvWelcome.text = "Welcome, $displayName!"

            val currentUser = auth.currentUser
            if (currentUser != null) {
                db.collection("staff")
                    .document(currentUser.uid)
                    .get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            val name = document.getString("name")
                            if (!name.isNullOrEmpty()) {
                                tvWelcome.text = "Welcome, $name!"
                                Log.d(TAG, "Staff name loaded: $name")
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to load staff name: ${e.message}")
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading staff info: ${e.message}")
            tvWelcome.text = "Welcome, Staff!"
        }
    }

    private fun setupClickListeners() {
        Log.d(TAG, "Setting up click listeners")

        try {
            // 1. Manage Menu - Navigate to StaffManageMenu
            cvManageMenu.setOnClickListener {
                Log.d(TAG, "Manage Menu clicked")
                try {
                    val intent = Intent(this, StaffManageMenu::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } catch (e: Exception) {
                    Log.e(TAG, "Error opening Manage Menu: ${e.message}")
                    Toast.makeText(this, "Manage Menu feature is under development", Toast.LENGTH_SHORT).show()
                }
            }

            // 2. View Orders - Navigate to StaffViewOrders
            cvViewOrders.setOnClickListener {
                Log.d(TAG, "View Orders clicked")
                try {
                    val intent = Intent(this, StaffViewOrders::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } catch (e: Exception) {
                    Log.e(TAG, "Error opening View Orders: ${e.message}")
                    Toast.makeText(this, "View Orders feature is under development", Toast.LENGTH_SHORT).show()
                }
            }

            // 3. Order History - Navigate to StaffOrderHistory
            cvOrderHistory.setOnClickListener {
                Log.d(TAG, "Order History clicked")
                try {
                    val intent = Intent(this, StaffOrderHistory::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } catch (e: Exception) {
                    Log.e(TAG, "Error opening Order History: ${e.message}")
                    Toast.makeText(this, "Order History feature is under development", Toast.LENGTH_SHORT).show()
                }
            }

            // 4. Logout button
            btnLogout.setOnClickListener {
                Log.d(TAG, "Logout clicked")
                showLogoutConfirmation()
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error setting click listeners: ${e.message}")
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                performLogout()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    private fun performLogout() {
        try {
            Log.d(TAG, "Performing logout")

            // Clear SharedPreferences
            sharedPreferences.edit().clear().apply()
            Log.d(TAG, "SharedPreferences cleared")

            // Sign out from Firebase Auth
            try {
                auth.signOut()
                Log.d(TAG, "Firebase Auth signed out")
            } catch (e: Exception) {
                Log.e(TAG, "Error signing out Firebase: ${e.message}")
            }

            // Show success message
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()

            // Navigate to Role Selection
            navigateToRoleSelection()

        } catch (e: Exception) {
            Log.e(TAG, "Error during logout: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Error during logout: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun navigateToRoleSelection() {
        Log.d(TAG, "Navigating to RoleSelection")
        val intent = Intent(this, RoleSelection::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun navigateToLogin() {
        Log.d(TAG, "Navigating to StaffLogin")
        val intent = Intent(this, StaffLogin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")

        if (!sharedPreferences.getBoolean("isLoggedIn", false)) {
            Log.d(TAG, "Login session lost in onResume")
            navigateToLogin()
            return
        }

        loadStaffInfo()
    }

    override fun onBackPressed() {
        Log.d(TAG, "Back button pressed")
        showLogoutConfirmation()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}