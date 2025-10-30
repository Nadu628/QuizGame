package com.individual_project2.quizgame.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import android.graphics.Color
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext


private val LightColorScheme = lightColorScheme(
    primary = BrownLightPrimary,
    secondary = BrownLightSecondary,
    background = BrownLightBackground,
    surface = BrownLightSurface,
    onPrimary = BrownLightOnPrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = BrownDarkPrimary,
    secondary = BrownDarkSecondary,
    background = BrownDarkBackground,
    surface = BrownDarkSurface,
    onPrimary = BrownDarkOnPrimary
)

@Composable
fun QuizGameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}