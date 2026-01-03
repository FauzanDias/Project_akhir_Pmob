package com.example.myapplication

data class LocationItem(
    val id: String,
    val nama: String,
    val lokasi: String,
    val lat: Double,
    val lng: Double,
    val logoRes: Int,
    val unit: List<String>,
    val jam: String
)

