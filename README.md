# LTC Trader — Android Paper Trading MVP

A Kotlin + Jetpack Compose Android starter app for virtual stock trading.

## Current MVP
- ₹10,00,000 virtual starting balance
- Sample watchlist with illustrative prices
- Buy and sell market orders
- Quantity and available-balance validation
- Basic positions and trade book
- Unrealized P&L and equity calculation
- Reset paper account

## Important limitations
- Prices are hard-coded sample values, not live NSE/BSE quotes.
- State is currently in memory and resets when the app process is restarted.
- No broker connection, real orders, authentication, chart feed, brokerage/tax model, or cloud sync.
- This is a learning simulator, not investment advice.

## Build
1. Install Android Studio (latest stable) and JDK 17.
2. Open this project folder in Android Studio.
3. Allow Gradle sync and install the Android SDK for API 35 if prompted.
4. Connect an Android phone with USB debugging enabled, or use an emulator.
5. Select the `app` run configuration and press Run.
6. To create an APK: Build → Build Bundle(s) / APK(s) → Build APK(s).

Package: `com.laddu.ltctrader`
Min Android version: Android 8.0 (API 26)
