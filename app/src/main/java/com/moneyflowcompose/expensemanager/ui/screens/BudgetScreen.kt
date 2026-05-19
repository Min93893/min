package com.moneyflowcompose.expensemanager.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel

@Composable
fun BudgetScreen(viewModel: ExpenseViewModel) {
    val scrollState = rememberScrollState()

    // Giả định Health là 600.0 y như mẫu của bạn trước đó
    val totalBudgetLimit = viewModel.budgetFood.value + viewModel.budgetTransport.value + viewModel.budgetShopping.value + 600.0

    val totalSpent = remember(viewModel.expenses.size) { viewModel.getTotalExpense() }
    val foodSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Ăn uống") }
    val transportSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Di chuyển") }
    val shoppingSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Mua sắm") }
    val healthSpent = remember(viewModel.expenses.size) { viewModel.getExpenseByCategory("Health") }

    val totalProgress = if (totalBudgetLimit > 0) (totalSpent / totalBudgetLimit).toFloat() else 0f
    val remainingBudget = totalBudgetLimit - totalSpent
    val totalPercentUsed = (totalProgress * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC)) // Nền xám nhẹ sang trọng đồng bộ toàn app
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ĐÃ SỬA: "Budget" -> dùng từ khóa "budget" động
            Text(
                text = viewModel.getString("budget"),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C24)
            )
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFF4))
            ) {
                Text(
                    text = "March 2026 🔽",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color(0xFF1A1C24)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF4D66FF))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // ĐÃ SỬA: "Total Monthly Budget" -> dùng từ khóa động (Ở đây mượn tạm "budget_settings" hoặc bạn có thể custom thêm)
                Text(
                    text = viewModel.getString("budget_settings"),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$$totalSpent / $$totalBudgetLimit",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Thanh tiến trình tổng
                LinearProgressIndicator(
                    progress = { totalProgress.coerceAtMost(1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // ĐÃ SỬA: "used" -> dịch động từ "spent"
                    Text(
                        text = "$totalPercentUsed% ${viewModel.getString("spent").lowercase()}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )

                    // ĐÃ SỬA: Phần còn lại hoặc vượt hạn mức ngân sách theo ngôn ngữ
                    val remainingText = if (remainingBudget >= 0) {
                        "$$remainingBudget ${viewModel.getString("remaining").lowercase()}"
                    } else {
                        if (viewModel.currentLanguage.value == "English") {
                            "$${-remainingBudget} overbudget!"
                        } else {
                            "Vượt quá $${-remainingBudget}!"
                        }
                    }
                    Text(
                        text = remainingText,
                        color = if (remainingBudget >= 0) Color.White.copy(alpha = 0.9f) else Color(0xFFFFCDD2),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        // ĐÃ SỬA: "Category Budgets" -> dùng từ khóa "category" động
        Text(
            text = viewModel.getString("category"),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(8.dp))

        // ĐÃ SỬA: Tên các danh mục bên dưới lấy trực tiếp từ từ điển đa ngôn ngữ của ViewModel
        BudgetCategoryCard(
            icon = "🍔",
            name = viewModel.getString("cat_food").replace("🍕 ", ""),
            spent = foodSpent,
            budget = viewModel.budgetFood.value,
            viewModel = viewModel
        )

        BudgetCategoryCard(
            icon = "🚗",
            name = viewModel.getString("cat_transport").replace("🚗 ", ""),
            spent = transportSpent,
            budget = viewModel.budgetTransport.value,
            viewModel = viewModel
        )

        BudgetCategoryCard(
            icon = "🛍️",
            name = viewModel.getString("cat_shopping").replace("🛍️ ", ""),
            spent = shoppingSpent,
            budget = viewModel.budgetShopping.value,
            viewModel = viewModel
        )

        BudgetCategoryCard(
            icon = "💊",
            name = if (viewModel.currentLanguage.value == "English") "Health" else "Sức khỏe",
            spent = healthSpent,
            budget = 600.0,
            viewModel = viewModel
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun BudgetCategoryCard(icon: String, name: String, spent: Double, budget: Double, viewModel: ExpenseViewModel) {
    val progress = if (budget > 0) (spent / budget).toFloat() else 0f
    val percent = (progress * 100).toInt()
    val isOver = spent > budget

    val barColor = when {
        isOver -> Color(0xFFFF3D00)
        percent >= 80 -> Color(0xFFFFB300)
        else -> Color(0xFF00E676)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = icon, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1C24))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when {
                            isOver -> "❌ "
                            percent >= 80 -> "⚠️ "
                            else -> "✅ "
                        },
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$percent%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = barColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // ĐÃ SỬA: Chữ "of" -> thay đổi theo ngôn ngữ "Đã tiêu / Tổng"
                val spentOfBudgetText = if (viewModel.currentLanguage.value == "English") {
                    "$$spent of $$budget"
                } else {
                    "Đã tiêu $$spent trên $$budget"
                }
                Text(text = spentOfBudgetText, fontSize = 13.sp, color = Color.Gray)

                if (isOver) {
                    // ĐÃ SỬA: chữ "over!" khi vượt chi tiêu
                    val overText = if (viewModel.currentLanguage.value == "English") {
                        "-$${spent - budget} over!"
                    } else {
                        "Vượt -$${spent - budget}!"
                    }
                    Text(
                        text = overText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF3D00)
                    )
                } else {
                    // ĐÃ SỬA: chữ "left" -> "còn lại" dựa trên từ khóa hệ thống
                    Text(
                        text = "$${budget - spent} ${viewModel.getString("remaining").lowercase()}",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress.coerceAtMost(1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = barColor,
                trackColor = Color(0xFFEFEFF4),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}