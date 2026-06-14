package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data

/**
 * Data class that represents the current UI state for the ordering flow.
 * Unified to track Local Room state, GPS Sensor values, and Remote API feeds.
 */
data class OrderUiState(
    // 👤 Customer & Order Metadata
    val customerName: String = "",
    val deliveryNote: String = "",

    // 🔍 Dynamic Search Tracking
    val searchQueryText: String = "",

    // 📦 Local Persistent Streams (Room DB representation blocks)
    val cartItems: List<FoodItem> = emptyList(),
    val favouriteItems: List<FoodItem> = emptyList(),

    // 📡 Hardware Location Sensor Variables
    val currentLatitude: Double = 0.0,
    val currentLongitude: Double = 0.0,

    // 🌐 Web API Request Management (OpenFoodFacts Data Stream)
    val nearCafes: List<FoodItem> = emptyList(),
    val networkLoading: Boolean = false,
    val errorMessage: String? = null,

    // ⚡ Real-Time Cloud Integration Stream (Firebase Firestore)
    val cloudSurplusInventory: List<CloudSurplusItem> = emptyList(),

    // 🌍 ✅ ADD THIS NEW VARIABLE LINE RIGHT HERE:
    // This temporarily maps an Item's ID to its fetched Open Food Facts country origin text!
    val fetchedOriginsCache: Map<Int, String> = emptyMap()
)