package com.moneyflowcompose.expensemanager.data

import java.util.UUID

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,        // Tên khoản chi (Ví dụ: Mua cơm, Tiền xăng)
    val amount: Double,       // Số tiền chi ra
    val category: String,     // Danh mục (Ăn uống, Di chuyển...)
    val date: String          // Ngày tháng thực hiện chi tiêu
)