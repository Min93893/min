package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PremiumScreen(onBack: () -> Unit, isDarkMode: Boolean) {
    // Biến trạng thái để chuyển đổi giữa màn hình giới thiệu và màn hình thanh toán
    var showPayment by remember { mutableStateOf(false) }

    if (showPayment) {
        // Gọi màn hình thanh toán bạn đã tạo
        PremiumPaymentScreen(onBack = { showPayment = false }, isDarkMode = isDarkMode)
    } else {
        // Giao diện giới thiệu Premium
        val bgColor = if (isDarkMode) Color(0xFF121212) else Color(0xFFF7F9FC)
        val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("👑", fontSize = 80.sp, modifier = Modifier.padding(top = 60.dp))

            Text(
                text = "Premium Plan",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = textColor
            )

            Text(
                text = "Trải nghiệm quản lý tài chính đỉnh cao",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            val benefits = listOf(
                "🚀 Không giới hạn giao dịch",
                "📊 Xuất báo cáo PDF/Excel chuyên nghiệp",
                "☁️ Sao lưu đám mây tự động",
                "🎨 Mở khóa toàn bộ màu sắc chủ đề"
            )

            benefits.forEach { benefit ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
                    )
                ) {
                    Text(
                        text = benefit,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Nút mua hàng: Đã sửa onClick để mở màn hình thanh toán
            Button(
                onClick = { showPayment = true },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Nâng cấp ngay - 49.000đ/tháng", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            TextButton(
                onClick = onBack,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Text("Quay lại", color = Color.Gray)
            }
        }
    }
}