package com.example.labrynthvalli

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

data class BusItem(
    val busNo: String,
    val routeName: String,
    val etaMins: Int,
    val crowdLevel: String, // "Low", "Medium", "High"
    val fare: Int,
    val sourceDest: String
)

class MainActivity : AppCompatActivity() {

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

    private val allBuses = listOf(
        BusItem("500-D", "Silk Board - Hebbal", 12, "Medium", 35, "Silk Board ➔ Hebbal"),
        BusItem("335-E", "Majestic - ITPL", 8, "High", 40, "Majestic ➔ ITPL"),
        BusItem("201-R", "Banashankari - Domlur", 18, "Low", 25, "Banashankari ➔ Domlur"),
        BusItem("V-365", "Majestic - Bannerghatta", 15, "Medium", 45, "Majestic ➔ Bannerghatta"),
        BusItem("401-K", "Yelahanka - Kengeri", 25, "Low", 50, "Yelahanka ➔ Kengeri"),
        BusItem("500-A", "Silk Board - KR Puram", 14, "Medium", 30, "Silk Board ➔ KR Puram"),
        BusItem("356-C", "Majestic - Electronic City", 20, "High", 45, "Majestic ➔ Electronic City"),
        BusItem("K-1", "Jayanagar - Whitefield", 22, "Medium", 40, "Jayanagar ➔ Whitefield"),
        BusItem("138", "Indiranagar - Majestic", 10, "Low", 25, "Indiranagar ➔ Majestic"),
        BusItem("600-V", "Electronic City - Hebbal", 30, "High", 55, "Electronic City ➔ Hebbal"),
        BusItem("215-H", "Koramangala - Banashankari", 16, "Low", 25, "Koramangala ➔ Banashankari"),
        BusItem("12-E", "Shivajinagar - MG Road", 6, "Low", 15, "Shivajinagar ➔ MG Road")
    )

    private var currentFilteredBuses = mutableListOf<BusItem>()
    private var currentSortMode = 0 // 0: Default, 1: ETA, 2: Crowd, 3: Fare, 4: Name

    private lateinit var busListContainer: LinearLayout
    private lateinit var etSearchFrom: AutoCompleteTextView
    private lateinit var etSearchTo: AutoCompleteTextView
    private lateinit var btnResetSearch: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        busListContainer = findViewById(R.id.busListContainer)
        etSearchFrom = findViewById(R.id.etSearchFrom)
        etSearchTo = findViewById(R.id.etSearchTo)
        btnResetSearch = findViewById(R.id.btnResetSearch)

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
                filterAndRenderBuses()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etSearchFrom.addTextChangedListener(searchWatcher)
        etSearchTo.addTextChangedListener(searchWatcher)

        etSearchFrom.setOnItemClickListener { _, _, _, _ -> filterAndRenderBuses() }
        etSearchTo.setOnItemClickListener { _, _, _, _ -> filterAndRenderBuses() }

        btnResetSearch.setOnClickListener {
            etSearchFrom.setText("")
            etSearchTo.setText("")
            currentSortMode = 0
            filterAndRenderBuses()
        }

