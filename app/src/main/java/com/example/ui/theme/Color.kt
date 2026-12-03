package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Identity
val BrandNavyPrimary = Color(0xFF123A7A)
val BrandNavyDeep = Color(0xFF0B2450)
val BrandGold = Color(0xFFD4AF37)
val BrandGoldLight = Color(0xFFF5D76E)

val LightBackground = Color(0xFFEEF2F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE3EAF6)

val DarkBackground = Color(0xFF070C17)
val DarkSurface = Color(0xFF0F182B)
val DarkSurfaceVariant = Color(0xFF17243F)

val EmergencyRed = Color(0xFFD32F2F)
val EmergencyRedContainer = Color(0xFFFFE5E5)
val SuccessGreen = Color(0xFF16A34A)
val WarningAmber = Color(0xFFF59E0B)
val WhatsAppGreen = Color(0xFF25D366)

data class AccentPalette(
    val id: String,
    val labelAr: String,
    val labelFr: String,
    val primary: Color,
    val primaryDark: Color,
    val secondary: Color
)

val AppAccentPalettes = listOf(
    AccentPalette("royal_blue", "الأزرق الملكي", "Bleu Royal", BrandNavyPrimary, BrandNavyDeep, BrandGold),
    AccentPalette("emerald", "الأخضر الزمردي", "Émeraude", Color(0xFF0F6B4E), Color(0xFF074230), BrandGold),
    AccentPalette("amber_gold", "الذهبي الصحراوي", "Or Saharien", Color(0xFF9C6A00), Color(0xFF5D3D00), Color(0xFF123A7A)),
    AccentPalette("crimson", "الأحمر الهندسي", "Rubis Pro", Color(0xFFA51D2A), Color(0xFF660E18), BrandGold),
    AccentPalette("teal", "الفيروزي التبريد", "Turquoise Froid", Color(0xFF0B6E75), Color(0xFF054348), BrandGold),
    AccentPalette("indigo", "النيلي الليلي", "Indigo Nuit", Color(0xFF3949AB), Color(0xFF1A237E), BrandGoldLight)
)
