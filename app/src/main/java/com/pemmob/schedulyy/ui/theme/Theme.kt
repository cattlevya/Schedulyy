package com.pemmob.schedulyy.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class ExtendedColors(
    val ink: Color,
    val textSecondary: Color,
    val tintCobalt: Color,
    val btnPeriwinkle: Color,
    val danger: Color,
    val pastelPink: Color,
    val pastelButter: Color,
    val pastelMint: Color,
    val pastelSky: Color,
    val pastelLilac: Color,
    val pastelLime: Color,
    val ipodBevel: Color,
    val ipodWheel: Color,
    val slateBlue: Color = SlateBlue,
    val slateBlueDeep: Color = SlateBlueDeep,
    val skyPowder: Color = SkyPowder,
    val skyWash: Color = SkyWash,
    val skyBorder: Color = SkyBorder,
    val paperMuted: Color = PaperMuted,
    val borderWarm: Color = BorderWarm,
    val alertRoseBg: Color = AlertRoseBg,
    val alertRoseCard: Color = AlertRoseCard,
    val alertRoseBorder: Color = AlertRoseBorder
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        ink = InkLight,
        textSecondary = TextSecondaryLight,
        tintCobalt = TintCobaltLight,
        btnPeriwinkle = BtnPeriwinkleLight,
        danger = DangerLight,
        pastelPink = PastelPinkLight,
        pastelButter = PastelButterLight,
        pastelMint = PastelMintLight,
        pastelSky = PastelSkyLight,
        pastelLilac = PastelLilacLight,
        pastelLime = PastelLimeLight,
        ipodBevel = IpodBevelLight,
        ipodWheel = IpodWheelLight
    )
}

private val LightColorScheme = lightColorScheme(
    primary = SlateBlueDeep,
    onPrimary = Color.White,
    primaryContainer = SkyWash,
    onPrimaryContainer = InkCharcoal,
    secondary = SlateBlue,
    onSecondary = Color.White,
    background = PaperCream,
    onBackground = InkCharcoal,
    surface = SurfaceWarm,
    onSurface = InkCharcoal,
    surfaceVariant = PaperMuted,
    onSurfaceVariant = InkSecondary,
    outline = SlateBlueDeep,
    outlineVariant = BorderWarm,
    error = AlertRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyPowder,
    onPrimary = InkCharcoal,
    primaryContainer = BtnPeriwinkleDark,
    onPrimaryContainer = InkDark,
    secondary = InkDark,
    onSecondary = InkCharcoal,
    background = BgGroupedDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceRaisedDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderWarm,
    outlineVariant = Color(0xFF383C42),
    error = DangerDark,
    onError = InkCharcoal
)

@Composable
fun SchedulyyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            ink = InkDark,
            textSecondary = TextSecondaryDark,
            tintCobalt = TintCobaltDark,
            btnPeriwinkle = BtnPeriwinkleDark,
            danger = DangerDark,
            pastelPink = PastelPinkDark,
            pastelButter = PastelButterDark,
            pastelMint = PastelMintDark,
            pastelSky = PastelSkyDark,
            pastelLilac = PastelLilacDark,
            pastelLime = PastelLimeDark,
            ipodBevel = IpodBevelDark,
            ipodWheel = IpodWheelDark,
            slateBlue = SkyPowder,
            slateBlueDeep = SkyPowder,
            skyPowder = BtnPeriwinkleDark,
            skyWash = Color(0xFF1F3142),
            skyBorder = Color(0xFF395670),
            paperMuted = SurfaceRaisedDark,
            borderWarm = Color(0xFF3E4248),
            alertRoseBg = PastelPinkDark,
            alertRoseCard = Color(0xFF2D1C1C),
            alertRoseBorder = Color(0xFF6B3636)
        )
    } else {
        ExtendedColors(
            ink = InkLight,
            textSecondary = TextSecondaryLight,
            tintCobalt = TintCobaltLight,
            btnPeriwinkle = BtnPeriwinkleLight,
            danger = DangerLight,
            pastelPink = PastelPinkLight,
            pastelButter = PastelButterLight,
            pastelMint = PastelMintLight,
            pastelSky = PastelSkyLight,
            pastelLilac = PastelLilacLight,
            pastelLime = PastelLimeLight,
            ipodBevel = IpodBevelLight,
            ipodWheel = IpodWheelLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

object SchedulyyTheme {
    val extendedColors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}
