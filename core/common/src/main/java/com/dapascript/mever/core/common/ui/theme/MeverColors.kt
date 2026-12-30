package com.dapascript.mever.core.common.ui.theme

import androidx.compose.ui.graphics.Color
import com.dapascript.mever.core.common.ui.theme.ThemePalette.CLASSIC
import com.dapascript.mever.core.common.ui.theme.ThemePalette.Doodle

// Neutrals
val MeverWhite = Color(0xFFFFFFFF)
val MeverBlack = Color(0xFF171717)
val MeverTransparent = Color(0x00000000)
val MeverDark = Color(0xFF1C1C1C)
val MeverDarkGray = Color(0xFF2C2F34)
val MeverGray = Color(0xFF8F9095)
val MeverMutedGray = Color(0xFFA8ABB2)
val MeverLightGray = Color(0xFFDCE0E6)

// Colorfuls
val MeverPurple = Color(0xFF667AF9)
val MeverSoftPurple = Color(0xFF93A3FF)
val MeverDarkPurpleSurface = Color(0xFF353B54)
val MeverDarkSoftPurple = Color(0xFF282C3D)
val MeverViolet = Color(0xFFE0E4FF)
val MeverLightPurple = Color(0xFFF0F2FE)
val MeverLightSoftPurple = Color(0xFFF4F5FF)
val MeverRed = Color(0xFFFF0000)
val MeverSoftRed = Color(0xFFFF6B6B)
val MeverDarkRedSurface = Color(0xFF3F2B2E)
val MeverLightOrange = Color(0xFFFFF8E7)
val MeverYellow = Color(0xFFF9D966)
val MeverLightGreen = Color(0xFFEDFFEC)
val MeverLightBlue = Color(0xFFD6EEFB)
val MeverPink = Color(0xFFFBD6D6)
val MeverLightPink = Color(0xFFF9E7FF)
val MeverCreamPink = Color(0xFFFBE5D6)
val MeverLightRed = Color(0xFFFFEBEE)
val MeverLightTeal = Color(0xFFE0F7F4)

// Doodle
val MeverDoodleDark = Color(0xFF121212)
val MeverDoodleDarkSoft = Color(0xFF1A1A1A)
val MeverDoodleDarkSurface = Color(0xFF1E1E1E)
val MeverDoodleDarkSubtle = Color(0xFF252525)
val MeverDoodleDarkElevated = Color(0xFF2A2A2A)
val MeverDoodleDarkBorder = Color(0xFF262626)
val MeverDoodleDarkGray = Color(0xFF374151)
val MeverDoodleMediumGray = Color(0xFF9CA3AF)
val MeverDoodleLightBorder = Color(0xFFD1D5DB)
val MeverDoodleLightSurface = Color(0xFFF9FAFB)
val MeverDoodleLightSoft = Color(0xFFF3F4F6)
val MeverDoodleLightGray = Color(0xFFE5E7EB)
val MeverDoodleGray = Color(0xFF6B7280)
val MeverDoodleCharcoal = Color(0xFF4B5563)

