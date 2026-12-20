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
    typography: androidx.compose.material3.Typography = YacineTypography,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.AUTO -> isAutoDarkHour()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val accent = AppAccentPalettes.find { it.id == accentId } ?: AppAccentPalettes.first()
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

    val targetScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        darkColorScheme(
            primary = BrandBlueBright,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF102A5C),
            onPrimaryContainer = Color(0xFFDCE8FF),
            secondary = BrandGold,
            onSecondary = DarkBackground,
            secondaryContainer = Color(0xFF2B2410),
            onSecondaryContainer = BrandGoldLight,
            tertiary = WhatsAppGreen,
            background = DarkBackground,
            onBackground = Color(0xFFF1F5F9),
            surface = DarkSurface,
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = Color(0xFFA2B2CD),
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF450A0A),
            outline = DarkBorder
        )
    } else {
        lightColorScheme(
            primary = accent.primary,
            onPrimary = Color.White,
            primaryContainer = BrandBlueSoft,
            onPrimaryContainer = accent.primaryDark,
            secondary = accent.secondary,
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
