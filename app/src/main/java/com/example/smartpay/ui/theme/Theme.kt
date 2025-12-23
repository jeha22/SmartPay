package com.example.smartpay.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Skema Warna Gelap (Dark Mode)
private val DarkColorScheme = darkColorScheme(
    primary = RedPrimary,
    secondary = RedSecondary,
    tertiary = RedTertiary,
    onPrimary = White,
    primaryContainer = RedSecondary,
    onPrimaryContainer = White
)

// Skema Warna Terang (Light Mode) - Ini yang utama kita pakai
private val LightColorScheme = lightColorScheme(
    primary = RedPrimary,            // Warna utama jadi Merah
    secondary = RedSecondary,
    tertiary = RedTertiary,

    // Warna background container (seperti kotak omzet dashboard)
    primaryContainer = RedContainer,
    onPrimaryContainer = RedSecondary, // Warna teks di dalam container

    background = White,
    surface = White,
    onPrimary = White,               // Warna teks di atas tombol merah (Putih)
    onSecondary = White,
    onTertiary = Black,
    onBackground = Black,
    onSurface = Black,
)

@Composable
fun SmartPayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color tersedia di Android 12+, kita set FALSE agar warna tetap Merah SmartPay
    // (Jika true, warna akan mengikuti wallpaper HP user)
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

    // Mengubah warna Status Bar (Bar sinyal/baterai di atas HP) jadi Merah juga
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb() // Status bar jadi Merah
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false // Icon status bar jadi putih
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Jika error merah, hapus baris ini atau buat file Type.kt default
        content = content
    )
}