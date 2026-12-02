package com.latihan.latihanp2_septianramasubhan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.latihan.latihanp2_septianramasubhan.presentation.CheckoutScreen
import com.latihan.latihanp2_septianramasubhan.ui.theme.LatihanP2_SeptianRamaSubhanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LatihanP2_SeptianRamaSubhanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CheckoutScreen()
                }
            }
        }
    }
}
