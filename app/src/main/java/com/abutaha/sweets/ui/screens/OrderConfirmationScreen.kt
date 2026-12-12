package com.abutaha.sweets.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abutaha.sweets.data.OrderRepository
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.theme.BackgroundScreen
import com.abutaha.sweets.ui.theme.GoldDark

@Composable
fun OrderConfirmationScreen(
    orderId: String,
    onContinueShopping: () -> Unit,
    onTrackOrder: () -> Unit
) {
    val isArabic = UserSession.IS_ARABIC
    val order = OrderRepository.getOrderById(orderId)

    Scaffold(containerColor = BackgroundScreen) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            if (order == null) {
                Text(if (isArabic) "الطلب غير متاح" else "Order unavailable")
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldDark)
                Text(
                    text = if (isArabic) "تم حفظ الطلب التجريبي" else "Test order saved",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(order.orderNumber)
                Text(order.deliveryAddress, textAlign = TextAlign.Center)
                AbuTahaButton(
                    text = if (isArabic) "عرض حالة الطلب" else "View order status",
                    onClick = onTrackOrder
                )
            }
            TextButton(onClick = onContinueShopping) {
                Text(if (isArabic) "متابعة التسوق" else "Continue shopping")
            }
        }
    }
}