        // Quick navigation explicit intents
        findViewById<MaterialCardView>(R.id.cardBookTicket).setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            startActivity(intent)
        }

        findViewById<MaterialCardView>(R.id.cardStudentPass).setOnClickListener {
            val intent = Intent(this, PassAndSafetyActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnSosMain).setOnClickListener {
            val intent = Intent(this, PassAndSafetyActivity::class.java)
            startActivity(intent)
        }

        // Sorting Challenge Buttons
        findViewById<MaterialButton>(R.id.btnSortEta).setOnClickListener {
            currentSortMode = 1
            filterAndRenderBuses()
        }

        findViewById<MaterialButton>(R.id.btnSortCrowd).setOnClickListener {
            currentSortMode = 2
            filterAndRenderBuses()
        }

        findViewById<MaterialButton>(R.id.btnSortFare).setOnClickListener {
            currentSortMode = 3
            filterAndRenderBuses()
        }

        findViewById<MaterialButton>(R.id.btnSortName).setOnClickListener {
            currentSortMode = 4
            filterAndRenderBuses()
        }

        // Initial load
        currentFilteredBuses.addAll(allBuses)
        renderBuses()
    }

    private fun filterAndRenderBuses() {
        val fromText = etSearchFrom.text.toString().trim()
        val toText = etSearchTo.text.toString().trim()

        currentFilteredBuses.clear()

        val fromLower = fromText.lowercase()
        val toLower = toText.lowercase()

        // 1. Find matching static buses
        val matchedStatic = allBuses.filter { bus ->
            val routeLower = bus.sourceDest.lowercase()
            val matchesFrom = fromLower.isEmpty() || routeLower.contains(fromLower)
            val matchesTo = toLower.isEmpty() || routeLower.contains(toLower)
            matchesFrom && matchesTo
        }

        currentFilteredBuses.addAll(matchedStatic)

        // 2. Permutation guarantee: If both 'from' and 'to' are specified, guarantee a direct bus connection between ANY 2 stops!
        if (fromText.isNotEmpty() && toText.isNotEmpty() && fromLower != toLower) {
            val hasExactPair = currentFilteredBuses.any {
                it.sourceDest.lowercase().contains(fromLower) && it.sourceDest.lowercase().contains(toLower)
            }
            if (!hasExactPair) {
                val fromIndex = bmtcStops.indexOfFirst { it.equals(fromText, ignoreCase = true) }
                val toIndex = bmtcStops.indexOfFirst { it.equals(toText, ignoreCase = true) }

                val distanceFactor = if (fromIndex != -1 && toIndex != -1) {
                    Math.abs(fromIndex - toIndex) + 1
                } else {
                    4
                }

                val dynamicBus = BusItem(
                    busNo = "BMTC-${(100..999).random()}",
                    routeName = "$fromText - $toText",
                    etaMins = distanceFactor * 3 + 3,
                    crowdLevel = if (distanceFactor % 2 == 0) "Medium" else "Low",
                    fare = Math.min(65, distanceFactor * 3 + 20),
                    sourceDest = "$fromText ➔ $toText"
                )
                currentFilteredBuses.add(0, dynamicBus)
            }
        } else if (fromText.isEmpty() && toText.isEmpty()) {
            currentFilteredBuses.addAll(allBuses)
        }

        // Apply sorting
        when (currentSortMode) {
            1 -> currentFilteredBuses.sortBy { it.etaMins }
            2 -> currentFilteredBuses.sortWith(compareBy {
                when (it.crowdLevel) {
                    "Low" -> 0
                    "Medium" -> 1
                    else -> 2
                }
            })
            3 -> currentFilteredBuses.sortBy { it.fare }
            4 -> currentFilteredBuses.sortBy { it.busNo }
        }

        renderBuses()
    }

    private fun renderBuses() {
        busListContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        if (currentFilteredBuses.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "No BMTC buses found matching your search stations."
                setTextColor(resources.getColor(R.color.text_muted, theme))
                textSize = 14f
                setPadding(16, 24, 16, 24)
            }
            busListContainer.addView(emptyTv)
            return
        }

        for (bus in currentFilteredBuses) {
            val itemView = inflater.inflate(R.layout.item_bus, busListContainer, false) as MaterialCardView

            val tvBusNo = itemView.findViewById<TextView>(R.id.tvBusNo)
            val tvBusFare = itemView.findViewById<TextView>(R.id.tvBusFare)
            val tvRouteName = itemView.findViewById<TextView>(R.id.tvRouteName)
            val tvEta = itemView.findViewById<TextView>(R.id.tvEta)
            val tvCrowd = itemView.findViewById<TextView>(R.id.tvCrowd)

            tvBusNo.text = bus.busNo
            tvBusFare.text = "₹${bus.fare}"
            tvRouteName.text = bus.sourceDest
            tvEta.text = "⚡ ETA: ${bus.etaMins} mins"
            tvCrowd.text = "${bus.crowdLevel} Crowd"

            // Style crowd badge color
            when (bus.crowdLevel) {
                "Low" -> {
                    tvCrowd.setBackgroundColor(0xFFE8F5E9.toInt())
                    tvCrowd.setTextColor(0xFF2E7D32.toInt())
                }
                "Medium" -> {
                    tvCrowd.setBackgroundColor(0xFFFFF3E0.toInt())
                    tvCrowd.setTextColor(0xFFEF6C00.toInt())
                }
                else -> {
                    tvCrowd.setBackgroundColor(0xFFFFEBEE.toInt())
                    tvCrowd.setTextColor(0xFFC62828.toInt())
                }
            }

            // Click bus card -> Explicit Intent to BookingActivity with extras
            itemView.setOnClickListener {
                val intent = Intent(this, BookingActivity::class.java).apply {
                    putExtra("EXTRA_ROUTE", bus.sourceDest)
                    putExtra("EXTRA_BUS_NO", bus.busNo)
                    putExtra("EXTRA_FARE", bus.fare)
                }
                startActivity(intent)
            }

            busListContainer.addView(itemView)
        }
    }
}
