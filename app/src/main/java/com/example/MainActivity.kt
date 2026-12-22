package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.ui.QasimApp
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.QasimBookCenterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NavyPrimary.toArgb())
        )
        setContent {
            QasimBookCenterTheme {
                QasimApp()
            }
        }
    }
}
