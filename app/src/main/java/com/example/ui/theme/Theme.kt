package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Ink,
    secondary = InkPrimaryActive,
    tertiary = GradientMint,
    background = SurfaceDark,
    surface = SurfaceDarkElevated,
    surfaceVariant = SurfaceDark,
    onPrimary = OnPrimary,
    onSecondary = OnPrimary,
    onTertiary = SurfaceDark,
    onBackground = OnDark,
    onSurface = OnDark,
    outline = HairlineStrong
)

private val LightColorScheme = lightColorScheme(
    primary = Ink,
    secondary = InkPrimaryActive,
    tertiary = GradientMint,
    background = Canvas,
    surface = SurfaceCard,
    surfaceVariant = CanvasSoft,
    onPrimary = OnPrimary,
    onSecondary = OnPrimary,
    onTertiary = Ink,
    onBackground = TextBody,
    onSurface = TextBodyStrong,
    outline = Hairline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // The design specifies no dark-canvas dev-tools atmosphere, but we provide
    // the dark theme using SurfaceDark for featured sections or system compliance.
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
