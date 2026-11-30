package com.nutrisnap.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTerracotta,
    onPrimary = OnPrimaryTerracotta,
    primaryContainer = PrimaryTerracottaContainer,
    onPrimaryContainer = OnPrimaryTerracottaContainer,
    secondary = SecondarySage,
    onSecondary = OnSecondarySage,
    secondaryContainer = SecondarySageContainer,
    onSecondaryContainer = OnSecondarySageContainer,
    tertiary = TertiaryHoney,
    onTertiary = OnTertiaryHoney,
    tertiaryContainer = TertiaryHoneyContainer,
    onTertiaryContainer = OnTertiaryHoneyContainer,
    background = BackgroundCream,
    onBackground = OnBackgroundPlum,
    surface = SurfaceWarm,
    onSurface = OnSurfacePlum,
    surfaceVariant = SurfaceVariantWarm,
    onSurfaceVariant = OnSurfaceVariantMuted,
    outline = OutlineSoft,
    outlineVariant = OutlineVariantSoft,
    error = ErrorRose,
    onError = OnErrorRose,
    errorContainer = ErrorContainerRose,
    onErrorContainer = OnErrorContainerRose
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryTerracottaContainer,
    onPrimary = OnPrimaryTerracottaContainer,
    primaryContainer = PrimaryTerracotta,
    onPrimaryContainer = OnPrimaryTerracottaContainer,
    secondary = SecondarySageContainer,
    onSecondary = OnSecondarySageContainer,
    tertiary = TertiaryHoneyContainer,
    onTertiary = OnTertiaryHoneyContainer,
    background = Color(0xFF1C1517),
    onBackground = Color(0xFFF7EFEA),
    surface = Color(0xFF261D20),
    onSurface = Color(0xFFF7EFEA),
    surfaceVariant = Color(0xFF33272B),
    onSurfaceVariant = Color(0xFFD6C8C5),
    outline = Color(0xFF4A3B40),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun NutriSnapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
