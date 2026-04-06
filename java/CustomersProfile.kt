package com.example.fyp1225

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import de.hdodenhof.circleimageview.CircleImageView
import java.io.IOException
import android.widget.LinearLayout
import android.widget.Button
import android.widget.EditText
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.view.LayoutInflater
import com.bumptech.glide.load.engine.DiskCacheStrategy

class CustomersProfile : AppCompatActivity() {

    // Profile Views
    private lateinit var profileImage: CircleImageView
    private lateinit var btnEditImage: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvCustomerName: TextView
    private lateinit var btnEditProfile: Button

    // Menu Buttons
    private lateinit var btnOrderHistory: LinearLayout
    private lateinit var btnMyVouchers: LinearLayout
    private lateinit var btnLogout: LinearLayout

    // Stats Cards
    private lateinit var tvPointsValue: TextView
    private lateinit var tvVouchersValue: TextView
    private lateinit var tvPointsApprox: TextView
    private lateinit var layoutPoints: CardView
    private lateinit var layoutVouchers: CardView

    // Firebase
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private var currentImageUrl: String? = null

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                uploadImageToFirebase(it)
            } catch (e: IOException) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.customers_profile)

        initViews()
        setupFirebase()
        setupClickListeners()
        loadUserData()
        loadPointsAndVouchers()
    }

    private fun initViews() {
        profileImage = findViewById(R.id.profile_image)
        btnEditImage = findViewById(R.id.btn_edit_image)
        tvEmail = findViewById(R.id.tv_email)
        tvPhone = findViewById(R.id.tv_phone)
        tvCustomerName = findViewById(R.id.tv_customer_name)
        btnEditProfile = findViewById(R.id.btn_edit_profile)
        btnOrderHistory = findViewById(R.id.btn_order_history)
        btnMyVouchers = findViewById(R.id.btn_my_vouchers)
        btnLogout = findViewById(R.id.btn_logout)

        tvPointsValue = findViewById(R.id.tv_points_value)
        tvVouchersValue = findViewById(R.id.tv_vouchers_value)
        tvPointsApprox = findViewById(R.id.tv_points_approx)
        layoutPoints = findViewById(R.id.layout_points)
        layoutVouchers = findViewById(R.id.layout_vouchers)

        tvPointsValue.text = "0"
        tvVouchersValue.text = "0"
        tvPointsApprox.text = "≈ RM0.00"

        // Make profile image clickable
        profileImage.setOnClickListener {
            showFullscreenImage()
        }
    }

    private fun setupFirebase() {
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    private fun setupClickListeners() {
        btnEditImage.setOnClickListener {
            getContent.launch("image/*")
        }

        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        btnOrderHistory.setOnClickListener {
            startActivity(Intent(this, CustomersOrderHistory::class.java))
        }

        btnMyVouchers.setOnClickListener {
            startActivity(Intent(this, CustomersVoucher::class.java))
        }

        layoutPoints.setOnClickListener {
            val points = tvPointsValue.text.toString()
            Toast.makeText(this, "You have $points points", Toast.LENGTH_SHORT).show()
        }

        layoutVouchers.setOnClickListener {
            val vouchers = tvVouchersValue.text.toString()
            Toast.makeText(this, "You have $vouchers active vouchers", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener { showLogoutDialog() }
    }

    // 🔥 Show fullscreen image dialog with centered image
    private fun showFullscreenImage() {
        Log.d("Profile", "showFullscreenImage called")
        Log.d("Profile", "currentImageUrl: $currentImageUrl")

        if (currentImageUrl.isNullOrEmpty()) {
            Toast.makeText(this, "No profile image", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = AlertDialog.Builder(this)
            .setView(R.layout.dialog_fullscreen_image)
            .setCancelable(true)
            .create()

        dialog.show()

        // Make dialog fullscreen
        dialog.window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.black)

        // Get the image view and load image
        val fullscreenImage = dialog.findViewById<ImageView>(R.id.fullscreenImage)

        Glide.with(this)
            .load(currentImageUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.profile)
            .error(R.drawable.profile)
            .into(fullscreenImage)

        // Click to close
        fullscreenImage?.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun showEditProfileDialog() {
        val currentUser = firebaseAuth.currentUser ?: return
        val userId = currentUser.uid

        val currentName = tvCustomerName.text.toString()
        val currentPhone = tvPhone.text.toString()

        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etPhone = dialogView.findViewById<EditText>(R.id.etPhone)

        etName.setText(currentName)
        etPhone.setText(currentPhone)

        AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newName = etName.text.toString().trim()
                val newPhone = etPhone.text.toString().trim()

                if (newName.isNotEmpty()) {
                    updateUserProfile(userId, newName, newPhone)
                } else {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateUserProfile(userId: String, name: String, phone: String) {
        val updates = hashMapOf<String, Any>(
            "name" to name,
            "phone" to phone
        )

        firestore.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                val sharedPref = getSharedPreferences("CustomerPref", MODE_PRIVATE)
                sharedPref.edit().putString("customer_name", name).apply()
                sharedPref.edit().putString("customer_phone", phone).apply()

                tvCustomerName.text = name
                tvPhone.text = phone
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadPointsAndVouchers() {
        val userId = firebaseAuth.currentUser?.uid ?: return

        val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val points = sharedPref.getInt("user_points", 0)
        tvPointsValue.text = points.toString()
        updatePointsApprox(points)

        firestore.collection("users")
            .document(userId)
            .collection("vouchers")
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { documents ->
                tvVouchersValue.text = documents.size().toString()
            }
            .addOnFailureListener {
                tvVouchersValue.text = "0"
            }

        firestore.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val firestorePoints = document.getLong("points")?.toInt() ?: points
                    if (firestorePoints != points) {
                        tvPointsValue.text = firestorePoints.toString()
                        updatePointsApprox(firestorePoints)
                        sharedPref.edit().putInt("user_points", firestorePoints).apply()
                    }
                }
            }
    }

    private fun updatePointsApprox(points: Int) {
        val approxValue = points / 100.0
        tvPointsApprox.text = "≈ RM${String.format("%.2f", approxValue)}"
    }

    private fun loadUserData() {
        val currentUser = firebaseAuth.currentUser ?: run {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val userId = currentUser.uid

        tvEmail.text = currentUser.email ?: "No email"

        Log.d("Profile", "🔍 Loading user data from Firestore for: $userId")

        firestore.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val name = document.getString("name") ?: "Customer"
                    val phone = document.getString("phone") ?: "Not provided"
                    val profileImageUrl = document.getString("profileImage")

                    currentImageUrl = profileImageUrl

                    Log.d("Profile", "✅ Loaded - Name: $name, Phone: $phone")
                    Log.d("Profile", "✅ Profile Image URL: $profileImageUrl")

                    tvCustomerName.text = name
                    tvPhone.text = if (phone.isNotEmpty()) phone else "Not provided"

                    if (!profileImageUrl.isNullOrEmpty()) {
                        Glide.with(this@CustomersProfile)
                            .load(profileImageUrl)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .placeholder(R.drawable.profile)
                            .error(R.drawable.profile)
                            .into(profileImage)
                    } else {
                        profileImage.setImageResource(R.drawable.profile)
                    }

                    val sharedPref = getSharedPreferences("CustomerPref", MODE_PRIVATE)
                    sharedPref.edit().putString("customer_name", name).apply()
                    sharedPref.edit().putString("customer_phone", phone).apply()

                } else {
                    Log.d("Profile", "⚠️ No user document found, using defaults")
                    tvCustomerName.text = "Customer"
                    tvPhone.text = "Not provided"
                    profileImage.setImageResource(R.drawable.profile)
                    currentImageUrl = null
                }
            }
            .addOnFailureListener { e ->
                Log.e("Profile", "❌ Error loading user data: ${e.message}")
                tvCustomerName.text = "Customer"
                tvPhone.text = "Not provided"
                profileImage.setImageResource(R.drawable.profile)
            }
    }

    private fun uploadImageToFirebase(imageUri: Uri) {
        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show()

        val userId = firebaseAuth.currentUser?.uid ?: return
        val imageUrl = imageUri.toString()

        firestore.collection("users").document(userId)
            .update("profileImage", imageUrl)
            .addOnSuccessListener {
                currentImageUrl = imageUrl
                Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.profile)
                    .into(profileImage)
                Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show()
                Log.d("Profile", "✅ Image URL saved: $imageUrl")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("Profile", "Error saving image: ${e.message}")
            }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                // 🔥 Clear SharedPreferences
                val sharedPref = getSharedPreferences("CustomerPref", MODE_PRIVATE)
                sharedPref.edit().clear().apply()

                // Sign out
                firebaseAuth.signOut()

                // Go to welcome page
                startActivity(Intent(this, RoleSelection::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadPointsAndVouchers()
        loadUserData()
    }
}