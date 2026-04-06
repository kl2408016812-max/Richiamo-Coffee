package com.example.fyp1225

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class PageWelcome : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var tvAutoRedirect: TextView
    private var progressStatus = 0
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_page)

        // Initialize views
        progressBar = findViewById(R.id.progressBar)
        tvAutoRedirect = findViewById(R.id.tvAutoRedirect)

        // Auto-redirect to customers after 3 seconds
        startAutoRedirect()
    }

    private fun startAutoRedirect() {
        // Simulate loading progress
        Thread {
            while (progressStatus < 100) {
                progressStatus += 1
                handler.post {
                    progressBar.progress = progressStatus
                    tvAutoRedirect.text = "Loading... $progressStatus%"
                }
                try {
                    Thread.sleep(30) // 3 seconds total for 100%
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
            // After loading completes, go to
            handler.post {
                navigateToRoleSelection()
            }
        }.start()
    }

    private fun navigateToRoleSelection() {
        val intent = Intent(this, RoleSelection::class.java)
        startActivity(intent)
        finish()
    }
}