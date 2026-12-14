package com.abutaha.sweets.model

data class Branch(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val cityAr: String,
    val cityEn: String,
    val addressAr: String,
    val addressEn: String,
    val workingHoursAr: String,
    val workingHoursEn: String,
    val phone: String,
    val imageRes: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

