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
    primary = CyanNeon,
    onPrimary = Color(0xFF00363F),
    primaryContainer = CyanDark,
    onPrimaryContainer = Color(0xFFE0F7FA),
    secondary = PurpleNeon,
    onSecondary = Color(0xFF2E0854),
    secondaryContainer = PurpleDark,
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = AmberWarning,
    onTertiary = Color(0xFF452B00),
    background = DarkBg,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = DarkSurfaceBorder,
    error = RoseError,
    onError = Color.White
)

private val LightColorScheme = DarkColorScheme // Video coder looks best in dark studio mode

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to dark pro studio theme
    dynamicColor: Boolean = false, // Keep branded cinema studio color scheme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> DarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
