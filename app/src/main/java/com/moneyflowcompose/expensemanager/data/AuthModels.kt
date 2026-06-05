package com.moneyflowcompose.expensemanager.data

// Gói dữ liệu gửi từ Android lên Server
data class LoginRequest(
    val usernameOrEmail: String,
    val javaPasswordKey: String // Đồng bộ khóa định danh
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val javaPasswordKey: String
)

// Gói dữ liệu Server PHP trả về cho Android
data class AuthResponse(
    val success: Boolean,
    val message: String,
    val user: UserData?
)

data class UserData(
    val id: Int,
    val username: String,
    val email: String
)