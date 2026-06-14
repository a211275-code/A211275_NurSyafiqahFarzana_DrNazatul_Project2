package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodRepository
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.OrderUiState
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.CloudSurplusItem
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.network.MealDbClient
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.utils.LocationTracker
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

class FoodViewModel(
    application: Application,
    private val foodRepository: FoodRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    private val tracker = LocationTracker(application)
    private val firestore = FirebaseFirestore.getInstance()

    // Master Catalogue reading directly from Cloud Firestore data streams
    val allCatalogItems: StateFlow<List<FoodItem>> =
        _uiState.map { it.cloudSurplusInventory }
            .combine(_uiState) { cloudList, currentUiState ->
                val lat = currentUiState.currentLatitude
                val lon = currentUiState.currentLongitude

                val mappedList = cloudList.map { item ->
                    val itemIdHash = item.itemId.hashCode()

                    // ✅ Look up the UI Cache Map using the unique hashed identity key
                    val dynamicText = currentUiState.fetchedOriginsCache[itemIdHash] ?: item.name

                    FoodItem(
                        id = itemIdHash,
                        name = item.name,
                        price = item.discountPrice,
                        vendor = item.cafeId,
                        imageName = item.imageName,
                        ingredients = dynamicText,
                        isInCart = false,
                        latitude = item.latitude,
                        longitude = item.longitude
                    )
                }

                if (lat != 0.0 && lon != 0.0) {
                    mappedList.sortedBy { item ->
                        calculateHaversineDistance(lat, lon, item.latitude, item.longitude)
                    }
                } else {
                    mappedList
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    val databaseCartItems: StateFlow<List<FoodItem>> =
        foodRepository.getCartItemsStream()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    init {
        observeCloudSurplusInventory()
        refreshUserCoordinates()
    }

    @SuppressLint("MissingPermission")
    fun refreshUserCoordinates() {
        viewModelScope.launch {
            val location = tracker.getCurrentLocation()
            if (location != null) {
                _uiState.update {
                    it.copy(currentLatitude = location.latitude, currentLongitude = location.longitude)
                }
            }
        }
    }

    fun updateSearchQuery(queryKeyword: String) {
        _uiState.update { it.copy(searchQueryText = queryKeyword) }
    }

    /**
     * PILLAR 3: Data from the Internet (TheMealDB Search API)
     * Automatically requests and parses origin provenance data based on string names.
     */
    fun fetchIngredientsForLocalFood(item: FoodItem) {
        viewModelScope.launch {
            try {
                // 🔍 Maps your custom campus items to keywords available in TheMealDB
                val searchKeyword = when {
                    item.name.contains("Geprek", ignoreCase = true) -> "Chicken"
                    item.name.contains("Chop", ignoreCase = true)    -> "Chicken"
                    item.name.contains("Roti", ignoreCase = true)    -> "Bread"
                    item.name.contains("Lemak", ignoreCase = true)   -> "Rice"
                    else -> item.name
                }

                // Hit the web server using the clean MealDbClient
                val networkResponse = MealDbClient.apiService.searchMealByName(mealName = searchKeyword)
                val matchingMeal = networkResponse.meals?.firstOrNull()

                // 🌍 EXTRACT THE ORIGIN: Read strArea from the JSON payload, fallback if blank
                val areaOrigin = matchingMeal?.strArea?.trim().takeIf { !it.isNullOrBlank() }
                    ?: "Malaysian"

                val mealCategory = matchingMeal?.strCategory ?: "Local Delicacy"

                // Construct the dynamic layout string
                val originSummary = "📍 Culinary Origin: $areaOrigin Region\n📦 Classification: $mealCategory\n🏭 Processed At: Selangor Campus Vendor Kitchen\n🛒 Region: Distributed across UKM"

                // ✅ UPDATE STATE CACHE: Updates the cache map inside _uiState
                _uiState.update { state ->
                    val updatedCache = state.fetchedOriginsCache.toMutableMap()
                    updatedCache[item.id] = originSummary
                    state.copy(fetchedOriginsCache = updatedCache)
                }

                // Persistent secondary backup local save statement
                foodRepository.insertItem(item.copy(ingredients = originSummary))

            } catch (e: Exception) {
                // 🛡️ Safe Fallback Mechanism if the device loses connection or API fails
                val backupOrigin = when {
                    item.name.contains("Lemak", ignoreCase = true) -> "📍 Culinary Origin: Malaysian Region\n📦 Classification: Traditional Rice\n🏭 Processed At: UKM Cafeteria Kitchen"
                    else -> "📍 Culinary Origin: Southeast Asian Region\n📦 Classification: Prepared Hot Food\n🏭 Processed At: Campus Vendor Kitchen"
                }

                _uiState.update { state ->
                    val updatedCache = state.fetchedOriginsCache.toMutableMap()
                    updatedCache[item.id] = backupOrigin
                    state.copy(fetchedOriginsCache = updatedCache)
                }
            }
        }
    }

    private fun observeCloudSurplusInventory() {
        firestore.collection("surplus_items")
            .addSnapshotListener { data, error ->
                if (error != null) {
                    _uiState.update { it.copy(errorMessage = "Cloud Stream Error: ${error.localizedMessage}") }
                    return@addSnapshotListener
                }
                if (data != null) {
                    val elements = data.toObjects(CloudSurplusItem::class.java)
                    _uiState.update { it.copy(cloudSurplusInventory = elements) }
                }
            }
    }

    fun addToCart(item: FoodItem) {
        viewModelScope.launch {
            foodRepository.insertItem(item.copy(isInCart = true))
        }
    }

    fun removeFromCart(item: FoodItem) { viewModelScope.launch { foodRepository.deleteFoodItemById(item.id) } }
    fun clearCart() { viewModelScope.launch { foodRepository.clearCartTable() } }
    fun setCustomerInfo(name: String, note: String) { _uiState.update { it.copy(customerName = name, deliveryNote = note) } }

    fun toggleFavourite(item: FoodItem) {
        _uiState.update { state ->
            val updatedList = state.favouriteItems.toMutableList()
            if (updatedList.contains(item)) updatedList.remove(item) else updatedList.add(item)
            state.copy(favouriteItems = updatedList)
        }
    }

    private fun calculateHaversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}