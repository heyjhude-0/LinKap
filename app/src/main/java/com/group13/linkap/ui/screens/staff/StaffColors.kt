package com.group13.linkap.ui.screens.staff

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.group13.linkap.ui.theme.BackgroundDark
import com.group13.linkap.ui.theme.BackgroundLight
import com.group13.linkap.ui.theme.GreenPrimary
import com.group13.linkap.ui.theme.GreenPrimaryDark
import com.group13.linkap.ui.theme.GreenSecondaryDark
import com.group13.linkap.ui.theme.SurfaceDark
import com.group13.linkap.ui.theme.SurfaceLight
import com.group13.linkap.ui.theme.TextPrimary
import com.group13.linkap.ui.theme.TextPrimaryDark
import com.group13.linkap.ui.theme.TextSecondary
import com.group13.linkap.ui.theme.TextSecondaryDark

data class StaffColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val heroBackground: Color,
    val heroText: Color,
    val success: Color
)

@Composable
fun rememberStaffColors(): StaffColors {
    val dark = isSystemInDarkTheme()
    return remember(dark) {
        if (dark) {
            StaffColors(
                background = BackgroundDark,
                surface = SurfaceDark,
                primary = GreenPrimaryDark,
                onPrimary = BackgroundDark,
                textPrimary = TextPrimaryDark,
                textSecondary = TextSecondaryDark,
                border = Color(0xFF2A3A30),
                heroBackground = GreenSecondaryDark,
                heroText = TextPrimaryDark,
                success = GreenPrimaryDark
            )
        } else {
            StaffColors(
                background = BackgroundLight,
                surface = SurfaceLight,
                primary = GreenPrimary,
                onPrimary = Color.White,
                textPrimary = TextPrimary,
                textSecondary = TextSecondary,
                border = Color(0xFFD5E5DB),
                heroBackground = GreenPrimary,
                heroText = Color.White,
                success = Color(0xFF256B00)
            )
        }
    }
}
