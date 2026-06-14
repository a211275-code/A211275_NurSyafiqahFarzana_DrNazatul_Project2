package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository that provides insert, update, delete, and retrieve of [FoodItem] from a given data source.
 */
interface FoodRepository {

    // Core Catalog Stream
    fun getAllItemsStream(): Flow<List<FoodItem>>

    // Provides specific access loop over items where isInCart is active
    fun getCartItemsStream(): Flow<List<FoodItem>>

    fun getItemStream(id: Int): Flow<FoodItem?>

    suspend fun insertItem(item: FoodItem)

    suspend fun deleteFoodItemById(id: Int)

    suspend fun clearCartTable()
}