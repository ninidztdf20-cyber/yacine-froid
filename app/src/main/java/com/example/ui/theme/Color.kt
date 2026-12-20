package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Identity — Saharan Blue Luxury (Royal Blue, Deep Navy, Crisp White, Champagne Gold)
val BrandBluePrimary = Color(0xFF0757D9)
val BrandBlueBright = Color(0xFF3D82F6)
val BrandBlueDeep = Color(0xFF06142F)
val BrandBlueSoft = Color(0xFFEFF5FF)
val BrandBlueTint = Color(0xFFD9E7FF)

// Legacy aliases kept compatible across existing brand components
val BrandNavyPrimary = Color(0xFF0757D9)
val BrandNavyDeep = Color(0xFF06142F)
val BrandGold = Color(0xFFD8B35A)
val BrandGoldLight = Color(0xFFF3DE9C)
val BrandGoldSoft = Color(0xFFFBF5E5)

val LightBackground = Color(0xFFF5F8FD)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFECF1F9)
val LightBorder = Color(0xFFDFE7F4)
val LightTextPrimary = Color(0xFF14233D)
val LightTextSecondary = Color(0xFF71809A)

val DarkBackground = Color(0xFF050B18)
val DarkSurface = Color(0xFF0D182D)
val DarkSurfaceVariant = Color(0xFF152440)
val DarkBorder = Color(0xFF233658)

val EmergencyRed = Color(0xFFC81E1E)
val EmergencyRedContainer = Color(0xFFFEE2E2)
val SuccessGreen = Color(0xFF15803D)
val SuccessGreenSoft = Color(0xFFDCFCE7)
val WarningAmber = Color(0xFFB45309)
val WarningAmberSoft = Color(0xFFFEF3C7)
val WhatsAppGreen = Color(0xFF1DA851)

val CategoryTileBackdrop = Color(0xFFEFF5FF)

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
