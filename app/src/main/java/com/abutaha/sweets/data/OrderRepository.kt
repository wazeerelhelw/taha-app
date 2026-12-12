package com.abutaha.sweets.data

import com.abutaha.sweets.model.CartItem
import com.abutaha.sweets.model.Order
import com.abutaha.sweets.model.OrderStatus
import com.abutaha.sweets.model.TrackingStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object OrderRepository {

    private val _orders = MutableStateFlow<List<Order>>(SampleData.initialOrders)
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun placeOrder(
        items: List<CartItem>,
        deliveryAddress: String,
        notes: String,
        recipientName: String,
        recipientPhone: String,
        deliveryFee: Double
    ): Order {
        val orderNum = "#${Random.nextInt(12590, 19999)}"
        val total = (items.sumOf { it.totalPrice } + deliveryFee - CartRepository.getDiscount()).coerceAtLeast(0.0)
        val now = Date()
        val locale = Locale.forLanguageTag("ar-EG")
        val summary = items.joinToString(" + ") { "${it.product.nameAr} (${it.selectedWeight.labelAr})" }
        val count = items.sumOf { it.quantity }

        val newOrder = Order(
            id = "ord_${System.currentTimeMillis()}",
            orderNumber = orderNum,
            dateFormatted = SimpleDateFormat("d MMMM yyyy", locale).format(now),
            timeFormatted = SimpleDateFormat("h:mm a", locale).format(now),
            itemsSummaryAr = summary,
            itemsCount = count,
            totalAmount = total,
            status = OrderStatus.PENDING,
            deliveryAddress = deliveryAddress,
            recipientName = recipientName,
            recipientPhone = recipientPhone,
            deliveryNotes = notes,
            trackingSteps = listOf(
                TrackingStep("تم استلام الطلب", "Order Received", "11:30 م", isCompleted = true, isCurrent = true),
                TrackingStep("قيد التجهيز", "In Preparation", "متوقع 11:45 م", isCompleted = false, isCurrent = false),
                TrackingStep("قيد التوصيل", "Out for Delivery", "متوقع 12:15 ص", isCompleted = false, isCurrent = false),
                TrackingStep("تم التسليم", "Delivered", "متوقع 12:45 ص", isCompleted = false, isCurrent = false)
            ),
            items = items
        )

        _orders.update { listOf(newOrder) + it }
        CartRepository.clearCart()
        return newOrder
    }

    fun getOrderById(id: String): Order? {
        return _orders.value.firstOrNull { it.id == id || it.orderNumber == id || it.orderNumber.replace("#", "") == id }
    }

    fun reOrder(order: Order) {
        order.items.forEach { item ->
            CartRepository.addItem(
                product = item.product,
                weight = item.selectedWeight,
                addOns = item.selectedAddOns,
                quantity = item.quantity
            )
        }
    }
}

