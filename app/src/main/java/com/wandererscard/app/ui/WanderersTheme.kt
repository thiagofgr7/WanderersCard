package com.wandererscard.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.wandererscard.app.domain.Element

private val DeepBackground = Color(0xFF14130F)
private val DeepSurface = Color(0xFF201E18)
private val LightBackground = Color(0xFFF7F4EE)
private val LightSurface = Color(0xFFFFFCF6)

private val WanderersTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
        displayMedium = base.displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
        headlineLarge = base.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
        titleLarge = base.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = 0.35.sp),
        titleMedium = base.titleMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp)
    )
}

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
    MaterialTheme(colorScheme = scheme, typography = WanderersTypography, content = content)
}
