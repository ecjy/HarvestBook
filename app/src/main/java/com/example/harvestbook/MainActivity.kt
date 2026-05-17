package com.example.harvestbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.example.harvestbook.di.LocalAppContainer
import com.example.harvestbook.nav.AppNavHost
import com.example.harvestbook.ui.theme.HarvestBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as HarvestBookApplication).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                HarvestBookTheme {
                    AppNavHost()
                }
            }
        }
    }
}
