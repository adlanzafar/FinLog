package com.example.finlog.presentation.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finlog.data.UserData
import com.example.finlog.data.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    userData: UserData?,
    viewModel: TransactionViewModel,
    onBack: () -> Unit
) {
    // STATE: Mengambil data kategori dari ViewModel
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    // STATE: Pilihan Tab (Pengeluaran / Pemasukan)
    var selectedTab by remember { mutableStateOf("EXPENSE") }

    // STATE: Dialog
    var showDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    // --- PERBAIKAN UTAMA: MEMASTIKAN DATA DIMUAT ---
    // Ketika layar ini dibuka, kita paksa ViewModel untuk mengambil data (termasuk initDefault jika kosong)
    LaunchedEffect(userData) {
        userData?.userId?.let { uid ->
            viewModel.initData(uid)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Atur Kategori") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCategory = null // Mode tambah baru
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // --- TAB SWITCHER ---
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                TabButton(
                    text = "Pengeluaran",
                    isSelected = selectedTab == "EXPENSE",
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTab = "EXPENSE" }
                )
                Spacer(modifier = Modifier.width(8.dp))
                TabButton(
                    text = "Pemasukan",
                    isSelected = selectedTab == "INCOME",
                    modifier = Modifier.weight(1f),
                    onClick = { selectedTab = "INCOME" }
                )
            }

            // --- FILTER LIST ---
            val filteredList = categories.filter { it.type == selectedTab }

            // --- TAMPILAN LIST ---
            if (categories.isEmpty()) {
                // Loading State jika data belum turun sama sekali
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filteredList.isEmpty()) {
                // State jika kategori kosong di tab tersebut
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Belum ada kategori di sini", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
                    items(filteredList) { category ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(category.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                Row {
                                    IconButton(onClick = {
                                        editingCategory = category
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray)
                                    }
                                    IconButton(onClick = {
                                        userData?.userId?.let { uid ->
                                            viewModel.deleteCategory(uid, category.id)
                                        }
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG TAMBAH/EDIT ---
    if (showDialog) {
        CategoryDialog(
            category = editingCategory,
            type = selectedTab,
            onDismiss = { showDialog = false },
            onConfirm = { name ->
                userData?.userId?.let { uid ->
                    if (editingCategory == null) {
                        // Tambah Baru
                        viewModel.addCategory(uid, name, selectedTab)
                    } else {
                        // Edit
                        viewModel.updateCategory(uid, editingCategory!!.copy(name = name))
                    }
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val txtColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50)) // Pill Shape
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = txtColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CategoryDialog(
    category: Category?,
    type: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(category?.name ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "Tambah Kategori" else "Edit Kategori") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Nama Kategori") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { if (text.isNotEmpty()) onConfirm(text) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}