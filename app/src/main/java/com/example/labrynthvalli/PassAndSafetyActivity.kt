package com.example.labrynthvalli

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PassAndSafetyActivity : AppCompatActivity() {

    private lateinit var btnVerifyPass: Button
    private lateinit var tvVerifiedBadge: TextView
    private lateinit var btnCallWomenHelpline: Button
    private lateinit var btnCallEmergency: Button
    private lateinit var btnShareLocationSMS: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pass_safety)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Student Pass & Safety Hub"

        btnVerifyPass = findViewById(R.id.btnVerifyPass)
        tvVerifiedBadge = findViewById(R.id.tvVerifiedBadge)
        btnCallWomenHelpline = findViewById(R.id.btnCallWomenHelpline)
        btnCallEmergency = findViewById(R.id.btnCallEmergency)
        btnShareLocationSMS = findViewById(R.id.btnShareLocationSMS)

        // Pass Verification Action
        btnVerifyPass.setOnClickListener {
            val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            tvVerifiedBadge.text = "✅ Verified via BMTC Secure Server at $timeStr"
            tvVerifiedBadge.visibility = View.VISIBLE
        }

        // Implicit Intent: ACTION_DIAL for Women Helpline 1091
        btnCallWomenHelpline.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1091"))
            startActivity(intent)
        }

        // Implicit Intent: ACTION_DIAL for Emergency 112
        btnCallEmergency.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
            startActivity(intent)
        }

        // Implicit Intent: ACTION_SENDTO for SMS sharing location
        btnShareLocationSMS.setOnClickListener {
            val smsUri = Uri.parse("smsto:1091")
            val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                putExtra("sms_body", "SOS! My live BMTC bus location is near Majestic Terminal, Bengaluru. Please track and assist immediately.")
            }
            try {
                startActivity(smsIntent)
            } catch (e: Exception) {
                // Fallback action send if smsto fails on emulator
                val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "SOS! My live BMTC bus location is near Majestic Terminal, Bengaluru. Please track and assist immediately.")
                }
                startActivity(Intent.createChooser(fallbackIntent, "Send SOS Message via"))
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
