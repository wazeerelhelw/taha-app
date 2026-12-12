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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material.icons.filled.ShoppingCart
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
import com.abutaha.sweets.data.CartRepository
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.model.CartItem
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.components.QuantitySelector
import com.abutaha.sweets.ui.theme.*

@Composable
fun CartScreen(
    onBackClick: () -> Unit,
    onCheckoutClick: () -> Unit,
    onStartShoppingClick: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = UserSession.IS_ARABIC
    val cartItems by CartRepository.cartItems.collectAsState()
    val appliedCoupon by CartRepository.appliedCoupon.collectAsState()
    val deliveryFee by CartRepository.deliveryFee.collectAsState()

    var couponInput by remember { mutableStateOf("") }

    val subtotal = CartRepository.getSubtotal()
    val discount = CartRepository.getDiscount()
    val total = CartRepository.getTotal()
    val totalCount = cartItems.sumOf { it.quantity }

    Scaffold(
        topBar = {
            AppTopBar(
                showBackButton = true,
                showCart = false,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundScreen)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    color = BackgroundScreen
                ) {
                    AbuTahaButton(
                        text = if (isArabic) "إتمام الطلب" else "Proceed to Checkout",
                        icon = Icons.Default.Lock,
                        onClick = onCheckoutClick
                    )
                }
            }
        },
        containerColor = BackgroundScreen
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            // Empty Cart State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(GoldSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveShoppingCart,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(50.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (isArabic) "سلة المشتريات فارغة" else "Your cart is empty",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isArabic) "أضف أشهى الحلويات واستمتع بالطعم الأصيل" else "Add delicious sweets and enjoy authentic taste",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                AbuTahaButton(
                    text = if (isArabic) "العودة للتسوق" else "Start Shopping",
                    onClick = onStartShoppingClick,
                    modifier = Modifier.width(220.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Badge matching Mockup-4
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(GoldPrimary)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = TextWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isArabic) "سلة المشتريات ($totalCount)" else "Shopping Cart ($totalCount)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }
                    }
                }

                // Cart Items List
                items(cartItems, key = { it.id }) { item ->
                    CartItemCard(
                        item = item,
                        isArabic = isArabic,
                        onQuantityChange = { newQty ->
                            CartRepository.updateQuantity(item.id, newQty)
                        },
                        onDeleteClick = {
                            CartRepository.removeItem(item.id)
                        }
                    )
                }

                // Coupon Code Section matching Mockup-4
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = GoldDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isArabic) "كود خصم (جرب ABUTAHA)" else "Coupon (Try ABUTAHA)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GoldPrimary)
                                        .clickable {
                                            if (couponInput.isNotBlank()) {
                                                val success = CartRepository.applyCoupon(couponInput)
                                                if (success) {
                                                    Toast.makeText(context, "تم تطبيق كود الخصم بنجاح! خصم 50 ج.م", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, "كود الخصم غير صحيح (جرب ABUTAHA)", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "تطبيق" else "Apply",
                                        color = TextWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it },
                                    placeholder = {
                                        Text(
                                            if (isArabic) "أدخل كود الخصم" else "Enter coupon code",
                                            fontSize = 13.sp,
                                            color = TextMuted
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldPrimary,
                                        unfocusedBorderColor = BorderLight
                                    )
                                )
                            }
                        }
                    }
                }

                // Price Summary matching Mockup-4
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
                            // Subtotal
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isArabic) "إجمالي المنتجات" else "Subtotal",
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${subtotal.toInt()} ${if (isArabic) "ج.م" else "EGP"}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }

                            // Delivery Fee
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "رسوم التوصيل" else "Delivery Fee",
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${deliveryFee.toInt()} ${if (isArabic) "ج.م" else "EGP"}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }

                            // Discount if applied
                            if (discount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isArabic) "خصم الكوبون" else "Discount",
                                        fontSize = 14.sp,
                                        color = SuccessGreen
                                    )
                                    Text(
                                        text = "-${discount.toInt()} ${if (isArabic) "ج.م" else "EGP"}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                }
                            }

                            Divider(color = BorderLight, thickness = 1.dp)

                            // Highlighted Gold Total Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldSurface)
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isArabic) "الإجمالي النهائي" else "Total Amount",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrownDark
                                    )
                                    Text(
                                        text = "${total.toInt()} ${if (isArabic) "ج.م" else "EGP"}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrownDark
                                    )
                                }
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
}

@Composable
fun CartItemCard(
    item: CartItem,
    isArabic: Boolean,
    onQuantityChange: (Int) -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Delete icon
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "حذف",
                    tint = ErrorRed
                )
            }

            // Price & Quantity Column
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${item.totalPrice.toInt()} ${if (isArabic) "ج.م" else "EGP"}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrownDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                QuantitySelector(
                    quantity = item.quantity,
                    onQuantityChange = onQuantityChange
                )
            }

            // Name & Weight
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1.2f)
            ) {
                Text(
                    text = if (isArabic) item.product.nameAr else item.product.nameEn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = if (isArabic) item.selectedWeight.labelAr else item.selectedWeight.labelEn,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Thumbnail
            Image(
                painter = painterResource(id = item.product.imageRes),
                contentDescription = item.product.nameAr,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

