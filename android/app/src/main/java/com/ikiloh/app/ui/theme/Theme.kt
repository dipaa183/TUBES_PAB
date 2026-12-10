package com.ikiloh.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ActionBlue,
    onPrimary = Ink,                 // sesuai mockup: teks gelap di atas tombol biru
    primaryContainer = SkyContainer,
    onPrimaryContainer = Navy,
    secondary = Navy,
    onSecondary = CardWhite,
    tertiary = Jackfruit,
    onTertiary = Ink,
    background = IceBackground,
    onBackground = Ink,
    surface = IceBackground,
    onSurface = Ink,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = CardWhite,
    surfaceContainer = SkyContainer,
    surfaceContainerHigh = SkyContainerHigh,
    outline = Outline,
    outlineVariant = OutlineSoft,
    error = ErrorRed,
    onError = OnErrorInk,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

@Composable
fun IkilohTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = IkilohShapes,
        content = content,
    )
}