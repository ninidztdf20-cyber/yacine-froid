package com.example.features.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppStrings
import com.example.core.ui.isGlassDarkMode
import com.example.core.ui.pressScale
import com.example.core.ui.rememberAnimationsEnabled
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.BrandGold
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.WhatsAppGreen

/**
 * Curved bottom navigation bar featuring a smooth central concave notch and a
 * raised circular gold-orange (+ طلب جديد) action button.
 */
@Composable
fun CurvedBottomBarWithRaisedGoldButton(
    language: String,
    selectedTab: Int,
    unreadOrdersBadge: Int,
    onSelectTab: (Int) -> Unit,
    onNewOrderClick: () -> Unit
) {
    val isDark = isGlassDarkMode()
    val animEnabled = rememberAnimationsEnabled()
    val barBg = if (isDark) Color(0xFF0C1830).copy(alpha = 0.96f) else Color.White.copy(alpha = 0.97f)
    val barBorder = if (isDark) BrandGold.copy(alpha = 0.28f) else Color(0xFFE6ECF3)
    val newBtnInteraction = remember { MutableInteractionSource() }

    val curvedShape = remember {
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val notchHalfW = w * 0.145f
            val notchDepth = h * 0.36f
            val cx = w * 0.5f
            moveTo(0f, 18f)
            quadraticTo(0f, 0f, 22f, 0f)
            lineTo(cx - notchHalfW - 22f, 0f)
            cubicTo(
                cx - notchHalfW, 0f,
                cx - notchHalfW * 0.72f, notchDepth,
                cx, notchDepth
            )
            cubicTo(
                cx + notchHalfW * 0.72f, notchDepth,
                cx + notchHalfW, 0f,
                cx + notchHalfW + 22f, 0f
            )
            lineTo(w - 22f, 0f)
            quadraticTo(w, 0f, w, 18f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(92.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Curved bottom bar surface with gliding gold active circle indicator
        Surface(
            shape = curvedShape,
            color = barBg,
            shadowElevation = 14.dp,
            border = BorderStroke(0.9.dp, barBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val activeSlotFraction = when (selectedTab) {
                    0 -> 0.10f
                    1 -> 0.29f
                    2 -> 0.71f
                    else -> 0.90f
                }
                val animatedSlot by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = activeSlotFraction,
                    animationSpec = if (animEnabled) {
                        androidx.compose.animation.core.spring(stiffness = 380f, dampingRatio = 0.78f)
                    } else {
                        androidx.compose.animation.core.tween(0)
                    },
                    label = "gliding_gold_nav"
                )
                androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val xOffset = (maxWidth * animatedSlot) - 22.dp
                    Box(
                        modifier = Modifier
                            .offset(x = xOffset, y = 8.dp)
                            .size(width = 44.dp, height = 30.dp)
                            .clip(CircleShape)
                            .background(BrandGold.copy(alpha = if (isDark) 0.26f else 0.18f))
                            .border(1.dp, BrandGold.copy(alpha = 0.45f), CircleShape)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CurvedNavDestination(
                            label = AppStrings.tr(language, "الرئيسية", "Accueil"),
                            icon = Icons.Rounded.Home,
                            selected = selectedTab == 0,
                            badgeCount = 0,
                            onClick = { onSelectTab(0) },
                            testTag = "bottom_nav_0"
                        )
                        CurvedNavDestination(
                            label = AppStrings.tr(language, "الخدمات", "Services"),
                            icon = Icons.Rounded.Build,
                            selected = selectedTab == 1,
                            badgeCount = 0,
                            onClick = { onSelectTab(1) },
                            testTag = "bottom_nav_1"
                        )
                    }

                    // Space beneath the raised gold center button
                    Spacer(modifier = Modifier.width(86.dp))

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CurvedNavDestination(
                            label = AppStrings.tr(language, "طلباتي", "Commandes"),
                            icon = Icons.Rounded.ReceiptLong,
                            selected = selectedTab == 2,
                            badgeCount = unreadOrdersBadge,
                            onClick = { onSelectTab(2) },
                            testTag = "bottom_nav_2"
                        )
                        CurvedNavDestination(
                            label = AppStrings.tr(language, "حسابي", "Compte"),
                            icon = Icons.Rounded.Person,
                            selected = selectedTab == 4,
                            badgeCount = 0,
                            onClick = { onSelectTab(4) },
                            testTag = "bottom_nav_4"
                        )
                    }
                }
            }
        }

        // Raised center glowing gold-orange "+ طلب جديد" button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .pressScale(newBtnInteraction, pressedScale = 0.92f)
                    .shadow(
                        elevation = if (isDark) 16.dp else 12.dp,
                        shape = CircleShape,
                        ambientColor = BrandGold.copy(alpha = 0.65f),
                        spotColor = BrandGold.copy(alpha = 0.65f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFF2B035), BrandGold, Color(0xFFB8740B))
                        )
                    )
                    .border(2.5.dp, if (isDark) Color(0xFF0C1830) else Color.White, CircleShape)
                    .clickable(
                        interactionSource = newBtnInteraction,
                        indication = null,
                        onClick = onNewOrderClick
                    )
                    .testTag("bottom_nav_new_order_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = AppStrings.tr(language, "طلب جديد", "Nouvelle demande"),
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = AppStrings.tr(language, "+ طلب جديد", "Nouveau"),
                color = if (isDark) Color(0xFFF5C35C) else BrandGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CurvedNavDestination(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    testTag: String
) {
    val animEnabled = rememberAnimationsEnabled()
    val tint by animateColorAsState(
        targetValue = if (selected) BrandBluePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(if (animEnabled) 180 else 0),
        label = "nav_icon_tint_$testTag"
    )
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (badgeCount > 0) {
            BadgedBox(
                badge = {
                    Badge(containerColor = BrandGold, contentColor = Color.White) {
                        Text(badgeCount.toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            }
        } else {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Radial expandable Call, WhatsApp & Emergency floating button.
 */
@Composable
fun RadialContactFab(
    language: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onEmergency: () -> Unit
) {
    val animEnabled = rememberAnimationsEnabled()
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 135f else 0f,
        animationSpec = if (animEnabled) spring(dampingRatio = Spring.DampingRatioMediumBouncy) else tween(0),
        label = "radial_rotate"
    )
    val dOffset = { target: androidx.compose.ui.unit.Dp ->
        if (expanded) target else 0.dp
    }
    val callY by animateDpAsState(dOffset((-66).dp), if (animEnabled) spring(dampingRatio = 0.7f) else tween(0), label = "call_y")
    val waX by animateDpAsState(dOffset((-62).dp), if (animEnabled) spring(dampingRatio = 0.7f) else tween(0), label = "wa_x")
    val waY by animateDpAsState(dOffset((-44).dp), if (animEnabled) spring(dampingRatio = 0.7f) else tween(0), label = "wa_y")
    val emX by animateDpAsState(dOffset((-72).dp), if (animEnabled) spring(dampingRatio = 0.7f) else tween(0), label = "em_x")

    Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.BottomEnd) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.4f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.4f),
            modifier = Modifier.offset(x = 0.dp, y = callY)
        ) {
            RadialCircleAction(
                color = BrandBluePrimary,
                icon = Icons.Rounded.Call,
                contentDescription = AppStrings.tr(language, "اتصال مباشر", "Appeler"),
                testTag = "fab_call_yacine",
                onClick = onCall
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.4f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.4f),
            modifier = Modifier.offset(x = waX, y = waY)
        ) {
            RadialCircleAction(
                color = WhatsAppGreen,
                icon = Icons.Rounded.Chat,
                contentDescription = AppStrings.tr(language, "واتساب", "WhatsApp"),
                testTag = "fab_whatsapp_yacine",
                onClick = onWhatsApp
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.4f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.4f),
            modifier = Modifier.offset(x = emX, y = 0.dp)
        ) {
            RadialCircleAction(
                color = EmergencyRed,
                icon = Icons.Rounded.WarningAmber,
                contentDescription = AppStrings.tr(language, "طوارئ", "Urgence"),
                testTag = "fab_emergency_yacine",
                onClick = onEmergency
            )
        }

        // Main radial trigger button
        Surface(
            shape = CircleShape,
            color = if (expanded) BrandBlueDeep else BrandBluePrimary,
            shadowElevation = 8.dp,
            border = BorderStroke(1.5.dp, BrandGold.copy(alpha = 0.72f)),
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggle)
                .testTag("fab_contact_menu")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.SupportAgent,
                    contentDescription = AppStrings.tr(language, "تواصل سريع", "Contacter"),
                    tint = Color.White,
                    modifier = Modifier
                        .size(23.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
            }
        }
    }
}

@Composable
private fun RadialCircleAction(
    color: Color,
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = color,
        shadowElevation = 8.dp,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.6f)),
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}
