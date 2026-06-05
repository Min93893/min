package com.moneyflowcompose.expensemanager.data

// Định dạng dữ liệu gửi lên server
data class ExpenseRequest(
    val amount: Double,
    val category: String,
    val note: String
)

// Định dạng dữ liệu phản hồi từ server
data class ApiResponse(
    val status: String,
    val message: String
)