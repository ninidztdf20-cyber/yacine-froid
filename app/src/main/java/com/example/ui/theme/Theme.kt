package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Calendar

val YacineShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
    themeMode: ThemeMode = ThemeMode.AUTO,
    accentId: String = "royal_blue",
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.AUTO -> isAutoDarkHour()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val accent = AppAccentPalettes.find { it.id == accentId } ?: AppAccentPalettes.first()
    val context = LocalContext.current

    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        darkColorScheme(
            primary = BrandGoldLight,
            onPrimary = accent.primaryDark,
            primaryContainer = accent.primary,
            onPrimaryContainer = Color.White,
            secondary = accent.secondary,
            onSecondary = DarkBackground,
            secondaryContainer = Color(0xFF28385E),
            onSecondaryContainer = BrandGoldLight,
            tertiary = WhatsAppGreen,
            background = DarkBackground,
            onBackground = Color(0xFFF1F5F9),
            surface = DarkSurface,
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = Color(0xFFB6C2D9),
            error = Color(0xFFFF6B6B),
            errorContainer = Color(0xFF4A1313),
            outline = Color(0xFF2B3D63)
        )
    } else {
        lightColorScheme(
            primary = accent.primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE6F7),
            onPrimaryContainer = accent.primaryDark,
            secondary = accent.secondary,
            onSecondary = Color(0xFF1A1400),
            secondaryContainer = Color(0xFFFAF0CA),
            onSecondaryContainer = Color(0xFF473700),
            tertiary = WhatsAppGreen,
            background = LightBackground,
            onBackground = Color(0xFF0E1B33),
            surface = LightSurface,
            onSurface = Color(0xFF0E1B33),
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = Color(0xFF475569),
            error = EmergencyRed,
            errorContainer = EmergencyRedContainer,
            outline = Color(0xFFCBD5E1)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = YacineTypography,
        shapes = YacineShapes,
        content = content
    )
}
