package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel

@Composable
fun HomeScreen(viewModel: ExpenseViewModel) {
    val scrollState = rememberScrollState()

    // Lấy số tiền thu nhập tĩnh từ ViewModel
    val income = viewModel.totalIncome.value

    // THEO DÕI THỜI GIAN THỰC: Khi kích thước (size) của danh sách expenses thay đổi (do thêm/xoá),
    // toàn bộ các thông số tính toán chi tiêu dưới đây sẽ tự động chạy lại để cập nhật sơ đồ!
    val totalExpense = remember(viewModel.expenses.size) { viewModel.getTotalExpense() }
    val foodSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Ăn uống") }
    val transportSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Di chuyển") }
    val shoppingSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Mua sắm") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC)) // Nền xám nhẹ sang trọng
            .verticalScroll(scrollState)
    ) {
        // --- PHẦN HEADER MÀU TÍM ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0xFF6200EE),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(top = 24.dp, bottom = 48.dp, start = 20.dp, end = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ĐÃ SỬA: Dùng "home" để hiển thị tiêu đề động (Dashboard / Trang chủ)
                Text(text = "${viewModel.getString("home")} 📊", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(text = "9:41", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }
        }

        // --- PHẦN KHỐI THU NHẬP & CHI TIÊU NẰM ĐÈ LÊN HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-24).dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thẻ Income
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // ĐÃ SỬA: "💚 Income" -> Dynamic string
                    Text(text = "💚 ${viewModel.getString("income")}", color = Color.Gray, fontSize = 14.sp)
                    Text(text = "$$income", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00C853))
                }
            }
            // Thẻ Expenses (Tự động cập nhật số tiền hiển thị)
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // ĐÃ SỬA: "🔴 Expenses" -> Dynamic string
                    Text(text = "🔴 ${viewModel.getString("expense")}", color = Color.Gray, fontSize = 14.sp)
                    Text(text = "$$totalExpense", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF3D00))
                }
            }
        }

        // --- PHẦN SPENDING OVERVIEW (BIỂU ĐỒ TRÒN THỜI GIAN THỰC) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // ĐÃ SỬA: "Spending Overview" -> Dynamic string
                Text(text = viewModel.getString("recent_transactions"), fontSize = 18.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(24.dp))

                // Vẽ biểu đồ tròn bằng Canvas dựa trên số liệu vừa cập nhật
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                        Canvas(modifier = Modifier.size(120.dp)) {
                            val strokeWidth = 40f
                            val total = if (totalExpense == 0.0) 1.0 else totalExpense
                            val angleFood = (foodSpent / total * 360).toFloat()
                            val angleTransport = (transportSpent / total * 360).toFloat()
                            val angleShopping = (shoppingSpent / total * 360).toFloat()
                            val angleOther = 360f - (angleFood + angleTransport + angleShopping)

                            drawArc(Color(0xFF7C4DFF), -90f, angleFood, false, style = Stroke(strokeWidth), size = Size(size.width, size.height))
                            drawArc(Color(0xFF00E676), -90f + angleFood, angleTransport, false, style = Stroke(strokeWidth), size = Size(size.width, size.height))
                            drawArc(Color(0xFFFFB300), -90f + angleFood + angleTransport, angleShopping, false, style = Stroke(strokeWidth), size = Size(size.width, size.height))
                            if (angleOther > 0) {
                                drawArc(Color(0xFF00B0FF), -90f + angleFood + angleTransport + angleShopping, angleOther, false, style = Stroke(strokeWidth), size = Size(size.width, size.height))
                            }
                        }
                        Text(text = "$$totalExpense", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Chú thích màu sắc biểu đồ (ĐÃ SỬA: Chuyển các chữ chú thích sang từ khóa đa ngôn ngữ động)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    IndicatorItem(color = Color(0xFF7C4DFF), text = viewModel.getString("cat_food").replace("🍕 ", ""))
                    IndicatorItem(color = Color(0xFF00E676), text = viewModel.getString("cat_transport").replace("🚗 ", ""))
                    IndicatorItem(color = Color(0xFFFFB300), text = viewModel.getString("cat_shopping").replace("🛍️ ", ""))
                }
            }
        }

        // --- PHẦN BUDGET OVERVIEW (TIẾN TRÌNH NGÂN SÁCH THỜI GIAN THỰC) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // ĐÃ SỬA: "Budget Overview" -> Dynamic string
                Text(text = viewModel.getString("budget_settings"), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

                // Thanh Ngân sách 1: Food (ĐÃ SỬA: Tên hiển thị đa ngôn ngữ)
                BudgetItem(
                    icon = "🍕",
                    name = viewModel.getString("cat_food").replace("🍕 ", ""),
                    spent = foodSpent,
                    budget = viewModel.budgetFood.value,
                    color = Color(0xFFFFB300)
                )

                // Thanh Ngân sách 2: Transport (ĐÃ SỬA: Tên hiển thị đa ngôn ngữ)
                BudgetItem(
                    icon = "🚗",
                    name = viewModel.getString("cat_transport").replace("🚗 ", ""),
                    spent = transportSpent,
                    budget = viewModel.budgetTransport.value,
                    color = Color(0xFF00E676)
                )

                // Thanh Ngân sách 3: Shopping (ĐÃ SỬA: Tên hiển thị đa ngôn ngữ)
                BudgetItem(
                    icon = "🛍️",
                    name = viewModel.getString("cat_shopping").replace("🛍️ ", ""),
                    spent = shoppingSpent,
                    budget = viewModel.budgetShopping.value,
                    color = Color(0xFFFF3D00)
                )

                // Kiểm tra vượt ngân sách Shopping
                if (shoppingSpent > viewModel.budgetShopping.value) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // ĐÃ SỬA: Chuỗi thông báo ghép động theo ngôn ngữ đã chọn
                        val warningText = if (viewModel.currentLanguage.value == "English") {
                            "⚠️ Shopping budget exceeded by $${shoppingSpent - viewModel.budgetShopping.value}"
                        } else {
                            "⚠️ Ngân sách mua sắm đã vượt quá $${shoppingSpent - viewModel.budgetShopping.value}"
                        }
                        Text(
                            text = warningText,
                            color = Color(0xFFC62828),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(70.dp))
    }
}

@Composable
fun IndicatorItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun BudgetItem(icon: String, name: String, spent: Double, budget: Double, color: Color) {
    val progress = if (budget > 0) (spent / budget).toFloat() else 0f
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "$icon $name", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = "$$spent / $$budget", fontSize = 14.sp, color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceAtMost(1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = Color(0xFFEEEEEE),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}