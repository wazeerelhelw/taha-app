package com.abutaha.sweets.model

data class WeightOption(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val multiplier: Double
)

data class AddOn(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val price: Double,
    val isSelected: Boolean = false
)

enum class Category(val id: String, val titleAr: String, val titleEn: String) {
    KUNAFA("kunafa", "كنافة", "Kunafa"),
    BAKLAVA("baklava", "بقلاوة", "Baklava"),
    BASBOUSA("basbousa", "بسبوسة", "Basbousa"),
    TORTE("torte", "تورتات", "Cakes & Tortes"),
    OTHER("other", "أخرى", "Others"),
    ALL("all", "الكل", "All")
}

data class Product(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val basePrice: Double,
    val originalPrice: Double? = null,
    val rating: Double = 4.9,
    val reviewsCount: Int = 1248,
    val imageRes: Int,
    val category: Category,
    val isBestSeller: Boolean = false,
    val isFavorite: Boolean = false,
    val availableWeights: List<WeightOption> = listOf(
        WeightOption("1kg", "1 كجم", "1 Kg", 1.0),
        WeightOption("1.5kg", "1.5 كجم", "1.5 Kg", 1.5),
        WeightOption("2kg", "2 كجم", "2 Kg", 2.0),
        WeightOption("3kg", "3 كجم", "3 Kg", 3.0)
    ),
    val availableAddOns: List<AddOn> = listOf(
        AddOn("pistachio", "فستق حلبي إضافي", "Extra Aleppo Pistachio", 60.0),
        AddOn("baladi_cream", "قشطة بلدي", "Baladi Cream", 50.0),
        AddOn("mixed_nuts", "مكسرات مشكلة", "Mixed Roasted Nuts", 40.0)
    )
)

