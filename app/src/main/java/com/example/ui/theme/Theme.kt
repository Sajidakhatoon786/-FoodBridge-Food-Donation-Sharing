package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FoodBridgeColorScheme = lightColorScheme(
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
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = MutedText,
    outline = SubtleBorder,
    error = UrgentRed,
    onError = PureWhite,
    errorContainer = UrgentRedSoft,
    onErrorContainer = UrgentRed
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
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FoodBridgeColorScheme,
        typography = FoodBridgeTypography,
        shapes = FoodBridgeShapes,
        content = content
    )
}
