package com.example.finlog.presentation.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finlog.data.UserData
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    userData: UserData?,
    viewModel: TransactionViewModel,
    onBack: () -> Unit
) {
    val transactionToEdit = viewModel.transactionToEdit
    val isEditMode = transactionToEdit != null

    // Helper Format Angka
    val numberFormatter = NumberFormat.getNumberInstance(Locale("id", "ID"))

    // State Form
    var title by remember { mutableStateOf(transactionToEdit?.title ?: "") }

    // AMOUNT: Inisialisasi dengan format titik jika mode edit (misal: "50.000")
    var amount by remember {
        mutableStateOf(
            if (transactionToEdit != null) {
                numberFormatter.format(transactionToEdit.amount.toLong())
            } else ""
        )
    }

    var type by remember { mutableStateOf(transactionToEdit?.type ?: "EXPENSE") }
    var categoryText by remember { mutableStateOf(transactionToEdit?.category ?: "") }

    // State Tanggal
    var selectedDateMillis by remember {
        mutableStateOf(transactionToEdit?.createdAt ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    // Logic Dropdown Kategori
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }

    val filteredCategories = categories.filter {
        it.type == type && it.name.contains(categoryText, ignoreCase = true)
    }

    // Helper Date Format
    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Transaksi" else "Catat Transaksi") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tipe Switcher
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                TypeButton(
                    text = "Pengeluaran",
                    isSelected = type == "EXPENSE",
                    modifier = Modifier.weight(1f)
                ) { type = "EXPENSE"; categoryText = "" }

                Spacer(modifier = Modifier.width(8.dp))

                TypeButton(
                    text = "Pemasukan",
                    isSelected = type == "INCOME",
                    modifier = Modifier.weight(1f)
                ) { type = "INCOME"; categoryText = "" }
            }

            // --- DATE PICKER INPUT ---
            OutlinedTextField(
                value = dateFormatter.format(Date(selectedDateMillis)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                    }
                },
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Input Keterangan
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Keterangan") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- INPUT NOMINAL (AUTO FORMAT) ---
            OutlinedTextField(
                value = amount,
                onValueChange = { input ->
                    // 1. Hapus semua karakter selain angka
                    val cleanString = input.filter { it.isDigit() }

                    // 2. Format ulang dengan titik (misal: 10000 -> 10.000)
                    if (cleanString.isNotEmpty()) {
                        try {
                            val parsed = cleanString.toLong()
                            amount = numberFormatter.format(parsed)
                        } catch (e: Exception) {
                            // Mencegah crash jika angka terlalu besar (overflow)
                        }
                    } else {
                        amount = ""
                    }
                },
                label = { Text("Nominal (Rp)") },
                placeholder = { Text("0") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("Rp ", fontWeight = FontWeight.Bold) } // Tambahan Prefix Rp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Dropdown Kategori
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = categoryText,
                    onValueChange = {
                        categoryText = it
                        expanded = true
                    },
                    label = { Text("Kategori") },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )

                if (filteredCategories.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        filteredCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    categoryText = category.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val finalCategory = if(categoryText.isBlank()) "Umum" else categoryText

                    // BERSIHKAN FORMAT TITIK SEBELUM SIMPAN
                    // "10.000" -> "10000"
                    val cleanAmountString = amount.replace(".", "").replace(",", "")

                    if (title.isNotEmpty() && cleanAmountString.isNotEmpty() && userData != null) {
                        val finalAmount = cleanAmountString.toDoubleOrNull() ?: 0.0

                        if (isEditMode && transactionToEdit != null) {
                            viewModel.updateTransaction(
                                userId = userData.userId,
                                transactionId = transactionToEdit.id,
                                title = title,
                                amount = finalAmount,
                                type = type,
                                category = finalCategory,
                                date = selectedDateMillis
                            )
                        } else {
                            viewModel.addTransaction(
                                userId = userData.userId,
                                title = title,
                                amount = finalAmount,
                                type = type,
                                category = finalCategory,
                                date = selectedDateMillis
                            )
                        }
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditMode) "Update Perubahan" else "Simpan", fontSize = 16.sp)
            }
        }
    }

    // --- DIALOG KALENDER ---
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        selectedDateMillis = it
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun TypeButton(text: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
    val contentColor = if (isSelected) Color.White else Color.Black

    Box(
        modifier = modifier
            .height(40.dp)
            .background(backgroundColor, RoundedCornerShape(20.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = contentColor, fontWeight = FontWeight.Bold)
    }
}