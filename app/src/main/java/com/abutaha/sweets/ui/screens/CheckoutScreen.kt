package com.abutaha.sweets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.data.CartRepository
import com.abutaha.sweets.data.OrderRepository
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.theme.*

@Composable
fun CheckoutScreen(
    onBackClick: () -> Unit,
    onOrderSuccess: (String) -> Unit
) {
    val isArabic = UserSession.IS_ARABIC
    val cartItems by CartRepository.cartItems.collectAsState()
    val deliveryFee by CartRepository.deliveryFee.collectAsState()
    val userName by UserSession.userName.collectAsState()
    val userPhone by UserSession.userPhone.collectAsState()
    val userAddress by UserSession.userAddress.collectAsState()

    var selectedDeliveryMethod by rememberSaveable { mutableIntStateOf(0) } // 0: Home delivery, 1: Pickup
    var selectedPaymentMethod by rememberSaveable { mutableIntStateOf(0) } // 0: Cash on delivery, 1: Card, 2: E-Wallet
    var orderNotes by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf(userAddress) }
    var name by rememberSaveable { mutableStateOf(userName) }
    var phone by rememberSaveable { mutableStateOf(userPhone) }
    var editAddress by rememberSaveable { mutableStateOf(false) }
    var editContact by rememberSaveable { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val subtotal = CartRepository.getSubtotal()
    val discount = CartRepository.getDiscount()
    val orderDeliveryFee = if (selectedDeliveryMethod == 0) deliveryFee else 0.0
    val total = (subtotal + orderDeliveryFee - discount).coerceAtLeast(0.0)
    val validContact = name.isNotBlank() && phone.count { it.isDigit() } in 10..15 &&
        phone.all { it.isDigit() || it == '+' || it == ' ' || it == '-' }

    if (editAddress || editContact) {
        val editingAddress = editAddress
        var firstValue by rememberSaveable { mutableStateOf(if (editingAddress) address else name) }
        var phoneValue by rememberSaveable { mutableStateOf(phone) }
        val title = if (editingAddress) {
            if (isArabic) "عنوان التوصيل" else "Delivery address"
        } else {
            if (isArabic) "بيانات العميل" else "Contact details"
        }
        AlertDialog(
            onDismissRequest = { editAddress = false; editContact = false },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = firstValue,
                        onValueChange = { firstValue = it },
                        label = { Text(if (editingAddress) title else if (isArabic) "الاسم" else "Name") }
                    )
                    if (!editingAddress) {
                        OutlinedTextField(
                            value = phoneValue,
                            onValueChange = { phoneValue = it },
                            label = { Text(if (isArabic) "رقم الهاتف" else "Phone") }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editingAddress) {
                        address = firstValue.trim()
                    } else {
                        name = firstValue.trim()
                        phone = phoneValue.trim()
                    }
                    editAddress = false
                    editContact = false
                }) { Text(if (isArabic) "حفظ" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { editAddress = false; editContact = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isArabic) "إتمام الطلب" else "Checkout",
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
                    text = if (isArabic) "تأكيد الطلب (${total.toInt()} ج.م)" else "Confirm Order (${total.toInt()} EGP)",
                    icon = Icons.Default.CheckCircle,
                    isLoading = isSubmitting,
                    enabled = cartItems.isNotEmpty() && validContact &&
                        (selectedDeliveryMethod != 0 || address.isNotBlank()) && selectedPaymentMethod == 0,
                    onClick = {
                        isSubmitting = true
                        val newOrder = OrderRepository.placeOrder(
                            items = cartItems,
                            deliveryAddress = if (selectedDeliveryMethod == 0) address
                                else if (isArabic) "استلام من الفرع - ميدان الجيزة" else "Pickup - Giza Square",
                            notes = orderNotes,
                            recipientName = name,
                            recipientPhone = phone,
                            deliveryFee = orderDeliveryFee
                        )
                        onOrderSuccess(newOrder.id)
                    }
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
            // Stepper Progress matching Mockup-5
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
                            .padding(horizontal = 8.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepperStep(title = "تأكيد الطلب", isDone = false, isCurrent = true, stepNum = 4)
                        StepDivider()
                        StepperStep(title = "التوصيل", isDone = true, isCurrent = false, stepNum = 3)
                        StepDivider()
                        StepperStep(title = "الدفع", isDone = true, isCurrent = false, stepNum = 2)
                        StepDivider()
                        StepperStep(title = "مراجعة الطلب", isDone = true, isCurrent = false, stepNum = 1)
                    }
                }
            }

            // Delivery Address matching Mockup-5
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "تعديل" else "Edit",
                                modifier = Modifier.clickable { editAddress = true }.padding(8.dp),
                                fontSize = 12.sp,
                                color = GoldDark,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "عنوان التوصيل",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = address,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Contact Info matching Mockup-5
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "تعديل" else "Edit",
                                modifier = Modifier.clickable { editContact = true }.padding(8.dp),
                                fontSize = 12.sp,
                                color = GoldDark,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "بيانات التواصل",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = phone,
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Delivery Method selection
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "طريقة التوصيل",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        // Option 1: Home Delivery
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (selectedDeliveryMethod == 0) GoldPrimary else BorderLight,
                                    RoundedCornerShape(10.dp)
                                )
                                .background(if (selectedDeliveryMethod == 0) GoldSurface else Color.White)
                                .clickable { selectedDeliveryMethod = 0 }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "40 ج.م",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldDark
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "توصيل للمنزل",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "خلال 60 - 90 دقيقة",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        // Option 2: Pickup
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (selectedDeliveryMethod == 1) GoldPrimary else BorderLight,
                                    RoundedCornerShape(10.dp)
                                )
                                .background(if (selectedDeliveryMethod == 1) GoldSurface else Color.White)
                                .clickable { selectedDeliveryMethod = 1 }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مجاني",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "استلام من الفرع",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "ميدان الجيزة",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Payment Method selection matching Mockup-5
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "طريقة الدفع",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        // Payment options
                        val paymentOptions = listOf(
                            Triple(0, if (isArabic) "الدفع عند الاستلام" else "Cash on delivery", Icons.Default.Payments),
                            Triple(1, if (isArabic) "بطاقة بنكية" else "Bank card", Icons.Default.CreditCard),
                            Triple(2, if (isArabic) "محفظة إلكترونية" else "Mobile wallet", Icons.Default.AccountBalanceWallet)
                        )

                        paymentOptions.forEach { (index, title, icon) ->
                            val isSelected = selectedPaymentMethod == index
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        1.dp,
                                        if (isSelected) GoldPrimary else BorderLight,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .background(if (isSelected) GoldSurface else Color.White)
                                    .clickable { selectedPaymentMethod = index }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedPaymentMethod = index },
                                    colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) GoldDark else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        if (selectedPaymentMethod != 0) {
                            Text(
                                text = if (isArabic) "الدفع الإلكتروني غير متاح في النسخة التجريبية"
                                    else "Online payment is unavailable in this preview.",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Order Notes matching Mockup-5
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
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ملاحظات على الطلب",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = orderNotes,
                            onValueChange = { orderNotes = it },
                            placeholder = {
                                Text(
                                    "مثلاً: مواعيد خاصة للتوصيل أو أي تفاصيل إضافية...",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderLight
                            )
                        )
                    }
                }
            }

            // Order Summary Card matching Mockup-5
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ملخص الطلب",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        cartItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.totalPrice.toInt()} ج.م",
                                    fontSize = 13.sp,
                                    color = BrownDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.product.nameAr} × ${item.quantity}",
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        Divider(color = BorderLight, modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "${subtotal.toInt()} ج.م", fontSize = 13.sp, color = TextPrimary)
                            Text(text = "إجمالي المنتجات", fontSize = 13.sp, color = TextSecondary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val fee = if (selectedDeliveryMethod == 0) deliveryFee else 0.0
                            Text(text = "${fee.toInt()} ج.م", fontSize = 13.sp, color = TextPrimary)
                            Text(text = "رسوم التوصيل", fontSize = 13.sp, color = TextSecondary)
                        }

                        if (discount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "-${discount.toInt()} ج.م", fontSize = 13.sp, color = SuccessGreen)
                                Text(text = "الخصم", fontSize = 13.sp, color = SuccessGreen)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(GoldSurface)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${total.toInt()} ج.م",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrownDark
                                )
                                Text(
                                    text = "الإجمالي النهائي",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrownDark
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StepperStep(
    title: String,
    isDone: Boolean,
    isCurrent: Boolean,
    stepNum: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isDone || isCurrent) GoldPrimary else BorderLight),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = TextWhite,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = "$stepNum",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) TextWhite else TextMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = 9.sp,
            color = if (isCurrent) BrownDark else TextMuted,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun StepDivider() {
    Box(
        modifier = Modifier
            .width(20.dp)
            .height(2.dp)
            .background(BorderLight)
    )
}

