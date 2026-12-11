package com.example.labrynthvalli

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BookingActivity : AppCompatActivity() {

    private companion object {
        private const val LOCATION_PERMISSION_REQ_CODE = 1001
    }

    private lateinit var dbHelper: BmtcDatabaseHelper

    private val bmtcStops = arrayOf(
        "Kengeri", "Vijayanagar", "Majestic", "Shivajinagar", "Indiranagar", "Tin Factory", "KR Puram", "Whitefield",
        "Silk Board", "BTM Layout", "Munneshwara Temple (Christ University)", "Koramangala", "Domlur", "Mekhri Circle", "Hebbal",
        "KR Market", "Jayanagar", "JP Nagar", "Banashankari", "Electronic City",
        "Yelahanka", "MG Road", "Shantinagar", "SG Palaya"
    )

    private val stopCoordinates = mapOf(
        "Kengeri" to LatLon(12.9143, 77.4813),
        "Vijayanagar" to LatLon(12.9716, 77.5370),
        "Majestic" to LatLon(12.9767, 77.5713),
        "Shivajinagar" to LatLon(12.9855, 77.6057),
        "Indiranagar" to LatLon(12.9719, 77.6412),
        "Tin Factory" to LatLon(13.0012, 77.6650),
        "KR Puram" to LatLon(13.0036, 77.6902),
        "Whitefield" to LatLon(12.9698, 77.7500),
        "Silk Board" to LatLon(12.9172, 77.6228),
        "BTM Layout" to LatLon(12.9165, 77.6101),
        "Munneshwara Temple (Christ University)" to LatLon(12.9345, 77.6062),
        "Koramangala" to LatLon(12.9352, 77.6245),
        "Domlur" to LatLon(12.9609, 77.6387),
        "Mekhri Circle" to LatLon(13.0076, 77.5850),
        "Hebbal" to LatLon(13.0358, 77.5970),
        "KR Market" to LatLon(12.9656, 77.5750),
        "Jayanagar" to LatLon(12.9299, 77.5826),
        "JP Nagar" to LatLon(12.9063, 77.5857),
        "Banashankari" to LatLon(12.9255, 77.5467),
        "Electronic City" to LatLon(12.8452, 77.6602),
        "Yelahanka" to LatLon(13.1007, 77.5963),
        "MG Road" to LatLon(12.9756, 77.6066),
        "Shantinagar" to LatLon(12.9575, 77.5956),
        "SG Palaya" to LatLon(12.9343, 77.6101)
    )

    private var baseFare: Int = 35
    private var passedBaseFare: Int = -1
    private var selectedRoute: String = ""
    private var busNo: String = "General"
    private var passedSource: String = ""
    private var passedDest: String = ""
    private var preferredTimeMins: Int = -1

    private lateinit var tvSelectedRouteInfo: TextView
    private lateinit var etSource: AutoCompleteTextView
    private lateinit var etDestination: AutoCompleteTextView
    private lateinit var btnSelectTime: Button
    private lateinit var btnShowBuses: Button
    private lateinit var tvAvailableHeader: TextView
    private lateinit var availableBusesContainer: LinearLayout
    private lateinit var bookingControlsContainer: LinearLayout
    private lateinit var tvLiveFare: TextView
    private lateinit var btnPayGenerate: Button
    private lateinit var cardTicketReceipt: MaterialCardView
    private lateinit var tvTicketId: TextView
    private lateinit var tvTicketTime: TextView
    private lateinit var tvTicketRoute: TextView
    private lateinit var tvTicketFarePaid: TextView
    private lateinit var btnShareTicket: Button
    private lateinit var btnViewMap: Button
    private lateinit var historyListContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)

        dbHelper = BmtcDatabaseHelper(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "BMTC Ticket Booking & Schedules"

        tvSelectedRouteInfo = findViewById(R.id.tvSelectedRouteInfo)
        etSource = findViewById(R.id.etSource)
        etDestination = findViewById(R.id.etDestination)
        btnSelectTime = findViewById(R.id.btnSelectTime)
        btnShowBuses = findViewById(R.id.btnShowBuses)
        tvAvailableHeader = findViewById(R.id.tvAvailableHeader)
        availableBusesContainer = findViewById(R.id.availableBusesContainer)
        bookingControlsContainer = findViewById(R.id.bookingControlsContainer)
        tvLiveFare = findViewById(R.id.tvLiveFare)
        btnPayGenerate = findViewById(R.id.btnPayGenerate)
        cardTicketReceipt = findViewById(R.id.cardTicketReceipt)
        tvTicketId = findViewById(R.id.tvTicketId)
        tvTicketTime = findViewById(R.id.tvTicketTime)
        tvTicketRoute = findViewById(R.id.tvTicketRoute)
        tvTicketFarePaid = findViewById(R.id.tvTicketFarePaid)
        btnShareTicket = findViewById(R.id.btnShareTicket)
        btnViewMap = findViewById(R.id.btnViewMap)
        historyListContainer = findViewById(R.id.historyListContainer)

        val stopsAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bmtcStops)
        etSource.setAdapter(stopsAdapter)
        etDestination.setAdapter(stopsAdapter)
        etSource.threshold = 1
        etDestination.threshold = 1

        etSource.setOnClickListener { etSource.showDropDown() }
        etSource.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etSource.showDropDown() }

        etDestination.setOnClickListener { etDestination.showDropDown() }
        etDestination.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etDestination.showDropDown() }

        // Time Picker Dialog
        btnSelectTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(this, { _, selectedHour, selectedMinute ->
                preferredTimeMins = selectedHour * 60 + selectedMinute
                val isPm = selectedHour >= 12
                val hour12 = when {
                    selectedHour == 0 -> 12
                    selectedHour > 12 -> selectedHour - 12
                    else -> selectedHour
                }
                val timeStr = String.format(Locale.getDefault(), "%02d:%02d %s", hour12, selectedMinute, if (isPm) "PM" else "AM")
                btnSelectTime.text = "🕒 Preferred Time: $timeStr"

                val sourceStr = etSource.text.toString().trim()
                if (sourceStr.isNotEmpty()) {
                    tvAvailableHeader.visibility = View.VISIBLE
                    loadAvailableBusesForRoute()
                }
            }, hour, minute, false).show()
        }

        // Retrieve extras from Intent
        val intentRoute = intent.getStringExtra("EXTRA_ROUTE")
        val intentBusNo = intent.getStringExtra("EXTRA_BUS_NO")
        val passedFare = intent.getIntExtra("EXTRA_FARE", -1)
        passedSource = intent.getStringExtra("EXTRA_SOURCE") ?: ""
        passedDest = intent.getStringExtra("EXTRA_DEST") ?: ""

        if (!intentRoute.isNullOrEmpty()) {
            selectedRoute = intentRoute
            busNo = intentBusNo ?: "General"
            tvSelectedRouteInfo.text = "Selected Route: $selectedRoute ($busNo)"

            if (passedSource.isNotEmpty() && passedDest.isNotEmpty()) {
                etSource.setText(passedSource)
                etDestination.setText(passedDest)
            } else if (selectedRoute.contains("➔")) {
                val parts = selectedRoute.split("➔")
                if (parts.size == 2) {
                    etSource.setText(parts[0].trim())
                    etDestination.setText(parts[1].trim())
                }
            }
            tvAvailableHeader.visibility = View.VISIBLE
            loadAvailableBusesForRoute()
            bookingControlsContainer.visibility = View.VISIBLE
        } else {
            tvSelectedRouteInfo.text = "Selected Route: Custom Booking"
        }

        if (passedFare != -1) {
            passedBaseFare = passedFare
            baseFare = passedFare
        }

        if (passedSource.isNotEmpty() && passedDest.isNotEmpty()) {
            val dbBus = dbHelper.getBusByRoute(passedSource, passedDest)
            if (dbBus != null) {
                passedBaseFare = dbBus.ordinaryFare
            }
        }

        btnShowBuses.setOnClickListener {
            val sourceStr = etSource.text.toString().trim()
            if (sourceStr.isEmpty()) {
                Toast.makeText(this, "Please select at least the 'From' station first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            tvAvailableHeader.visibility = View.VISIBLE
            loadAvailableBusesForRoute()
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

        calculateDynamicFare()

        btnPayGenerate.setOnClickListener {
            val source = etSource.text.toString().ifEmpty { "Silk Board" }
            val destination = etDestination.text.toString().ifEmpty { "Hebbal" }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    LOCATION_PERMISSION_REQ_CODE
                )
            } else {
                validateLocationAndBook(source, destination)
            }
        }

        btnShareTicket.setOnClickListener {
            val shareText = "My BMTC Digital Ticket (${tvTicketId.text}): ${tvTicketRoute.text} - ${tvTicketFarePaid.text}. Issued securely via SQLite BMTC App."
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Share BMTC Ticket via"))
        }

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

        loadBookingHistory()
    }

    private fun loadAvailableBusesForRoute() {
        availableBusesContainer.removeAllViews()
        val sourceStr = etSource.text.toString().trim()
        val destStr = etDestination.text.toString().trim()

        if (sourceStr.isEmpty()) {
            return
        }

        var buses = dbHelper.searchIntermediateBuses(sourceStr, destStr)
        if (preferredTimeMins != -1) {
            buses = buses.filter { parseTimeToMinutes(it.departureTime) >= preferredTimeMins }
        }

        val inflater = LayoutInflater.from(this)

        if (buses.isEmpty()) {
            val tv = TextView(this).apply {
                text = "No buses found for this time slot. You can select a different time or proceed with custom booking."
                setTextColor(resources.getColor(R.color.text_muted, theme))
                textSize = 13f
            }
            availableBusesContainer.addView(tv)
            return
        }

        for (bus in buses) {
            val card = inflater.inflate(R.layout.item_bus, availableBusesContainer, false) as MaterialCardView
            val tvBusNo = card.findViewById<TextView>(R.id.tvBusNo)
            val tvBusFare = card.findViewById<TextView>(R.id.tvBusFare)
            val tvRouteName = card.findViewById<TextView>(R.id.tvRouteName)
            val tvSchedule = card.findViewById<TextView>(R.id.tvSchedule)
            val tvEta = card.findViewById<TextView>(R.id.tvEta)
            val tvCrowd = card.findViewById<TextView>(R.id.tvCrowd)

            tvBusNo.text = bus.busNo
            tvBusFare.text = "₹${bus.ordinaryFare}"
            tvRouteName.text = bus.route
            tvSchedule.text = "🕒 Dep: ${bus.departureTime} ➔ Arr: ${bus.arrivalTime}"
            tvEta.text = "⚡ Duration: ${bus.etaMinutes} mins"
            tvCrowd.text = bus.bookingStatus

            when {
                bus.bookingStatus.contains("Book Now") -> {
                    tvCrowd.setBackgroundColor(0xFFE8F5E9.toInt())
                    tvCrowd.setTextColor(0xFF2E7D32.toInt())
                }
                bus.bookingStatus.contains("Booking opens") -> {
                    tvCrowd.setBackgroundColor(0xFFFFF3E0.toInt())
                    tvCrowd.setTextColor(0xFFEF6C00.toInt())
                }
                else -> {
                    tvCrowd.setBackgroundColor(0xFFEEEEEE.toInt())
                    tvCrowd.setTextColor(0xFF757575.toInt())
                }
            }

            if (bus.busNo == busNo) {
                card.strokeColor = resources.getColor(R.color.bmtc_blue, theme)
                card.strokeWidth = 3
            }

            card.setOnClickListener {
                busNo = bus.busNo
                passedBaseFare = bus.ordinaryFare
                baseFare = bus.ordinaryFare
                tvSelectedRouteInfo.text = "Selected Bus: ${bus.route} (${bus.busNo}) - Dep: ${bus.departureTime}"
                calculateDynamicFare()
                loadAvailableBusesForRoute()

                bookingControlsContainer.visibility = View.VISIBLE
                bookingControlsContainer.requestFocus()
            }

            availableBusesContainer.addView(card)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQ_CODE) {
            val source = etSource.text.toString().ifEmpty { "Silk Board" }
            val destination = etDestination.text.toString().ifEmpty { "Hebbal" }
            validateLocationAndBook(source, destination)
        }
    }

    private fun validateLocationAndBook(source: String, destination: String) {
        checkUserReachableFromStop(source) { canReach, distanceKm ->
            if (!canReach) {
                val formattedDist = String.format(Locale.getDefault(), "%.1f", distanceKm)
                AlertDialog.Builder(this)
                    .setTitle("📍 Boarding Location Warning")
                    .setMessage("You are approximately $formattedDist km away from the boarding stop ($source). Since this bus departs shortly, you cannot reach the stop in time.")
                    .setPositiveButton("Booking for someone else?") { _, _ ->
                        executeTicketBooking(source, destination)
                    }
                    .setNegativeButton("Choose different stop", null)
                    .show()
            } else {
                executeTicketBooking(source, destination)
            }
        }
    }

    private fun getCurrentUserLatLon(): Pair<Double, Double> {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                val gps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                val net = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                val best = gps ?: net
                if (best != null) {
                    return Pair(best.latitude, best.longitude)
                }
            }
        } catch (_: Exception) {
            // Fallback
        }
        return Pair(12.9343, 77.6101)
    }

    private fun checkUserReachableFromStop(sourceStop: String, onResult: (Boolean, Double) -> Unit) {
        val stopCoord = stopCoordinates[sourceStop] ?: LatLon(12.9767, 77.5713)
        val userLoc = getCurrentUserLatLon()

        val earthRadius = 6371.0
        val dLat = Math.toRadians(stopCoord.lat - userLoc.first)
        val dLon = Math.toRadians(stopCoord.lon - userLoc.second)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(userLoc.first)) * Math.cos(Math.toRadians(stopCoord.lat)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        val distanceKm = earthRadius * c

        if (distanceKm > 4.0) {
            onResult(false, distanceKm)
        } else {
            onResult(true, distanceKm)
        }
    }

    private fun executeTicketBooking(source: String, destination: String) {
        val ticketCode = "TKT-BMTC-${(1000..9999).random()}"
        val timeStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        val routeText = "$source ➔ $destination ($busNo)"

        dbHelper.insertTicket(
            ticketCode = ticketCode,
            route = routeText,
            busNo = busNo,
            source = source,
            dest = destination,
            busType = "Ordinary",
            fare = baseFare,
            bookedAt = timeStr
        )

        tvTicketId.text = "Ticket ID: $ticketCode"
        tvTicketTime.text = "Issued: $timeStr"
        tvTicketRoute.text = "Route: $routeText"
        tvTicketFarePaid.text = "Fare Paid: ₹$baseFare"
        cardTicketReceipt.visibility = View.VISIBLE
        cardTicketReceipt.requestFocus()

        loadBookingHistory()
    }

    private fun calculateDynamicFare() {
        val sourceStr = etSource.text.toString().trim()
        val destStr = etDestination.text.toString().trim()

        val dbBus = dbHelper.getBusByRoute(sourceStr, destStr)
        baseFare = if (dbBus != null) {
            dbBus.ordinaryFare
        } else {
            val fromIdx = bmtcStops.indexOfFirst { it.equals(sourceStr, ignoreCase = true) }
            val toIdx = bmtcStops.indexOfFirst { it.equals(destStr, ignoreCase = true) }
            if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
                val dist = Math.abs(fromIdx - toIdx)
                Math.max(20, dist * 3 + 15)
            } else if (passedBaseFare != -1) {
                passedBaseFare
            } else {
                35
            }
        }

        tvLiveFare.text = "Total Fare: ₹$baseFare"
    }

    private fun loadBookingHistory() {
        historyListContainer.removeAllViews()
        val tickets = dbHelper.getAllTickets()
        val inflater = LayoutInflater.from(this)

        if (tickets.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "No recent booking history found."
                setTextColor(resources.getColor(R.color.text_muted, theme))
                textSize = 14f
                setPadding(8, 12, 8, 12)
            }
            historyListContainer.addView(emptyTv)
            return
        }

        for (ticket in tickets) {
            val card = inflater.inflate(R.layout.item_bus, historyListContainer, false) as MaterialCardView
            val tvBusNo = card.findViewById<TextView>(R.id.tvBusNo)
            val tvBusFare = card.findViewById<TextView>(R.id.tvBusFare)
            val tvRouteName = card.findViewById<TextView>(R.id.tvRouteName)
            val tvEta = card.findViewById<TextView>(R.id.tvEta)
            val tvCrowd = card.findViewById<TextView>(R.id.tvCrowd)

            tvBusNo.text = ticket.ticketCode
            tvBusFare.text = "₹${ticket.fare}"
            tvRouteName.text = ticket.route
            tvEta.text = "🕒 ${ticket.bookedAt}"
            tvCrowd.text = ticket.busType
            tvCrowd.setBackgroundColor(0xFFE8F5E9.toInt())
            tvCrowd.setTextColor(0xFF2E7D32.toInt())

            historyListContainer.addView(card)
        }
    }

    private fun parseTimeToMinutes(timeStr: String): Int {
        try {
            val parts = timeStr.split(" ")
            val hm = parts[0].split(":")
            var h = hm[0].toInt()
            val m = hm[1].toInt()
            if (parts.size > 1 && parts[1].uppercase() == "PM" && h < 12) h += 12
            if (parts.size > 1 && parts[1].uppercase() == "AM" && h == 12) h = 0
            return h * 60 + m
        } catch (_: Exception) {
            return 0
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
