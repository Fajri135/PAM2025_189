package com.example.kirana.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Skema Warna Gelap (Opsional, kita samakan dulu nuansanya)
private val DarkColorScheme = darkColorScheme(
    primary = Brown80,
    secondary = Green80,
    tertiary = Terracotta80,
    background = Color(0xFF1E1E1E), // Gelap
    surface = Color(0xFF2D2D2D)
)

// Skema Warna Terang (Utama)
private val LightColorScheme = lightColorScheme(
    primary = Brown80,       // Cokelat
    secondary = Green80,     // Hijau
    tertiary = Terracotta80, // Terakota
    background = Cream,      // Cream lembut
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onTertiary = White,
    onBackground = Black,
    onSurface = Black
)

@Composable
fun KIRANATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Ubah ke FALSE agar warna branding Kirana (Cokelat) selalu muncul
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Kode tambahan untuk mewarnai Status Bar (bagian baterai/jam di HP)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Pastikan file Type.kt ada (default project)
        content = content
    )
}