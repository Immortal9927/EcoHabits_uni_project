package com.ecohabits

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ecohabits.ui.EcoHabitsApp
import com.ecohabits.ui.theme.EcoHabitsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as EcoHabitsApplication).container

        setContent {
            EcoHabitsTheme {
                EcoHabitsApp(container = container)
            }
        }
    }
}
