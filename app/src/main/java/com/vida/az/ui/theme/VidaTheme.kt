package com.vida.az.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AccentOption(val label: String, val color: Color)

val VIDA_ACCENTS = listOf(
    AccentOption("Azul", Color(0xFF0A84FF)),
    AccentOption("Verde", Color(0xFF10B981)),
    AccentOption("Índigo", Color(0xFF6366F1)),
    AccentOption("Coral", Color(0xFFF43F5E))
)

@Immutable
data class VidaPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val glassBorderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val activeBg: Color,
    val activeText: Color,
    val accent: Color = Color(0xFF0A84FF),
    val emerald: Color = Color(0xFF10B981),
    val coral: Color = Color(0xFFFB7185),
    val amber: Color = Color(0xFFF59E0B),
    val indigo: Color = Color(0xFF818CF8),
    val pink: Color = Color(0xFFF472B6)
)

private val DarkVidaPalette = VidaPalette(
    isDark = true,
    background = Color(0xFF05060A),
    surface = Color(0xFF111216),
    surfaceElevated = Color(0xFF181A20),
    glassFill = Color(0x18FFFFFF),
    glassBorder = Color(0x28FFFFFF),
    glassBorderSubtle = Color(0x14FFFFFF),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFA0A4B0),
    textMuted = Color(0xFF6B7080),
    activeBg = Color(0xFF0A84FF),
    activeText = Color(0xFFFFFFFF)
)

private val LightVidaPalette = VidaPalette(
    isDark = false,
    background = Color(0xFFF3F4F8),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE9EBF2),
    glassFill = Color(0xB8FFFFFF),
    glassBorder = Color(0x33000000),
    glassBorderSubtle = Color(0x14000000),
    textPrimary = Color(0xFF11131A),
    textSecondary = Color(0xFF4F5566),
    textMuted = Color(0xFF7D8496),
    activeBg = Color(0xFF11131A),
    activeText = Color(0xFFFFFFFF)
)

private val LocalVidaPalette = staticCompositionLocalOf { DarkVidaPalette }

object VidaColors {
    val IsDark: Boolean @Composable get() = LocalVidaPalette.current.isDark
    val Accent: Color @Composable get() = LocalVidaPalette.current.accent
    val Background: Color @Composable get() = LocalVidaPalette.current.background
    val ActiveText: Color @Composable get() = LocalVidaPalette.current.activeText
    val Surface: Color @Composable get() = LocalVidaPalette.current.surface
    val SurfaceElevated: Color @Composable get() = LocalVidaPalette.current.surfaceElevated
    val GlassFill: Color @Composable get() = LocalVidaPalette.current.glassFill
    val GlassBorder: Color @Composable get() = LocalVidaPalette.current.glassBorder
    val GlassBorderSubtle: Color @Composable get() = LocalVidaPalette.current.glassBorderSubtle
    val TextPrimary: Color @Composable get() = LocalVidaPalette.current.textPrimary
    val TextSecondary: Color @Composable get() = LocalVidaPalette.current.textSecondary
    val TextMuted: Color @Composable get() = LocalVidaPalette.current.textMuted
    val Emerald: Color @Composable get() = LocalVidaPalette.current.emerald
    val Coral: Color @Composable get() = LocalVidaPalette.current.coral
    val Amber: Color @Composable get() = LocalVidaPalette.current.amber
    val Indigo: Color @Composable get() = LocalVidaPalette.current.indigo
    val Pink: Color @Composable get() = LocalVidaPalette.current.pink
}

@Composable
fun VidaAzTheme(
    isDark: Boolean,
    accentIndex: Int,
    content: @Composable () -> Unit
) {
    val accent = VIDA_ACCENTS.getOrElse(accentIndex) { VIDA_ACCENTS.first() }.color
    val base = if (isDark) DarkVidaPalette else LightVidaPalette
    val palette = base.copy(
        accent = accent,
        activeBg = if (isDark) accent else Color(0xFF11131A)
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent,
            background = palette.background,
            surface = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent,
            background = palette.background,
            surface = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalVidaPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
