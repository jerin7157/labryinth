# 🚌 BMTC Smart Commuter & Student Companion (v1.2)

A feature-rich, professional Android application designed to make daily travel on Bengaluru's BMTC buses smoother, safer, and fully predictable for students, working professionals, and everyday commuters.

## ✨ Key Features & Version 1.2 Updates
* **📍 GPS Current Location Header Badge:** Automatically detects the user's nearest BMTC stop via device GPS and Haversine distance calculations, displaying a live location badge in the header with a tap-to-refresh action.
* **🚌 Master Trunk Corridors & Hourly Frequencies:** Configured with Bengaluru's primary corridors featuring 4 bus numbers per corridor (2 forward, 2 return) running from **05:30 AM onwards** with hourly schedules and dynamic time-propagation for intermediate stops.
* **🌐 Google Maps Transit API & Symmetric Routing:** Live intermediate stop ETAs dynamically calculated via the Google Maps Directions API (with offline fallback), featuring bidirectional symmetric segment timing (`A ➔ B` equals `B ➔ A`).
* **🎟️ SQLite Ticket Booking & Persistent History:** Select source, destination, and time slots to generate secure digital tickets stored persistently in local SQLite (`bmtc_commuter.db`).
* **🎓 Digital Student Pass Vault:** Verifiable digital BMTC concession pass with offline SQLite server verification timestamping.
* **🛡️ Women Safety & SOS Hub:** Instant access to emergency helplines (**1091** / **112**) and one-tap live bus location SMS alerts.
* **🌓 Light & Dark Theme Support:** Fully adaptive Light and Dark Mode switching accessible via an in-app Material Design Bottom Sheet navigation menu.

## 🛠️ Tech Stack
* **Language:** Kotlin
* **UI:** Android Views (XML), Material Design 3 Components, and Material Bottom Sheets
* **Architecture:** Multi-Activity navigation using Explicit/Implicit Intents, SQLiteOpenHelper (`BmtcDatabaseHelper`), Coroutines, and AppCompatDelegate dynamic theming.

## 🚀 How to Run (v1.2)
1. Clone this repository:
   ```bash
   git clone https://github.com/jerin7157/labryinth.git
   ```
2. Open the project in Android Studio (Arctic Fox or newer).
3. Build and run `app:assembleDebug` on an Android emulator or physical device.
