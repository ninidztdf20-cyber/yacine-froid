package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import java.util.Calendar

val YacineShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

enum class ThemeMode {
    AUTO, LIGHT, DARK
}

fun isAutoDarkHour(): Boolean {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return hour < 6 || hour >= 19
}

@Composable
fun YacineLdfProTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    accentId: String = "royal_blue",
    useDynamicColor: Boolean = false,
    seasonalTheme: String = "default",
    typography: androidx.compose.material3.Typography = YacineTypography,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.AUTO -> isAutoDarkHour()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val accent = AppAccentPalettes.find { it.id == accentId } ?: AppAccentPalettes.first()
    val seasonalPrimary = when (seasonalTheme.lowercase()) {
        "ramadan" -> Color(0xFF0F4C5C)
        "eid" -> Color(0xFF0D6E5E)
        "summer" -> Color(0xFF0284C7)
        else -> accent.primary
    }
    val seasonalSecondary = when (seasonalTheme.lowercase()) {
        "ramadan" -> Color(0xFFE0A42B)
        "eid" -> Color(0xFFD9931F)
        "summer" -> Color(0xFFF59E0B)
        else -> accent.secondary
    }
    val seasonalPrimaryContainer = when (seasonalTheme.lowercase()) {
        "ramadan" -> Color(0xFFE0F2F1)
        "eid" -> Color(0xFFE3F5EE)
        "summer" -> Color(0xFFE0F2FE)
        else -> BrandBlueSoft
    }
    val context = LocalContext.current
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val targetScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && seasonalTheme == "default") {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        darkColorScheme(
            primary = if (seasonalTheme == "default") Color(0xFF3B82F6) else seasonalPrimary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF102A5C),
            onPrimaryContainer = Color(0xFFDCE8FF),
            secondary = if (seasonalTheme == "default") Color(0xFFF0B429) else seasonalSecondary,
            onSecondary = Color(0xFF0A1428),
            secondaryContainer = Color(0xFF332609),
            onSecondaryContainer = Color(0xFFFCE39D),
            tertiary = WhatsAppGreen,
            background = Color(0xFF061024),
            onBackground = Color(0xFFF2F6FC),
            surface = Color(0xFF0D1D3B),
            onSurface = Color(0xFFF2F6FC),
            surfaceVariant = Color(0xFF15294E),
            onSurfaceVariant = Color(0xFFA8B9D6),
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF450A0A),
            outline = Color(0xFF253C68)
        )
    } else {
        lightColorScheme(
            primary = seasonalPrimary,
            onPrimary = Color.White,
            primaryContainer = seasonalPrimaryContainer,
            onPrimaryContainer = accent.primaryDark,
            secondary = seasonalSecondary,
            onSecondary = Color(0xFF1F1600),
            secondaryContainer = BrandGoldSoft,
            onSecondaryContainer = Color(0xFF6B4F00),
            tertiary = WhatsAppGreen,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            error = EmergencyRed,
            errorContainer = EmergencyRedContainer,
            outline = LightBorder
        )
    }

    MaterialTheme(
        colorScheme = targetScheme,
        typography = typography,
        shapes = YacineShapes,
        content = content
    )
}
