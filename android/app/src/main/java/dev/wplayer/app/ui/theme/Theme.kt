package dev.wplayer.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import dev.wplayer.app.data.model.AccentColor
import dev.wplayer.app.data.model.ThemeMode

/**
 * The accent chosen in Settings, for screens that draw without loading the
 * settings first (the player and the picture viewer open from an intent).
 */
object MeroAccent {
    var current: AccentColor = AccentColor.VIOLET
}

/**
 * A Material 3 scheme built from the chosen accent: the accent itself for
 * buttons, highlights and the bottom bar, and every surface tinted with its
 * hue, so the colour runs through the whole app rather than sitting on grey.
 */
private fun accentScheme(accent: Color, dark: Boolean) = accent.toArgb().let { argb ->
    val hsl = argbToHsl(argb)
    val hue = hsl[0]
    val saturation = hsl[1].coerceIn(0.25f, 1f)
    fun tint(lightness: Float, saturationScale: Float = 1f, saturationBase: Float = 0f): Color =
        Color.hsl(hue, (saturation * saturationScale + saturationBase).coerceIn(0f, 1f), lightness.coerceIn(0f, 1f))

    if (dark) {
        darkColorScheme(
            primary = tint(0.76f, 0.9f),
            onPrimary = tint(0.17f, 1f),
            primaryContainer = tint(0.34f, 0.85f),
            onPrimaryContainer = tint(0.91f, 0.6f),
            inversePrimary = tint(0.40f, 0.9f),
            secondary = tint(0.80f, 0.30f, 0.02f),
            onSecondary = tint(0.17f, 0.4f),
            secondaryContainer = tint(0.30f, 0.40f),
            onSecondaryContainer = tint(0.91f, 0.30f),
            tertiary = tint(0.78f, 0.45f, 0.06f),
            onTertiary = tint(0.17f, 0.5f),
            tertiaryContainer = tint(0.32f, 0.50f),
            onTertiaryContainer = tint(0.91f, 0.40f),
            background = tint(0.075f, 0.35f),
            onBackground = tint(0.91f, 0.12f),
            surface = tint(0.075f, 0.35f),
            onSurface = tint(0.91f, 0.12f),
            surfaceVariant = tint(0.30f, 0.25f),
            onSurfaceVariant = tint(0.82f, 0.15f),
            outline = tint(0.60f, 0.20f),
            outlineVariant = tint(0.32f, 0.20f),
            surfaceContainerLowest = tint(0.05f, 0.30f),
            surfaceContainerLow = tint(0.11f, 0.30f),
            surfaceContainer = tint(0.13f, 0.30f),
            surfaceContainerHigh = tint(0.17f, 0.30f),
            surfaceContainerHighest = tint(0.21f, 0.30f),
            inverseSurface = tint(0.91f, 0.12f),
            inverseOnSurface = tint(0.15f, 0.20f),
        )
    } else {
        lightColorScheme(
            primary = tint(0.36f, 0.95f),
            onPrimary = Color.White,
            primaryContainer = tint(0.90f, 0.70f),
            onPrimaryContainer = tint(0.16f, 0.90f),
            inversePrimary = tint(0.76f, 0.90f),
            secondary = tint(0.44f, 0.35f, 0.02f),
            onSecondary = Color.White,
            secondaryContainer = tint(0.92f, 0.45f),
            onSecondaryContainer = tint(0.18f, 0.55f),
            tertiary = tint(0.40f, 0.50f, 0.05f),
            onTertiary = Color.White,
            tertiaryContainer = tint(0.91f, 0.55f),
            onTertiaryContainer = tint(0.17f, 0.60f),
            background = tint(0.985f, 0.30f),
            onBackground = tint(0.13f, 0.18f),
            surface = tint(0.985f, 0.30f),
            onSurface = tint(0.13f, 0.18f),
            surfaceVariant = tint(0.90f, 0.25f),
            onSurfaceVariant = tint(0.33f, 0.20f),
            outline = tint(0.55f, 0.20f),
            outlineVariant = tint(0.82f, 0.20f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = tint(0.97f, 0.35f),
            surfaceContainer = tint(0.95f, 0.35f),
            surfaceContainerHigh = tint(0.93f, 0.35f),
            surfaceContainerHighest = tint(0.90f, 0.35f),
            inverseSurface = tint(0.20f, 0.20f),
            inverseOnSurface = tint(0.95f, 0.25f),
        )
    }
}

/** Hue in degrees, saturation and lightness 0..1, from a packed ARGB colour. */
private fun argbToHsl(argb: Int): FloatArray {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val lightness = (max + min) / 2f
    val delta = max - min
    val saturation = if (delta == 0f) 0f else delta / (1f - kotlin.math.abs(2f * lightness - 1f))
    val hue = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    return floatArrayOf(if (hue < 0f) hue + 360f else hue, saturation.coerceIn(0f, 1f), lightness)
}

@Composable
fun MeroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    /** Colors from the wallpaper (Android 12+) instead of the chosen accent. */
    dynamicColor: Boolean = false,
    accent: AccentColor = MeroAccent.current,
    content: @Composable () -> Unit,
) {
    val base = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> accentScheme(Color(accent.argb), darkTheme)
    }
    // OLED black: only the large background surfaces; containers keep their tint for contrast.
    val colorScheme = if (darkTheme && pureBlack) {
        base.copy(background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black)
    } else {
        base
    }
    MaterialTheme(colorScheme = colorScheme, typography = MeroTypography) {
        CompositionLocalProvider(LocalRippleConfiguration provides FocusVisibleRipple, content = content)
    }
}

