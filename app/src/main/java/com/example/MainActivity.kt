package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mahmoudgerman.app.MahmoudGermanApp
import com.mahmoudgerman.app.ui.theme.MahmoudGermanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MahmoudGermanTheme {
                MahmoudGermanApp()
            }
        }
    }
}
