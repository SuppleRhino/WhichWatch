package com.supplerhino.whichwatch.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.supplerhino.whichwatch.data.ThemeMode

/** The three looks chosen from the palette concept boards. */
enum class AppTheme(val label: String) {
    MintDial("Mint Dial"),
    DeepPetrol("Deep Petrol"),
    RallyChrono("Rally Chrono"),
}

/** Maps the stored theme choice (including Follow system) to one of the three looks. */
fun resolveAppTheme(mode: ThemeMode, systemDark: Boolean): AppTheme = when (mode) {
    ThemeMode.MINT_DIAL -> AppTheme.MintDial
    ThemeMode.DEEP_PETROL -> AppTheme.DeepPetrol
    ThemeMode.RALLY_CHRONO -> AppTheme.RallyChrono
    ThemeMode.FOLLOW_SYSTEM -> if (systemDark) AppTheme.DeepPetrol else AppTheme.MintDial
}

val LocalWWColors = staticCompositionLocalOf { MintDialColors }

/** Convenience accessor: `WWTheme.colors` inside composables. */
object WWTheme {
    val colors: WWColors
        @Composable get() = LocalWWColors.current
}

fun colorsFor(theme: AppTheme): WWColors = when (theme) {
    AppTheme.MintDial -> MintDialColors
    AppTheme.DeepPetrol -> DeepPetrolColors
    AppTheme.RallyChrono -> RallyChronoColors
}

/** 12dp rounded squares for tiles and cards (the cut-corner silhouette was dropped). */
val WhichWatchShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

private fun WWColors.materialScheme() = if (dark) {
    darkColorScheme(
        primary = ctaBg,
        onPrimary = ctaText,
        secondary = gold,
        onSecondary = Brand.Ink,
        tertiary = plum,
        onTertiary = onPlum,
        background = screen,
        onBackground = ink,
        surface = panel,
        onSurface = ink,
        surfaceVariant = panel,
        onSurfaceVariant = body,
        outline = meta,
        error = plum,
        onError = onPlum,
    )
} else {
    lightColorScheme(
        primary = ctaBg,
        onPrimary = ctaText,
        secondary = gold,
        onSecondary = Brand.Ink,
        tertiary = plum,
        onTertiary = onPlum,
        background = screen,
        onBackground = ink,
        surface = panel,
        onSurface = ink,
        surfaceVariant = panel,
        onSurfaceVariant = body,
        outline = meta,
        error = plum,
        onError = onPlum,
    )
}

@Composable
fun WhichWatchTheme(
    theme: AppTheme = AppTheme.MintDial,
    content: @Composable () -> Unit,
) {
    val palette = colorsFor(theme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !palette.dark
            controller.isAppearanceLightNavigationBars = !palette.dark
        }
    }

    MaterialTheme(
        colorScheme = palette.materialScheme(),
        typography = WhichWatchTypography,
        shapes = WhichWatchShapes,
    ) {
        CompositionLocalProvider(LocalWWColors provides palette, content = content)
    }
}
