package com.example.finlog.presentation.transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finlog.data.UserData
import com.example.finlog.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    userData: UserData?,
    viewModel: TransactionViewModel,
    onBack: () -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    val transactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val groupedTransactions = remember(transactions) {
        transactions.groupBy { getHistoryDayHeader(it.createdAt) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat & Pencarian") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari judul atau kategori...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = { if (searchQuery.isNotEmpty()) IconButton({ viewModel.onSearchQueryChange("") }) { Icon(Icons.Default.Clear, "Clear") } },
                singleLine = true, shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Tidak ada data ditemukan", color = Color.Gray) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    groupedTransactions.forEach { (header, transList) ->
                        item { Text(header, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp)) }
                        items(items = transList, key = { it.id }) { transaction ->
                            // Menggunakan Shared Component dari TransactionScreen.kt
                            SwipeToDeleteContainer(
                                item = transaction,
                                onDelete = { userData?.userId?.let { uid -> viewModel.deleteTransaction(uid, transaction.id) } }
                            ) {
                                TransactionItem(transaction, onClick = { onTransactionClick(transaction) })
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper Lokal (Agar tidak perlu import dari file lain jika private, tapi dibuat public pun tidak masalah)
fun getHistoryDayHeader(timestamp: Long): String {
    val date = Date(timestamp)
    val now = Date()
    val cal1 = Calendar.getInstance().apply { time = date }
    val cal2 = Calendar.getInstance().apply { time = now }
    return when {
        cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR) -> "Hari Ini"
        cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR) - 1 -> "Kemarin"
        else -> SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(date)
    }
}