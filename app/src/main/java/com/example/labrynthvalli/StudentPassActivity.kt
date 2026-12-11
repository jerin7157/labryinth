package com.example.labrynthvalli

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudentPassActivity : AppCompatActivity() {

    private lateinit var dbHelper: BmtcDatabaseHelper
    private lateinit var passesListContainer: LinearLayout
    private lateinit var btnOpenApplyPass: Button

    private val bmtcStops = arrayOf(
        "Kengeri", "Vijayanagar", "Majestic", "Shivajinagar", "Indiranagar", "Tin Factory", "KR Puram", "Whitefield",
        "Silk Board", "BTM Layout", "Munneshwara Temple (Christ University)", "Koramangala", "Domlur", "Mekhri Circle", "Hebbal",
        "KR Market", "Jayanagar", "JP Nagar", "Banashankari", "Electronic City",
        "Yelahanka", "MG Road", "Shantinagar", "SG Palaya"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_pass)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)
        dbHelper = BmtcDatabaseHelper(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Digital Student Concession Passes"

        passesListContainer = findViewById(R.id.passesListContainer)
        btnOpenApplyPass = findViewById(R.id.btnOpenApplyPass)

        btnOpenApplyPass.setOnClickListener {
            showApplyPassBottomSheet()
        }

        loadAllPasses()
    }

    private fun loadAllPasses() {
        passesListContainer.removeAllViews()
        val passes = dbHelper.getAllStudentPasses()
        val inflater = LayoutInflater.from(this)

        if (passes.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "No active student passes found. Apply for one above."
                setTextColor(resources.getColor(R.color.text_muted, theme))
                textSize = 14f
                setPadding(8, 16, 8, 16)
            }
            passesListContainer.addView(emptyTv)
            return
        }

        for (pass in passes) {
            val card = inflater.inflate(R.layout.item_bus, passesListContainer, false) as MaterialCardView
            val tvBusNo = card.findViewById<TextView>(R.id.tvBusNo)
            val tvBusFare = card.findViewById<TextView>(R.id.tvBusFare)
            val tvRouteName = card.findViewById<TextView>(R.id.tvRouteName)
            val tvEta = card.findViewById<TextView>(R.id.tvEta)
            val tvCrowd = card.findViewById<TextView>(R.id.tvCrowd)

            tvBusNo.text = pass.passId
            tvBusFare.text = "ACTIVE"
            tvRouteName.text = "${pass.studentName} (${pass.validRoute})"
            tvEta.text = "Validity: ${pass.validUntil}"
            tvCrowd.text = "🛡️ Valid Student Pass"

            tvCrowd.setBackgroundColor(0xFFE8F5E9.toInt())
            tvCrowd.setTextColor(0xFF2E7D32.toInt())

            passesListContainer.addView(card)
        }
    }

    private fun showApplyPassBottomSheet() {
        val sheetDialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_apply_pass, null)

        val etName = view.findViewById<TextInputEditText>(R.id.etStudentName)
        val etCollege = view.findViewById<TextInputEditText>(R.id.etCollegeName)
        val etId = view.findViewById<TextInputEditText>(R.id.etStudentId)
        val etFrom = view.findViewById<AutoCompleteTextView>(R.id.etPassFrom)
        val etTo = view.findViewById<AutoCompleteTextView>(R.id.etPassTo)
        val tvMonthlyFare = view.findViewById<TextView>(R.id.tvPassMonthlyFare)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitPassApplication)

        val stopsAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bmtcStops)
        etFrom.setAdapter(stopsAdapter)
        etFrom.threshold = 1

        etFrom.setOnClickListener { etFrom.showDropDown() }
        etFrom.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etFrom.showDropDown() }

        var calculatedMonthlyFare = 650

        etFrom.setOnItemClickListener { _, _, _, _ ->
            val fromStop = etFrom.text.toString().trim()
            val validDestinations = dbHelper.getValidDestinationStops(fromStop)
            val destAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, validDestinations)
            etTo.setAdapter(destAdapter)
            etTo.setText("")
        }

        val fareWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val fromStop = etFrom.text.toString().trim()
                val toStop = etTo.text.toString().trim()
                if (fromStop.isNotEmpty() && toStop.isNotEmpty()) {
                    val fromIdx = bmtcStops.indexOfFirst { it.equals(fromStop, ignoreCase = true) }
                    val toIdx = bmtcStops.indexOfFirst { it.equals(toStop, ignoreCase = true) }
                    val segments = if (fromIdx != -1 && toIdx != -1) Math.abs(fromIdx - toIdx) else 3
                    calculatedMonthlyFare = 350 + (segments * 45)
                    tvMonthlyFare.text = "Monthly Concession Fare: ₹$calculatedMonthlyFare / month"
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etFrom.addTextChangedListener(fareWatcher)
        etTo.addTextChangedListener(fareWatcher)

        etTo.setOnClickListener { etTo.showDropDown() }
        etTo.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etTo.showDropDown() }

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val college = etCollege.text.toString().trim()
            val stId = etId.text.toString().trim()
            val from = etFrom.text.toString().trim()
            val to = etTo.text.toString().trim()

            if (name.isEmpty() || from.isEmpty() || to.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passId = "BMTC-STU-2025-${(1000..9999).random()}"
            val validRoute = "$from ➔ $to ($college [ID: $stId] - ₹$calculatedMonthlyFare/mo)"
            dbHelper.insertStudentPass(name, passId, validRoute, "Dec 31, 2025", "ACTIVE")

            sheetDialog.dismiss()
            Toast.makeText(this, "Student pass generated successfully!", Toast.LENGTH_LONG).show()
            loadAllPasses()
        }

        sheetDialog.setContentView(view)
        sheetDialog.show()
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
