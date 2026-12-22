package com.example.calculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class CalculatorColors(
    val background: Color,
    val displaySurface: Color,
    val displayText: Color,
    val previewText: Color,
    val errorText: Color,
    val digitKey: Color,
    val digitKeyText: Color,
    val utilityKey: Color,
    val utilityKeyText: Color,
    val operatorKey: Color,
    val operatorKeyText: Color,
    val equalsKey: Color,
    val equalsKeyText: Color,
    val clearKey: Color,
    val clearKeyText: Color,
    val scientificKey: Color,
    val scientificKeyText: Color,
    val sheetBackground: Color,
    val divider: Color
)

private val DarkCalculatorColors = CalculatorColors(
    background = Color(0xFF0E1415),
    displaySurface = Color(0xFF151E20),
    displayText = Color(0xFFF1F5F4),
    previewText = Color(0xFF8CA3A0),
    errorText = Color(0xFFF87171),
    digitKey = Color(0xFF1C272A),
    digitKeyText = Color(0xFFF1F5F4),
    utilityKey = Color(0xFF28373B),
    utilityKeyText = Color(0xFFB5DDD8),
    operatorKey = Color(0xFF134E4A),
    operatorKeyText = Color(0xFF99F6E4),
    equalsKey = Color(0xFFF59E0B),
    equalsKeyText = Color(0xFF1C1302),
    clearKey = Color(0xFF451A1E),
    clearKeyText = Color(0xFFFCA5A5),
    scientificKey = Color(0xFF172225),
    scientificKeyText = Color(0xFF99D5CE),
    sheetBackground = Color(0xFF162022),
    divider = Color(0xFF243336)
)

private val LightCalculatorColors = CalculatorColors(
    background = Color(0xFFF3F6F6),
    displaySurface = Color(0xFFFFFFFF),
    displayText = Color(0xFF102022),
    previewText = Color(0xFF567072),
    errorText = Color(0xFFDC2626),
    digitKey = Color(0xFFFFFFFF),
    digitKeyText = Color(0xFF102022),
    utilityKey = Color(0xFFE1ECEB),
    utilityKeyText = Color(0xFF0F766E),
    operatorKey = Color(0xFFCCFBF1),
    operatorKeyText = Color(0xFF115E59),
    equalsKey = Color(0xFF0F766E),
    equalsKeyText = Color(0xFFFFFFFF),
    clearKey = Color(0xFFFEE2E2),
    clearKeyText = Color(0xFFB91C1C),
    scientificKey = Color(0xFFEBF2F1),
    scientificKeyText = Color(0xFF1D4D4A),
    sheetBackground = Color(0xFFFFFFFF),
    divider = Color(0xFFDCE5E4)
)

private val DarkMaterialScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    secondary = Color(0xFFF59E0B),
    background = Color(0xFF0E1415),
    surface = Color(0xFF151E20),
    onBackground = Color(0xFFF1F5F4),
    onSurface = Color(0xFFF1F5F4)
)

private val LightMaterialScheme = lightColorScheme(
    primary = Color(0xFF0F766E),
    secondary = Color(0xFFD97706),
    background = Color(0xFFF3F6F6),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF102022),
    onSurface = Color(0xFF102022)
)

val LocalCalculatorColors = staticCompositionLocalOf { LightCalculatorColors }

@Composable
fun AndroidCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val calcColors = if (darkTheme) DarkCalculatorColors else LightCalculatorColors
    val materialScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalCalculatorColors provides calcColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
