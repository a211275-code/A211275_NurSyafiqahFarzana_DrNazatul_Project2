package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 1. Root container parsing the top-level "meals" array payload
data class MealDbResponse(
    val meals: List<MealDbProductData>?
)

// 2. Individual meal payload properties mapping the database keys
data class MealDbProductData(
    val strMeal: String?,
    val strArea: String?,          // 🌍 Captures the target origin country/culture (e.g., "Malaysian")
    val strCategory: String?,      // Captures the category (e.g., "Chicken", "Beef")
    val strInstructions: String?   // Captures recipe steps as an extra fallback option
)

// 3. Retrofit interface hitting the free developer endpoint
interface MealDbApiService {
    @GET("api/json/v1/1/search.php")
    suspend fun searchMealByName(
        @Query("s") mealName: String
    ): MealDbResponse
}

// 4. Centralized Singleton Retrofit Client Setup
object MealDbClient {
    private const val BASE_URL = "https://www.themealdb.com/"

    val apiService: MealDbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MealDbApiService::class.java)
    }
}