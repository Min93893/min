package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumPaymentScreen(onBack: () -> Unit, isDarkMode: Boolean) {
    val bgColor = if (isDarkMode) Color(0xFF121212) else Color(0xFFF7F9FC)
    val cardColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color.Black

    // Biến lưu phương thức thanh toán đang chọn
    var selectedMethod by remember { mutableStateOf("momo") }
    // Biến quản lý việc hiển thị màn hình QR
    var showQRCode by remember { mutableStateOf(false) }

    if (showQRCode) {
        // HIỂN THỊ MÀN HÌNH QR
        QRCodeScreen(onConfirm = {
            // Khi người dùng bấm "Tôi đã chuyển tiền xong"
            showQRCode = false
        })
    } else {
        // HIỂN THỊ GIAO DIỆN CHỌN PHƯƠNG THỨC
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Thanh toán Premium", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
                    }
                )
            },
            containerColor = bgColor
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Chọn phương thức thanh toán", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                Spacer(modifier = Modifier.height(20.dp))

                PaymentMethodItem("Ví MoMo", "momo", "🌸", selectedMethod == "momo", cardColor, textColor) { selectedMethod = "momo" }
                PaymentMethodItem("ZaloPay", "zalopay", "🔹", selectedMethod == "zalopay", cardColor, textColor) { selectedMethod = "zalopay" }
                PaymentMethodItem("Thẻ Ngân hàng", "bank", "💳", selectedMethod == "bank", cardColor, textColor) { selectedMethod = "bank" }

                Spacer(modifier = Modifier.height(30.dp))

                // NÚT MỞ MÀN HÌNH QR
                Button(
                    onClick = { showQRCode = true },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Thanh toán bằng mã QR 📸", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { /* Xử lý thanh toán các phương thức khác */ },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Xác nhận thanh toán", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun PaymentMethodItem(
    name: String,
    id: String,
    icon: String,
    isSelected: Boolean,
    cardColor: Color,
    textColor: Color,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onSelect() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF4A148C)) else null
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Text(name, modifier = Modifier.weight(1f), color = textColor, fontWeight = FontWeight.Medium)
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4A148C))
            }
        }
    }
}