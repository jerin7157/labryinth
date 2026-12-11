package com.example.labrynthvalli

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PassAndSafetyActivity : AppCompatActivity() {

    private lateinit var dbHelper: BmtcDatabaseHelper

    private lateinit var btnVerifyPass: Button
    private lateinit var tvVerifiedBadge: TextView
    private lateinit var btnCallWomenHelpline: Button
    private lateinit var btnCallEmergency: Button
    private lateinit var btnShareLocationSMS: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pass_safety)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)

        dbHelper = BmtcDatabaseHelper(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Student Pass & Safety Hub (SQLite)"

        btnVerifyPass = findViewById(R.id.btnVerifyPass)
        tvVerifiedBadge = findViewById(R.id.tvVerifiedBadge)
        btnCallWomenHelpline = findViewById(R.id.btnCallWomenHelpline)
        btnCallEmergency = findViewById(R.id.btnCallEmergency)
        btnShareLocationSMS = findViewById(R.id.btnShareLocationSMS)

        loadPassData()

        btnVerifyPass.setOnClickListener {
            val timeStr = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date())
            dbHelper.markPassVerified(timeStr)
            loadPassData()
            tvVerifiedBadge.visibility = View.VISIBLE
        }

        btnCallWomenHelpline.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1091"))
            startActivity(intent)
        }

        btnCallEmergency.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
            startActivity(intent)
        }

        btnShareLocationSMS.setOnClickListener {
            val smsUri = Uri.parse("smsto:112")
            val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                putExtra("sms_body", "EMERGENCY SOS: I need immediate assistance on my BMTC commute route. My location is being shared via BMTC Smart Commuter App.")
            }
            try {
                startActivity(intent)
            } catch (_: Exception) {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:112?body=" + Uri.encode("EMERGENCY SOS: I need immediate assistance on my BMTC commute route.")))
                startActivity(fallbackIntent)
            }
        }
    }

    private fun loadPassData() {
        val pass = dbHelper.getStudentPass()
        if (pass != null && pass.lastVerifiedAt != "Not Verified") {
            tvVerifiedBadge.text = "🛡️ Verified Offline Pass (${pass.lastVerifiedAt})"
            tvVerifiedBadge.visibility = View.VISIBLE
        } else {
            tvVerifiedBadge.visibility = View.GONE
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
