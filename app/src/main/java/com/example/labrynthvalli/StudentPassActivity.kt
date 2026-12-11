package com.example.labrynthvalli

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudentPassActivity : AppCompatActivity() {

    private lateinit var dbHelper: BmtcDatabaseHelper
    private lateinit var btnVerifyPass: Button
    private lateinit var tvVerifiedBadge: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_pass)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)
        dbHelper = BmtcDatabaseHelper(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Digital Student Concession Pass"

        btnVerifyPass = findViewById(R.id.btnVerifyPass)
        tvVerifiedBadge = findViewById(R.id.tvVerifiedBadge)

        loadPassData()

        btnVerifyPass.setOnClickListener {
            val timeStr = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date())
            dbHelper.markPassVerified(timeStr)
            loadPassData()
            tvVerifiedBadge.visibility = View.VISIBLE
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
