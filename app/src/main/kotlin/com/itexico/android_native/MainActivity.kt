package com.itexico.android_native

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.itexico.android_native.core.designsystem.theme.PopMoviesTheme
import com.itexico.android_native.navigation.PopMoviesApp
import dagger.hilt.android.AndroidEntryPoint

/** Single activity: every screen is a composable destination of [PopMoviesApp]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Draw behind the system bars (mandatory when targeting Android 15+); screens apply insets.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PopMoviesTheme {
                PopMoviesApp()
            }
        }
    }
}
