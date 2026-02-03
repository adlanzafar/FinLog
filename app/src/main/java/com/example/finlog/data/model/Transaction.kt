package com.example.finlog.data.model

data class Transaction(
    val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val type: String = "EXPENSE", // Bisa "INCOME" atau "EXPENSE"
    val category: String = "Others", // Misal: Food, Transport, Salary
    val createdAt: Long = System.currentTimeMillis()
)