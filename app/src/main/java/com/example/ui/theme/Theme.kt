package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

@Immutable
data class SemanticColors(
    val completed: Color,
    val dueNow: Color,
    val pending: Color,
    val overdue: Color,
    val missed: Color,
    val skipped: Color,
    val gold: Color,
    val isDark: Boolean
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        completed = StatusCompletedLight,
        dueNow = StatusDueNowLight,
        pending = StatusPendingLight,
        overdue = StatusOverdueLight,
        missed = StatusMissedLight,
        skipped = StatusSkippedLight,
        gold = WarmGoldLight,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealSoftLight,
    onPrimaryContainer = NavyDeep,
    secondary = SlateBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E9F4),
    onSecondaryContainer = NavyDeep,
    tertiary = WarmGoldLight,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E9F0),
    error = StatusMissedLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = TealBright,
    onPrimary = NavyMidnight,
    primaryContainer = TealSoftDark,
    onPrimaryContainer = Color(0xFFBFF0EA),
    secondary = Color(0xFF7CA7DA),
    onSecondary = NavyMidnight,
    secondaryContainer = Color(0xFF1F3452),
    onSecondaryContainer = Color(0xFFD8E6F7),
    tertiary = WarmGoldDark,
    onTertiary = NavyMidnight,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF203048),
    error = StatusMissedDark,
    onError = NavyMidnight
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun DisciplineTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme
    val semantic = if (darkTheme) {
        SemanticColors(
            completed = StatusCompletedDark,
            dueNow = StatusDueNowDark,
            pending = StatusPendingDark,
            overdue = StatusOverdueDark,
            missed = StatusMissedDark,
            skipped = StatusSkippedDark,
            gold = WarmGoldDark,
            isDark = true
        )
    } else {
        SemanticColors(
            completed = StatusCompletedLight,
            dueNow = StatusDueNowLight,
            pending = StatusPendingLight,
            overdue = StatusOverdueLight,
            missed = StatusMissedLight,
            skipped = StatusSkippedLight,
            gold = WarmGoldLight,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalSemanticColors provides semantic) {
        MaterialTheme(
            colorScheme = colors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object DisciplineColors {
    val semantic: SemanticColors
        @Composable get() = LocalSemanticColors.current
}
