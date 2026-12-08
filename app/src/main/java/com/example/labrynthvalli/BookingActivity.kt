package com.example.labrynthvalli

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingActivity : AppCompatActivity() {

    private val bmtcStops = arrayOf(
        "Silk Board",
        "Hebbal",
        "Majestic",
        "ITPL",
        "Banashankari",
        "Domlur",
        "Bannerghatta",
        "Yelahanka",
        "Kengeri",
        "Jayanagar",
        "Indiranagar",
        "KR Market",
        "Shivajinagar",
        "Electronic City",
        "Marathahalli",
        "MG Road",
        "Tin Factory",
        "KR Puram",
        "Mekhri Circle",
        "Vijayanagar",
        "BTM Layout",
        "JP Nagar",
        "Whitefield",
        "Yeshwanthpur",
        "Shantinagar",
        "Koramangala"
    )

    private var baseFare: Int = 35
    private var passedBaseFare: Int = -1
    private var selectedRoute: String = ""
    private var busNo: String = "General"

    private lateinit var tvSelectedRouteInfo: TextView
    private lateinit var etSource: AutoCompleteTextView
    private lateinit var etDestination: AutoCompleteTextView
    private lateinit var rgBusType: RadioGroup
    private lateinit var tvLiveFare: TextView
    private lateinit var btnPayGenerate: Button
    private lateinit var cardTicketReceipt: MaterialCardView
    private lateinit var tvTicketId: TextView
    private lateinit var tvTicketTime: TextView
    private lateinit var tvTicketRoute: TextView
    private lateinit var tvTicketFarePaid: TextView
    private lateinit var btnShareTicket: Button
    private lateinit var btnViewMap: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        // Enable action bar back arrow
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "BMTC Ticket Booking"

        tvSelectedRouteInfo = findViewById(R.id.tvSelectedRouteInfo)
        etSource = findViewById(R.id.etSource)
        etDestination = findViewById(R.id.etDestination)
        rgBusType = findViewById(R.id.rgBusType)
        tvLiveFare = findViewById(R.id.tvLiveFare)
        btnPayGenerate = findViewById(R.id.btnPayGenerate)
        cardTicketReceipt = findViewById(R.id.cardTicketReceipt)
        tvTicketId = findViewById(R.id.tvTicketId)
        tvTicketTime = findViewById(R.id.tvTicketTime)
        tvTicketRoute = findViewById(R.id.tvTicketRoute)
        tvTicketFarePaid = findViewById(R.id.tvTicketFarePaid)
        btnShareTicket = findViewById(R.id.btnShareTicket)
        btnViewMap = findViewById(R.id.btnViewMap)

        val stopsAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bmtcStops)
        etSource.setAdapter(stopsAdapter)
        etDestination.setAdapter(stopsAdapter)
        etSource.threshold = 1
        etDestination.threshold = 1

        etSource.setOnClickListener { etSource.showDropDown() }
        etSource.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etSource.showDropDown() }

        etDestination.setOnClickListener { etDestination.showDropDown() }
        etDestination.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etDestination.showDropDown() }

        // Retrieve extras from Intent if launched from bus list card
        val intentRoute = intent.getStringExtra("EXTRA_ROUTE")
        val intentBusNo = intent.getStringExtra("EXTRA_BUS_NO")
        val passedFare = intent.getIntExtra("EXTRA_FARE", -1)

        if (!intentRoute.isNullOrEmpty()) {
            selectedRoute = intentRoute
            busNo = intentBusNo ?: "General"
            tvSelectedRouteInfo.text = "Selected Route: $selectedRoute ($busNo)"

            if (selectedRoute.contains("➔")) {
                val parts = selectedRoute.split("➔")
                if (parts.size == 2) {
                    etSource.setText(parts[0].trim())
                    etDestination.setText(parts[1].trim())
                }
            }
        } else {
            tvSelectedRouteInfo.text = "Selected Route: Custom Booking (Select Source & Destination)"
        }

        if (passedFare != -1) {
            passedBaseFare = passedFare
            baseFare = passedFare
        }

        val fareWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calculateDynamicFare()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etSource.addTextChangedListener(fareWatcher)
        etDestination.addTextChangedListener(fareWatcher)
        etSource.setOnItemClickListener { _, _, _, _ -> calculateDynamicFare() }
        etDestination.setOnItemClickListener { _, _, _, _ -> calculateDynamicFare() }

        calculateDynamicFare()

        rgBusType.setOnCheckedChangeListener { _, _ ->
            calculateDynamicFare()
        }

        btnPayGenerate.setOnClickListener {
            val source = etSource.text.toString().ifEmpty { "Silk Board" }
            val destination = etDestination.text.toString().ifEmpty { "Hebbal" }
            val busTypeStr = if (rgBusType.checkedRadioButtonId == R.id.rbVajraAc) "Vajra AC" else "Ordinary"
            val ticketId = "TKT-BMTC-${(1000..9999).random()}"
            val timeStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

            val routeText = "$source ➔ $destination ($busNo)"

            // Save ticket in SharedPreferences
            val prefs = getSharedPreferences("BMTC_TICKETS", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString("LAST_TICKET_ID", ticketId)
                putString("LAST_ROUTE", routeText)
                putString("LAST_TIME", timeStr)
                putString("LAST_FARE", "₹$baseFare ($busTypeStr)")
                apply()
            }

            // Display Digital Ticket Card
            tvTicketId.text = "Ticket ID: $ticketId"
            tvTicketTime.text = "Issued: $timeStr"
            tvTicketRoute.text = "Route: $routeText"
            tvTicketFarePaid.text = "Fare Paid: ₹$baseFare ($busTypeStr)"
            cardTicketReceipt.visibility = View.VISIBLE
            cardTicketReceipt.requestFocus()
        }

        // Implicit Intent: ACTION_SEND for sharing ticket
        btnShareTicket.setOnClickListener {
            val shareText = "My BMTC Digital Ticket (${tvTicketId.text}): ${tvTicketRoute.text} - ${tvTicketFarePaid.text}. Issued securely via BMTC Smart Commuter App."
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Share BMTC Ticket via"))
        }

        // Implicit Intent: ACTION_VIEW for geo map of BMTC bus stop Bengaluru
        btnViewMap.setOnClickListener {
            val destination = etDestination.text.toString().ifEmpty { "Bengaluru" }
            val query = "$destination BMTC Bus Stop Bengaluru"
            val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${Uri.encode(query)}"))
                startActivity(browserIntent)
            }
        }
    }

    private fun calculateDynamicFare() {
        val sourceStr = etSource.text.toString().trim()
        val destStr = etDestination.text.toString().trim()
        val isVajra = rgBusType.checkedRadioButtonId == R.id.rbVajraAc

        val fromIdx = bmtcStops.indexOfFirst { it.equals(sourceStr, ignoreCase = true) }
        val toIdx = bmtcStops.indexOfFirst { it.equals(destStr, ignoreCase = true) }

        val calculatedBase = if (passedBaseFare != -1 && sourceStr.isNotEmpty() && destStr.isNotEmpty()) {
            passedBaseFare
        } else if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
            val dist = Math.abs(fromIdx - toIdx)
            Math.max(20, dist * 3 + 15)
        } else {
            35
        }

        baseFare = if (isVajra) calculatedBase + 20 else calculatedBase
        val busTypeStr = if (isVajra) "Vajra AC" else "Ordinary"
        tvLiveFare.text = "Total Fare: ₹$baseFare ($busTypeStr)"
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
