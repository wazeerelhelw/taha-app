package com.abutaha.sweets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.abutaha.sweets.ui.navigation.AppNavigation
import com.abutaha.sweets.data.StorefrontApi
import com.abutaha.sweets.ui.screens.LiveStorefront
import com.abutaha.sweets.ui.theme.AbuTahaSweetsTheme
import com.abutaha.sweets.ui.theme.BackgroundScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AbuTahaSweetsTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundScreen
                ) {
                    if (StorefrontApi.isConfigured) LiveStorefront() else AppNavigation()
                }
            }
        }
    }
}