/**
 * The standard ripple, with a focus highlight strong enough to follow from a
 * sofa: a remote or keyboard has no pointer, so the highlight is all there is.
 * Focus only shows in key navigation, so touch use looks the same.
 */
private val FocusVisibleRipple = RippleConfiguration(
    rippleAlpha = RippleAlpha(draggedAlpha = 0.16f, focusedAlpha = FOCUS_HIGHLIGHT_ALPHA, hoveredAlpha = 0.08f, pressedAlpha = 0.1f),
)

/** Opacity of the content color over a focused element, for highlights drawn outside the ripple. */
const val FOCUS_HIGHLIGHT_ALPHA = 0.28f

/** Whether [mode] means a dark theme right now. */
@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/**
 * The default type scale with heavier weights, as the user asks of every Mero
 * app, and phrase-based line breaking so labels wrap between words instead of
 * breaking mid-word. Honored on Android 13+.
 */
private val MeroTypography: Typography = Typography().run {
    val lineBreak = LineBreak.Paragraph.copy(wordBreak = LineBreak.WordBreak.Phrase)
    fun TextStyle.heavy(weight: FontWeight) = copy(fontWeight = weight, lineBreak = lineBreak)
    copy(
        displayLarge = displayLarge.heavy(FontWeight.SemiBold),
        displayMedium = displayMedium.heavy(FontWeight.SemiBold),
        displaySmall = displaySmall.heavy(FontWeight.SemiBold),
        headlineLarge = headlineLarge.heavy(FontWeight.Bold),
        headlineMedium = headlineMedium.heavy(FontWeight.Bold),
        headlineSmall = headlineSmall.heavy(FontWeight.SemiBold),
        titleLarge = titleLarge.heavy(FontWeight.Bold),
        titleMedium = titleMedium.heavy(FontWeight.SemiBold),
        titleSmall = titleSmall.heavy(FontWeight.SemiBold),
        bodyLarge = bodyLarge.heavy(FontWeight.Medium),
        bodyMedium = bodyMedium.heavy(FontWeight.Medium),
        bodySmall = bodySmall.heavy(FontWeight.Medium),
        labelLarge = labelLarge.heavy(FontWeight.SemiBold),
        labelMedium = labelMedium.heavy(FontWeight.SemiBold),
        labelSmall = labelSmall.heavy(FontWeight.Medium),
    )
}
