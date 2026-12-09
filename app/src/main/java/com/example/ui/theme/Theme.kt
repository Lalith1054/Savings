package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val LocalSavingsDarkTheme = staticCompositionLocalOf { false }

private val SavingsLightColorScheme = lightColorScheme(
    primary = ObsidianInk,
    onPrimary = PureWhite,
    primaryContainer = SurfaceContainerHighLight,
    onPrimaryContainer = ObsidianInk,
    secondary = AccentLavender,
    onSecondary = PureWhite,
    secondaryContainer = PastelLavenderLight,
    onSecondaryContainer = ObsidianInk,
    tertiary = PositiveMint,
    onTertiary = PureWhite,
    tertiaryContainer = PastelMatchaLight,
    onTertiaryContainer = ObsidianInk,
    background = PureWhite,
    onBackground = ObsidianInk,
    surface = PureWhite,
    onSurface = ObsidianInk,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = MutedInkLight,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftCanvasLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineSubtleLight,
    outlineVariant = OutlineSubtleLight,
    error = NegativeCoral,
    onError = PureWhite,
)

private val SavingsDarkColorScheme = darkColorScheme(
    primary = CrispOffWhite,
    onPrimary = DeepCharcoal,
    primaryContainer = SurfaceContainerHighDark,
    onPrimaryContainer = CrispOffWhite,
    secondary = AccentLavenderLight,
    onSecondary = DeepCharcoal,
    secondaryContainer = PastelLavenderDark,
    onSecondaryContainer = CrispOffWhite,
    tertiary = PositiveMintDark,
    onTertiary = DeepCharcoal,
    tertiaryContainer = PastelMatchaDark,
    onTertiaryContainer = CrispOffWhite,
    background = DeepCharcoal,
    onBackground = CrispOffWhite,
    surface = DeepCharcoal,
    onSurface = CrispOffWhite,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = MutedInkDark,
    surfaceContainerLowest = DeepCharcoal,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineSubtleDark,
    outlineVariant = OutlineSubtleDark,
    error = NegativeCoralDark,
    onError = DeepCharcoal,
)

val SavingsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SavingsTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SavingsDarkColorScheme
        else -> SavingsLightColorScheme
    }

    CompositionLocalProvider(LocalSavingsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SavingsTypography,
            shapes = SavingsShapes,
            content = content,
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    SavingsTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
