package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.FirebaseBootstrap
import com.example.ui.AppShell
import com.example.ui.theme.SyrianExamsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseBootstrap.ensureInitialized(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#031A3C")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#061533")),
        )
        setContent {
            SyrianExamsTheme {
                AppShell()
            }
        }
    }
}
