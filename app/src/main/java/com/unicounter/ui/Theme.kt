package com.unicounter.ui

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat

private val UniCounterColors = darkColorScheme(
    primary = Color(0xFFAAA0FF),
    onPrimary = Color(0xFF171326),
    secondary = Color(0xFF8CE6C1),
    background = Color(0xFF0B0B0E),
    onBackground = Color(0xFFF5F3FA),
    surface = Color(0xFF131318),
    onSurface = Color(0xFFF5F3FA),
    surfaceVariant = Color(0xFF1C1C23),
    onSurfaceVariant = Color(0xFFB8B4C4),
    outline = Color(0xFF34323E),
    error = Color(0xFFFF8A98),
)

@Composable
fun UniCounterTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowInsetsControllerCompat(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    MaterialTheme(
        colorScheme = UniCounterColors,
        content = content,
    )
}
