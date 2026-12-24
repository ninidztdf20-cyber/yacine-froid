package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Identity — High-Priority Design Direction (Royal Blue #1565C0, Warm Gold-Orange #D9931F, White, Light Grey #F6F7F9)
val BrandBluePrimary = Color(0xFF1565C0)
val BrandBlueBright = Color(0xFF1E88E5)
val BrandBlueDeep = Color(0xFF0D47A1)
val BrandBlueSoft = Color(0xFFE8F1FB)
val BrandBlueTint = Color(0xFFCCE0F7)

// Legacy aliases kept compatible across existing brand components
val BrandNavyPrimary = Color(0xFF1565C0)
val BrandNavyDeep = Color(0xFF0D47A1)
val BrandGold = Color(0xFFD9931F)
val BrandGoldLight = Color(0xFFF5D89C)
val BrandGoldSoft = Color(0xFFFDF4E3)
val BannerCharcoal = Color(0xFF262B33)

val LightBackground = Color(0xFFF6F7F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF1F5)
val LightBorder = Color(0xFFE6EAF0)
val LightTextPrimary = Color(0xFF182230)
val LightTextSecondary = Color(0xFF6B7686)

val DarkBackground = Color(0xFF050B18)
val DarkSurface = Color(0xFF0D182D)
val DarkSurfaceVariant = Color(0xFF152440)
val DarkBorder = Color(0xFF233658)

val EmergencyRed = Color(0xFFD94848)
val EmergencyRedContainer = Color(0xFFFEE2E2)
val SuccessGreen = Color(0xFF239B68)
val SuccessGreenSoft = Color(0xFFDCFCE7)
val WarningAmber = Color(0xFFE9A52A)
val WarningAmberSoft = Color(0xFFFEF3C7)
val WhatsAppGreen = Color(0xFF1DA851)

val CategoryTileBackdrop = Color(0xFFEFF5FF)

// Login Screen Palette Tokens
val LoginRoyalBlue = Color(0xFF0757D9)
val LoginDeepNavy = Color(0xFF071B3D)
val LoginBrightBlue = Color(0xFF2864F5)
val LoginGold = Color(0xFFD9AD45)
val LoginFieldBackground = Color(0xFFF7F9FC)
val LoginTextPrimary = Color(0xFF142238)
val LoginTextSecondary = Color(0xFF7A8596)
val LoginBorder = Color(0xFFE0E6EF)

data class AccentPalette(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val primary: Color,
    val primaryDark: Color,
    val secondary: Color
)

val AppAccentPalettes = listOf(
    AccentPalette("royal_blue", "الأزرق الملكي", "Bleu Royal", BrandBluePrimary, BrandBlueDeep, BrandGold),
    AccentPalette("emerald", "الأخضر الزمردي", "Émeraude", Color(0xFF047857), Color(0xFF064E3B), BrandGold),
    AccentPalette("amber_gold", "الذهبي الصحراوي", "Or Saharien", Color(0xFF9A6700), Color(0xFF6B4500), BrandBluePrimary),
    AccentPalette("crimson", "الأحمر الهندسي", "Rubis Pro", Color(0xFFBE123C), Color(0xFF881337), BrandGold),
    AccentPalette("teal", "الفيروزي التبريد", "Turquoise Froid", Color(0xFF0369A1), Color(0xFF0C4A6E), BrandGold),
    AccentPalette("indigo", "النيلي العصري", "Indigo Pro", Color(0xFF4338CA), Color(0xFF312E81), BrandGoldLight)
)
