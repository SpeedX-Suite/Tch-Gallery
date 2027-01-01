package ir.amirmoeini.tchgallery.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ir.amirmoeini.tchgallery.data.ThemeMode

private val Teal = Color(0xFF0F766E)
private val TealLight = Color(0xFF5EEAD4)
private val Amber = Color(0xFFF59E0B)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF042F2E),
    secondary = Amber,
    onSecondary = Color(0xFF3B2600),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF11181C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF11181C),
    surfaceVariant = Color(0xFFE7EEF0),
    onSurfaceVariant = Color(0xFF445055),
    outline = Color(0xFF7A8A90),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = TealLight,
    onPrimary = Color(0xFF00332E),
    primaryContainer = Color(0xFF0B4F49),
    onPrimaryContainer = Color(0xFFB7F5EC),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF3B2600),
    background = Color(0xFF0E1416),
    onBackground = Color(0xFFE1E6E8),
    surface = Color(0xFF151D20),
    onSurface = Color(0xFFE1E6E8),
    surfaceVariant = Color(0xFF243034),
    onSurfaceVariant = Color(0xFFB9C6CA),
    outline = Color(0xFF8A9A9F),
    error = Color(0xFFF2B8B5)
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontSize = 14.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 12.sp)
)

@Composable
fun TchGalleryTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
