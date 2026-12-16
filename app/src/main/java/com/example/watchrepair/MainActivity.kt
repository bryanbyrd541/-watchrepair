package com.example.watchrepair

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.watchrepair.ui.WatchMovementApp
import com.example.watchrepair.ui.theme.WatchrepairTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WatchrepairTheme {
                WatchMovementApp()
            }
        }
    }
}
