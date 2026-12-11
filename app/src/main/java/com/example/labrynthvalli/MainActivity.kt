package com.example.labrynthvalli

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private companion object {
        private const val LOCATION_PERMISSION_REQ_CODE = 2001
    }

    private lateinit var dbHelper: BmtcDatabaseHelper
    private var currentSortColumn = BmtcDatabaseHelper.COL_BUS_ETA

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

    private lateinit var busListContainer: LinearLayout
    private lateinit var etSearchFrom: AutoCompleteTextView
    private lateinit var etSearchTo: AutoCompleteTextView
    private lateinit var btnResetSearch: Button
    private lateinit var tvCurrentLocationHeader: TextView

    private var nearestCurrentStop: String = "Koramangala"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)
        dbHelper = BmtcDatabaseHelper(this)

        busListContainer = findViewById(R.id.busListContainer)
        etSearchFrom = findViewById(R.id.etSearchFrom)
        etSearchTo = findViewById(R.id.etSearchTo)
        btnResetSearch = findViewById(R.id.btnResetSearch)
        tvCurrentLocationHeader = findViewById(R.id.tvCurrentLocationHeader)

        // Request location permission & update header
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQ_CODE
            )
        } else {
            updateUserLocationAndHeader()
        }

        tvCurrentLocationHeader.setOnClickListener {
            updateUserLocationAndHeader()
            loadAndRenderBuses()
            Toast.makeText(this, "Location refreshed!", Toast.LENGTH_SHORT).show()
        }

        // In-App Bottom Sheet Menu Popup (Commercial App Style)
        findViewById<Button>(R.id.btnToggleMenu).setOnClickListener {
            showInAppMenuBottomSheet()
        }

        val stopsAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bmtcStops)
        etSearchFrom.setAdapter(stopsAdapter)
        etSearchTo.setAdapter(stopsAdapter)
        etSearchFrom.threshold = 1
        etSearchTo.threshold = 1

        etSearchFrom.setOnClickListener { etSearchFrom.showDropDown() }
        etSearchFrom.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etSearchFrom.showDropDown() }

        etSearchTo.setOnClickListener { etSearchTo.showDropDown() }
        etSearchTo.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) etSearchTo.showDropDown() }

        val searchWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadAndRenderBuses()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etSearchFrom.addTextChangedListener(searchWatcher)
        etSearchTo.addTextChangedListener(searchWatcher)

        etSearchFrom.setOnItemClickListener { _, _, _, _ -> loadAndRenderBuses() }
        etSearchTo.setOnItemClickListener { _, _, _, _ -> loadAndRenderBuses() }

        btnResetSearch.setOnClickListener {
            etSearchFrom.setText("")
            etSearchTo.setText("")
            currentSortColumn = BmtcDatabaseHelper.COL_BUS_ETA
            loadAndRenderBuses()
        }

        // SOS button goes to SafetyHubActivity
        findViewById<Button>(R.id.btnSosMain).setOnClickListener {
            val intent = Intent(this, SafetyHubActivity::class.java)
            startActivity(intent)
        }

        // Sorting Challenge Buttons powered by SQLite ORDER BY columns
        findViewById<MaterialButton>(R.id.btnSortEta).setOnClickListener {
            currentSortColumn = BmtcDatabaseHelper.COL_BUS_ETA
            loadAndRenderBuses()
        }

        findViewById<MaterialButton>(R.id.btnSortDep).setOnClickListener {
            currentSortColumn = BmtcDatabaseHelper.COL_BUS_DEPARTURE
            loadAndRenderBuses()
        }

        findViewById<MaterialButton>(R.id.btnSortFare).setOnClickListener {
            currentSortColumn = BmtcDatabaseHelper.COL_BUS_ORD_FARE
            loadAndRenderBuses()
        }

        findViewById<MaterialButton>(R.id.btnSortName).setOnClickListener {
            currentSortColumn = BmtcDatabaseHelper.COL_BUS_NO
            loadAndRenderBuses()
        }

        // Initial load
        loadAndRenderBuses()
    }

    private fun showInAppMenuBottomSheet() {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_bottom_menu, null)

        view.findViewById<View>(R.id.sheetBookTicket).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, BookingActivity::class.java))
        }
        view.findViewById<View>(R.id.sheetStudentPass).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, StudentPassActivity::class.java))
        }
        view.findViewById<View>(R.id.sheetSafetyHub).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, SafetyHubActivity::class.java))
        }
        view.findViewById<View>(R.id.sheetThemeToggle).setOnClickListener {
            dialog.dismiss()
            val current = AppCompatDelegate.getDefaultNightMode()
            if (current == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        dialog.setContentView(view)
        dialog.show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menu?.add(0, 1, 0, "Toggle Light/Dark Theme")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == 1) {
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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQ_CODE) {
            updateUserLocationAndHeader()
            loadAndRenderBuses()
        }
    }

    private fun updateUserLocationAndHeader() {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        var userLat = 12.9343 // default SG Palaya
        var userLon = 77.6101

        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                val providers = locationManager.allProviders
                var bestLocation: android.location.Location? = null
                for (provider in providers) {
                    val loc = locationManager.getLastKnownLocation(provider)
                    if (loc != null) {
                        if (bestLocation == null || loc.time > bestLocation.time) {
                            bestLocation = loc
                        }
                    }
                }
                if (bestLocation != null) {
                    userLat = bestLocation.latitude
                    userLon = bestLocation.longitude
                }
            }
        } catch (_: Exception) {
            // Fallback
        }

        var minDistance = Double.MAX_VALUE
        for ((stopName, coord) in stopCoordinates) {
            val dist = calculateHaversineDistance(userLat, userLon, coord.lat, coord.lon)
            if (dist < minDistance) {
                minDistance = dist
                nearestCurrentStop = stopName
            }
        }

        tvCurrentLocationHeader.text = "📍 Near $nearestCurrentStop"
    }

    private fun calculateHaversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return earthRadius * c
    }

    private fun loadAndRenderBuses() {
        val fromText = etSearchFrom.text.toString().trim()
        val tText = etSearchTo.text.toString().trim()

        val isRecommendation = fromText.isEmpty() && tText.isEmpty()
        val rawBuses = if (isRecommendation) {
            dbHelper.searchIntermediateBuses(nearestCurrentStop, "", currentSortColumn)
        } else {
            dbHelper.searchIntermediateBuses(fromText, tText, currentSortColumn)
        }

        val bookableBuses = rawBuses.filter { it.bookingStatus.contains("Book Now") }
        renderBuses(bookableBuses, isRecommendation)
    }

    private fun renderBuses(buses: List<BusItemModel>, isRecommendation: Boolean = false) {
        busListContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        if (isRecommendation && buses.isNotEmpty()) {
            val headerTv = TextView(this).apply {
                text = "⭐ Recommended Buses Near You ($nearestCurrentStop):"
                setTextColor(resources.getColor(R.color.bmtc_blue, theme))
                textSize = 15f
                setPadding(4, 8, 4, 12)
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            busListContainer.addView(headerTv)
        }

        if (buses.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "No BMTC buses found matching your search."
                setTextColor(resources.getColor(R.color.text_muted, theme))
                textSize = 14f
                setPadding(16, 24, 16, 24)
            }
            busListContainer.addView(emptyTv)
            return
        }

        for (bus in buses) {
            val itemView = inflater.inflate(R.layout.item_bus, busListContainer, false) as MaterialCardView

            val tvBusNo = itemView.findViewById<TextView>(R.id.tvBusNo)
            val tvBusFare = itemView.findViewById<TextView>(R.id.tvBusFare)
            val tvRouteName = itemView.findViewById<TextView>(R.id.tvRouteName)
            val tvSchedule = itemView.findViewById<TextView>(R.id.tvSchedule)
            val tvEta = itemView.findViewById<TextView>(R.id.tvEta)
            val tvCur = itemView.findViewById<TextView>(R.id.tvCrowd)

            tvBusNo.text = bus.busNo
            tvBusFare.text = "₹${bus.ordinaryFare}"
            tvRouteName.text = bus.route
            tvSchedule.text = "🕒 Dep: ${bus.departureTime} / Arr: ${bus.arrivalTime}"
            tvEta.text = "⚡ Estimated Duration: ${bus.etaMinutes} mins"
            tvCur.text = bus.bookingStatus

            when {
                bus.bookingStatus.contains("Book Now") -> {
                    tvCur.setBackgroundColor(0xFFE8F5E9.toInt())
                    tvCur.setTextColor(0xFF2E7D32.toInt())
                }
                bus.bookingStatus.contains("Booking opens") -> {
                    tvCur.setBackgroundColor(0xFFFFF3E0.toInt())
                    tvCur.setTextColor(0xFFEF6C00.toInt())
                }
                else -> {
                    tvCur.setBackgroundColor(0xFFEEEEEE.toInt())
                    tvCur.setTextColor(0xFF757575.toInt())
                }
            }

            // Click bus tile -> Open RouteDetailsActivity screen
            itemView.setOnClickListener {
                val intent = Intent(this, RouteDetailsActivity::class.java).apply {
                    putExtra("EXTRA_ROUTE", bus.route)
                    putExtra("EXTRA_BUS_NO", bus.busNo)
                    putExtra("EXTRA_FARE", bus.ordinaryFare)
                    putExtra("EXTRA_SOURCE", bus.source)
                    putExtra("EXTRA_DEST", bus.destination)
                    putExtra("EXTRA_STOP_SEQUENCE", bus.stopSequence)
                    putExtra("EXTRA_DEPARTURE", bus.departureTime)
                }
                startActivity(intent)
            }

            busListContainer.addView(itemView)
        }
    }
}
