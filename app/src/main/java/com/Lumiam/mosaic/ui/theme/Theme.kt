package com.Lumiam.mosaic.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = MosaicPrimaryLight,
    onPrimary = MosaicOnPrimaryLight,
    secondary = MosaicSecondaryLight,
    tertiary = MosaicTertiaryLight,
)

private val DarkColors = darkColorScheme(
    primary = MosaicPrimaryDark,
    onPrimary = MosaicOnPrimaryDark,
    secondary = MosaicSecondaryDark,
    tertiary = MosaicTertiaryDark,
)

@Composable
fun MosaicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MosaicTypography,
        content = content,
    )
}
