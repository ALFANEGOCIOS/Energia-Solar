package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SolarLightColorScheme = lightColorScheme(
    primary = SolarEmerald,
    onPrimary = Color.White,
    primaryContainer = LightSolarEmeraldSoft,
    onPrimaryContainer = LightSolarEmeraldDark,
    secondary = BatteryBlue,
    onSecondary = Color.White,
    secondaryContainer = LightBatteryBlueSoft,
    onSecondaryContainer = BatteryBlue,
    tertiary = ConsumptionAmber,
    onTertiary = Color.White,
    tertiaryContainer = LightConsumptionAmberSoft,
    onTertiaryContainer = LightConsumptionAmberDark,
    background = LightIceBackground,
    onBackground = LightInkPrimary,
    surface = LightPureWhite,
    onSurface = LightInkPrimary,
    surfaceVariant = LightSoftFieldBg,
    onSurfaceVariant = LightInkSecondary,
    outline = LightHairlineBorder,
    outlineVariant = LightHairlineBorder,
    error = AlertCoral,
    onError = Color.White,
    errorContainer = LightAlertCoralSoft,
    onErrorContainer = AlertCoral
)

private val SolarDarkColorScheme = darkColorScheme(
    primary = SolarEmerald,
    onPrimary = Color.White,
    primaryContainer = DarkSolarEmeraldSoft,
    onPrimaryContainer = SolarEmeraldGlow,
    secondary = BatteryBlueLight,
    onSecondary = Color.White,
    secondaryContainer = DarkBatteryBlueSoft,
    onSecondaryContainer = Color(0xFF93C5FD),
    tertiary = ConsumptionAmber,
    onTertiary = Color(0xFF1F1600),
    tertiaryContainer = DarkConsumptionAmberSoft,
    onTertiaryContainer = DarkConsumptionAmberBright,
    background = DarkSurface,
    onBackground = DarkInkPrimary,
    surface = DarkCard,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkFieldBg,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = AlertCoral,
    onError = Color.White,
    errorContainer = DarkAlertCoralSoft,
    onErrorContainer = Color(0xFFFCA5A5)
)

val SolarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun EnergiaSolarCubaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalSolarDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) SolarDarkColorScheme else SolarLightColorScheme,
            typography = SolarTypography,
            shapes = SolarShapes,
            content = content
        )
    }
}
