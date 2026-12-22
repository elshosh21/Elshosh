package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class YaqeenThemeColors(
    val border: Color,
    val subText: Color,
    val goldAccent: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val switchOnTrack: Color = YaqeenSwitchOnEmerald,
    val switchOffTrack: Color,
    val switchOffBorder: Color,
    val isDark: Boolean
)

val LocalYaqeenColors = staticCompositionLocalOf {
    YaqeenThemeColors(
        border = EmeraldLightBorder,
        subText = EmeraldLightSubText,
        goldAccent = YaqeenGold,
        heroStart = Color(0xFF064E3B),
        heroEnd = Color(0xFF0F766E),
        switchOffTrack = YaqeenSwitchOffLightTrack,
        switchOffBorder = YaqeenSwitchOffLightBorder,
        isDark = false
    )
}

enum class YaqeenThemeId(val key: String, val arabicName: String, val storePrice: Int, val previewColor: Color) {
    EMERALD("emerald", "الزمرد النبوي", 0, Color(0xFF065F46)),
    ROYAL_GOLD("royal_gold", "الذهب المكي", 1100, Color(0xFFB58A1B)),
    MAKKAH_SAND("makkah_sand", "نور الحرمين", 1200, Color(0xFF8D5524)),
    QUDS_TEAL("quds_teal", "أقصى الفيروز", 1350, Color(0xFF0F766E)),
    MADINAH_OLIVE("madinah_olive", "زيتون المدينة", 1450, Color(0xFF4D6B2A)),
    DAMASCUS_NIGHT("damascus_night", "الليل الدمشقي", 1600, Color(0xFF1E3A8A));

    companion object {
        fun fromKey(key: String?): YaqeenThemeId =
            entries.firstOrNull { it.key == key } ?: EMERALD
    }
}

