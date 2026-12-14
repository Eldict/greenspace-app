package com.example.greenspace.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light theme. Each role below says where Material uses the colour.
private val GreenSpaceLightColors = lightColorScheme(
    primary = LeafGreen,
    onPrimary = Color.White,
    primaryContainer = PaleLeaf,
    onPrimaryContainer = DeepLeaf,
    secondary = SunYellow,
    onSecondary = SoilBrown,
    secondaryContainer = PaleSun,
    onSecondaryContainer = SoilBrown,
    background = WarmCream,
    onBackground = SoilBrown,
    surface = WarmCream,
    onSurface = SoilBrown,
    surfaceVariant = PaleLeaf,
    onSurfaceVariant = DeepLeaf,
    outline = StemGreen,
    // Action text on dark message bars, like Undo. Replaces the default purple.
    inversePrimary = SproutGreen,
    // Backgrounds of dialogs, menus and the time picker. Replaces the default lavender tints.
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmCream,
    surfaceContainer = CreamShade,
    surfaceContainerHigh = CreamShade,
    surfaceContainerHighest = CreamDeep
)

// Dark theme, used when the phone is set to dark mode. Same roles, darker backgrounds,
// lighter text and buttons. Every text pair is at least 4.5 to 1.
private val GreenSpaceDarkColors = darkColorScheme(
    primary = NightLeaf,
    onPrimary = NightLeafText,
    primaryContainer = NightMoss,
    onPrimaryContainer = NightSprout,
    secondary = SunYellow,
    onSecondary = SoilBrown,
    secondaryContainer = NightSun,
    onSecondaryContainer = PaleSun,
    background = NightSoil,
    onBackground = NightCream,
    surface = NightSoil,
    onSurface = NightCream,
    surfaceVariant = NightCard,
    onSurfaceVariant = NightSprout,
    outline = NightStem,
    // Message bars (like Undo) are light in dark mode, so their action text is dark green.
    inverseSurface = NightCream,
    inverseOnSurface = SoilBrown,
    inversePrimary = DeepLeaf,
    surfaceContainerLowest = NightContainerLowest,
    surfaceContainerLow = NightContainerLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightContainerHigh,
    surfaceContainerHighest = NightContainerHighest
)

// Picks the light or dark colours from the phone's setting.
@Composable
fun GreenSpaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) GreenSpaceDarkColors else GreenSpaceLightColors,
        typography = Typography,
        content = content
    )
}
// The green top bar used on every screen. Leaf green in light mode, deep green in dark mode,
// always with white title and arrow (at least 5.1 to 1).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun greenSpaceTopBarColors(): TopAppBarColors {
    return TopAppBarDefaults.topAppBarColors(
        containerColor = if (isSystemInDarkTheme()) DeepLeaf else LeafGreen,
        titleContentColor = Color.White,
        navigationIconContentColor = Color.White
    )
}
