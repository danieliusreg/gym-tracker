package com.example.sporto_programele

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.sporto_programele.ui.navigation.GymTrackerRoot
import com.example.sporto_programele.ui.theme.GymTrackerTheme

/**
 * AppCompatActivity is kept because AppCompat handles the per-app language (LT/EN)
 * and the light/dark override on every supported Android version.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymTrackerTheme {
                GymTrackerRoot()
            }
        }
    }
}
