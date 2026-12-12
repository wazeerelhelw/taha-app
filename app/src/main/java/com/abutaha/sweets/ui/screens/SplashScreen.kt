package com.abutaha.sweets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abutaha.sweets.R
import com.abutaha.sweets.ui.components.AbuTahaButton
import com.abutaha.sweets.ui.theme.BorderGold
import com.abutaha.sweets.ui.theme.BrownDark
import com.abutaha.sweets.ui.theme.GoldLight
import com.abutaha.sweets.ui.theme.TextWhite

@Composable
fun SplashScreen(
    onStartClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrownDark)
    ) {
        // Background dessert mockup image
        Image(
            painter = painterResource(id = R.drawable.img_splash_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay for smooth contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xDD21170F),
                            Color(0x8821170F),
                            Color(0xEE21170F)
                        )
                    )
                )
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Brand section matching Mockup-1
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_arabic),
                    contentDescription = "شعار أبو طه",
                    modifier = Modifier
                        .height(90.dp)
                        .width(220.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "حلويات أبو طه",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Divider line with subtitle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(0.7f)
                ) {
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(BorderGold))
                    Text(
                        text = " أصالة الحلويات الشرقية ",
                        color = GoldLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(BorderGold))
                }

            }

            // Bottom Buttons matching Collection Screen 1
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AbuTahaButton(
                    text = "ابدأ الآن",
                    onClick = onStartClick
                )

                // Secondary Button: تسجيل الدخول
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(Color.White)
                        .clickable { onLoginClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "تسجيل الدخول",
                        color = BrownDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Tertiary Button: إنشاء حساب جديد
                Text(
                    text = "إنشاء حساب جديد",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable { onRegisterClick() }
                        .padding(vertical = 6.dp)
                )
            }
        }
    }
}

