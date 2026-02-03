package com.example.finlog.presentation.transaction

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    viewModel: TransactionViewModel,
    onBack: () -> Unit
) {
    val income by viewModel.analysisIncome.collectAsStateWithLifecycle()
    val expense by viewModel.analysisExpense.collectAsStateWithLifecycle()
    val categories by viewModel.categorySummaries.collectAsStateWithLifecycle()

    val selectedRange by viewModel.analysisTimeRange.collectAsStateWithLifecycle()
    val selectedDate by viewModel.analysisDate.collectAsStateWithLifecycle()

    // UPDATE: Mengambil teks tanggal yang sudah diproses ViewModel secara Live
    val dateText by viewModel.analysisDateDisplay.collectAsStateWithLifecycle()

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analisis Keuangan") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().height(40.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    FilterTab("Hari", selectedRange == TimeRange.DAY) { viewModel.setAnalysisTimeRange(TimeRange.DAY) }
                    FilterTab("Minggu", selectedRange == TimeRange.WEEK) { viewModel.setAnalysisTimeRange(TimeRange.WEEK) }
                    FilterTab("Bulan", selectedRange == TimeRange.MONTH) { viewModel.setAnalysisTimeRange(TimeRange.MONTH) }
                    FilterTab("Tahun", selectedRange == TimeRange.YEAR) { viewModel.setAnalysisTimeRange(TimeRange.YEAR) }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.prevAnalysisPeriod() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Prev") }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showDatePicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            // UPDATE: Menampilkan text live dari ViewModel
                            Text(dateText, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        }
                        IconButton(onClick = { viewModel.nextAnalysisPeriod() }) { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next") }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard("Pemasukan", income, Color(0xFF4CAF50), Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(16.dp))
                    SummaryCard("Pengeluaran", expense, Color(0xFFE91E63), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
            item {
                if (categories.isNotEmpty() && expense > 0) {
                    Text("Komposisi Pengeluaran", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedDonutChart(categories, Modifier.size(200.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total Keluar", fontSize = 12.sp, color = Color.Gray)
                            Text(formatRupiah(expense), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) { Text("Tidak ada data pengeluaran.", color = Color.Gray) }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
            if (categories.isNotEmpty()) {
                item { Text("Detail Kategori", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(8.dp)) }
                items(categories) { item -> CategoryLegendItem(item); Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { datePickerState.selectedDateMillis?.let { viewModel.setAnalysisDate(it) }; showDatePicker = false }) { Text("Pilih") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) { DatePicker(state = datePickerState) }
    }
}

// Helpers
@Composable
fun FilterTab(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val txtColor = if (isSelected) Color.White else Color.Gray
    Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(bgColor).clickable { onClick() }.padding(16.dp, 8.dp), contentAlignment = Alignment.Center) {
        Text(text, color = txtColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
@Composable
fun AnimatedDonutChart(categories: List<CategorySummary>, modifier: Modifier = Modifier) {
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(categories) { animationProgress.animateTo(1f, tween(1000)) }
    Canvas(modifier = modifier) {
        val strokeWidth = 40f
        val radius = size.minDimension / 2 - strokeWidth
        val center = Offset(size.width / 2, size.height / 2)
        var startAngle = -90f
        categories.forEach { category ->
            val sweepAngle = 360f * category.percentage * animationProgress.value
            drawArc(
                color = Color(category.colorHex),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            startAngle += sweepAngle
        }
    }
}
@Composable
fun SummaryCard(title: String, amount: Double, color: Color, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontSize = 14.sp, color = Color.Gray)
            Text(formatRupiah(amount), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
@Composable
fun CategoryLegendItem(summary: CategorySummary) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(Color(summary.colorHex)))
            Spacer(Modifier.width(12.dp))
            Column { Text(summary.category, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("${(summary.percentage*100).toInt()}%", color = Color.Gray, fontSize = 12.sp) }
        }
        Text(formatRupiah(summary.totalAmount), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}