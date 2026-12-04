package com.vknxworks.lumenctrl.ui.ctrl

import com.vknxworks.lumenctrl.tr
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.lumenctrl.R

/**
 * Tokens from the "Ctrl Series Redesign" canvas: Ctrl / Signal (dark) and
 * Ctrl / Signal Light (follows the device theme).
 */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    val bg: Color,          // screen ground
    val surface: Color,     // cards, raised buttons
    val border: Color,      // card outline
    val borderStrong: Color,// button and nav outline
    val divider: Color,     // list row rules
    val track: Color,       // progress and slider track
    val text: Color,
    val muted: Color,
    val dim: Color,         // inactive states
    val accent: Color,      // fills
    val onAccent: Color,
    val accentText: Color,  // accent used as text on bg (darker in light mode for contrast)
    val navBg: Color,       // floating nav, 92% opaque surface
)

val SignalDark get() = CtrlPalette(
    isDark = true,
    bg = Color(0xFF000000), surface = Color(0xFF111215),
    border = Color(0xFF111215), borderStrong = Color(0xFF1F2025),
    divider = Color(0xFF1C1D22), track = Color(0xFF1F2025),
    text = Color(0xFFF4F5F7), muted = Color(0xFF8E929B), dim = Color(0xFF7A7E87),
    accent = PulseAccent.fill(Color(0xFF34D399)), onAccent = Color(0xFF000000), accentText = PulseAccent.fill(Color(0xFF34D399)),
    navBg = Color(0xE61C1D22),
)

val SignalLight get() = CtrlPalette(
    isDark = false,
    bg = Color(0xFFF3F4F7), surface = Color(0xFFFFFFFF),
    border = Color(0xFFFFFFFF), borderStrong = Color(0xFFD9DCE2),
    divider = Color(0xFFECEEF1), track = Color(0xFFE3E6EA),
    text = Color(0xFF111216), muted = Color(0xFF5E626C), dim = Color(0xFF747882),
    accent = PulseAccent.fill(Color(0xFF34D399)), onAccent = Color(0xFF000000), accentText = PulseAccent.ink(Color(0xFF0B7A5C)),
    navBg = Color(0xEBFFFFFF),
)

val LocalCtrl = staticCompositionLocalOf { SignalDark }

object Ctrl {
    val colors: CtrlPalette @Composable get() = LocalCtrl.current
}

@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, w: Int) =
    Font(res, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

val SystemSans: FontFamily = FontFamily.Default

val JetBrainsMono = FontFamily(
    variable(R.font.jetbrains_mono, 400),
    variable(R.font.jetbrains_mono, 500),
    variable(R.font.jetbrains_mono, 600),
)

/** Named text styles used across the series. */
object CtrlType {
    /** 11sp uppercase mono with wide tracking, e.g. "NODE · ONLINE". */
    val label = TextStyle(fontFamily = SystemSans, fontSize = 11.sp, letterSpacing = 0.em, fontWeight = FontWeight.W500)
    /** Mono values next to rows, e.g. "+0.30 EV". */
    val value = TextStyle(fontFamily = SystemSans, fontSize = 12.sp, fontWeight = FontWeight.W500)
    /** Wordmark, e.g. "PROX/CTRL". */
    val wordmark = TextStyle(fontFamily = SystemSans, fontSize = 13.sp, letterSpacing = 0.em, fontWeight = FontWeight.W600)
    /** Screen headline, e.g. "VKLab". */
    val display = TextStyle(fontFamily = SystemSans, fontSize = 56.sp, lineHeight = 53.sp, letterSpacing = (-0.04).em, fontWeight = FontWeight.W700)
    val title = TextStyle(fontFamily = SystemSans, fontSize = 18.sp, fontWeight = FontWeight.W600)
    val body = TextStyle(fontFamily = SystemSans, fontSize = 16.sp, fontWeight = FontWeight.W500)
    val button = TextStyle(fontFamily = SystemSans, fontSize = 14.sp, fontWeight = FontWeight.W600)
}

private fun Typography.withFamily(f: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = f), displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f), headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f), headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f), titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f), bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f), bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f), labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f),
)

/** The accent options from the canvas's accent tweak. */
data class Accent(val name: String, val dark: Color, val lightFill: Color, val lightOn: Color, val lightText: Color)

val ACCENTS = listOf(
    Accent(tr(R.string.lavender), PulseAccent.fill(Color(0xFF34D399)), PulseAccent.fill(Color(0xFF34D399)), Color(0xFF000000), PulseAccent.ink(Color(0xFF0B7A5C))),
    Accent(tr(R.string.ember), Color(0xFFFF6A2B), Color(0xFFFF6A2B), Color(0xFF000000), Color(0xFFB8400F)),
    Accent(tr(R.string.sky), Color(0xFF5CC8FF), Color(0xFF5CC8FF), Color(0xFF000000), Color(0xFF0A6E9E)),
    Accent(tr(R.string.chalk), Color(0xFFF4F5F7), Color(0xFF111216), Color(0xFFF3F4F7), Color(0xFF111216)),
)

@Composable
fun CtrlTheme(accentIndex: Int = 0, content: @Composable () -> Unit) {
    val pulseContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember(pulseContext.resources.configuration) { PulseAccent.load(pulseContext); 0 }
    val a = ACCENTS.getOrElse(accentIndex) { ACCENTS[0] }
    val dark = isSystemInDarkTheme()
    // Ctrl Tonal: backgrounds, borders and text tones from the wallpaper, or from the chosen accent.
    val t = PulseAccent.tonal(a.dark, dark)
    val p = (if (dark) SignalDark.copy(accent = a.dark, accentText = a.dark)
    else SignalLight.copy(accent = a.lightFill, onAccent = a.lightOn, accentText = a.lightText))
        .copy(bg = t.background, surface = t.surface, border = t.raised, borderStrong = t.highest, divider = t.raised, track = t.raised, text = t.text, muted = t.muted, navBg = t.highest)
    val scheme = if (p.isDark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent, background = p.bg, onBackground = p.text,
            surface = p.surface, onSurface = p.text, onSurfaceVariant = p.muted, outline = p.borderStrong,
            surfaceContainerHigh = p.surface, surfaceContainer = p.surface,
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent, background = p.bg, onBackground = p.text,
            surface = p.surface, onSurface = p.text, onSurfaceVariant = p.muted, outline = p.borderStrong,
            surfaceContainerHigh = p.surface, surfaceContainer = p.surface,
        )
    }
    MaterialTheme(colorScheme = scheme, typography = Typography().withFamily(SystemSans)) {
        CompositionLocalProvider(LocalCtrl provides p, LocalContentColor provides p.text, content = content)
    }
}
