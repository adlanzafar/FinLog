package com.example.finlog.presentation.sign_in

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SignInScreen(
    state: SignInState,
    onSignInClick: () -> Unit
) {
    val context = LocalContext.current

    // Menampilkan pesan error jika login gagal
    LaunchedEffect(key1 = state.signInError) {
        state.signInError?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }

    // Data untuk Teks Berjalan (Carousel)
    val features = listOf(
        "Catat & Pantau Keuangan Harian",
        "Analisis Grafik yang Cerdas",
        "Data Aman Tersimpan di Cloud"
    )
    var currentFeatureIndex by remember { mutableIntStateOf(0) }

    // Logic Auto-Scroll (Ganti teks setiap 4 detik)
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            currentFeatureIndex = (currentFeatureIndex + 1) % features.size
        }
    }

    // --- STRUKTUR UTAMA ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D47A1), // Biru Tua (Atas)
                        Color(0xFF1976D2), // Biru Standard (Tengah)
                        Color(0xFF42A5F5)  // Biru Terang (Bawah)
                    )
                )
            )
    ) {
        // Layer Overlay Transparan (Agar teks lebih menonjol)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.1f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pendorong ke bawah (Spacer flexible)
            Spacer(modifier = Modifier.weight(1f))

            // 2. BRANDING LOGO (Teks Besar & Tegas)
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold, color = Color.White)) {
                        append("Fin")
                    }
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Normal, color = Color(0xFFBBDEFB))) {
                        append("Log")
                    }
                },
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 56.sp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Solusi Cerdas Keuangan Anda",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(0.5f))

            // 3. CAROUSEL FITUR (Teks Putih Bersih)
            Crossfade(
                targetState = currentFeatureIndex,
                animationSpec = tween(600),
                label = "FeatureCarousel"
            ) { index ->
                Text(
                    text = features[index],
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(80.dp) // Tinggi fix agar layout tidak lompat
                        .wrapContentHeight(Alignment.CenterVertically)
                )
            }

            // Indikator Titik (Dots)
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            ) {
                features.forEachIndexed { index, _ ->
                    val isSelected = index == currentFeatureIndex
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .width(if (isSelected) 24.dp else 8.dp) // Dot aktif jadi lonjong
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Color.White
                                else Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.8f))

            // 4. TOMBOL GOOGLE STANDAR (Putih Menonjol)
            Button(
                onClick = onSignInClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White, // Tombol Putih
                    contentColor = Color.DarkGray // Teks Abu Gelap
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Placeholder Logo Google (Gunakan Icon Akun sementara)
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Lanjutkan dengan Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}