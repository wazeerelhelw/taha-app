package com.abutaha.sweets.model

data class Offer(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val currentPrice: Double,
    val oldPrice: Double,
    val discountPercent: Int,
    val imageRes: Int,
    val tagAr: String = "عرض خاص",
    val tagEn: String = "Special Deal"
)

