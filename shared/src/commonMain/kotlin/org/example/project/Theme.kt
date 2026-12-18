package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.poppins_regular
import formyvehiclesai.shared.generated.resources.poppins_medium
import formyvehiclesai.shared.generated.resources.poppins_semibold
import formyvehiclesai.shared.generated.resources.poppins_bold
import formyvehiclesai.shared.generated.resources.inter_regular
import formyvehiclesai.shared.generated.resources.inter_medium
import formyvehiclesai.shared.generated.resources.inter_semibold
import formyvehiclesai.shared.generated.resources.inter_bold
import formyvehiclesai.shared.generated.resources.inter_tight_regular
import formyvehiclesai.shared.generated.resources.inter_tight_medium
import formyvehiclesai.shared.generated.resources.inter_tight_semibold
import formyvehiclesai.shared.generated.resources.inter_tight_bold
import formyvehiclesai.shared.generated.resources.plus_jakarta_sans_regular
import formyvehiclesai.shared.generated.resources.plus_jakarta_sans_medium
import formyvehiclesai.shared.generated.resources.plus_jakarta_sans_semibold
import formyvehiclesai.shared.generated.resources.plus_jakarta_sans_bold

val LightAppColorScheme = lightColorScheme(
    primary = Color(0xFF682BF7), // Figma Brand Purple
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF0EEFF),
    onPrimaryContainer = Color(0xFF682BF7),
    secondary = Color(0xFF607181),
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color(0xFF1A232C),
    surface = Color.White,
    onSurface = Color(0xFF1A232C),
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF607181),
    surfaceTint = Color.Transparent, // Disables default Material 3 pink/purple surface tinting
    outline = Color(0xFFC5C6CC),
    outlineVariant = Color(0xFFE2E8F0)
)

@Composable
fun getPlusJakartaSansFontFamily(): FontFamily {
    val regular = Font(Res.font.plus_jakarta_sans_regular, weight = FontWeight.Normal, style = FontStyle.Normal)
    val medium = Font(Res.font.plus_jakarta_sans_medium, weight = FontWeight.Medium, style = FontStyle.Normal)
    val semibold = Font(Res.font.plus_jakarta_sans_semibold, weight = FontWeight.SemiBold, style = FontStyle.Normal)
    val bold = Font(Res.font.plus_jakarta_sans_bold, weight = FontWeight.Bold, style = FontStyle.Normal)
    return remember(regular, medium, semibold, bold) {
        FontFamily(regular, medium, semibold, bold)
    }
}

@Composable
fun getJakartaSansFontFamily(): FontFamily {
    return getPlusJakartaSansFontFamily()
}

@Composable
fun getPoppinsFontFamily(): FontFamily {
    val regular = Font(Res.font.poppins_regular, weight = FontWeight.Normal, style = FontStyle.Normal)
    val medium = Font(Res.font.poppins_medium, weight = FontWeight.Medium, style = FontStyle.Normal)
    val semibold = Font(Res.font.poppins_semibold, weight = FontWeight.SemiBold, style = FontStyle.Normal)
    val bold = Font(Res.font.poppins_bold, weight = FontWeight.Bold, style = FontStyle.Normal)
    return remember(regular, medium, semibold, bold) {
        FontFamily(regular, medium, semibold, bold)
    }
}

enum class AppFontFamily {
    PLUS_JAKARTA_SANS,
    INTER,
    INTER_TIGHT,
    POPPINS
}

// Change this single line to switch the app-wide font family.
var activeAppFont: AppFontFamily = AppFontFamily.PLUS_JAKARTA_SANS

@Composable
fun getAppFontFamily(): FontFamily = when (activeAppFont) {
    AppFontFamily.PLUS_JAKARTA_SANS -> getPlusJakartaSansFontFamily()
    AppFontFamily.INTER -> {
        val regular = Font(Res.font.inter_regular, weight = FontWeight.Normal, style = FontStyle.Normal)
        val medium = Font(Res.font.inter_medium, weight = FontWeight.Medium, style = FontStyle.Normal)
        val semibold = Font(Res.font.inter_semibold, weight = FontWeight.SemiBold, style = FontStyle.Normal)
        val bold = Font(Res.font.inter_bold, weight = FontWeight.Bold, style = FontStyle.Normal)
        remember(regular, medium, semibold, bold) {
            FontFamily(regular, medium, semibold, bold)
        }
    }
    AppFontFamily.INTER_TIGHT -> getInterTightFontFamily()
    AppFontFamily.POPPINS -> getPoppinsFontFamily()
}

@Composable
fun getInterFontFamily(): FontFamily = getAppFontFamily()

@Composable
fun getInterTightFontFamily(): FontFamily {
    val regular = Font(Res.font.inter_tight_regular, weight = FontWeight.Normal, style = FontStyle.Normal)
    val medium = Font(Res.font.inter_tight_medium, weight = FontWeight.Medium, style = FontStyle.Normal)
    val semibold = Font(Res.font.inter_tight_semibold, weight = FontWeight.SemiBold, style = FontStyle.Normal)
    val bold = Font(Res.font.inter_tight_bold, weight = FontWeight.Bold, style = FontStyle.Normal)
    return remember(regular, medium, semibold, bold) {
        FontFamily(regular, medium, semibold, bold)
    }
}

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    val interTightFontFamily = getAppFontFamily()
    val typography = remember(interTightFontFamily) {
        Typography(
            displayLarge = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
            displayMedium = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 29.sp, lineHeight = 43.sp, letterSpacing = 0.32.sp),
            displaySmall = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = 0.26.sp),
            headlineLarge = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = 0.26.sp),
            headlineMedium = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
            headlineSmall = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
            titleLarge = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.32.sp),
            titleMedium = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.3.sp),
            titleSmall = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.28.sp),
            bodyLarge = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
            bodyMedium = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
            labelLarge = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.32.sp),
            labelMedium = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
            labelSmall = TextStyle(fontFamily = interTightFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 14.sp)
        )
    }

    MaterialTheme(
        colorScheme = LightAppColorScheme,
        typography = typography,
        content = content
    )
}
