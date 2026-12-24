package com.vida.az.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import com.vida.az.game.GameTab
import com.vida.az.ui.theme.VidaColors

val LocalBgBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * Fundo ambiente com orbes luminosos cacheados em drawWithCache (zero alocação por frame).
 */
@Composable
fun AmbientGlassBackground(
    isDark: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val baseColor = if (isDark) Color(0xFF05060A) else Color(0xFFF2F5FA)
    Box(
        modifier = modifier
            .background(baseColor)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val c1 = Offset(w * 0.14f, h * 0.09f)
                val r1 = (w * 0.72f).coerceAtLeast(1f)
                val b1 = Brush.radialGradient(
                    listOf(accentColor.copy(alpha = if (isDark) 0.24f else 0.18f), Color.Transparent),
                    c1, r1
                )

                val c2 = Offset(w * 0.88f, h * 0.22f)
                val r2 = (w * 0.62f).coerceAtLeast(1f)
                val b2 = Brush.radialGradient(
                    listOf(Color(0xFF10B981).copy(alpha = if (isDark) 0.18f else 0.14f), Color.Transparent),
                    c2, r2
                )

                val c3 = Offset(w * 0.45f, h * 0.88f)
                val r3 = (w * 0.78f).coerceAtLeast(1f)
                val b3 = Brush.radialGradient(
                    listOf(Color(0xFF6366F1).copy(alpha = if (isDark) 0.18f else 0.12f), Color.Transparent),
                    c3, r3
                )

                onDrawBehind {
                    drawCircle(brush = b1, radius = r1, center = c1)
                    drawCircle(brush = b2, radius = r2, center = c2)
                    drawCircle(brush = b3, radius = r3, center = c3)
                }
            }
    )
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = VidaColors.Surface,
    borderColor: Color = VidaColors.GlassBorderSubtle,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        tintColor.copy(alpha = (tintColor.alpha * 1.15f).coerceAtMost(1f)),
                        tintColor.copy(alpha = tintColor.alpha * 0.85f),
                        tintColor.copy(alpha = tintColor.alpha.coerceAtMost(1f))
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        borderColor.copy(alpha = (borderColor.alpha * 1.4f).coerceAtMost(0.55f)),
                        borderColor.copy(alpha = borderColor.alpha * 0.35f)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Botão REAL Liquid Glass usando Kyant0/backdrop (mesma engine AGSL de refração e lente).
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalBgBackdrop.current,
    shape: Shape = Capsule(),
    isActive: Boolean = false,
    accentOverride: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = VidaColors.IsDark
    val accentColor = accentOverride ?: VidaColors.Accent
    val surfaceTint = when {
        isActive && isDark -> accentColor
        isActive && !isDark -> accentColor
        else -> Color.Unspecified
    }
    val glassWash = when {
        isActive -> Color.Transparent
        isDark -> Color.White.copy(alpha = 0.06f)
        else -> Color.White.copy(alpha = 0.42f)
    }

    val baseModifier = if (backdrop != null) {
        modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(6f.dp.toPx())
                lens(
                    refractionHeight = 12f.dp.toPx(),
                    refractionAmount = 22f.dp.toPx(),
                    depthEffect = true,
                    chromaticAberration = true
                )
            },
            highlight = {
                Highlight.Default.copy(alpha = if (isDark) 0.95f else 1.0f)
            },
            shadow = {
                Shadow(
                    radius = if (isDark) 14f.dp else 10f.dp,
                    alpha = if (isDark) 0.32f else 0.14f
                )
            },
            innerShadow = {
                InnerShadow(
                    radius = 6f.dp,
                    alpha = if (isDark) 0.25f else 0.14f
                )
            },
            onDrawSurface = {
                if (surfaceTint != Color.Unspecified) {
                    drawRect(surfaceTint, blendMode = BlendMode.Hue)
                    drawRect(surfaceTint.copy(alpha = if (isDark) 0.72f else 0.86f))
                } else {
                    drawRect(glassWash)
                }
            }
        )
    } else {
        modifier
            .clip(shape)
            .background(
                if (surfaceTint != Color.Unspecified) surfaceTint
                else if (isDark) Color.White.copy(alpha = 0.10f)
                else Color.White.copy(alpha = 0.76f)
            )
            .border(
                width = 0.8.dp,
                color = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.10f),
                shape = shape
            )
    }

    Box(
        modifier = baseModifier
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Dock inferior flutuante Liquid Glass (pílula de abas + botão circular "+1" destacado).
 * Refrata o conteúdo real que passa por trás via contentBackdrop!
 */
@Composable
fun FloatingGlassGameDock(
    selectedTab: GameTab,
    onSelectTab: (GameTab) -> Unit,
    onAdvanceYear: () -> Unit,
    isAlive: Boolean,
    backdrop: Backdrop,
    modifier: Modifier = Modifier
) {
    val isDark = VidaColors.IsDark
    val accent = VidaColors.Accent

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Pílula de navegação principal com refração real
        Row(
            modifier = Modifier
                .weight(1f)
                .height(60.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        vibrancy()
                        blur(12f.dp.toPx())
                        lens(
                            refractionHeight = 14f.dp.toPx(),
                            refractionAmount = 26f.dp.toPx(),
                            depthEffect = true,
                            chromaticAberration = true
                        )
                    },
                    highlight = { Highlight.Default },
                    shadow = {
                        Shadow(
                            radius = if (isDark) 18f.dp else 14f.dp,
                            alpha = if (isDark) 0.42f else 0.18f
                        )
                    },
                    innerShadow = {
                        InnerShadow(
                            radius = 7f.dp,
                            alpha = if (isDark) 0.28f else 0.14f
                        )
                    },
                    onDrawSurface = {
                        drawRect(if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.62f))
                    }
                )
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(Capsule())
                        .background(
                            if (selected) accent.copy(alpha = if (isDark) 0.28f else 0.18f)
                            else Color.Transparent
                        )
                        .border(
                            width = if (selected) 0.8.dp else 0.dp,
                            color = if (selected) accent.copy(alpha = 0.55f) else Color.Transparent,
                            shape = Capsule()
                        )
                        .clickable { onSelectTab(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) accent else VidaColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        // Botão circular destacado Liquid Glass "+1 Ano"
        Box(
            modifier = Modifier
                .size(60.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { CircleShape },
                    effects = {
                        vibrancy()
                        blur(10f.dp.toPx())
                        lens(
                            refractionHeight = 14f.dp.toPx(),
                            refractionAmount = 28f.dp.toPx(),
                            depthEffect = true,
                            chromaticAberration = true
                        )
                    },
                    highlight = { Highlight.Default },
                    shadow = {
                        Shadow(
                            radius = 16f.dp,
                            alpha = if (isDark) 0.45f else 0.22f
                        )
                    },
                    onDrawSurface = {
                        drawRect(accent, blendMode = BlendMode.Hue)
                        drawRect(accent.copy(alpha = if (isDark) 0.78f else 0.90f))
                    }
                )
                .clickable(enabled = isAlive, onClick = onAdvanceYear),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "+1",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    lineHeight = 16.sp
                )
                Text(
                    text = "ANO",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    lineHeight = 9.sp
                )
            }
        }
    }
}
