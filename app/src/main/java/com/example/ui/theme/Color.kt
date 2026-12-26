package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalSolarDarkTheme = staticCompositionLocalOf { false }

// Static brand accents (vibrant in both light and dark modes)
val SolarEmerald = Color(0xFF10B981)
val SolarEmeraldGlow = Color(0xFF34D399)
val BatteryBlue = Color(0xFF2563EB)
val BatteryBlueLight = Color(0xFF3B82F6)
val ConsumptionAmber = Color(0xFFF59E0B)
val AlertCoral = Color(0xFFEF4444)

// Static Light palette values
val LightPureWhite = Color(0xFFFFFFFF)
val LightIceBackground = Color(0xFFF4F7FA)
val LightSoftFieldBg = Color(0xFFF1F5F9)
val LightHairlineBorder = Color(0xFFE6ECF2)
val LightInkPrimary = Color(0xFF111827)
val LightInkSecondary = Color(0xFF6B7280)
val LightInkTertiary = Color(0xFF9CA3AF)
val LightIconNeutral = Color(0xFF475569)
val LightSkyHeaderTop = Color(0xFFDDEEFB)
val LightSkyHeaderMid = Color(0xFFEAF3FA)
val LightSolarEmeraldDark = Color(0xFF059669)
val LightSolarEmeraldSoft = Color(0xFFE6F9F2)
val LightBatteryBlueSoft = Color(0xFFEAF2FF)
val LightConsumptionAmberDark = Color(0xFFD97706)
val LightConsumptionAmberSoft = Color(0xFFFEF5E4)
val LightAlertCoralSoft = Color(0xFFFDECEC)

// Static Dark palette values
val DarkSurface = Color(0xFF0B1220)
val DarkCard = Color(0xFF162032)
val DarkFieldBg = Color(0xFF1E293B)
val DarkBorder = Color(0xFF2B3A4F)
val DarkInkPrimary = Color(0xFFF1F5F9)
val DarkInkSecondary = Color(0xFF94A3B8)
val DarkInkTertiary = Color(0xFF64748B)
val DarkIconNeutral = Color(0xFFCBD5E1)
val DarkSkyHeaderTop = Color(0xFF0F2740)
val DarkSkyHeaderMid = Color(0xFF102033)
val DarkSolarEmeraldSoft = Color(0xFF0F3329)
val DarkBatteryBlueSoft = Color(0xFF132A4F)
val DarkConsumptionAmberBright = Color(0xFFFBBF24)
val DarkConsumptionAmberSoft = Color(0xFF3B2A0F)
val DarkAlertCoralSoft = Color(0xFF3E1A1F)

// Theme-aware semantic tokens used across all screens
val PureWhite: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkCard else LightPureWhite

val IceBackground: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkSurface else LightIceBackground

val SoftFieldBg: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkFieldBg else LightSoftFieldBg

val HairlineBorder: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkBorder else LightHairlineBorder

val InkPrimary: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkInkPrimary else LightInkPrimary

val InkSecondary: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkInkSecondary else LightInkSecondary

val InkTertiary: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkInkTertiary else LightInkTertiary

val IconNeutral: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkIconNeutral else LightIconNeutral

val SkyHeaderTop: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkSkyHeaderTop else LightSkyHeaderTop

val SkyHeaderMid: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkSkyHeaderMid else LightSkyHeaderMid

val SolarEmeraldDark: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) SolarEmeraldGlow else LightSolarEmeraldDark

val SolarEmeraldSoft: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkSolarEmeraldSoft else LightSolarEmeraldSoft

val BatteryBlueSoft: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkBatteryBlueSoft else LightBatteryBlueSoft

val ConsumptionAmberDark: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkConsumptionAmberBright else LightConsumptionAmberDark

val ConsumptionAmberSoft: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkConsumptionAmberSoft else LightConsumptionAmberSoft

val AlertCoralSoft: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalSolarDarkTheme.current) DarkAlertCoralSoft else LightAlertCoralSoft
