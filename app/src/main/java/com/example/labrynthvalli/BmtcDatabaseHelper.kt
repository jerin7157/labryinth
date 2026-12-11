package com.example.labrynthvalli

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar
import java.util.Locale

data class LatLon(val lat: Double, val lon: Double)

data class BusItemModel(
    val id: Long,
    val route: String,
    val busNo: String,
    val source: String,
    val destination: String,
    val etaMinutes: Int,
    val departureTime: String,
    val arrivalTime: String,
    val crowdRank: Int,
    val crowdLabel: String,
    val ordinaryFare: Int,
    val vajraFare: Int,
    val stopSequence: String,
    val bookingStatus: String
)

data class TicketModel(
    val id: Long,
    val ticketCode: String,
    val route: String,
    val busNo: String,
    val source: String,
    val destination: String,
    val busType: String,
    val fare: Int,
    val bookedAt: String
)

data class StudentPassModel(
    val id: Long,
    val studentName: String,
    val passId: String,
    val validRoute: String,
    val validUntil: String,
    val status: String,
    val lastVerifiedAt: String
)

data class MasterTrunkCorridor(
    val forwardBusNos: List<String>,
    val returnBusNos: List<String>,
    val sequence: List<String>,
    val eta: Int,
    val crowdRank: Int,
    val crowdLabel: String,
    val ordFare: Int,
    val vajraFare: Int
)

class BmtcDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "bmtc_commuter.db"
        private const val DATABASE_VERSION = 17

        // Tables
        const val TABLE_BUSES = "buses"
        const val TABLE_TICKETS = "tickets"
        const val TABLE_STUDENT_PASS = "student_pass"

        // Buses columns
        const val COL_BUS_ID = "id"
        const val COL_BUS_ROUTE = "route"
        const val COL_BUS_NO = "bus_no"
        const val COL_BUS_SOURCE = "source"
        const val COL_BUS_DEST = "destination"
        const val COL_BUS_ETA = "eta_minutes"
        const val COL_BUS_DEPARTURE = "departure_time"
        const val COL_BUS_ARRIVAL = "arrival_time"
        const val COL_BUS_CROWD_RANK = "crowd_rank"
        const val COL_BUS_CROWD_LABEL = "crowd_label"
        const val COL_BUS_ORD_FARE = "ordinary_fare"
        const val COL_BUS_VAJRA_FARE = "vajra_fare"
        const val COL_BUS_SEQUENCE = "stop_sequence"

        // Tickets columns
        const val COL_TICKET_ID = "id"
        const val COL_TICKET_CODE = "ticket_code"
        const val COL_TICKET_ROUTE = "route"
        const val COL_TICKET_BUS_NO = "bus_no"
        const val COL_TICKET_SOURCE = "source"
        const val COL_TICKET_DEST = "destination"
        const val COL_TICKET_BUS_TYPE = "bus_type"
        const val COL_TICKET_FARE = "fare"
        const val COL_TICKET_BOOKED_AT = "booked_at"

        // Student Pass columns
        const val COL_PASS_ID = "id"
        const val COL_PASS_STUDENT_NAME = "student_name"
        const val COL_PASS_PASS_ID = "pass_id"
        const val COL_PASS_VALID_ROUTE = "valid_route"
        const val COL_PASS_VALID_UNTIL = "valid_until"
        const val COL_PASS_STATUS = "status"
        const val COL_PASS_LAST_VERIFIED = "last_verified_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createBusesTable = """
            CREATE TABLE $TABLE_BUSES (
                $COL_BUS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_BUS_ROUTE TEXT,
                $COL_BUS_NO TEXT,
                $COL_BUS_SOURCE TEXT,
                $COL_BUS_DEST TEXT,
                $COL_BUS_ETA INTEGER,
                $COL_BUS_DEPARTURE TEXT,
                $COL_BUS_ARRIVAL TEXT,
                $COL_BUS_CROWD_RANK INTEGER,
                $COL_BUS_CROWD_LABEL TEXT,
                $COL_BUS_ORD_FARE INTEGER,
                $COL_BUS_VAJRA_FARE INTEGER,
                $COL_BUS_SEQUENCE TEXT
            )
        """

        val createTicketsTable = """
            CREATE TABLE $TABLE_TICKETS (
                $COL_TICKET_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TICKET_CODE TEXT,
                $COL_TICKET_ROUTE TEXT,
                $COL_TICKET_BUS_NO TEXT,
                $COL_TICKET_SOURCE TEXT,
                $COL_TICKET_DEST TEXT,
                $COL_TICKET_BUS_TYPE TEXT,
                $COL_TICKET_FARE INTEGER,
                $COL_TICKET_BOOKED_AT TEXT
            )
        """

        val createPassTable = """
            CREATE TABLE $TABLE_STUDENT_PASS (
                $COL_PASS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PASS_STUDENT_NAME TEXT,
                $COL_PASS_PASS_ID TEXT,
                $COL_PASS_VALID_ROUTE TEXT,
                $COL_PASS_VALID_UNTIL TEXT,
                $COL_PASS_STATUS TEXT,
                $COL_PASS_LAST_VERIFIED TEXT
            )
        """

        db.execSQL(createBusesTable)
        db.execSQL(createTicketsTable)
        db.execSQL(createPassTable)

        seedInitialData()
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BUSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TICKETS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENT_PASS")
        onCreate(db)
    }

    private fun seedInitialData() {
        // Empty on start: commuter applies for passes dynamically
    }

    // Bidirectional Intermediate Stop Search with Symmetric Segment Timings (A->B equals B->A)
    fun searchIntermediateBuses(fromStop: String, toStop: String, sortOrderColumn: String = COL_BUS_ETA): List<BusItemModel> {
        val corridors = listOf(
            MasterTrunkCorridor(
                listOf("K-10", "K-12"),
                listOf("K-11", "K-13"),
                listOf("Kengeri", "Vijayanagar", "Majestic", "Shivajinagar", "Indiranagar", "Tin Factory", "KR Puram", "Whitefield"),
                45, 2, "Medium", 45, 65
            ),
            MasterTrunkCorridor(
                listOf("500-C", "500-D"),
                listOf("500-E", "500-F"),
                listOf("Silk Board", "BTM Layout", "Munneshwara Temple (Christ University)", "Koramangala", "Domlur", "Indiranagar", "Mekhri Circle", "Hebbal"),
                40, 3, "High", 35, 55
            ),
            MasterTrunkCorridor(
                listOf("356-M", "356-C"),
                listOf("356-E", "356-F"),
                listOf("Majestic", "KR Market", "Jayanagar", "JP Nagar", "Banashankari", "Electronic City"),
                30, 1, "Low", 40, 60
            ),
            MasterTrunkCorridor(
                listOf("401-B", "401-K"),
                listOf("401-M", "401-N"),
                listOf("Yelahanka", "Mekhri Circle", "Shivajinagar", "MG Road", "Shantinagar", "Jayanagar", "Banashankari"),
                40, 2, "Medium", 45, 65
            )
        )

        val expandedBuses = mutableListOf<BusItemModel>()
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val currentTimeMins = currentHour * 60 + currentMinute

        for (corr in corridors) {
            evaluateDirection(corr.sequence, corr.forwardBusNos, corr, fromStop, toStop, currentTimeMins, expandedBuses)
            evaluateDirection(corr.sequence.reversed(), corr.returnBusNos, corr, fromStop, toStop, currentTimeMins, expandedBuses)
        }

        return when (sortOrderColumn) {
            COL_BUS_DEPARTURE -> expandedBuses.sortedBy { parseTimeToMinutes(it.departureTime) }
            COL_BUS_CROWD_RANK -> expandedBuses.sortedWith(compareBy({ it.crowdRank }, { it.etaMinutes }))
            COL_BUS_ORD_FARE -> expandedBuses.sortedBy { it.ordinaryFare }
            COL_BUS_NO -> expandedBuses.sortedBy { it.busNo }
            else -> expandedBuses.sortedBy { it.etaMinutes }
        }
    }

    private fun evaluateDirection(
        stops: List<String>,
        busNos: List<String>,
        corr: MasterTrunkCorridor,
        fromStop: String,
        toStop: String,
        currentTimeMins: Int,
        outList: MutableList<BusItemModel>
    ) {
        val fromIdx = if (fromStop.isNotEmpty()) stops.indexOfFirst { it.equals(fromStop, ignoreCase = true) } else 0
        val toIdx = if (toStop.isNotEmpty()) stops.indexOfFirst { it.equals(toStop, ignoreCase = true) } else stops.size - 1

        val matchesFrom = fromStop.isEmpty() || fromIdx != -1
        val matchesTo = toStop.isEmpty() || toIdx != -1

        if (matchesFrom && matchesTo) {
            val isValidBoarding = if (fromStop.isEmpty() || toStop.isEmpty()) {
                fromIdx < stops.size - 1
            } else {
                fromIdx < toIdx
            }

            if (isValidBoarding) {
                val segmentCount = when {
                    fromStop.isNotEmpty() && toStop.isNotEmpty() -> Math.abs(toIdx - fromIdx)
                    fromStop.isNotEmpty() -> Math.max(1, stops.size - 1 - fromIdx)
                    else -> Math.max(1, stops.size - 1)
                }

                val baseMultiplier = corr.eta.toDouble() / corr.sequence.size.toDouble()
                val start = Math.min(fromIdx, toIdx)
                val end = Math.max(fromIdx, toIdx)

                var dynamicEta = 0
                for (i in start until end) {
                    dynamicEta += getSegmentTime(stops[i], stops[i + 1], baseMultiplier)
                }
                dynamicEta = Math.max(10, dynamicEta)

                val adjustedOrdFare = Math.max(25, segmentCount * 12 + 10)
                val adjustedVajraFare = adjustedOrdFare + 25

                val actSource = if (fromStop.isNotEmpty()) fromStop else stops.first()
                val actDest = if (toStop.isNotEmpty()) toStop else stops.last()
                val seqString = stops.joinToString(",")

                var originDepMins = 5 * 60 + 30 // 05:30 AM
                val endDayMins = 21 * 60 // 09:00 PM
                var index = 0

                while (originDepMins <= endDayMins) {
                    var offsetToFromStop = 0
                    for (i in 0 until fromIdx) {
                        offsetToFromStop += getSegmentTime(stops[i], stops[i + 1], baseMultiplier)
                    }

                    val intermediateDepMins = originDepMins + offsetToFromStop
                    if (intermediateDepMins >= currentTimeMins) {
                        val intermediateArrMins = intermediateDepMins + dynamicEta

                        val assignedBusNo = busNos[index % busNos.size]
                        val depTimeStr = formatMinutesToTime(intermediateDepMins)
                        val arrTimeStr = formatMinutesToTime(intermediateArrMins)

                        val status = if (intermediateDepMins <= currentTimeMins + 120) {
                            "🟢 Book Now"
                        } else {
                            val openMins = intermediateDepMins - 120
                            "⏳ Booking opens at ${formatMinutesToTime(openMins)}"
                        }

                        val timedBus = BusItemModel(
                            id = (corr.sequence.first().hashCode() * 100000L) + originDepMins + index,
                            route = "$actSource ➔ $actDest",
                            busNo = assignedBusNo,
                            source = actSource,
                            destination = actDest,
                            etaMinutes = dynamicEta,
                            departureTime = depTimeStr,
                            arrivalTime = arrTimeStr,
                            crowdRank = corr.crowdRank,
                            crowdLabel = corr.crowdLabel,
                            ordinaryFare = adjustedOrdFare,
                            vajraFare = adjustedVajraFare,
                            stopSequence = seqString,
                            bookingStatus = status
                        )
                        outList.add(timedBus)
                    }
                    originDepMins += 60
                    index++
                }
            }
        }
    }

    private fun getSegmentTime(stop1: String, stop2: String, baseMultiplier: Double): Int {
        val key = if (stop1.compareTo(stop2, ignoreCase = true) <= 0) "$stop1-$stop2" else "$stop2-$stop1"
        val variation = Math.abs(key.hashCode()) % 3
        return Math.max(4, (baseMultiplier + variation).toInt())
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

    fun getBusByRoute(source: String, dest: String): BusItemModel? {
        val list = searchIntermediateBuses(source, dest)
        if (list.isNotEmpty()) return list.first()
        return null
    }

    // Tickets
    fun insertTicket(ticketCode: String, route: String, busNo: String, source: String, dest: String, busType: String, fare: Int, bookedAt: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TICKET_CODE, ticketCode)
            put(COL_TICKET_ROUTE, route)
            put(COL_TICKET_BUS_NO, busNo)
            put(COL_TICKET_SOURCE, source)
            put(COL_TICKET_DEST, dest)
            put(COL_TICKET_BUS_TYPE, busType)
            put(COL_TICKET_FARE, fare)
            put(COL_TICKET_BOOKED_AT, bookedAt)
        }
        return db.insert(TABLE_TICKETS, null, values)
    }

    fun getAllTickets(): List<TicketModel> {
        val list = mutableListOf<TicketModel>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TICKETS, null, null, null, null, null, "$COL_TICKET_ID DESC")
        while (cursor.moveToNext()) {
            list.add(
                TicketModel(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TICKET_ID)),
                    ticketCode = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_CODE)),
                    route = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_ROUTE)),
                    busNo = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_BUS_NO)),
                    source = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_SOURCE)),
                    destination = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_DEST)),
                    busType = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_BUS_TYPE)),
                    fare = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TICKET_FARE)),
                    bookedAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_TICKET_BOOKED_AT))
                )
            )
        }
        cursor.close()
        return list
    }

    // Student Pass
    fun getStudentPass(): StudentPassModel? {
        val db = readableDatabase
        val cursor = db.query(TABLE_STUDENT_PASS, null, null, null, null, null, null, "1")
        var pass: StudentPassModel? = null
        if (cursor.moveToFirst()) {
            pass = StudentPassModel(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PASS_ID)),
                studentName = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_STUDENT_NAME)),
                passId = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_PASS_ID)),
                validRoute = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_VALID_ROUTE)),
                validUntil = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_VALID_UNTIL)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_STATUS)),
                lastVerifiedAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_LAST_VERIFIED))
            )
        }
        cursor.close()
        return pass
    }

    fun insertStudentPass(studentName: String, passId: String, validRoute: String, validUntil: String, status: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_PASS_STUDENT_NAME, studentName)
            put(COL_PASS_PASS_ID, passId)
            put(COL_PASS_VALID_ROUTE, validRoute)
            put(COL_PASS_VALID_UNTIL, validUntil)
            put(COL_PASS_STATUS, status)
            put(COL_PASS_LAST_VERIFIED, "Not Verified")
        }
        return db.insert(TABLE_STUDENT_PASS, null, values)
    }

    fun getAllStudentPasses(): List<StudentPassModel> {
        val list = mutableListOf<StudentPassModel>()
        val db = readableDatabase
        val cursor = db.query(TABLE_STUDENT_PASS, null, null, null, null, null, "$COL_PASS_ID DESC")
        while (cursor.moveToNext()) {
            list.add(
                StudentPassModel(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PASS_ID)),
                    studentName = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_STUDENT_NAME)),
                    passId = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_PASS_ID)),
                    validRoute = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_VALID_ROUTE)),
                    validUntil = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_VALID_UNTIL)),
                    status = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_STATUS)),
                    lastVerifiedAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASS_LAST_VERIFIED))
                )
            )
        }
        cursor.close()
        return list
    }

    fun getValidDestinationStops(sourceStop: String): List<String> {
        val corridors = listOf(
            listOf("Kengeri", "Vijayanagar", "Majestic", "Shivajinagar", "Indiranagar", "Tin Factory", "KR Puram", "Whitefield"),
            listOf("Silk Board", "BTM Layout", "Munneshwara Temple (Christ University)", "Koramangala", "Domlur", "Indiranagar", "Mekhri Circle", "Hebbal"),
            listOf("Majestic", "KR Market", "Jayanagar", "JP Nagar", "Banashankari", "Electronic City"),
            listOf("Yelahanka", "Mekhri Circle", "Shivajinagar", "MG Road", "Shantinagar", "Jayanagar", "Banashankari")
        )

        val validDestinations = mutableSetOf<String>()
        for (stops in corridors) {
            val idx = stops.indexOfFirst { it.equals(sourceStop, ignoreCase = true) }
            if (idx != -1) {
                for ((i, stop) in stops.withIndex()) {
                    if (i != idx) validDestinations.add(stop)
                }
            }
        }
        return validDestinations.toList()
    }

    fun markPassVerified(timestamp: String, passId: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_PASS_LAST_VERIFIED, timestamp)
        }
        db.update(TABLE_STUDENT_PASS, values, "$COL_PASS_ID = ?", arrayOf(passId.toString()))
    }

    fun markPassVerified(timestamp: String) {
        markPassVerified(timestamp, 1L)
    }
}
