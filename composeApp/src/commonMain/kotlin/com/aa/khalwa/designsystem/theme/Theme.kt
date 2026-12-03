package com.aa.khalwa.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

@Immutable
class KhalwaColors(
    val bg: Color,
    val surface: Color,
    val surfaceSunken: Color,
    val ink: Color,
    val inkMuted: Color,
    val line: Color,
    val brand: Color,
    val onBrand: Color,
    val brandDeep: Color,
    val onDeep: Color,
    val gold: Color,
    val onGold: Color,
    val goldInk: Color,
    val goldWash: Color,
    val growth: Color,
    val alert: Color,
)

val LightKhalwaColors = KhalwaColors(
    bg = BgLight,
    surface = SurfaceLight,
    surfaceSunken = SurfaceSunkenLight,
    ink = InkLight,
    inkMuted = InkMutedLight,
    line = LineLight,
    brand = BrandLight,
    onBrand = OnBrandLight,
    brandDeep = BrandDeepLight,
    onDeep = OnDeepLight,
    gold = GoldLight,
    onGold = OnGoldLight,
    goldInk = GoldInkLight,
    goldWash = GoldWashLight,
    growth = GrowthLight,
    alert = AlertLight,
)

val DarkKhalwaColors = KhalwaColors(
    bg = BgDark,
    surface = SurfaceDark,
    surfaceSunken = SurfaceSunkenDark,
    ink = InkDark,
    inkMuted = InkMutedDark,
    line = LineDark,
    brand = BrandDark,
    onBrand = OnBrandDark,
    brandDeep = BrandDeepDark,
    onDeep = OnDeepDark,
    gold = GoldDark,
    onGold = OnGoldDark,
    goldInk = GoldInkDark,
    goldWash = GoldWashDark,
    growth = GrowthDark,
    alert = AlertDark,
)

object Spacing {
    val s1: Dp = 4.dp
    val s2: Dp = 8.dp
    val s3: Dp = 12.dp
    val s4: Dp = 16.dp
    val s5: Dp = 24.dp
    val s6: Dp = 32.dp
}

object Radius {
    val sm = RoundedCornerShape(14.dp)
    val md = RoundedCornerShape(22.dp)
    val lg = RoundedCornerShape(30.dp)
    val pill = RoundedCornerShape(999.dp)
}

val LocalKhalwaColors = staticCompositionLocalOf { LightKhalwaColors }
val LocalKhalwaTypography = staticCompositionLocalOf { KhalwaTypography() }

object KhalwaTheme {
    val colors: KhalwaColors @Composable @ReadOnlyComposable get() = LocalKhalwaColors.current
    val typography: KhalwaTypography @Composable @ReadOnlyComposable get() = LocalKhalwaTypography.current
}

@Composable
fun KhalwaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkKhalwaColors else LightKhalwaColors
    val typography = KhalwaTypography(
        ui = cairoFamily(),
        scripture = amiriFamily(),
    )
    // RTL first: Arabic app.
    CompositionLocalProvider(
        LocalKhalwaColors provides colors,
        LocalKhalwaTypography provides typography,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        content()
    }
}
