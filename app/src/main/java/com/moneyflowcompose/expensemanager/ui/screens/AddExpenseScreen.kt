package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(viewModel: ExpenseViewModel, onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    var amountText by remember { mutableStateOf("0.00") }
    var noteText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("Credit Card") }

    val categories = listOf(
        CategoryData("Food", "🍔", Color(0xFFFFB300)),
        CategoryData("Transport", "🚗", Color(0xFF00E676)),
        CategoryData("Shopping", "🛍️", Color(0xFF00B0FF)),
        CategoryData("Health", "💊", Color(0xFFFF5252))
    )
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    val currentDate = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .verticalScroll(scrollState)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFD32F2F)) // Màu đỏ chuẩn
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.clickable { onBack() }
                )
                Text("Back", color = Color.White, modifier = Modifier.padding(start = 8.dp))
            }
            Text(
                "Enter Amount",
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Text(
                "$$amountText",
                color = Color.White,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Card(
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "⌫")
            )
            Column(modifier = Modifier.padding(8.dp)) {
                keys.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            TextButton(
                                onClick = {
                                    if (key == "⌫") {
                                        if (amountText.length > 1) amountText = amountText.dropLast(1)
                                        else amountText = "0"
                                    } else {
                                        if (amountText == "0" || amountText == "0.00") amountText = key
                                        else amountText += key
                                    }
                                },
                                modifier = Modifier.weight(1f).height(60.dp)
                            ) {
                                Text(key, fontSize = 24.sp, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Card(
                    modifier = Modifier.weight(1f).clickable { selectedCategory = cat },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) cat.color.copy(alpha = 0.1f) else Color.White
                    ),
                    border = if (isSelected) BorderStroke(2.dp, cat.color) else null
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(cat.icon, fontSize = 24.sp)
                        Text(cat.name, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            OutlinedTextField(
                value = currentDate,
                onValueChange = {},
                readOnly = true,
                label = { Text("DATE") },
                trailingIcon = { Icon(Icons.Default.DateRange, null) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = selectedMethod,
                onValueChange = { selectedMethod = it },
                label = { Text("PAYMENT METHOD") },
                leadingIcon = { Text("💳", modifier = Modifier.padding(start = 8.dp)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("NOTES (OPTIONAL)") },
                placeholder = { Text("Add a note...") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("📷 Tap to attach receipt", color = Color.Gray)
            }

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        viewModel.addExpense(
                            title = if (noteText.isBlank()) "Chi tiêu ${selectedCategory.name}" else noteText,
                            amount = amount,
                            category = selectedCategory.name,
                            date = currentDate
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("💾 Save Expense", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
data class CategoryData(val name: String, val icon: String, val color: Color)