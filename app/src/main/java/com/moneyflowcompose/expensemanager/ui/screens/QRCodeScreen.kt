package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QRCodeScreen(onConfirm: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quét mã QR để thanh toán", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(20.dp))

        // Bạn có thể đặt Image ở đây. Tạm thời dùng Card làm khung
        Card(modifier = Modifier.size(250.dp)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("https://www.deheus.com.vn/siteassets/claras-lib/img-news/phong-tranh-cac-benh-thuong-gap-o-bo-thit-thumbnail.png")
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("Tôi đã chuyển tiền xong")
        }
    }
}