package com.example.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandBlueBright
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandGold

/**
 * Optical elevation tiers for the YACINE LDF PRO Glass System.
 * Engineered to render smoothly at 60fps on mid-range Android phones
 * (using layered translucent gradients, specular edge strokes, and soft top sheen).
 */
enum class GlassTier {
    /** Light frosted tint for inline pills, search bars, and secondary tiles. */
    SUBTLE,
    /** Balanced frosted glass for primary cards, panels, and grouped surfaces. */
    REGULAR,
    /** High-clarity elevated glass for floating docks, menus, and interactive controls. */
    PROMINENT,
    /** Translucent dark-backdrop glass designed to sit over royal-blue/navy heroes or photos. */
    HERO_DARK
}

object GlassTokens {
    val SpecularWhite = Color.White
    val SubtleGoldRim = BrandGold
    val CoolTint = BrandBlueBright

    fun fillBrush(tier: GlassTier, isDark: Boolean, accentTint: Color?): Brush {
        val baseColors = when (tier) {
            GlassTier.HERO_DARK -> listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.11f),
                (accentTint ?: BrandBlueBright).copy(alpha = 0.12f)
            )
            GlassTier.SUBTLE -> if (isDark) {
                listOf(
                    Color(0xFF1A2D50).copy(alpha = 0.64f),
                    Color(0xFF0E1B33).copy(alpha = 0.56f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.86f),
                    Color(0xFFF3F7FE).copy(alpha = 0.72f)
                )
            }
            GlassTier.REGULAR -> if (isDark) {
                listOf(
                    Color(0xFF1C3056).copy(alpha = 0.74f),
                    Color(0xFF0D1A32).copy(alpha = 0.66f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.90f),
                    Color(0xFFF6F9FF).copy(alpha = 0.80f)
                )
            }
            GlassTier.PROMINENT -> if (isDark) {
                listOf(
                    Color(0xFF1E345E).copy(alpha = 0.84f),
                    Color(0xFF0B162C).copy(alpha = 0.78f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFEFF4FC).copy(alpha = 0.84f)
                )
            }
        }
        return Brush.linearGradient(
            colors = if (accentTint != null && tier != GlassTier.HERO_DARK) {
                listOf(
                    accentTint.copy(alpha = if (isDark) 0.20f else 0.12f),
                    baseColors.last()
                )
            } else {
                baseColors
            }
        )
    }

    fun borderBrush(tier: GlassTier, isDark: Boolean, accentTint: Color?): Brush {
        val rimHighlight = accentTint?.copy(alpha = if (tier == GlassTier.HERO_DARK) 0.72f else 0.42f)
        return when (tier) {
            GlassTier.HERO_DARK -> Brush.linearGradient(
                colors = listOf(
                    rimHighlight ?: Color.White.copy(alpha = 0.50f),
                    Color.White.copy(alpha = 0.14f),
                    (accentTint ?: BrandGold).copy(alpha = 0.28f)
                )
            )
            GlassTier.PROMINENT -> Brush.linearGradient(
                colors = if (isDark) {
                    listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.08f),
                        (accentTint ?: BrandGold).copy(alpha = 0.30f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.96f),
                        BrandBluePrimary.copy(alpha = 0.14f),
                        (accentTint ?: BrandGold).copy(alpha = 0.28f)
                    )
                }
            )
            else -> Brush.linearGradient(
                colors = if (isDark) {
                    listOf(
                        rimHighlight ?: Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.92f),
                        (accentTint ?: BrandBluePrimary).copy(alpha = 0.14f)
                    )
                }
            )
        }
    }

    fun shadowTint(isDark: Boolean): Color =
        if (isDark) Color.Black.copy(alpha = 0.55f) else BrandBlueDeep.copy(alpha = 0.18f)
}

/**
 * Determines whether the active MaterialTheme surface is dark.
 */
@Composable
fun isGlassDarkMode(): Boolean {
    val bgLum = MaterialTheme.colorScheme.background.luminance()
    return bgLum < 0.35f || (bgLum == 0.5f && isSystemInDarkTheme())
}

/**
 * Reusable optical frosted-glass modifier: applies layered translucent gradient fill,
 * specular top sheen, directional glass rim border, and optional soft ambient shadow.
 */
@Composable
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    tier: GlassTier = GlassTier.REGULAR,
    accentTint: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp
): Modifier {
    val isDark = isGlassDarkMode()
    val fillBrush = remember(tier, isDark, accentTint) {
        GlassTokens.fillBrush(tier, isDark, accentTint)
    }
    val borderBrush = remember(tier, isDark, accentTint) {
        GlassTokens.borderBrush(tier, isDark, accentTint)
    }
    val shadowColor = GlassTokens.shadowTint(isDark)
    val sheenColor = if (tier == GlassTier.HERO_DARK || isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.55f)
    }

    return this
        .then(
            if (elevation > 0.dp) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .drawWithContent {
            drawContent()
            // Delicate top-edge specular sheen that gives optical glass depth
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(sheenColor, Color.Transparent),
                    startY = 0f,
                    endY = (size.height * 0.28f).coerceAtLeast(10f)
                )
            )
        }
        .border(width = borderWidth, brush = borderBrush, shape = shape)
}

/**
 * Subtle ambient light-catching orbs painted behind scrollable content so frosted glass
 * surfaces naturally catch soft royal-blue and warm saharan-gold color refraction.
 */
@Composable
fun GlassAmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isGlassDarkMode()
    val primaryGlow = if (isDark) BrandBlueBright.copy(alpha = 0.16f) else BrandBluePrimary.copy(alpha = 0.08f)
    val goldGlow = if (isDark) BrandGold.copy(alpha = 0.09f) else BrandGold.copy(alpha = 0.10f)

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.10f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.14f, size.height * 0.10f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(goldGlow, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.34f),
                        radius = size.width * 0.58f
                    ),
                    radius = size.width * 0.58f,
                    center = Offset(size.width * 0.88f, size.height * 0.34f)
                )
            },
        content = content
    )
}

/**
 * Glass Card component with optional press-scale micro-interaction.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    tier: GlassTier = GlassTier.REGULAR,
    accentTint: Color? = null,
    elevation: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val interactiveMod = if (onClick != null) {
        Modifier
            .pressScale(interactionSource, pressedScale = 0.98f)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .glassSurface(shape = shape, tier = tier, accentTint = accentTint, elevation = elevation)
            .then(interactiveMod)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Sleek frosted Glass Pill for status badges, shortcuts, location bars, and floating chips.
 */
@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    tier: GlassTier = GlassTier.SUBTLE,
    accentTint: Color? = null,
    elevation: Dp = 0.dp,
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(999.dp)
    val clickMod = if (onClick != null) {
        Modifier
            .pressScale(interactionSource, pressedScale = 0.95f)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (tier == GlassTier.HERO_DARK) Color.White.copy(alpha = 0.3f) else BrandBluePrimary.copy(alpha = 0.2f)),
                onClick = onClick
            )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .glassSurface(shape = shape, tier = tier, accentTint = accentTint, borderWidth = borderWidth, elevation = elevation)
            .then(clickMod)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

/**
 * Frosted circular or rounded-square icon housing.
 */
@Composable
fun GlassIconBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    shape: Shape = CircleShape,
    tier: GlassTier = GlassTier.HERO_DARK,
    accentTint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .glassSurface(shape = shape, tier = tier, accentTint = accentTint),
        contentAlignment = Alignment.Center,
        content = content
    )
}
