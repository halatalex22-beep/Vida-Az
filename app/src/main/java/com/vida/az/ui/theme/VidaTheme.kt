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
    AccentOption("Oceano", Color(0xFF0A84FF)),
    AccentOption("Esmeralda", Color(0xFF10B981)),
    AccentOption("Ametista", Color(0xFF8B5CF6)),
    AccentOption("Pôr do Sol", Color(0xFFF97316))
)

@Immutable
data class VidaPalette(
    val isDark: Boolean,
    val accent: Color,
    val activeText: Color,
    val surface: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val glassBorderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val emerald: Color = Color(0xFF10B981),
    val coral: Color = Color(0xFFFB7185),
    val amber: Color = Color(0xFFFBBF24),
    val indigo: Color = Color(0xFF818CF8),
    val pink: Color = Color(0xFFF472B6)
)

private val LocalVidaPalette = staticCompositionLocalOf {
    VidaPalette(
        isDark = true,
        accent = Color(0xFF0A84FF),
        activeText = Color.White,
        surface = Color(0x18FFFFFF),
        glassFill = Color(0x1EFFFFFF),
        glassBorder = Color(0x38FFFFFF),
        glassBorderSubtle = Color(0x22FFFFFF),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFFCBD5E1),
        textMuted = Color(0xFF94A3B8)
    )
}

object VidaColors {
    val IsDark: Boolean @Composable get() = LocalVidaPalette.current.isDark
    val Accent: Color @Composable get() = LocalVidaPalette.current.accent
    val ActiveText: Color @Composable get() = LocalVidaPalette.current.activeText
    val Surface: Color @Composable get() = LocalVidaPalette.current.surface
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
    val palette = if (isDark) {
        VidaPalette(
            isDark = true,
            accent = accent,
            activeText = Color.White,
            surface = Color(0x16FFFFFF),
            glassFill = Color(0x1EFFFFFF),
            glassBorder = Color(0x3CFFFFFF),
            glassBorderSubtle = Color(0x22FFFFFF),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFCBD5E1),
            textMuted = Color(0xFF94A3B8)
        )
    } else {
        VidaPalette(
            isDark = false,
            accent = accent,
            activeText = Color.White,
            surface = Color(0xB8FFFFFF),
            glassFill = Color(0xCCFFFFFF),
            glassBorder = Color(0x400F172A),
            glassBorderSubtle = Color(0x1C0F172A),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF334155),
            textMuted = Color(0xFF64748B)
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(primary = accent, background = Color(0xFF05060A), surface = Color(0xFF0F172A))
    } else {
        lightColorScheme(primary = accent, background = Color(0xFFF3F4F8), surface = Color.White)
    }

    CompositionLocalProvider(LocalVidaPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
