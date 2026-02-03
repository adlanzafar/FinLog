package com.example.finlog.ui.theme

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

// Skema Warna Gelap (Dark Mode) - Tetap profesional tapi nyaman di mata
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,      // Biru lebih terang agar terbaca di background gelap
    onPrimary = TextWhite,
    secondary = SecondaryTeal,
    onSecondary = TextWhite,
    tertiary = ExpenseRed,       // Menggunakan merah sebagai aksen ketiga
    background = BackgroundDark,
    surface = SurfaceDark,
    onBackground = TextWhite,
    onSurface = TextWhite,
    surfaceVariant = SurfaceDark // Untuk kartu varian
)

// Skema Warna Terang (Light Mode) - Standar Korporat/Bank
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,       // Biru Utama (Royal Blue)
    onPrimary = TextWhite,       // Teks di atas biru harus putih
    secondary = SecondaryGrey,
    onSecondary = TextWhite,
    tertiary = IncomeGreen,      // Menggunakan hijau sebagai aksen ketiga
    background = BackgroundLight, // Abu-abu sangat muda
    surface = SurfaceWhite,       // Kartu putih bersih
    onBackground = TextBlack,     // Teks hitam
    onSurface = TextBlack,
    surfaceVariant = BackgroundLight,
    onSurfaceVariant = TextGrey
)

@Composable
fun FinLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    // KITA SET FALSE AGAR BRANDING BIRU KITA KONSISTEN (Tidak mengikuti wallpaper HP)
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

    // Mengatur warna Status Bar (Bagian atas HP yang ada jam/baterai)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Status bar mengikuti warna Primary (Biru) agar terlihat menyatu (Immersive)
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}