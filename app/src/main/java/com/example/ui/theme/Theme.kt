package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LaxmiDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = RoyalDeep,
    primaryContainer = RoyalBlueBright,
    onPrimaryContainer = PureWhite,
    secondary = WhatsAppGreen,
    onSecondary = RoyalDeep,
    secondaryContainer = RoyalBlueMid,
    onSecondaryContainer = GoldPrimary,
    tertiary = BrandRed,
    onTertiary = PureWhite,
    background = RoyalDeep,
    onBackground = TextPrimary,
    surface = RoyalNavy,
    onSurface = TextPrimary,
    surfaceVariant = RoyalBlueMid,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = ErrorRed,
    onError = PureWhite,
)

@Composable
fun LaxmiMobileShopTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LaxmiDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
