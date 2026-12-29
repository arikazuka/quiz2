package com.kalata.groceries.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kalata.groceries.R

private val Persimmon = Color(0xFFC2411C)
private val Blush = Color(0xFFFFE3D3)
private val Cream = Color(0xFFFFF9F2)
private val Plum = Color(0xFF3B1D33)
private val Mauve = Color(0xFF75606E)
private val Sand = Color(0xFFEFE2D3)

private val Colors = lightColorScheme(
    primary = Persimmon,
    onPrimary = Color.White,
    primaryContainer = Blush,
    onPrimaryContainer = Plum,
    background = Cream,
    onBackground = Plum,
    surface = Color.White,
    onSurface = Plum,
    surfaceVariant = Sand,
    onSurfaceVariant = Mauve,
    outlineVariant = Sand,
    inverseSurface = Plum,
    inverseOnSurface = Cream,
)

private val Urbanist = FontFamily(
    Font(R.font.urbanist_regular, FontWeight.Normal),
    Font(R.font.urbanist_medium, FontWeight.Medium),
    Font(R.font.urbanist_semibold, FontWeight.SemiBold),
    Font(R.font.urbanist_bold, FontWeight.Bold),
)

private fun style(weight: FontWeight, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = Urbanist,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

private val Type = Typography(
    headlineMedium = style(FontWeight.Bold, 28, 34),
    headlineSmall = style(FontWeight.Bold, 24, 30),
    titleLarge = style(FontWeight.Bold, 20, 26),
    titleMedium = style(FontWeight.SemiBold, 17, 22),
    bodyLarge = style(FontWeight.Medium, 16, 24),
    bodyMedium = style(FontWeight.Medium, 14, 20),
    labelLarge = style(FontWeight.SemiBold, 16, 20),
    labelMedium = style(FontWeight.SemiBold, 14, 18),
)

private val KalataShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(topStart = 28.dp, topEnd = 10.dp, bottomEnd = 28.dp, bottomStart = 10.dp),
    large = RoundedCornerShape(28.dp),
)

/** Soft backdrop behind a product picture; the same category always gets the same tint. */
fun categoryTint(category: String): Color = Tints[Math.floorMod(category.hashCode(), Tints.size)]

private val Tints = listOf(
    Color(0xFFFFE9B8),
    Color(0xFFD9EBCB),
    Color(0xFFFBD5CF),
    Color(0xFFD6E6F2),
    Color(0xFFE8DCF3),
    Color(0xFFCFEAE4),
)

@Composable
fun KalataTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, shapes = KalataShapes, content = content)
}
