package com.example.finlog.data.repository

import com.example.finlog.data.model.Category
import com.example.finlog.data.model.Transaction
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TransactionRepository {

    private val firestore = FirebaseFirestore.getInstance()

    // --- COLLECTION REFERENCES ---
    private fun getTransactionCollection(userId: String) =
        firestore.collection("users").document(userId).collection("transactions")

    private fun getCategoryCollection(userId: String) =
        firestore.collection("users").document(userId).collection("categories")

    // ================= TRANSAKSI (LAMA) =================

    fun getTransactions(userId: String): Flow<List<Transaction>> = callbackFlow {
        val subscription = getTransactionCollection(userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val transactions = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                    }
                    trySend(transactions)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addTransaction(userId: String, transaction: Transaction) {
        getTransactionCollection(userId).add(transaction).await()
    }

    suspend fun updateTransaction(userId: String, transaction: Transaction) {
        getTransactionCollection(userId).document(transaction.id).set(transaction).await()
    }

    suspend fun deleteTransaction(userId: String, transactionId: String) {
        getTransactionCollection(userId).document(transactionId).delete().await()
    }

    // ================= KATEGORI (BARU) =================

    // 1. Ambil Data Kategori (Real-time)
    fun getCategories(userId: String): Flow<List<Category>> = callbackFlow {
        val subscription = getCategoryCollection(userId)
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val categories = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Category::class.java)?.copy(id = doc.id)
                    }
                    trySend(categories)
                }
            }
        awaitClose { subscription.remove() }
    }

    // 2. Inisialisasi Data Bawaan (Hanya jika kosong)
    suspend fun initDefaultCategories(userId: String) {
        val snapshot = getCategoryCollection(userId).get().await()
        if (snapshot.isEmpty) {
            val defaults = listOf(
                // Pengeluaran
                Category(name = "Makan", type = "EXPENSE"),
                Category(name = "Transport", type = "EXPENSE"),
                Category(name = "Belanja", type = "EXPENSE"),
                Category(name = "Tagihan", type = "EXPENSE"),
                Category(name = "Hiburan", type = "EXPENSE"),
                Category(name = "Kesehatan", type = "EXPENSE"),
                // Pemasukan
                Category(name = "Gaji", type = "INCOME"),
                Category(name = "Bonus", type = "INCOME"),
                Category(name = "Usaha", type = "INCOME")
            )

            // Upload satu per satu (Batch write lebih baik tapi ini cukup untuk pemula)
            defaults.forEach { category ->
                getCategoryCollection(userId).add(category).await()
            }
        }
    }

    // 3. CRUD Kategori
    suspend fun addCategory(userId: String, category: Category) {
        getCategoryCollection(userId).add(category).await()
    }

    suspend fun updateCategory(userId: String, category: Category) {
        getCategoryCollection(userId).document(category.id).set(category).await()
    }

    suspend fun deleteCategory(userId: String, categoryId: String) {
        getCategoryCollection(userId).document(categoryId).delete().await()
    }
}