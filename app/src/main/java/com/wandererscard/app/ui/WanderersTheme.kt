package com.wandererscard.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.wandererscard.app.domain.Element

private val DeepBackground = Color(0xFF14130F)
private val DeepSurface = Color(0xFF201E18)
private val LightBackground = Color(0xFFF7F4EE)
private val LightSurface = Color(0xFFFFFCF6)

@Composable
fun WanderersTheme(element: Element, dark: Boolean, content: @Composable () -> Unit) {
    val accent = Color(element.color)
    val scheme = if (dark) {
        darkColorScheme(primary = accent, onPrimary = Color(0xFF16130F), secondary = accent,
            background = DeepBackground, surface = DeepSurface, surfaceVariant = Color(0xFF302D25),
            onBackground = Color(0xFFF6F1E6), onSurface = Color(0xFFF6F1E6), onSurfaceVariant = Color(0xFFD1C8B8))
    } else {
        lightColorScheme(primary = accent, onPrimary = Color.White, secondary = accent,
            background = LightBackground, surface = LightSurface, surfaceVariant = Color(0xFFEDE8DE),
            onBackground = Color(0xFF211D16), onSurface = Color(0xFF211D16), onSurfaceVariant = Color(0xFF5D554A))
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

