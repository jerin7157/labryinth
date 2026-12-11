package com.example.labrynthvalli

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class RouteDetailsActivity : AppCompatActivity() {

    private lateinit var tvRouteHeaderTitle: TextView
    private lateinit var tvRouteHeaderSubtitle: TextView
    private lateinit var stopsListContainer: LinearLayout
    private lateinit var btnBookThisRoute: Button

    private var routeName: String = ""
    private var busNo: String = ""
    private var fare: Int = 35
    private var source: String = ""
    private var destination: String = ""
    private var stopSequence: String = ""
    private var departureTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_details)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bmtc_blue)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Route Itinerary"

        tvRouteHeaderTitle = findViewById(R.id.tvRouteHeaderTitle)
        tvRouteHeaderSubtitle = findViewById(R.id.tvRouteHeaderSubtitle)
        stopsListContainer = findViewById(R.id.stopsListContainer)
        btnBookThisRoute = findViewById(R.id.btnBookThisRoute)

        routeName = intent.getStringExtra("EXTRA_ROUTE") ?: ""
        busNo = intent.getStringExtra("EXTRA_BUS_NO") ?: ""
        fare = intent.getIntExtra("EXTRA_FARE", 35)
        source = intent.getStringExtra("EXTRA_SOURCE") ?: ""
        destination = intent.getStringExtra("EXTRA_DEST") ?: ""
        stopSequence = intent.getStringExtra("EXTRA_STOP_SEQUENCE") ?: ""
        departureTime = intent.getStringExtra("EXTRA_DEPARTURE") ?: "08:00 AM"

        tvRouteHeaderTitle.text = "Bus $busNo: $routeName"
        tvRouteHeaderSubtitle.text = "Boarding at $source: $departureTime | Standard Fare: ₹$fare"

        val stops = if (stopSequence.isNotEmpty()) {
            stopSequence.split(",").map { it.trim() }
        } else {
            listOf(source, destination)
        }

        loadRouteItineraryWithMapsApi(stops, departureTime)

        // Reverted to navigating to BookingActivity so user can select their exact destination and confirm booking
        btnBookThisRoute.setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java).apply {
                putExtra("EXTRA_ROUTE", routeName)
                putExtra("EXTRA_BUS_NO", busNo)
                putExtra("EXTRA_FARE", fare)
                putExtra("EXTRA_SOURCE", source)
                putExtra("EXTRA_DEST", destination)
            }
            startActivity(intent)
        }
    }

    private fun loadRouteItineraryWithMapsApi(stops: List<String>, departureTime: String) {
        val baseMins = parseTimeToMinutes(departureTime)

        stopsListContainer.removeAllViews()
        val loadingTv = TextView(this).apply {
            text = "⏳ Calculating live intermediate stop ETAs via Google Maps Transit API..."
            setTextColor(resources.getColor(R.color.text_muted, theme))
            textSize = 13f
            setPadding(12, 16, 12, 16)
        }
        stopsListContainer.addView(loadingTv)

        Thread {
            var calculatedLegs: List<Int>? = null
            try {
                if (stops.size >= 2) {
                    val origin = Uri.encode(stops.first() + ", Bengaluru")
                    val destination = Uri.encode(stops.last() + ", Bengaluru")
                    val waypoints = if (stops.size > 2) {
                        "optimize:false|" + stops.subList(1, stops.size - 1).joinToString("|") { Uri.encode("$it, Bengaluru") }
                    } else ""

                    val apiKey = "AIzaSyDummyKeyForDemoOrUserKey"
                    val urlStr = "https://maps.googleapis.com/maps/api/directions/json?origin=$origin&destination=$destination&waypoints=$waypoints&mode=transit&key=$apiKey"

                    val url = URL(urlStr)
                    val conn = url.openConnection() as HttpURLConnection
                    conn.connectTimeout = 4000
                    conn.readTimeout = 4000

                    if (conn.responseCode == 200) {
                        val jsonStr = conn.inputStream.bufferedReader().use { it.readText() }
                        val jsonObj = JSONObject(jsonStr)
                        val routes = jsonObj.getJSONArray("routes")
                        if (routes.length() > 0) {
                            val legs = routes.getJSONObject(0).getJSONArray("legs")
                            val legDurations = mutableListOf<Int>()
                            for (i in 0 until legs.length()) {
                                val leg = legs.getJSONObject(i)
                                val durationSec = leg.getJSONObject("duration").getInt("value")
                                legDurations.add(durationSec / 60)
                            }
                            if (legDurations.isNotEmpty()) {
                                calculatedLegs = legDurations
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Fallback
            }

            runOnUiThread {
                stopsListContainer.removeAllViews()
                val fromIdx = if (source.isNotEmpty()) stops.indexOfFirst { it.equals(source, ignoreCase = true) } else 0
                val trueOriginMins = baseMins - (if (fromIdx != -1) fromIdx * 6 else 0)

                var currentMins = trueOriginMins
                for ((index, stop) in stops.withIndex()) {
                    val stopTimeStr = formatMinutesToTime(currentMins)

                    val stopView = TextView(this).apply {
                        text = "📍 Stop ${index + 1}: $stop\n   ↳ Scheduled Arrival: $stopTimeStr"
                        setTextColor(resources.getColor(R.color.text_dark, theme))
                        textSize = 14f
                        setPadding(12, 16, 12, 16)
                    }
                    stopsListContainer.addView(stopView)

                    val increment = if (calculatedLegs != null && index < calculatedLegs.size) {
                        calculatedLegs[index]
                    } else {
                        when (index % 4) {
                            0 -> 5
                            1 -> 8
                            2 -> 4
                            else -> 7
                        }
                    }
                    currentMins += increment
                }
            }
        }.start()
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
            return 9 * 60
        }
    }

    private fun formatMinutesToTime(totalMins: Int): String {
        val normalizedMins = totalMins % (24 * 60)
        val hour24 = normalizedMins / 60
        val minute = normalizedMins % 60
        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, if (isPm) "PM" else "AM")
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
