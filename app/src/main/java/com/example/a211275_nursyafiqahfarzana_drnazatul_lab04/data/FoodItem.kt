package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Double,
    val vendor: String,
    val imageName: String,
    val ingredients: String,
    val isInCart: Boolean = false,
    val latitude: Double = 0.0,  // Added for sorting/curating local items by proximity
    val longitude: Double = 0.0  // Added for sorting/curating local items by proximity
)