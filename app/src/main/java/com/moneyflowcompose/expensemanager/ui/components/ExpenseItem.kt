package com.moneyflowcompose.expensemanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.data.Expense

@Composable
fun ExpenseItem(expense: Expense, onDeleteClick: () -> Unit) {
    // Tách lấy Emoji đầu tiên của Category để làm Icon tròn cho giống hình mẫu
    val emoji = expense.category.take(2).trim()
    val categoryName = expense.category.drop(2).trim()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Icon tròn chứa Emoji đại diện danh mục
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFF0F2F8), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            // 2. Nội dung text (Tên chi tiêu & Danh mục/Ngày)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1C24)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$categoryName • ${expense.date}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // 3. Số tiền chi tiêu hiển thị màu đỏ âm (-$$) y như hình mẫu
            Text(
                text = "-$$${expense.amount}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF3D00) // Màu đỏ rực rỡ trực quan
            )

            // 4. Nút xóa nhanh nếu người dùng bấm nhầm
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.LightGray
                )
            }
        }
    }
}