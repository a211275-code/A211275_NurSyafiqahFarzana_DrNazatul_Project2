/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem

/**
 * Database access object to access the Food database
 */
@Dao
interface FoodDao {

    // 1. Home Menu Catalog reads EVERYTHING saved in the local database
    @Query("SELECT * from food_items ORDER BY name ASC")
    fun getAllItems(): Flow<List<FoodItem>>

    // 2. Cart lists ONLY items where the student flipped the active checkout flag
    @Query("SELECT * from food_items WHERE isInCart = 1 ORDER BY name ASC")
    fun getCartItems(): Flow<List<FoodItem>>

    @Query("SELECT * from food_items WHERE id = :id")
    fun getItem(id: Int): Flow<FoodItem>

    // Use REPLACE strategy so if we update an item's cart status flag, it replaces the old state
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodItem)

    @Update
    suspend fun updateItem(item: FoodItem)

    // Removes an individual item from your active cart layout by flipping flag to false
    @Query("UPDATE food_items SET isInCart = 0 WHERE id = :itemId")
    suspend fun removeFoodItemFromCart(itemId: Int)

    // ✅ FIXED BLANK HOME SCREEN BUG: Resets cart items to 0 without deleting them from the menu catalog!
    @Query("UPDATE food_items SET isInCart = 0 WHERE isInCart = 1")
    suspend fun clearCartTable()
}