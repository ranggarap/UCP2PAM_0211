package com.example.ternakkuucp2.uicontroller.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.ternakkuucp2.R

@Composable
fun TernakkuUcp2Theme(content: @Composable () -> Unit) {
    // Semua warna diambil dari colors.xml, tidak ditulis langsung di kode.
    val colorScheme = lightColorScheme(
        primary = colorResource(R.color.primary_green),
        onPrimary = colorResource(R.color.white),
        primaryContainer = colorResource(R.color.primary_container),
        onPrimaryContainer = colorResource(R.color.on_primary_container),
        secondary = colorResource(R.color.secondary_gray),
        onSecondary = colorResource(R.color.white),
        background = colorResource(R.color.background_surface),
        onBackground = colorResource(R.color.on_surface),
        surface = colorResource(R.color.white),
        onSurface = colorResource(R.color.on_surface),
        surfaceVariant = colorResource(R.color.surface_variant),
        onSurfaceVariant = colorResource(R.color.on_surface_variant),
        outline = colorResource(R.color.outline),
        outlineVariant = colorResource(R.color.outline_variant),
        error = colorResource(R.color.error_red),
        onError = colorResource(R.color.white),
        errorContainer = colorResource(R.color.error_container),
        onErrorContainer = colorResource(R.color.on_error_container)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
