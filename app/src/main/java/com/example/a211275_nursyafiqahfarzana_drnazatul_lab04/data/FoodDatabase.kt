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

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Database class with a singleton Instance object.
 */
// FIXED: Bumped version from 1 to 2 to match your updated schema modifications (isInCart)
@Database(entities = [FoodItem::class], version = 2, exportSchema = false)
abstract class FoodDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao

    companion object {
        @Volatile
        private var Instance: FoodDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): FoodDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    FoodDatabase::class.java,
                    "food_database"
                )
                    // FIXED: Clears old conflicting tables safely if schemas mismatch
                    .fallbackToDestructiveMigration()
                    .addCallback(FoodDatabaseCallback(scope))
                    .build()
                    .also { Instance = it }
            }
        }
    }

    private class FoodDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            Instance?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.foodDao()

                    // FIXED: Pre-populating rows with the exact matching variables (including 'isInCart = false')
                    // Example coordinates update for your FoodDatabase.kt Callback insert blocks:
                    dao.insert(FoodItem(1, "Nasi Ayam Geprek", 3.50, "Cafe Kolej Pendeta Za'ba", "nasiayamgeprek", "White Rice, Chicken...", isInCart = false, latitude = 2.9289, longitude = 101.7812))
                    dao.insert(FoodItem(2, "Roti Canai", 2.00, "Lot 10, Pusanika", "roticanai", "Flour, Dhal...", isInCart = false, latitude = 2.9210, longitude = 101.7774))
                    dao.insert(FoodItem(3, "Chicken Chop", 5.00, "Unikeb Food Court", "chickenchop", "Grilled Chicken Breast, Black Pepper Sauce, French Fries, Creamy Coleslaw Salad.", isInCart = false, latitude = 2.9248, longitude = 101.7702))
                    dao.insert(FoodItem(4, "Nasi Lemak", 1.50, "Cafe D, FTSM", "nasilemak", "Coconut Rice, Fried Anchovies, Peanuts, Hard Boiled Egg, Sweet Tamarind Sambal Paste.", isInCart = false, latitude = 2.9224, longitude = 101.7721))
                }
            }
        }
    }
}