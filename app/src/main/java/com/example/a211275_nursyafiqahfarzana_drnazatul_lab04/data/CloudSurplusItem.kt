package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data

data class CloudSurplusItem(
    val itemId: String = "",
    val name: String = "",
    val cafeId: String = "",
    val originalPrice: Double = 0.0,
    val discountPrice: Double = 0.0,
    val stockLeft: Int = 0,
    //  ADD THESE TWO FIELDS TO FIX THE COMPILER ERROR
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageName: String = ""
)