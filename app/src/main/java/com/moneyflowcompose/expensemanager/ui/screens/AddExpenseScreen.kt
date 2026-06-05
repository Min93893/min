package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(viewModel: ExpenseViewModel, onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    // Hiệu ứng trượt lướt mượt mà khi mở màn hình nhập liệu
    var isAnimationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        isAnimationTriggered = true
    }

    // [GIỮ NGUYÊN HOÀN TOÀN TRẠNG THÁI GỐC CỦA BẠN]
    var amountText by remember { mutableStateOf("0.00") }
    var noteText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("Credit Card") }

    // Nâng cấp nhẹ bảng màu Category sang tone Pastel FinTech sang xịn mịn
    val categories = remember {
        listOf(
            CategoryData("Food", "🍔", Color(0xFF6366F1)),      // Indigo
            CategoryData("Transport", "🚗", Color(0xFF10B981)), // Mint
            CategoryData("Shopping", "🛍️", Color(0xFFF59E0B)),  // Amber
            CategoryData("Health", "💊", Color(0xFFEC4899))     // Pink
        )
    }
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    val currentDate = remember { SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // Nền Slate đồng bộ toàn hệ thống
            .verticalScroll(scrollState)
    ) {
        // --- 1. LUXURY OBSIDIAN HEADER (MÀN HÌNH NHẬP TIỀN SÂU THẲM) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)) // Tone Obsidian tối thượng
                    ),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(top = 20.dp, bottom = 38.dp)
        ) {
            Column {
                // Thanh điều hướng Back tinh tế
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable { onBack() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (viewModel.currentLanguage.value == "English") "Back" else "Quay lại",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (viewModel.currentLanguage.value == "English") "ENTER AMOUNT" else "NHẬP SỐ TIỀN THỰC TẾ",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Khu vực hiển thị số tiền lớn, sắc nét
                Text(
                    text = "$$amountText",
                    color = Color(0xFFFF453A), // Đỏ Coral rực rỡ, phản ánh đúng trạng thái Chi tiêu (Expense) trên nền Obsidian
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Khối nội dung thân dưới chạy hiệu ứng mượt mà
        AnimatedVisibility(
            visible = isAnimationTriggered,
            enter = fadeIn(animationSpec = tween(550)) + slideInVertically(animationSpec = tween(550), initialOffsetY = { 35 })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                // --- 2. PREMIUM SMOOTH DIGITAL KEYBOARD ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-20).dp)
                        .shadow(8.dp, shape = RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf(".", "0", "⌫")
                    )
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        keys.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { key ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clickable {
                                                // [GIỮ NGUYÊN HOÀN TOÀN LOGIC NÚT BẤM CỦA BẠN]
                                                if (key == "⌫") {
                                                    if (amountText.length > 1) amountText = amountText.dropLast(1)
                                                    else amountText = "0"
                                                } else {
                                                    if (amountText == "0" || amountText == "0.00") amountText = key
                                                    else amountText += key
                                                }
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (key == "⌫") Color(0xFFFFE4E6) else Color(0xFFF8FAFC) // Tô sắc hồng nhẹ cho nút xóa xóa điệu nghệ
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Text(
                                                text = key,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (key == "⌫") Color(0xFFE11D48) else Color(0xFF0F172A)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- 3. PREMIUM HORIZONTAL CATEGORY SELECTOR ---
                Text(
                    text = (if (viewModel.currentLanguage.value == "English") "SELECT CATEGORY" else "CHỌN DANH MỤC CHI TIÊU").uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) cat.color.copy(alpha = 0.08f) else Color.White
                            ),
                            border = if (isSelected) BorderStroke(1.5.dp, cat.color) else BorderStroke(0.5.dp, Color(0xFFE2E8F0)),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) cat.color.copy(alpha = 0.15f) else Color(0xFFF1F5F9),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(cat.icon, fontSize = 16.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = cat.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) cat.color else Color(0xFF334155),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // --- 4. DETAILS FORM INPUTS ---
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // DATE FIELD
                    // 1. Ô nhập DATE
                    OutlinedTextField(
                        value = currentDate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("DATE") },
                        trailingIcon = { Icon(Icons.Default.DateRange, null, tint = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

// 2. Ô nhập PAYMENT METHOD
                    OutlinedTextField(
                        value = selectedMethod,
                        onValueChange = { selectedMethod = it },
                        label = { Text("PAYMENT METHOD") },
                        leadingIcon = { Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) { Text("💳", fontSize = 16.sp) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

// 3. Ô nhập NOTES
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("NOTES (OPTIONAL)") },
                        placeholder = { Text("Add a note...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    // ATTACH RECEIPT BUTTON (Dạng thẻ dashed mờ nhã nhặn)
                    Surface(
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📷  ${if (viewModel.currentLanguage.value == "English") "Tap to attach receipt" else "Chụp/Đính kèm hóa đơn"}",
                                color = Color(0xFF475569),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- 5. LUXURY SAVE BUTTON (GRADIENT CRIMSON RED) ---
                    Button(
                        onClick = {
                            // [GIỮ NGUYÊN HOÀN TOÀN LOGIC LƯU DỮ LIỆU CỦA BẠN]
                            val amount = amountText.toDoubleOrNull() ?: 0.0
                            if (amount > 0) {
                                viewModel.addExpenseToServer(amount, selectedCategory.name, noteText) { success ->
                                    if (success) onBack()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = Color(0xFFEF4444),
                                spotColor = Color(0xFFEF4444)
                            ),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFEF4444), Color(0xFFDC2626)) // Dải màu Đỏ Đậm chất lừ, đồng điệu với số tiền hiển thị ở Header
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (viewModel.currentLanguage.value == "English") "Save Expense" else "Ghi Nhận Chi Tiêu",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// Giữ nguyên Data Class mẫu cấu trúc của bạn bên dưới cùng file
data class CategoryData(val name: String, val icon: String, val color: Color)