sealed class MeverColors(
    val alwaysPurple: Color,
    val alwaysWhite: Color,
    val alwaysWhiteBlack: Color,
    val alwaysGray: Color,
    val whiteBlack: Color,
    val whiteDark: Color,
    val blackWhite: Color,
    val grayLightGray: Color,
    val grayMutedGray: Color,
    val whiteDarkGray: Color,
    val lightGrayGray: Color,
    val lightGrayDarkGray: Color,
    val purpleTransparent: Color,
    val purpleSoftPurple: Color,
    val lightSoftPurpleDark: Color,
    val lightSoftPurpleDarkPurple: Color,
    val lightPurpleDarkGray: Color,
    val lightPurpleDarkPurple: Color,
    val lightRedDarkRed: Color,
    val redSoftRed: Color
) {
    data object Light : MeverColors(
        alwaysPurple = MeverPurple,
        alwaysWhite = MeverWhite,
        alwaysWhiteBlack = MeverWhite,
        alwaysGray = MeverGray,
        whiteBlack = MeverWhite,
        whiteDark = MeverWhite,
        blackWhite = MeverBlack,
        grayLightGray = MeverGray,
        grayMutedGray = MeverGray,
        whiteDarkGray = MeverWhite,
        lightGrayGray = MeverLightGray,
        lightGrayDarkGray = MeverLightGray,
        purpleTransparent = MeverPurple,
        purpleSoftPurple = MeverPurple,
        lightSoftPurpleDark = MeverLightSoftPurple,
        lightSoftPurpleDarkPurple = MeverLightSoftPurple,
        lightPurpleDarkGray = MeverLightPurple,
        lightPurpleDarkPurple = MeverLightPurple,
        lightRedDarkRed = MeverLightRed,
        redSoftRed = MeverRed
    )

    data object Dark : MeverColors(
        alwaysPurple = MeverPurple,
        alwaysWhite = MeverWhite,
        alwaysWhiteBlack = MeverWhite,
        alwaysGray = MeverGray,
        whiteBlack = MeverBlack,
        whiteDark = MeverDark,
        blackWhite = MeverWhite,
        grayLightGray = MeverLightGray,
        grayMutedGray = MeverMutedGray,
        whiteDarkGray = MeverDarkGray,
        lightGrayGray = MeverGray,
        lightGrayDarkGray = MeverDarkGray,
        purpleTransparent = MeverTransparent,
        purpleSoftPurple = MeverSoftPurple,
        lightSoftPurpleDark = MeverDark,
        lightSoftPurpleDarkPurple = MeverDarkSoftPurple,
        lightPurpleDarkGray = MeverDarkGray,
        lightPurpleDarkPurple = MeverDarkPurpleSurface,
        lightRedDarkRed = MeverDarkRedSurface,
        redSoftRed = MeverSoftRed
    )

    class PaletteColors(
        alwaysPurple: Color,
        alwaysWhite: Color,
        alwaysWhiteBlack: Color,
        alwaysGray: Color,
        whiteBlack: Color,
        whiteDark: Color,
        blackWhite: Color,
        grayLightGray: Color,
        grayMutedGray: Color,
        whiteDarkGray: Color,
        lightGrayGray: Color,
        lightGrayDarkGray: Color,
        purpleTransparent: Color,
        purpleSoftPurple: Color,
        lightSoftPurpleDark: Color,
        lightSoftPurpleDarkPurple: Color,
        lightPurpleDarkGray: Color,
        lightPurpleDarkPurple: Color,
        lightRedDarkRed: Color,
        redSoftRed: Color
    ) : MeverColors(
        alwaysPurple = alwaysPurple,
        alwaysWhite = alwaysWhite,
        alwaysWhiteBlack = alwaysWhiteBlack,
        alwaysGray = alwaysGray,
        whiteBlack = whiteBlack,
        whiteDark = whiteDark,
        blackWhite = blackWhite,
        grayLightGray = grayLightGray,
        grayMutedGray = grayMutedGray,
        whiteDarkGray = whiteDarkGray,
        lightGrayGray = lightGrayGray,
        lightGrayDarkGray = lightGrayDarkGray,
        purpleTransparent = purpleTransparent,
        purpleSoftPurple = purpleSoftPurple,
        lightSoftPurpleDark = lightSoftPurpleDark,
        lightSoftPurpleDarkPurple = lightSoftPurpleDarkPurple,
        lightPurpleDarkGray = lightPurpleDarkGray,
        lightPurpleDarkPurple = lightPurpleDarkPurple,
        lightRedDarkRed = lightRedDarkRed,
        redSoftRed = redSoftRed
    )

    companion object {
        fun getColors(
            isDarkMode: Boolean,
            palette: ThemePalette = CLASSIC
        ): MeverColors {
            return when (palette) {
                CLASSIC -> if (isDarkMode) Dark else Light
                Doodle -> if (isDarkMode) {
                    PaletteColors(
                        alwaysPurple = MeverWhite,
                        alwaysWhite = MeverWhite,
                        alwaysWhiteBlack = MeverBlack,
                        alwaysGray = MeverDoodleMediumGray,
                        whiteBlack = MeverBlack,
                        whiteDark = MeverDoodleDark,
                        blackWhite = MeverWhite,
                        grayLightGray = MeverDoodleLightBorder,
                        grayMutedGray = MeverDoodleMediumGray,
                        whiteDarkGray = MeverDoodleDarkSurface,
                        lightGrayGray = MeverDoodleDarkGray,
                        lightGrayDarkGray = MeverDoodleDarkBorder,
                        purpleTransparent = MeverTransparent,
                        purpleSoftPurple = MeverWhite,
                        lightSoftPurpleDark = MeverDoodleDarkSoft,
                        lightSoftPurpleDarkPurple = MeverDoodleDarkSubtle,
                        lightPurpleDarkGray = MeverDoodleDarkSurface,
                        lightPurpleDarkPurple = MeverDoodleDarkElevated,
                        lightRedDarkRed = MeverDarkRedSurface,
                        redSoftRed = MeverSoftRed
                    )
                } else {
                    PaletteColors(
                        alwaysPurple = MeverBlack,
                        alwaysWhite = MeverWhite,
                        alwaysWhiteBlack = MeverWhite,
                        alwaysGray = MeverDoodleGray,
                        whiteBlack = MeverWhite,
                        whiteDark = MeverWhite,
                        blackWhite = MeverBlack,
                        grayLightGray = MeverDoodleCharcoal,
                        grayMutedGray = MeverDoodleGray,
                        whiteDarkGray = MeverDoodleLightSurface,
                        lightGrayGray = MeverDoodleLightGray,
                        lightGrayDarkGray = MeverDoodleLightGray,
                        purpleTransparent = MeverBlack,
                        purpleSoftPurple = MeverBlack,
                        lightSoftPurpleDark = MeverDoodleLightSoft,
                        lightSoftPurpleDarkPurple = MeverDoodleLightSoft,
                        lightPurpleDarkGray = MeverDoodleLightSoft,
                        lightPurpleDarkPurple = MeverDoodleLightSoft,
                        lightRedDarkRed = MeverDoodleLightSoft,
                        redSoftRed = MeverRed
                    )
                }
            }
        }
    }
}
