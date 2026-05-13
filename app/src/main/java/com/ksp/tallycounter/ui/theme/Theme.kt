package com.ksp.tallycounter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkScheme = darkColorScheme(
    primary = CountZenColors.Primary,
    onPrimary = CountZenColors.OnPrimary,
    primaryContainer = CountZenColors.PrimaryMuted,
    onPrimaryContainer = CountZenColors.OnSurface,

    secondary = CountZenColors.Accent,
    onSecondary = CountZenColors.OnAccent,
    secondaryContainer = CountZenColors.AccentMuted,
    onSecondaryContainer = CountZenColors.OnAccent,

    tertiary = CountZenColors.Info,
    onTertiary = CountZenColors.OnPrimary,

    background = CountZenColors.Background,
    onBackground = CountZenColors.OnSurface,

    surface = CountZenColors.Surface,
    onSurface = CountZenColors.OnSurface,
    surfaceVariant = CountZenColors.SurfaceElevated,
    onSurfaceVariant = CountZenColors.OnSurfaceMuted,
    surfaceContainer = CountZenColors.Surface,
    surfaceContainerHigh = CountZenColors.SurfaceElevated,
    surfaceContainerHighest = CountZenColors.SurfaceMuted,

    outline = CountZenColors.Outline,
    outlineVariant = CountZenColors.Outline,

    error = CountZenColors.Danger,
    onError = CountZenColors.OnPrimary,
)

private val LightScheme = lightColorScheme(
    primary = CountZenLightColors.Primary,
    onPrimary = CountZenLightColors.OnPrimary,
    primaryContainer = CountZenLightColors.PrimaryMuted,
    onPrimaryContainer = CountZenLightColors.OnSurface,

    secondary = CountZenLightColors.Accent,
    onSecondary = CountZenLightColors.OnAccent,
    secondaryContainer = CountZenLightColors.AccentMuted,
    onSecondaryContainer = CountZenLightColors.OnAccent,

    tertiary = CountZenLightColors.Info,
    onTertiary = CountZenLightColors.OnPrimary,

    background = CountZenLightColors.Background,
    onBackground = CountZenLightColors.OnSurface,

    surface = CountZenLightColors.Surface,
    onSurface = CountZenLightColors.OnSurface,
    surfaceVariant = CountZenLightColors.SurfaceElevated,
    onSurfaceVariant = CountZenLightColors.OnSurfaceMuted,
    surfaceContainer = CountZenLightColors.Surface,
    surfaceContainerHigh = CountZenLightColors.SurfaceElevated,
    surfaceContainerHighest = CountZenLightColors.SurfaceMuted,

    outline = CountZenLightColors.Outline,
    outlineVariant = CountZenLightColors.Outline,

    error = CountZenLightColors.Danger,
    onError = CountZenLightColors.OnPrimary,
)

@Composable
fun CountZenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = CountZenTypography,
        shapes = CountZenShapes,
        content = content,
    )
}
