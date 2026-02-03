package com.example.finlog.presentation.transaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finlog.data.model.Category
import com.example.finlog.data.model.Transaction
import com.example.finlog.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CategorySummary(
    val category: String,
    val totalAmount: Double,
    val percentage: Float,
    val colorHex: Long
)

enum class TimeRange {
    DAY, WEEK, MONTH, YEAR
}

class TransactionViewModel : ViewModel() {

    private val repository = TransactionRepository()

    // --- DATA MENTAH ---
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())

    // ==========================================
    // 1. LOGIC HOME (DASHBOARD)
    // ==========================================
    private val _homeDate = MutableStateFlow(System.currentTimeMillis())
    val homeDate: StateFlow<Long> = _homeDate

    val dailyTransactions: StateFlow<List<Transaction>> = combine(_transactions, _homeDate) { list, dateMillis ->
        val targetCal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        list.filter { trans ->
            val transCal = Calendar.getInstance().apply { timeInMillis = trans.createdAt }
            transCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
                    transCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setHomeDate(millis: Long) { _homeDate.value = millis }

    fun prevHomeDay() {
        val cal = Calendar.getInstance().apply { timeInMillis = _homeDate.value }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        _homeDate.value = cal.timeInMillis
    }

    fun nextHomeDay() {
        val cal = Calendar.getInstance().apply { timeInMillis = _homeDate.value }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        _homeDate.value = cal.timeInMillis
    }

    // ==========================================
    // 2. LOGIC ANALISIS - REAKTIF & FAST RESPONSE
    // ==========================================
    private val _analysisDate = MutableStateFlow(System.currentTimeMillis())
    val analysisDate: StateFlow<Long> = _analysisDate

    private val _analysisTimeRange = MutableStateFlow(TimeRange.MONTH)
    val analysisTimeRange: StateFlow<TimeRange> = _analysisTimeRange

    // LOGIC BARU: Teks Tanggal sekarang menjadi STATE agar update instan
    val analysisDateDisplay: StateFlow<String> = combine(_analysisDate, _analysisTimeRange) { millis, range ->
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val locale = Locale("id", "ID")

        when (range) {
            TimeRange.DAY -> SimpleDateFormat("dd MMM yyyy", locale).format(cal.time)
            TimeRange.WEEK -> {
                cal.firstDayOfWeek = Calendar.MONDAY // Set senin hari pertama
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                val start = SimpleDateFormat("dd MMM", locale).format(cal.time)
                cal.add(Calendar.DAY_OF_WEEK, 6)
                val end = SimpleDateFormat("dd MMM yyyy", locale).format(cal.time)
                "$start - $end"
            }
            TimeRange.MONTH -> SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
            TimeRange.YEAR -> SimpleDateFormat("yyyy", locale).format(cal.time)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    // List Transaksi Analisis (Filter Otomatis)
    private val displayedAnalysisList: StateFlow<List<Transaction>> = combine(_transactions, _analysisDate, _analysisTimeRange) { list, dateMillis, range ->
        val targetCal = Calendar.getInstance().apply { timeInMillis = dateMillis }

        list.filter { trans ->
            val transCal = Calendar.getInstance().apply { timeInMillis = trans.createdAt }
            when (range) {
                TimeRange.DAY -> {
                    transCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
                            transCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)
                }
                TimeRange.WEEK -> {
                    // Logic Minggu yang lebih akurat
                    targetCal.firstDayOfWeek = Calendar.MONDAY
                    transCal.firstDayOfWeek = Calendar.MONDAY
                    targetCal.get(Calendar.WEEK_OF_YEAR) == transCal.get(Calendar.WEEK_OF_YEAR) &&
                            targetCal.get(Calendar.YEAR) == transCal.get(Calendar.YEAR)
                }
                TimeRange.MONTH -> {
                    transCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
                            transCal.get(Calendar.MONTH) == targetCal.get(Calendar.MONTH)
                }
                TimeRange.YEAR -> {
                    transCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setAnalysisTimeRange(range: TimeRange) { _analysisTimeRange.value = range }
    fun setAnalysisDate(millis: Long) { _analysisDate.value = millis }

    fun prevAnalysisPeriod() {
        val cal = Calendar.getInstance().apply { timeInMillis = _analysisDate.value }
        when (_analysisTimeRange.value) {
            TimeRange.DAY -> cal.add(Calendar.DAY_OF_YEAR, -1)
            TimeRange.WEEK -> cal.add(Calendar.WEEK_OF_YEAR, -1)
            TimeRange.MONTH -> cal.add(Calendar.MONTH, -1)
            TimeRange.YEAR -> cal.add(Calendar.YEAR, -1)
        }
        _analysisDate.value = cal.timeInMillis
    }

    fun nextAnalysisPeriod() {
        val cal = Calendar.getInstance().apply { timeInMillis = _analysisDate.value }
        when (_analysisTimeRange.value) {
            TimeRange.DAY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            TimeRange.WEEK -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            TimeRange.MONTH -> cal.add(Calendar.MONTH, 1)
            TimeRange.YEAR -> cal.add(Calendar.YEAR, 1)
        }
        _analysisDate.value = cal.timeInMillis
    }

    // ==========================================
    // 3. STATISTIK & DATA LAIN
    // ==========================================

    private val _allTimeBalance = MutableStateFlow(0.0)
    val allTimeBalance: StateFlow<Double> = _allTimeBalance

    private val _analysisIncome = MutableStateFlow(0.0)
    val analysisIncome: StateFlow<Double> = _analysisIncome

    private val _analysisExpense = MutableStateFlow(0.0)
    val analysisExpense: StateFlow<Double> = _analysisExpense

    private val _categorySummaries = MutableStateFlow<List<CategorySummary>>(emptyList())
    val categorySummaries: StateFlow<List<CategorySummary>> = _categorySummaries

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredTransactions: StateFlow<List<Transaction>> = combine(_transactions, _searchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.title.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    var transactionToEdit by mutableStateOf<Transaction?>(null)
        private set

    fun initData(userId: String) {
        viewModelScope.launch {
            repository.initDefaultCategories(userId)
            launch {
                repository.getTransactions(userId).collect { list ->
                    _transactions.value = list
                    calculateGlobalBalance(list)
                }
            }
            launch {
                displayedAnalysisList.collect { list ->
                    calculateAnalysisStats(list)
                }
            }
            launch {
                repository.getCategories(userId).collect { list -> _categories.value = list }
            }
        }
    }

    private fun calculateGlobalBalance(list: List<Transaction>) {
        val inc = list.filter { it.type == "INCOME" }.sumOf { it.amount }
        val exp = list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        _allTimeBalance.value = inc - exp
    }

    private fun calculateAnalysisStats(list: List<Transaction>) {
        val incomeList = list.filter { it.type == "INCOME" }
        val expenseList = list.filter { it.type == "EXPENSE" }
        _analysisIncome.value = incomeList.sumOf { it.amount }
        _analysisExpense.value = expenseList.sumOf { it.amount }

        val totalExp = _analysisExpense.value
        val groupedMap = expenseList.groupBy { it.category }
        val summaries = groupedMap.map { (category, transList) ->
            val totalPerCategory = transList.sumOf { it.amount }
            val percent = if (totalExp > 0) (totalPerCategory / totalExp).toFloat() else 0f
            CategorySummary(category, totalPerCategory, percent, getCategoryColor(category))
        }.sortedByDescending { it.totalAmount }
        _categorySummaries.value = summaries
    }

    fun onSearchQueryChange(q: String) { _searchQuery.value = q }

    fun selectTransaction(t: Transaction) { transactionToEdit = t }
    fun clearSelectedTransaction() { transactionToEdit = null }

    fun addTransaction(userId: String, title: String, amount: Double, type: String, category: String, date: Long) {
        viewModelScope.launch { repository.addTransaction(userId, Transaction(title=title, amount=amount, type=type, category=category, createdAt=date)) }
    }

    fun updateTransaction(userId: String, transactionId: String, title: String, amount: Double, type: String, category: String, date: Long) {
        viewModelScope.launch { repository.updateTransaction(userId, Transaction(id=transactionId, title=title, amount=amount, type=type, category=category, createdAt=date)) }
    }

    fun deleteTransaction(userId: String, transactionId: String) {
        viewModelScope.launch { repository.deleteTransaction(userId, transactionId) }
    }

    fun addCategory(userId: String, name: String, type: String) {
        viewModelScope.launch { repository.addCategory(userId, Category(name=name, type=type)) }
    }
    fun updateCategory(userId: String, c: Category) {
        viewModelScope.launch { repository.updateCategory(userId, c) }
    }
    fun deleteCategory(userId: String, id: String) {
        viewModelScope.launch { repository.deleteCategory(userId, id) }
    }
    private fun getCategoryColor(c: String): Long {
        return when(c.lowercase()) {
            "makan" -> 0xFFFFA726; "transport" -> 0xFF42A5F5; "belanja" -> 0xFFEC407A
            "tagihan" -> 0xFFEF5350; "gaji" -> 0xFF66BB6A; else -> 0xFF78909C
        }
    }
}