package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.FirebaseBootstrap
import com.example.data.configureAppCheck
import com.example.ui.AppShell
import com.example.ui.theme.SyrianExamsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        FirebaseBootstrap.ensureInitialized(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#230052")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#1B0040")),
        )
        setContent {
            SyrianExamsTheme {
                AppShell()
            }
        }
    }
}
