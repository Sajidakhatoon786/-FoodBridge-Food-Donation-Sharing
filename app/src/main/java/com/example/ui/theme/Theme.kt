package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FoodBridgeLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = FreshGreenSoft,
    onPrimaryContainer = ForestGreenDark,
    secondary = FreshGreen,
    onSecondary = PureWhite,
    secondaryContainer = CreamSurfaceVariant,
    onSecondaryContainer = DarkText,
    tertiary = WarningOrange,
    onTertiary = PureWhite,
    background = CreamBackground,
    onBackground = DarkText,
    surface = PureWhite,
    onSurface = DarkText,
    surfaceVariant = LightGrey,
    onSurfaceVariant = MutedText,
    outline = SubtleBorder,
    error = UrgentRed,
    onError = PureWhite,
    errorContainer = UrgentRedSoft,
    onErrorContainer = UrgentRed
)

private val FoodBridgeDarkColorScheme = darkColorScheme(
    primary = FreshGreen,
    onPrimary = PureWhite,
    primaryContainer = ForestGreenDark,
    onPrimaryContainer = FreshGreenSoft,
    secondary = ForestGreen,
    onSecondary = PureWhite,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = WarningOrange,
    onTertiary = PureWhite,
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    error = UrgentRed,
    onError = PureWhite,
    errorContainer = UrgentRed.copy(alpha = 0.22f),
    onErrorContainer = UrgentRedSoft
)

val FoodBridgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FoodBridgeTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) FoodBridgeDarkColorScheme else FoodBridgeLightColorScheme,
        typography = FoodBridgeTypography,
        shapes = FoodBridgeShapes,
        content = content
    )
}