private fun schemeAndExtras(themeId: YaqeenThemeId, dark: Boolean): Pair<ColorScheme, YaqeenThemeColors> {
    return when (themeId) {
        YaqeenThemeId.EMERALD -> if (!dark) {
            lightColorScheme(
                primary = EmeraldPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD1FAE5),
                onPrimaryContainer = Color(0xFF064E3B),
                secondary = YaqeenGold,
                onSecondary = Color(0xFF1B1404),
                background = EmeraldLightBg,
                onBackground = EmeraldLightText,
                surface = EmeraldLightSurface,
                onSurface = EmeraldLightText,
                surfaceVariant = EmeraldLightSurfaceVar,
                onSurfaceVariant = EmeraldLightSubText,
                outline = EmeraldLightBorder
            ) to YaqeenThemeColors(
                border = EmeraldLightBorder, subText = EmeraldLightSubText,
                goldAccent = YaqeenGold, heroStart = Color(0xFF054A38), heroEnd = Color(0xFF0C7458),
                switchOffTrack = YaqeenSwitchOffLightTrack, switchOffBorder = YaqeenSwitchOffLightBorder,
                isDark = false
            )
        } else {
            darkColorScheme(
                primary = EmeraldPrimaryBright,
                onPrimary = Color(0xFF032318),
                primaryContainer = Color(0xFF0D3A2C),
                onPrimaryContainer = Color(0xFFA7F3D0),
                secondary = YaqeenGoldSoft,
                onSecondary = Color(0xFF1D1603),
                background = EmeraldDarkBg,
                onBackground = EmeraldDarkText,
                surface = EmeraldDarkSurface,
                onSurface = EmeraldDarkText,
                surfaceVariant = EmeraldDarkSurfaceVar,
                onSurfaceVariant = EmeraldDarkSubText,
                outline = EmeraldDarkBorder
            ) to YaqeenThemeColors(
                border = EmeraldDarkBorder, subText = EmeraldDarkSubText,
                goldAccent = YaqeenGoldSoft, heroStart = Color(0xFF063A2C), heroEnd = Color(0xFF0D5944),
                switchOffTrack = YaqeenSwitchOffDarkTrack, switchOffBorder = YaqeenSwitchOffDarkBorder,
                isDark = true
            )
        }

        YaqeenThemeId.ROYAL_GOLD -> if (!dark) {
            lightColorScheme(
                primary = RoyalGoldPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFAF0D1),
                onPrimaryContainer = Color(0xFF3E2E05),
                secondary = EmeraldPrimary,
                onSecondary = Color.White,
                background = RoyalGoldLightBg,
                onBackground = RoyalGoldLightText,
                surface = RoyalGoldLightSurface,
                onSurface = RoyalGoldLightText,
                surfaceVariant = RoyalGoldLightSurfaceVar,
                onSurfaceVariant = RoyalGoldLightSubText,
                outline = RoyalGoldLightBorder
            ) to YaqeenThemeColors(
                border = RoyalGoldLightBorder, subText = RoyalGoldLightSubText,
                goldAccent = RoyalGoldAccent, heroStart = Color(0xFF5A4209), heroEnd = Color(0xFF9C7516),
                switchOffTrack = YaqeenSwitchOffLightTrack, switchOffBorder = YaqeenSwitchOffLightBorder,
                isDark = false
            )
        } else {
            darkColorScheme(
                primary = RoyalGoldAccent,
                onPrimary = Color(0xFF211702),
                primaryContainer = Color(0xFF3B2C0A),
                onPrimaryContainer = Color(0xFFF6E3A6),
                secondary = EmeraldPrimaryBright,
                onSecondary = Color(0xFF032318),
                background = RoyalGoldDarkBg,
                onBackground = RoyalGoldDarkText,
                surface = RoyalGoldDarkSurface,
                onSurface = RoyalGoldDarkText,
                surfaceVariant = RoyalGoldDarkSurfaceVar,
                onSurfaceVariant = RoyalGoldDarkSubText,
                outline = RoyalGoldDarkBorder
            ) to YaqeenThemeColors(
                border = RoyalGoldDarkBorder, subText = RoyalGoldDarkSubText,
                goldAccent = RoyalGoldAccent, heroStart = Color(0xFF423007), heroEnd = Color(0xFF7D5D10),
                switchOffTrack = YaqeenSwitchOffDarkTrack, switchOffBorder = YaqeenSwitchOffDarkBorder,
                isDark = true
            )
        }

        YaqeenThemeId.MAKKAH_SAND -> if (!dark) {
            lightColorScheme(
                primary = MakkahSandPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFF5E5D5),
                onPrimaryContainer = Color(0xFF43260D),
                secondary = YaqeenGold,
                onSecondary = Color(0xFF1A1303),
                background = MakkahSandLightBg,
                onBackground = MakkahSandLightText,
                surface = MakkahSandLightSurface,
                onSurface = MakkahSandLightText,
                surfaceVariant = MakkahSandLightSurfaceVar,
                onSurfaceVariant = MakkahSandLightSubText,
                outline = MakkahSandLightBorder
            ) to YaqeenThemeColors(
                border = MakkahSandLightBorder, subText = MakkahSandLightSubText,
                goldAccent = MakkahSandAccent, heroStart = Color(0xFF6B3F18), heroEnd = Color(0xFFA26733),
                switchOffTrack = YaqeenSwitchOffLightTrack, switchOffBorder = YaqeenSwitchOffLightBorder,
                isDark = false
            )
        } else {
            darkColorScheme(
                primary = MakkahSandAccent,
                onPrimary = Color(0xFF231305),
                primaryContainer = Color(0xFF3E2613),
                onPrimaryContainer = Color(0xFFF0D0B1),
                secondary = YaqeenGoldSoft,
                onSecondary = Color(0xFF1E1502),
                background = MakkahSandDarkBg,
                onBackground = MakkahSandDarkText,
                surface = MakkahSandDarkSurface,
                onSurface = MakkahSandDarkText,
                surfaceVariant = MakkahSandDarkSurfaceVar,
                onSurfaceVariant = MakkahSandDarkSubText,
                outline = MakkahSandDarkBorder
            ) to YaqeenThemeColors(
                border = MakkahSandDarkBorder, subText = MakkahSandDarkSubText,
                goldAccent = MakkahSandAccent, heroStart = Color(0xFF4E2E12), heroEnd = Color(0xFF815026),
                switchOffTrack = YaqeenSwitchOffDarkTrack, switchOffBorder = YaqeenSwitchOffDarkBorder,
                isDark = true
            )
        }

        YaqeenThemeId.QUDS_TEAL -> if (!dark) {
            lightColorScheme(
                primary = QudsTealPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFCCFBF1),
                onPrimaryContainer = Color(0xFF115E59),
                secondary = YaqeenGold,
                onSecondary = Color(0xFF1C1403),
                background = QudsTealLightBg,
                onBackground = QudsTealLightText,
                surface = QudsTealLightSurface,
                onSurface = QudsTealLightText,
                surfaceVariant = QudsTealLightSurfaceVar,
                onSurfaceVariant = QudsTealLightSubText,
                outline = QudsTealLightBorder
            ) to YaqeenThemeColors(
                border = QudsTealLightBorder, subText = QudsTealLightSubText,
                goldAccent = YaqeenGold, heroStart = Color(0xFF0A4D48), heroEnd = Color(0xFF0F7D75),
                switchOffTrack = YaqeenSwitchOffLightTrack, switchOffBorder = YaqeenSwitchOffLightBorder,
                isDark = false
            )
        } else {
            darkColorScheme(
                primary = QudsTealAccent,
                onPrimary = Color(0xFF042220),
                primaryContainer = Color(0xFF123B39),
                onPrimaryContainer = Color(0xFF99F6E4),
                secondary = YaqeenGoldSoft,
                onSecondary = Color(0xFF1D1502),
                background = QudsTealDarkBg,
                onBackground = QudsTealDarkText,
                surface = QudsTealDarkSurface,
                onSurface = QudsTealDarkText,
                surfaceVariant = QudsTealDarkSurfaceVar,
                onSurfaceVariant = QudsTealDarkSubText,
                outline = QudsTealDarkBorder
            ) to YaqeenThemeColors(
                border = QudsTealDarkBorder, subText = QudsTealDarkSubText,
                goldAccent = YaqeenGoldSoft, heroStart = Color(0xFF093A37), heroEnd = Color(0xFF0E615C),
                switchOffTrack = YaqeenSwitchOffDarkTrack, switchOffBorder = YaqeenSwitchOffDarkBorder,
                isDark = true
            )
        }

        YaqeenThemeId.MADINAH_OLIVE -> if (!dark) {
            lightColorScheme(
                primary = MadinahOlivePrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE6F0D5),
                onPrimaryContainer = Color(0xFF283A12),
                secondary = YaqeenGold,
                onSecondary = Color(0xFF1B1403),
                background = MadinahOliveLightBg,
                onBackground = MadinahOliveLightText,
                surface = MadinahOliveLightSurface,
                onSurface = MadinahOliveLightText,
                surfaceVariant = MadinahOliveLightSurfaceVar,
                onSurfaceVariant = MadinahOliveLightSubText,
                outline = MadinahOliveLightBorder
            ) to YaqeenThemeColors(
                border = MadinahOliveLightBorder, subText = MadinahOliveLightSubText,
                goldAccent = YaqeenGold, heroStart = Color(0xFF354C1A), heroEnd = Color(0xFF5D7F32),
                switchOffTrack = YaqeenSwitchOffLightTrack, switchOffBorder = YaqeenSwitchOffLightBorder,
                isDark = false
            )
        } else {
            darkColorScheme(
                primary = MadinahOliveAccent,
                onPrimary = Color(0xFF162107),
                primaryContainer = Color(0xFF293818),
                onPrimaryContainer = Color(0xFFD9EDB9),
                secondary = YaqeenGoldSoft,
                onSecondary = Color(0xFF1B1403),
                background = MadinahOliveDarkBg,
                onBackground = MadinahOliveDarkText,
                surface = MadinahOliveDarkSurface,
                onSurface = MadinahOliveDarkText,
                surfaceVariant = MadinahOliveDarkSurfaceVar,
                onSurfaceVariant = MadinahOliveDarkSubText,
                outline = MadinahOliveDarkBorder
            ) to YaqeenThemeColors(
                border = MadinahOliveDarkBorder, subText = MadinahOliveDarkSubText,
                goldAccent = YaqeenGoldSoft, heroStart = Color(0xFF243512), heroEnd = Color(0xFF425D23),
                switchOffTrack = YaqeenSwitchOffDarkTrack, switchOffBorder = YaqeenSwitchOffDarkBorder,
                isDark = true
            )
        }

        YaqeenThemeId.DAMASCUS_NIGHT -> if (!dark) {
            lightColorScheme(
                primary = DamascusNightPrimary,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF172554),
                secondary = YaqeenGold,
                onSecondary = Color(0xFF1A1403),
                background = DamascusNightLightBg,
                onBackground = DamascusNightLightText,
                surface = DamascusNightLightSurface,
                onSurface = DamascusNightLightText,
                surfaceVariant = DamascusNightLightSurfaceVar,
                onSurfaceVariant = DamascusNightLightSubText,
                outline = DamascusNightLightBorder
            ) to YaqeenThemeColors(
                border = DamascusNightLightBorder, subText = DamascusNightLightSubText,
                goldAccent = YaqeenGold, heroStart = Color(0xFF13255E), heroEnd = Color(0xFF24439B),
                switchOffTrack = YaqeenSwitchOffLightTrack, switchOffBorder = YaqeenSwitchOffLightBorder,
                isDark = false
            )
        } else {
            darkColorScheme(
                primary = DamascusNightAccent,
                onPrimary = Color(0xFF0A1938),
                primaryContainer = Color(0xFF182A52),
                onPrimaryContainer = Color(0xFFBFDBFE),
                secondary = YaqeenGoldSoft,
                onSecondary = Color(0xFF1D1502),
                background = DamascusNightDarkBg,
                onBackground = DamascusNightDarkText,
                surface = DamascusNightDarkSurface,
                onSurface = DamascusNightDarkText,
                surfaceVariant = DamascusNightDarkSurfaceVar,
                onSurfaceVariant = DamascusNightDarkSubText,
                outline = DamascusNightDarkBorder
            ) to YaqeenThemeColors(
                border = DamascusNightDarkBorder, subText = DamascusNightDarkSubText,
                goldAccent = YaqeenGoldSoft, heroStart = Color(0xFF0E1B42), heroEnd = Color(0xFF1C3578),
                switchOffTrack = YaqeenSwitchOffDarkTrack, switchOffBorder = YaqeenSwitchOffDarkBorder,
                isDark = true
            )
        }
    }
}

val YaqeenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YaqeenTheme(
    themeId: YaqeenThemeId = YaqeenThemeId.EMERALD,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val (colorScheme, extras) = schemeAndExtras(themeId, darkTheme)
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalYaqeenColors provides extras
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = YaqeenTypography,
            shapes = YaqeenShapes,
            content = content
        )
    }
}
