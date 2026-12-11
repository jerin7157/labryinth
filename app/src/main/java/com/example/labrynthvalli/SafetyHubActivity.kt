package com.example.labrynthvalli

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat

class SafetyHubActivity : AppCompatActivity() {

    private lateinit var btnCallWomenHelpline: Button
    private lateinit var btnCallEmergency: Button
    private lateinit var btnShareLocationSMS: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_safety_hub)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Women & Commuter Safety Hub"

        btnCallWomenHelpline = findViewById(R.id.btnCallWomenHelpline)
        btnCallEmergency = findViewById(R.id.btnCallEmergency)
        btnShareLocationSMS = findViewById(R.id.btnShareLocationSMS)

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

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menu?.add(0, 1, 0, "Toggle Light/Dark Theme")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        } else if (item.itemId == 1) {
            val current = AppCompatDelegate.getDefaultNightMode()
            if (current == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
