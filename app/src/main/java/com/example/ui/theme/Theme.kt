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
    primary = OceanTealLight,
    onPrimary = OnOceanTealContainer,
    primaryContainer = OceanTealPrimary,
    onPrimaryContainer = OceanTealContainer,
    secondary = SageMintLight,
    onSecondary = OnSageMintContainer,
    secondaryContainer = SageMintSecondary,
    onSecondaryContainer = SageMintContainer,
    tertiary = WarmAmberLight,
    onTertiary = OnWarmAmberContainer,
    tertiaryContainer = WarmAmberTertiary,
    onTertiaryContainer = WarmAmberContainer,
    background = MidnightBackground,
    onBackground = OnMidnightSurface,
    surface = MidnightSurface,
    onSurface = OnMidnightSurface,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = OnMidnightSurfaceVariant,
    outline = MidnightOutline,
    error = SoftCoralContainer,
    onError = SoftCoralError
)

private val LightColorScheme = lightColorScheme(
    primary = OceanTealPrimary,
    onPrimary = Color.White,
    primaryContainer = OceanTealContainer,
    onPrimaryContainer = OnOceanTealContainer,
    secondary = SageMintSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageMintContainer,
    onSecondaryContainer = OnSageMintContainer,
    tertiary = WarmAmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberContainer,
    onTertiaryContainer = OnWarmAmberContainer,
    background = CalmCreamBackground,
    onBackground = OnCalmSurface,
    surface = CalmSurface,
    onSurface = OnCalmSurface,
    surfaceVariant = CalmSurfaceVariant,
    onSurfaceVariant = OnCalmSurfaceVariant,
    outline = CalmOutline,
    error = SoftCoralError,
    onError = Color.White
)

@Composable
fun PrioSpaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
