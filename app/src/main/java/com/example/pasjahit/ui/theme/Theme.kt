package com.example.pasjahit.ui.theme

import android.app.Activity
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
    primary = MutedBrass,
    onPrimary = PureWhite,
    secondary = MutedBrass,
    background = DeepEspresso,
    surface = Color(0xFF38322D),
    onBackground = WarmIvory,
    onSurface = WarmIvory,
    surfaceVariant = Color(0xFF453D37)
)

private val LightColorScheme = lightColorScheme(
    primary = DeepEspresso,
    onPrimary = PureWhite,
    secondary = MutedBrass,
    onSecondary = PureWhite,
    tertiary = MutedBrass,
    background = WarmIvory,
    onBackground = DeepEspresso,
    surface = PureWhite,
    onSurface = DeepEspresso,
    surfaceVariant = WarmSurfaceVariant,
    outline = WarmGrayBorder
)

@Composable
fun PasJahitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamicColor false by default to preserve the signature Warm Atelier boutique look
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
