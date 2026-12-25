package com.vida.az.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.tanh

private val LocalGameTabScale = staticCompositionLocalOf { { 1f } }

/**
 * Dock inferior flutuante Liquid Glass (iOS 26 / Convx) do Vida Az:
 * - Esquerda: cápsula translúcida com 3 camadas ópticas, ícones vetoriais grandes (24dp) e lente deslizável
 * - Direita (separado): botão circular flutuante Liquid Glass "+1 ANO" (68dp) com física elástica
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
    val isLightTheme = !VidaColors.IsDark
    val haptic = LocalHapticFeedback.current
    val tabs = GameTab.entries
    val tabsCount = tabs.size
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    val accentColor = VidaColors.Accent
    val containerColor = if (isLightTheme) {
        Color(0xFFFFFFFF).copy(alpha = 0.66f)
    } else {
        Color(0xFF14161D).copy(alpha = 0.44f)
    }
    val baseIconColor = if (isLightTheme) Color(0xFF1C202B) else Color.White.copy(alpha = 0.84f)

    val tabsBackdrop = rememberLayerBackdrop()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cápsula principal de navegação (esquerda)
        BoxWithConstraints(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            val density = LocalDensity.current
            val tabWidth = with(density) {
                (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount
            }

            val offsetAnimation = remember { Animatable(0f) }
            val panelOffset by remember(density) {
                derivedStateOf {
                    val fraction = (offsetAnimation.value / constraints.maxWidth.coerceAtLeast(1)).fastCoerceIn(-1f, 1f)
                    with(density) {
                        5f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                    }
                }
            }

            val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
            val animationScope = rememberCoroutineScope()
            var currentIndex by remember { mutableIntStateOf(selectedIndex) }
            var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }

            val dampedDragAnimation = remember(animationScope) {
                DampedDragAnimation(
                    animationScope = animationScope,
                    initialValue = selectedIndex.toFloat(),
                    valueRange = 0f..(tabsCount - 1).toFloat(),
                    visibilityThreshold = 0.001f,
                    initialScale = 1f,
                    pressedScale = 74f / 54f,
                    onDragStarted = {},
                    onDragStopped = {
                        val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                        if (targetIndex != currentIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        currentIndex = targetIndex
                        animateToValue(targetIndex.toFloat())
                        onSelectTab(tabs[targetIndex])
                        animationScope.launch {
                            offsetAnimation.animateTo(0f, spring(1f, 320f, 0.5f))
                        }
                    },
                    onDrag = { _, dragAmount ->
                        val nextVal = (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                        val hovered = nextVal.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                        if (hovered != lastHapticIndex) {
                            lastHapticIndex = hovered
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        updateValue(nextVal)
                        animationScope.launch {
                            offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                        }
                    }
                )
            }

            LaunchedEffect(selectedIndex) {
                if (currentIndex != selectedIndex) {
                    currentIndex = selectedIndex
                    lastHapticIndex = selectedIndex
                    dampedDragAnimation.animateToValue(selectedIndex.toFloat())
                }
            }
            LaunchedEffect(dampedDragAnimation) {
                snapshotFlow { currentIndex }
                    .drop(1)
                    .collectLatest { index ->
                        dampedDragAnimation.animateToValue(index.toFloat())
                        onSelectTab(tabs[index])
                    }
            }

            val interactiveHighlight = remember(animationScope) {
                InteractiveHighlight(
                    animationScope = animationScope,
                    position = { size, _ ->
                        Offset(
                            if (isLtr) (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset
                            else size.width - (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset,
                            size.height / 2f
                        )
                    }
                )
            }

            val tabsRowContent: @Composable RowScope.() -> Unit = {
                tabs.forEachIndexed { idx, tab ->
                    GameLiquidTabCell(
                        tab = tab,
                        color = baseIconColor,
                        onClick = {
                            if (currentIndex != idx) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            currentIndex = idx
                            lastHapticIndex = idx
                            onSelectTab(tab)
                        }
                    )
                }
            }

            // 1. Cápsula base translúcida que refrata o conteúdo atrás
            Row(
                Modifier
                    .graphicsLayer { translationX = panelOffset }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { Capsule() },
                        effects = {
                            vibrancy()
                            blur(12f.dp.toPx())
                            lens(
                                refractionHeight = 22f.dp.toPx(),
                                refractionAmount = 22f.dp.toPx(),
                                depthEffect = true
                            )
                        },
                        highlight = { Highlight.Default.copy(alpha = if (isLightTheme) 0.95f else 0.85f) },
                        shadow = { Shadow(radius = 22f.dp, alpha = if (isLightTheme) 0.24f else 0.45f) },
                        innerShadow = { InnerShadow(radius = 8f.dp, alpha = if (isLightTheme) 0.12f else 0.20f) },
                        layerBlock = {
                            val progress = dampedDragAnimation.pressProgress
                            val scale = lerp(1f, 1f + 10f.dp.toPx() / size.width.coerceAtLeast(1f), progress)
                            scaleX = scale
                            scaleY = scale
                        },
                        onDrawSurface = { drawRect(containerColor) }
                    )
                    .then(interactiveHighlight.modifier)
                    .height(62f.dp)
                    .fillMaxWidth()
                    .padding(4f.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = tabsRowContent
            )

            // 2. Camada oculta com ícones na cor de destaque (amostrada pela lente)
            CompositionLocalProvider(
                LocalGameTabScale provides { lerp(1f, 1.18f, dampedDragAnimation.pressProgress) }
            ) {
                Row(
                    Modifier
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .layerBackdrop(tabsBackdrop)
                        .graphicsLayer { translationX = panelOffset }
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { Capsule() },
                            effects = {
                                val progress = dampedDragAnimation.pressProgress
                                vibrancy()
                                blur(12f.dp.toPx())
                                lens(20f.dp.toPx() * progress, 20f.dp.toPx() * progress)
                            },
                            highlight = {
                                val progress = dampedDragAnimation.pressProgress
                                Highlight.Default.copy(alpha = progress)
                            },
                            onDrawSurface = { drawRect(containerColor) }
                        )
                        .then(interactiveHighlight.modifier)
                        .height(52f.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 4f.dp)
                        .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
                    verticalAlignment = Alignment.CenterVertically,
                    content = tabsRowContent
                )
            }

            // 3. Lente Liquid Glass deslizável (efeito óptico Convx)
            Box(
                Modifier
                    .padding(horizontal = 4f.dp)
                    .graphicsLayer {
                        translationX =
                            if (isLtr) dampedDragAnimation.value * tabWidth + panelOffset
                            else size.width - (dampedDragAnimation.value + 1f) * tabWidth + panelOffset
                    }
                    .then(interactiveHighlight.gestureModifier)
                    .then(dampedDragAnimation.modifier)
                    .drawBackdrop(
                        backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                        shape = { Capsule() },
                        effects = {
                            val progress = dampedDragAnimation.pressProgress
                            val factor = lerp(0.55f, 1.05f, progress)
                            lens(
                                refractionHeight = 10f.dp.toPx() * factor,
                                refractionAmount = 14f.dp.toPx() * factor,
                                depthEffect = true,
                                chromaticAberration = true
                            )
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            Highlight.Default.copy(alpha = lerp(0.75f, 1f, progress))
                        },
                        shadow = {
                            val progress = dampedDragAnimation.pressProgress
                            Shadow(radius = 14f.dp, alpha = lerp(0.22f, 0.85f, progress))
                        },
                        innerShadow = {
                            val progress = dampedDragAnimation.pressProgress
                            InnerShadow(
                                radius = 8f.dp * lerp(0.55f, 1f, progress),
                                alpha = lerp(0.26f, 0.95f, progress)
                            )
                        },
                        layerBlock = {
                            scaleX = dampedDragAnimation.scaleX
                            scaleY = dampedDragAnimation.scaleY
                            val velocity = dampedDragAnimation.velocity / 10f
                            scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.22f, 0.22f)
                            scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.22f, 0.22f)
                        },
                        onDrawSurface = {
                            val progress = dampedDragAnimation.pressProgress
                            drawRect(
                                if (isLightTheme) Color.Black.copy(alpha = 0.05f)
                                else Color.White.copy(alpha = 0.12f),
                                alpha = 1f - progress * 0.72f
                            )
                            drawRect(accentColor.copy(alpha = 0.08f * (1f - progress)))
                        }
                    )
                    .height(52f.dp)
                    .fillMaxWidth(1f / tabsCount)
            )
        }

        // Botão circular flutuante "+1 ANO" separado à direita
        DetachedAdvanceYearGlassButton(
            onClick = {
                if (isAlive) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAdvanceYear()
                }
            },
            backdrop = backdrop,
            isLightTheme = isLightTheme,
            accentColor = accentColor
        )
    }
}

@Composable
private fun DetachedAdvanceYearGlassButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    isLightTheme: Boolean,
    accentColor: Color
) {
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) {
        InteractiveHighlight(animationScope = animationScope)
    }
    val surfaceColor = if (isLightTheme) {
        Color(0xFFFFFFFF).copy(alpha = 0.66f)
    } else {
        Color(0xFF14161D).copy(alpha = 0.44f)
    }

    Box(
        modifier = Modifier
            .size(62.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    blur(12f.dp.toPx())
                    lens(
                        refractionHeight = 18f.dp.toPx(),
                        refractionAmount = 24f.dp.toPx(),
                        depthEffect = true,
                        chromaticAberration = true
                    )
                },
                highlight = { Highlight.Default.copy(alpha = if (isLightTheme) 0.95f else 0.88f) },
                shadow = { Shadow(radius = 22f.dp, alpha = if (isLightTheme) 0.24f else 0.45f) },
                innerShadow = { InnerShadow(radius = 8f.dp, alpha = if (isLightTheme) 0.12f else 0.22f) },
                layerBlock = {
                    val progress = interactiveHighlight.pressProgress
                    val offset = interactiveHighlight.offset
                    if (progress != 0f || offset != Offset.Zero) {
                        val width = size.width
                        val height = size.height
                        val scale = lerp(1f, 1.12f, progress)
                        val maxOffset = size.minDimension.coerceAtLeast(1f)
                        translationX = maxOffset * tanh(0.06f * offset.x / maxOffset)
                        translationY = maxOffset * tanh(0.06f * offset.y / maxOffset)
                        val maxDragScale = 5f.dp.toPx() / height.coerceAtLeast(1f)
                        val angle = atan2(offset.y, offset.x)
                        scaleX = scale + maxDragScale * abs(cos(angle) * offset.x / size.maxDimension.coerceAtLeast(1f)) * (width / height.coerceAtLeast(1f)).fastCoerceAtMost(1f)
                        scaleY = scale + maxDragScale * abs(sin(angle) * offset.y / size.maxDimension.coerceAtLeast(1f)) * (height / width.coerceAtLeast(1f)).fastCoerceAtMost(1f)
                    }
                },
                onDrawSurface = {
                    drawRect(surfaceColor)
                    drawRect(accentColor.copy(alpha = if (isLightTheme) 0.18f else 0.24f))
                }
            )
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "+1",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = accentColor,
                lineHeight = 20.sp
            )
            Text(
                text = "ANO",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                color = if (isLightTheme) Color(0xFF1C202B) else Color.White.copy(alpha = 0.88f),
                lineHeight = 10.sp
            )
        }
    }
}

@Composable
private fun RowScope.GameLiquidTabCell(
    tab: GameTab,
    color: Color,
    onClick: () -> Unit
) {
    val scale = LocalGameTabScale.current
    Column(
        modifier = Modifier
            .clip(Capsule())
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            }
            .weight(1f)
            .fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTabIcon(tab = tab, color = color, modifier = Modifier.size(22.dp))
        Text(
            text = tab.label,
            color = color,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun GameTabIcon(
    tab: GameTab,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (tab) {
            GameTab.VIDA -> {
                // Ampulheta / Linha da Vida moderna (círculo + pulso interno)
                drawCircle(
                    color = color,
                    radius = w * 0.40f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = stroke
                )
                val pulse = Path().apply {
                    moveTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.37f, h * 0.52f)
                    lineTo(w * 0.45f, h * 0.32f)
                    lineTo(w * 0.55f, h * 0.70f)
                    lineTo(w * 0.63f, h * 0.46f)
                    lineTo(w * 0.76f, h * 0.52f)
                }
                drawPath(pulse, color = color, style = stroke)
            }
            GameTab.CARREIRA -> {
                // Maleta executiva com fecho central
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.12f, h * 0.30f),
                    size = Size(w * 0.76f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.15f, w * 0.15f),
                    style = stroke
                )
                val handle = Path().apply {
                    moveTo(w * 0.35f, h * 0.30f)
                    lineTo(w * 0.35f, h * 0.17f)
                    lineTo(w * 0.65f, h * 0.17f)
                    lineTo(w * 0.65f, h * 0.30f)
                }
                drawPath(handle, color = color, style = stroke)
                drawLine(
                    color = color,
                    start = Offset(w * 0.14f, h * 0.54f),
                    end = Offset(w * 0.86f, h * 0.54f),
                    strokeWidth = w * 0.085f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = color, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.54f))
            }
            GameTab.RELACOES -> {
                // Duas pessoas / Relações sociais
                drawCircle(color = color, radius = w * 0.15f, center = Offset(w * 0.36f, h * 0.30f), style = stroke)
                val body1 = Path().apply {
                    moveTo(w * 0.12f, h * 0.82f)
                    cubicTo(w * 0.12f, h * 0.56f, w * 0.60f, h * 0.56f, w * 0.60f, h * 0.82f)
                }
                drawPath(body1, color = color, style = stroke)
                drawCircle(color = color, radius = w * 0.125f, center = Offset(w * 0.70f, h * 0.34f), style = stroke)
                val body2 = Path().apply {
                    moveTo(w * 0.62f, h * 0.58f)
                    cubicTo(w * 0.78f, h * 0.58f, w * 0.88f, h * 0.66f, w * 0.88f, h * 0.82f)
                }
                drawPath(body2, color = color, style = stroke)
            }
            GameTab.BENS -> {
                // Diamante / Patrimônio
                val gem = Path().apply {
                    moveTo(w * 0.24f, h * 0.22f)
                    lineTo(w * 0.76f, h * 0.22f)
                    lineTo(w * 0.90f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.10f, h * 0.44f)
                    close()
                }
                drawPath(gem, color = color, style = stroke)
                drawLine(
                    color = color,
                    start = Offset(w * 0.12f, h * 0.44f),
                    end = Offset(w * 0.88f, h * 0.44f),
                    strokeWidth = w * 0.085f,
                    cap = StrokeCap.Round
                )
            }
            GameTab.ATIVIDADES -> {
                // Sparkles (estrela principal + brilho lateral)
                val bigStar = Path().apply {
                    moveTo(w * 0.44f, h * 0.12f)
                    quadraticTo(w * 0.46f, h * 0.44f, w * 0.78f, h * 0.48f)
                    quadraticTo(w * 0.46f, h * 0.52f, w * 0.44f, h * 0.84f)
                    quadraticTo(w * 0.42f, h * 0.52f, w * 0.10f, h * 0.48f)
                    quadraticTo(w * 0.42f, h * 0.44f, w * 0.44f, h * 0.12f)
                    close()
                }
                drawPath(bigStar, color = color, style = stroke)
                drawCircle(color = color, radius = w * 0.06f, center = Offset(w * 0.80f, h * 0.22f))
                drawCircle(color = color, radius = w * 0.045f, center = Offset(w * 0.78f, h * 0.76f))
            }
        }
    }
}
