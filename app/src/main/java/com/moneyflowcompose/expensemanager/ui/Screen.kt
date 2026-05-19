package com.moneyflowcompose.expensemanager.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Login : Screen("login", "Đăng nhập")
    object Register : Screen("register", "Đăng ký")

    // Cập nhật 4 tab chuẩn chỉnh như thanh điều hướng dưới đáy hình mẫu 2
    object Home : Screen("home", "HOME", Icons.Default.Home)
    object History : Screen("history", "HISTORY", Icons.Default.List)
    object Budget : Screen("budget", "BUDGET", Icons.Default.DateRange)
    object Profile : Screen("profile", "PROFILE", Icons.Default.AccountCircle)
}