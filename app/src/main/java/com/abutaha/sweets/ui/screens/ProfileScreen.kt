package com.abutaha.sweets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.data.UserSession
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.theme.*

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onBranchesClick: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = UserSession.IS_ARABIC
    val userName by UserSession.userName.collectAsState()
    val userPhone by UserSession.userPhone.collectAsState()

    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundScreen)
    ) {
        AppTopBar(
            title = if (isArabic) "حسابي" else "My Account",
            showCart = false
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Header Card matching Collection-10
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(GoldSurface)
                                .border(2.dp, GoldPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = GoldDark,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // User Name & Phone
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = userName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = userPhone,
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Menu Items List matching Collection-10
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        ProfileMenuItem(
                            title = "بياناتي الشخصية",
                            icon = Icons.Default.Badge,
                            onClick = { Toast.makeText(context, "البيانات الشخصية", Toast.LENGTH_SHORT).show() }
                        )
                        ProfileMenuItem(
                            title = "عناويني المحفوظة",
                            icon = Icons.Default.LocationOn,
                            onClick = { Toast.makeText(context, "العناوين المحفوظة", Toast.LENGTH_SHORT).show() }
                        )
                        ProfileMenuItem(
                            title = "فروع أبو طه",
                            icon = Icons.Default.Storefront,
                            onClick = onBranchesClick
                        )
                        ProfileMenuItem(
                            title = "طرق الدفع",
                            icon = Icons.Default.Payment,
                            onClick = { Toast.makeText(context, "طرق الدفع", Toast.LENGTH_SHORT).show() }
                        )
                        ProfileMenuItem(
                            title = "المفضلة",
                            icon = Icons.Default.Favorite,
                            onClick = { Toast.makeText(context, "قائمة المفضلة", Toast.LENGTH_SHORT).show() }
                        )
                        ProfileMenuItem(
                            title = "الإشعارات",
                            icon = Icons.Default.Notifications,
                            badgeText = "3",
                            onClick = { Toast.makeText(context, "الإشعارات", Toast.LENGTH_SHORT).show() }
                        )
                    }
                }
            }

            // Support & About Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        ProfileMenuItem(
                            title = "المساعدة والدعم",
                            icon = Icons.AutoMirrored.Filled.Help,
                            onClick = { Toast.makeText(context, "الاتصال بالدعم الفني: 19999", Toast.LENGTH_SHORT).show() }
                        )
                        ProfileMenuItem(
                            title = "عن حلويات أبو طه",
                            icon = Icons.Default.Info,
                            onClick = { showAboutDialog = true }
                        )
                        ProfileMenuItem(
                            title = "تسجيل الخروج",
                            icon = Icons.AutoMirrored.Filled.Logout,
                            iconTint = ErrorRed,
                            titleColor = ErrorRed,
                            onClick = {
                                UserSession.logout()
                                onLogout()
                            }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "حلويات أبو طه v1.0.0 — أصالة الطعم الشرقي",
                    fontSize = 11.sp,
                    color = TextMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            icon = {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.abutaha.sweets.R.drawable.ic_logo_arabic),
                    contentDescription = "شعار أبو طه",
                    modifier = Modifier.height(55.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            },
            title = {
                Text("حلويات أبو طه — Abu Taha Sweets", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("منذ عقود، نقدم أصالة الحلويات الشرقية، الكنافة النابلسية بالسمن البلدي الفاخر، والبقلاوة الشامية المقرمشة، والبسبوسة المرملة، مع التزام تام بالجودة العالية والنظافة وطعم لا يُنسى.")
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("إغلاق", color = GoldDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun ProfileMenuItem(
    title: String,
    icon: ImageVector,
    iconTint: Color = GoldDark,
    titleColor: Color = TextPrimary,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD32F2F)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        color = TextWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = titleColor
            )

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GoldSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

