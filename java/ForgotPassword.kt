package com.example.fyp1225

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions

class ForgotPassword : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var nextButton: Button
    private lateinit var securityLayout: LinearLayout
    private lateinit var passwordLayout: LinearLayout
    private lateinit var securityQuestionText: TextView
    private lateinit var securityAnswerEditText: EditText
    private lateinit var verifyAnswerButton: Button
    private lateinit var newPasswordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var resetPasswordButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var backToLoginTextView: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var functions: FirebaseFunctions

    private var userId: String = ""
    private var userEmail: String = ""
    private var securityAnswer: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.forgot_password)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        functions = FirebaseFunctions.getInstance()

        // Initialize views
        emailEditText = findViewById(R.id.emailEditText)
        nextButton = findViewById(R.id.nextButton)
        securityLayout = findViewById(R.id.securityLayout)
        passwordLayout = findViewById(R.id.passwordLayout)
        securityQuestionText = findViewById(R.id.securityQuestionText)
        securityAnswerEditText = findViewById(R.id.securityAnswerEditText)
        verifyAnswerButton = findViewById(R.id.verifyAnswerButton)
        newPasswordEditText = findViewById(R.id.newPasswordEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)
        resetPasswordButton = findViewById(R.id.resetPasswordButton)
        progressBar = findViewById(R.id.progressBar)
        backToLoginTextView = findViewById(R.id.backToLoginTextView)

        // Initially hide other layouts
        securityLayout.visibility = View.GONE
        passwordLayout.visibility = View.GONE

        nextButton.setOnClickListener { checkEmail() }
        verifyAnswerButton.setOnClickListener { verifySecurityAnswer() }
        resetPasswordButton.setOnClickListener { resetPasswordDirect() }
        backToLoginTextView.setOnClickListener { finish() }
    }

    private fun checkEmail() {
        val email = emailEditText.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            emailEditText.error = "Email required"
            return
        }

        progressBar.visibility = View.VISIBLE
        nextButton.isEnabled = false

        // Get user from Firestore
        firestore.collection("users")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { documents ->
                progressBar.visibility = View.GONE
                nextButton.isEnabled = true

                if (documents.isEmpty) {
                    Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show()
                } else {
                    val user = documents.first()
                    userId = user.id
                    userEmail = email

                    val question = user.getString("securityQuestion") ?: "What is your mother's maiden name?"
                    securityAnswer = user.getString("securityAnswer")?.lowercase() ?: ""

                    // Show security question
                    securityQuestionText.text = question
                    emailEditText.visibility = View.GONE
                    nextButton.visibility = View.GONE
                    securityLayout.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                nextButton.isEnabled = true
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun verifySecurityAnswer() {
        val answer = securityAnswerEditText.text.toString().trim().lowercase()

        if (TextUtils.isEmpty(answer)) {
            securityAnswerEditText.error = "Please answer the security question"
            return
        }

        progressBar.visibility = View.VISIBLE
        verifyAnswerButton.isEnabled = false

        if (answer == securityAnswer) {
            // Answer correct, show password fields
            securityLayout.visibility = View.GONE
            passwordLayout.visibility = View.VISIBLE
            progressBar.visibility = View.GONE
            verifyAnswerButton.isEnabled = true
            Toast.makeText(this, "Answer verified! Enter new password.", Toast.LENGTH_SHORT).show()
        } else {
            progressBar.visibility = View.GONE
            verifyAnswerButton.isEnabled = true
            Toast.makeText(this, "Incorrect answer", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetPasswordDirect() {
        val newPassword = newPasswordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()

        if (TextUtils.isEmpty(newPassword)) {
            newPasswordEditText.error = "Password required"
            return
        }

        if (newPassword.length < 6) {
            newPasswordEditText.error = "Password must be at least 6 characters"
            return
        }

        if (newPassword != confirmPassword) {
            confirmPasswordEditText.error = "Passwords do not match"
            return
        }

        progressBar.visibility = View.VISIBLE
        resetPasswordButton.isEnabled = false

        // Call Cloud Function to reset password directly
        val data = hashMapOf(
            "email" to userEmail,
            "newPassword" to newPassword,
            "userId" to userId
        )

        functions.getHttpsCallable("resetUserPassword")
            .call(data)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE

                AlertDialog.Builder(this)
                    .setTitle("Password Reset Successful!")
                    .setMessage("Your password has been reset successfully.\n\nPlease login with your new password.")
                    .setPositiveButton("Login Now") { _, _ ->
                        auth.signOut()
                        finish()
                    }
                    .setCancelable(false)
                    .show()
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                resetPasswordButton.isEnabled = true

                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Failed to reset password: ${e.message}")
                    .setPositiveButton("OK", null)
                    .show()
            }
    }
}