package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.ui.components.ExpenseItem
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(viewModel: ExpenseViewModel) {
    // Hiệu ứng chuyển động mượt mà khi danh sách tải lên lần đầu
    var isAnimationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60)
        isAnimationTriggered = true
    }

    // [GIỮ NGUYÊN HOÀN TOÀN KHAI BÁO BIẾN & LOGIC DIỄN GIẢI CỦA BẠN]
    val searchQuery = remember { mutableStateOf("") }
    val allExpenses = viewModel.expenses
    val filteredExpenses = allExpenses.filter {
        it.title.contains(searchQuery.value, ignoreCase = true) ||
                it.category.contains(searchQuery.value, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // Nền Slate siêu sạch cao cấp đồng bộ toàn hệ thống
    ) {
        // --- 1. LUXURY OBSIDIAN HEADER BLOCK (CÓ CHIỀU SÂU THỊ GIÁC) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                    ),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(top = 28.dp, bottom = 48.dp, start = 20.dp, end = 20.dp)
        ) {
            Column {
                Text(
                    text = viewModel.getString("recent_transactions"),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (viewModel.currentLanguage.value == "English")
                        "Track and manage your detailed logs"
                    else
                        "Theo dõi và quản lý chi tiết các bản ghi chi tiêu",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // --- 2. FLOATING PREMIUM SEARCH BAR (THANH TÌM KIẾM NỔI HIỆN ĐẠI) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp) // Đẩy thanh Search gối nhẹ lên khối Header tạo hiệu ứng lớp Layer cực nghệ
        ) {
            OutlinedTextField(
                value = searchQuery.value,
                onValueChange = { searchQuery.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                        spotColor = Color(0xFF6366F1).copy(alpha = 0.15f)
                    ),
                placeholder = {
                    val searchPlaceholder = if (viewModel.currentLanguage.value == "English") "Search transactions..." else "Tìm kiếm giao dịch..."
                    Text(searchPlaceholder, color = Color(0xFF94A3B8), fontSize = 14.sp)
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF6366F1)) },
                shape = RoundedCornerShape(18.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF6366F1), // Sáng viền xanh Indigo cực công nghệ khi chạm vào gõ
                    unfocusedBorderColor = Color.Transparent,
                    focusedLeadingIconColor = Color(0xFF6366F1),
                    unfocusedLeadingIconColor = Color(0xFF94A3B8)
                )
            )
        }

        // --- 3. ANIMATED TRANSACTION LIST OR EMPTY STATE ---
        AnimatedVisibility(
            visible = isAnimationTriggered,
            enter = fadeIn(animationSpec = tween(500)) + slideInVertically(animationSpec = tween(500), initialOffsetY = { 40 }),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (filteredExpenses.isEmpty()) {
                // NÂNG CẤP GIAO DIỆN TRỐNG (EMPTY STATE CARD) NHÌN ĐẦY ĐẶN CHUYÊN NGHIỆP
                Box(
                    modifier = Modifier.fillMaxSize().padding(bottom = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(76.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("📝", fontSize = 32.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (viewModel.currentLanguage.value == "English") "No history transactions found" else "Không tìm thấy lịch sử giao dịch nào",
                            color = Color(0xFF64748B),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (viewModel.currentLanguage.value == "English") "Try adjusting your search keywords" else "Hãy thử thay đổi từ khóa tìm kiếm của bạn",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // NÂNG CẤP KHOẢNG CÁCH LIST ĐỂ THOÁNG MẮT (SCANNABLE UX)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp) // Tăng từ 4.dp lên 10.dp để các ô Item có khoảng thở, không bị dính lẹo thô kệch
                ) {
                    items(filteredExpenses) { expense ->
                        ExpenseItem(
                            expense = expense,
                            onDeleteClick = { viewModel.deleteExpense(expense) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(100.dp)) // Khoảng đệm đáy cuộn mượt mà qua thanh TabBar
                    }
                }
            }
        }
    }
}