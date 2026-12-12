package com.abutaha.sweets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.R
import com.abutaha.sweets.data.OrderRepository
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.model.Order
import com.abutaha.sweets.model.OrderStatus
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.theme.*

@Composable
fun OrdersScreen(
    onOrderClick: (Order) -> Unit,
    onCartClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = UserSession.IS_ARABIC
    val orders by OrderRepository.orders.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Active, 1: Past

    val activeOrders = orders.filter { it.status == OrderStatus.PENDING || it.status == OrderStatus.PREPARING || it.status == OrderStatus.OUT_FOR_DELIVERY }
    val pastOrders = orders.filter { it.status == OrderStatus.COMPLETED || it.status == OrderStatus.CANCELLED }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundScreen)
    ) {
        // Top App Bar
        AppTopBar(
            showCart = true,
            showNotifications = true,
            onCartClick = onCartClick,
            onNotificationClick = onNotificationsClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: طلباتي - تابع جميع طلباتك وحالتها
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "طلباتي 📋",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "تابع جميع طلباتك وحالتها لحظة بلحظة",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }

            // Tabs matching Mockup-6: الطلبات الحالية (X) | الطلبات السابقة (Y)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBackground)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Active Orders Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 0) GoldPrimary else Color.Transparent)
                            .clickable { selectedTab = 0 }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "الطلبات الحالية (${activeOrders.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) TextWhite else TextSecondary
                        )
                    }

                    // Past Orders Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 1) GoldPrimary else Color.Transparent)
                            .clickable { selectedTab = 1 }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "الطلبات السابقة (${pastOrders.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) TextWhite else TextSecondary
                        )
                    }
                }
            }

            // Display Orders based on Tab
            val displayedOrders = if (selectedTab == 0) activeOrders else pastOrders

            if (displayedOrders.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == 0) "لا توجد طلبات جارية حالياً" else "لا توجد طلبات سابقة",
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                items(displayedOrders, key = { it.id }) { order ->
                    OrderCard(
                        order = order,
                        isArabic = isArabic,
                        onViewDetails = { onOrderClick(order) },
                        onReorder = {
                            OrderRepository.reOrder(order)
                            Toast.makeText(context, "تمت إضافة أصناف الطلب إلى السلة!", Toast.LENGTH_SHORT).show()
                            onCartClick()
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun OrderCard(
    order: Order,
    isArabic: Boolean,
    onViewDetails: () -> Unit,
    onReorder: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Order Number, Date/Time & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge
                StatusBadge(status = order.status)

                // Order Number & Date
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = order.orderNumber,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${order.dateFormatted} – ${order.timeFormatted}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            Divider(color = BorderLight, thickness = 1.dp)

            // Middle: Thumbnail preview & Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Total Price
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "الإجمالي: ${order.totalAmount.toInt()} ج.م",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrownDark
                    )
                    Text(
                        text = "${order.itemsCount} أصناف (${order.itemsSummaryAr})",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Preview Thumbnail
                Image(
                    painter = painterResource(id = R.drawable.img_prod_kunafa),
                    contentDescription = null,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // Bottom Actions matching Mockup-6: "عرض التفاصيل" & "إعادة الطلب"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // View Details Button (Outlined)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .border(1.dp, GoldPrimary, RoundedCornerShape(19.dp))
                        .clickable { onViewDetails() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = GoldDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "عرض التفاصيل",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldDark
                        )
                    }
                }

                // Reorder Button (Golden fill)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(GoldPrimary)
                        .clickable { onReorder() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = TextWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "إعادة الطلب",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: OrderStatus) {
    val (bgColor, textColor, text) = when (status) {
        OrderStatus.PENDING -> Triple(WarningOrangeLight, WarningOrange, "تم الاستلام")
        OrderStatus.PREPARING -> Triple(Color(0xFFEDE7F6), Color(0xFF673AB7), "قيد التجهيز 👨‍🍳")
        OrderStatus.OUT_FOR_DELIVERY -> Triple(Color(0xFFE3F2FD), Color(0xFF1976D2), "قيد التوصيل 🛵")
        OrderStatus.COMPLETED -> Triple(SuccessGreenLight, SuccessGreen, "تم التسليم ✓")
        OrderStatus.CANCELLED -> Triple(ErrorRedLight, ErrorRed, "ملغي ✕")
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

