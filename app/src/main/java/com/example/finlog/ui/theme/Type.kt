package com.example.finlog.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles
val Typography = Typography(
    // 1. GAYA UNTUK SALDO UTAMA (Besar & Tebal)
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp, // Ukuran besar untuk Hero Card
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),

    // 2. GAYA UNTUK JUDUL TRANSAKSI (Tegas)
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),

    // 3. GAYA UNTUK ISI TEKS BIASA (Deskripsi/Tanggal)
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),

    // 4. GAYA KHUSUS ANGKA / UANG (Monospace - Lebar angka sama)
    // Gunakan ini nanti untuk semua Text yang menampilkan "Rp ..."
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace, // Agar terlihat teknikal & rapi
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )
)