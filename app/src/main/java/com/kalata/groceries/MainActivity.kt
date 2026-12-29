package com.kalata.groceries

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kalata.groceries.ui.navigation.KalataNavHost
import com.kalata.groceries.ui.theme.KalataTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as KalataApplication).container
        setContent {
            KalataTheme {
                KalataNavHost(container)
            }
        }
    }
}
