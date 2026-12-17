package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = TechBlue,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF004E5B),
    onPrimaryContainer = Color(0xFFB2F5FF),
    secondary = TechGreen,
    onSecondary = Color(0xFF002209),
    secondaryContainer = Color(0xFF00531E),
    onSecondaryContainer = Color(0xFFB1FFCD),
    tertiary = TechOrange,
    background = SlateDarkBackground,
    surface = SlateDarkSurface,
    onBackground = SlateDarkOnSurface,
    onSurface = SlateDarkOnSurface,
    surfaceVariant = SlateDarkCard,
    onSurfaceVariant = SlateDarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF006978),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2F4FF),
    onPrimaryContainer = Color(0xFF002026),
    secondary = Color(0xFF006E2B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2FFCD),
    onSecondaryContainer = Color(0xFF002209),
    tertiary = TechOrange,
    background = Color(0xFFFAFDFE),
    surface = Color(0xFFFAFDFE),
    onBackground = Color(0xFF191C1D),
    onSurface = Color(0xFF191C1D),
    surfaceVariant = Color(0xFFE0E3E5),
    onSurfaceVariant = Color(0xFF40484A)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Allow forcing dark theme for beautiful telemetry atmosphere, defaults to darkTheme value
    forceDark: Boolean = darkTheme,
    dynamicColor: Boolean = false, // Set false to prioritize our handcrafted premium tech branding
    content: @Composable () -> Unit,
) {
    val colorScheme = if (forceDark) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
