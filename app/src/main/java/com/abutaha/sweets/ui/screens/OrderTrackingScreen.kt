package com.abutaha.sweets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.data.OrderRepository
import com.abutaha.sweets.data.SampleData
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.model.Order
import com.abutaha.sweets.model.TrackingStep
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.theme.*

@Composable
fun OrderTrackingScreen(
    orderId: String,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = UserSession.IS_ARABIC
    val order = remember(orderId) {
        OrderRepository.getOrderById(orderId) ?: SampleData.initialOrders.first()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isArabic) "تتبع الطلب" else "Track Order",
                showBackButton = true,
                showCart = false,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundScreen)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                color = BackgroundScreen
            ) {
                AbuTahaButton(
                    text = if (isArabic) "العودة للرئيسية" else "Back to Home",
                    icon = Icons.Default.Home,
                    onClick = onHomeClick
                )
            }
        },
        containerColor = BackgroundScreen
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Order Header Card matching Collection-7
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "الإجمالي",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "${order.totalAmount.toInt()} ج.م",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrownDark
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "رقم الطلب",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Text(
                                text = order.orderNumber,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Timeline Steps Card matching Collection-7
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Text(
                            text = "مراحل تجهيز الطلب",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        order.trackingSteps.forEachIndexed { index, step ->
                            TimelineItem(
                                step = step,
                                isLast = index == order.trackingSteps.size - 1
                            )
                        }
                    }
                }
            }

            // Estimated Delivery Card matching Collection-7
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "موعد التوصيل المتوقع",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrownDark
                            )
                            Text(
                                text = order.estimatedTime,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = GoldDark,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            // Delivery Address and Driver support
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "عنوان التسليم",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = order.deliveryAddress,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        Divider(color = BorderLight, modifier = Modifier.padding(vertical = 4.dp))

                        // Call support button
                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "جاري الاتصال بخدمة عملاء أبو طه...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldDark)
                        ) {
                            Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "مساعدة / الاتصال بالفرع", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun TimelineItem(
    step: TrackingStep,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        // Step Icon & Vertical line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (step.isCompleted) GoldPrimary
                        else if (step.isCurrent) GoldDark
                        else BorderLight
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (step.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = TextWhite,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (step.isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TextWhite)
                    )
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(if (step.isCompleted) GoldPrimary else BorderLight)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Step Label & Time
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = step.titleAr,
                fontSize = 14.sp,
                fontWeight = if (step.isCurrent || step.isCompleted) FontWeight.Bold else FontWeight.Normal,
                color = if (step.isCurrent || step.isCompleted) TextPrimary else TextMuted
            )

            Text(
                text = step.time,
                fontSize = 12.sp,
                color = if (step.isCurrent) GoldDark else TextMuted
            )
        }
    }
}

