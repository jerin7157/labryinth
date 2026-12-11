# Implementation Plan - SQLite Database Refactoring for BMTC Smart Commuter App

Refactor the BMTC Smart Commuter Android app from hardcoded in-memory collections to a real local SQLite database (`SQLiteOpenHelper`), ensuring all bus data, ticket booking history, and student pass records persist locally across app sessions.

## User Review Required

> [!IMPORTANT]
> - All hardcoded bus lists, student pass data, and ticket states will be moved to SQLite.
> - A new SQLite helper class (`BmtcDatabaseHelper.kt`) will manage three tables: `buses`, `tickets`, and `student_pass`.
> - Sorting Challenge will be powered by SQL `ORDER BY` queries.
> - Booking history will display past tickets loaded directly from SQLite.

## Proposed Changes

### Database Layer
#### [NEW] [BmtcDatabaseHelper.kt](file:///C:/Users/JERIN/AndroidStudioProjects/labrynthvalli/app/src/main/java/com/example/labrynthvalli/BmtcDatabaseHelper.kt)
- Create `SQLiteOpenHelper` subclass named `BmtcDatabaseHelper`.
- Define tables:
  - `buses`: `id`, `route`, `bus_no`, `source`, `destination`, `eta_minutes`, `crowd_rank`, `crowd_label`, `ordinary_fare`, `vajra_fare`.
  - `tickets`: `id`, `ticket_code`, `route`, `bus_no`, `source`, `destination`, `bus_type`, `fare`, `booked_at`.
  - `student_pass`: `id`, `student_name`, `pass_id`, `valid_route`, `valid_until`, `status`, `last_verified_at`.
- Seed initial Bengaluru BMTC buses and the default active student pass in `onCreate()`.
- Implement query methods: `getAllBuses(sortOrder)`, `searchBuses(from, to, sortOrder)`, `insertTicket(...)`, `getAllTickets()`, `getStudentPass()`, `markPassVerified(...)`, `getAllStops()`.

### Activities & UI
#### [MODIFY] [MainActivity.kt](file:///C:/Users/JERIN/AndroidStudioProjects/labrynthvalli/app/src/main/java/com/example/labrynthvalli/MainActivity.kt)
- Fetch buses and stop lists from `BmtcDatabaseHelper`.
- Wire Sorting Challenge buttons to SQLite `ORDER BY` clauses (`eta_minutes ASC`, `crowd_rank ASC`, `ordinary_fare ASC`, `bus_no ASC`).
- Wire station search and permutation generation to SQLite queries.

#### [MODIFY] [BookingActivity.kt](file:///C:/Users/JERIN/AndroidStudioProjects/labrynthvalli/app/src/main/java/com/example/labrynthvalli/BookingActivity.kt) & [activity_booking.xml](file:///C:/Users/JERIN/AndroidStudioProjects/labrynthvalli/app/src/main/res/layout/activity_booking.xml)
- Load autocomplete stops from SQLite database.
- Save booked tickets into SQLite `tickets` table.
- Display a Booking History list of past tickets retrieved from SQLite below the digital receipt.

#### [MODIFY] [PassAndSafetyActivity.kt](file:///C:/Users/JERIN/AndroidStudioProjects/labrynthvalli/app/src/main/java/com/example/labrynthvalli/PassAndSafetyActivity.kt)
- Load student pass details from SQLite.
- Persist verification timestamp in SQLite when "Verify Pass" is tapped.

## Verification Plan

### Automated Tests
- Run Gradle build (`app:assembleDebug`) to verify zero compilation errors.

### Manual Verification
- Deploy app and test sorting, searching, ticket booking with SQLite persistence, booking history, and student pass verification.
