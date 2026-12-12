package com.abutaha.sweets.model

enum class OrderStatus(val titleAr: String, val titleEn: String) {
    PENDING("تم الاستلام", "Received"),
    PREPARING("قيد التجهيز", "Preparing"),
    OUT_FOR_DELIVERY("قيد التوصيل", "Out for Delivery"),
    COMPLETED("تم التوصيل", "Delivered"),
    CANCELLED("ملغي", "Cancelled")
}

data class TrackingStep(
    val titleAr: String,
    val titleEn: String,
    val time: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean
)

data class Order(
    val id: String,
    val orderNumber: String,
    val dateFormatted: String,
    val timeFormatted: String,
    val itemsSummaryAr: String,
    val itemsCount: Int,
    val totalAmount: Double,
    val status: OrderStatus,
    val deliveryAddress: String,
    val recipientName: String = "أحمد محمود",
    val recipientPhone: String = "+20 100 741 9344",
    val estimatedTime: String = "اليوم بين 2:00 م - 5:00 م",
    val trackingSteps: List<TrackingStep> = emptyList(),
    val items: List<CartItem> = emptyList(),
    val deliveryNotes: String = ""
)

