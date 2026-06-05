package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel
import kotlinx.coroutines.delay

@Composable
fun BudgetScreen(viewModel: ExpenseViewModel) {
    val scrollState = rememberScrollState()

    // Kích hoạt hiệu ứng mượt mà khi người dùng vừa chuyển qua tab Hạn mức
    var isAnimationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        isAnimationTriggered = true
    }

    // [GIỮ NGUYÊN HOÀN TOÀN LOGIC DỮ LIỆU CỦA BẠN]
    val totalBudgetLimit = viewModel.budgetFood.value + viewModel.budgetTransport.value + viewModel.budgetShopping.value + 600.0
    val totalSpent = remember(viewModel.expenses.size) { viewModel.getTotalExpense() }
    val foodSpent = viewModel.foodSpentState.value
    val transportSpent = viewModel.transportSpentState.value
    val shoppingSpent = viewModel.shoppingSpentState.value
    val healthSpent = viewModel.budgetHealth.value

    val totalProgress = if (totalBudgetLimit > 0) (totalSpent / totalBudgetLimit).toFloat() else 0f
    val remainingBudget = totalBudgetLimit - totalSpent
    val totalPercentUsed = (totalProgress * 100).toInt()

    // Hiệu ứng chạy thanh tiến trình tổng mượt mà từ 0% đến đích
    val animatedTotalProgress by animateFloatAsState(
        targetValue = if (isAnimationTriggered) totalProgress.coerceAtMost(1f) else 0f,
        animationSpec = tween(durationMillis = 1000)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // Nền Slate siêu sạch, cao cấp đồng bộ toàn hệ thống
            .verticalScroll(scrollState)
    ) {
        // --- 1. PREMIUM EDGE-TO-EDGE OBSIDIAN HEADER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                    ),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(top = 28.dp, bottom = 54.dp, start = 20.dp, end = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.getString("budget"),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )

                    // Dropdown hiển thị thời gian cách điệu thanh lịch
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.15f))
                    ) {
                        Text(
                            text = "March 2026  ▼",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Toàn bộ khối nội dung bên dưới được bọc hiệu ứng dịch chuyển êm mắt
        AnimatedVisibility(
            visible = isAnimationTriggered,
            enter = fadeIn(animationSpec = tween(600)) + slideInVertically(animationSpec = tween(600), initialOffsetY = { 30 })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                // --- 2. HERO TOTAL MONTHLY BUDGET CARD (GRADIENT NEON GLOW) ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-28).dp)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = Color(0xFF4F46E5),
                            spotColor = Color(0xFF4F46E5)
                        ),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4F46E5), Color(0xFF6366F1)) // Cặp màu Indigo pha trộn cực nghệ thuật
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column {
                            Text(
                                text = viewModel.getString("budget_settings").uppercase(),
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "$$totalSpent",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = " / $$totalBudgetLimit",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            LinearProgressIndicator(
                                progress = { animatedTotalProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.2f),
                                strokeCap = StrokeCap.Round
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$totalPercentUsed% ${viewModel.getString("spent").lowercase()}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                val remainingText = if (remainingBudget >= 0) {
                                    "$$remainingBudget ${viewModel.getString("remaining").lowercase()}"
                                } else {
                                    if (viewModel.currentLanguage.value == "English") {
                                        "$${-remainingBudget} overbudget!"
                                    } else {
                                        "Vượt quá $${-remainingBudget}!"
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (remainingBudget >= 0) Color.White.copy(alpha = 0.12f) else Color(0xFFFFE4E6).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = remainingText,
                                        color = if (remainingBudget >= 0) Color.White else Color(0xFFFECDD3),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // --- 3. SECTION: CATEGORY BUDGETS ---
                Text(
                    text = viewModel.getString("category").uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B), // Slate Grey định danh nhóm rõ ràng, scannable tốt
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Danh sách thẻ danh mục (Đã bọc Badge, khóa dòng chữ chống tràn bug layout)
                BudgetCategoryCard(
                    icon = "🍔",
                    name = viewModel.getString("cat_food").replace("🍕 ", ""),
                    spent = foodSpent,
                    budget = viewModel.budgetFood.value,
                    themeColor = Color(0xFF6366F1),
                    viewModel = viewModel
                )

                BudgetCategoryCard(
                    icon = "🚗",
                    name = viewModel.getString("cat_transport").replace("🚗 ", ""),
                    spent = transportSpent,
                    budget = viewModel.budgetTransport.value,
                    themeColor = Color(0xFF10B981),
                    viewModel = viewModel
                )

                BudgetCategoryCard(
                    icon = "🛍️",
                    name = viewModel.getString("cat_shopping").replace("🛍️ ", ""),
                    spent = shoppingSpent,
                    budget = viewModel.budgetShopping.value,
                    themeColor = Color(0xFFF59E0B),
                    viewModel = viewModel
                )

                BudgetCategoryCard(
                    icon = "💊",
                    name = if (viewModel.currentLanguage.value == "English") "Health" else "Sức khỏe",
                    spent = healthSpent,
                    budget = 600.0,
                    themeColor = Color(0xFFEC4899), // Hồng mâm xôi thời thượng cho danh mục Y tế
                    viewModel = viewModel
                )

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun BudgetCategoryCard(
    icon: String,
    name: String,
    spent: Double,
    budget: Double,
    themeColor: Color,
    viewModel: ExpenseViewModel
) {
    val progress = if (budget > 0) (spent / budget).toFloat() else 0f
    val percent = (progress * 100).toInt()
    val isOver = spent > budget

    // Tinh chỉnh thang màu hệ thống thiết kế cao cấp (Thay cho mã màu nguyên bản chói mắt cũ)
    val barColor = when {
        isOver -> Color(0xFFE11D48)       // Crimson Red quý phái khi vượt hạn mức
        percent >= 80 -> Color(0xFFF59E0B) // Amber Gold cảnh báo
        else -> themeColor                 // Đồng bộ theo màu sắc định danh của từng cấu hình danh mục
    }

    // Hiệu ứng tăng tiến trình mượt mà riêng lẻ cho từng mục
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceAtMost(1f),
        animationSpec = tween(durationMillis = 850)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    // Thêm khung nền mờ tròn tinh tế (Icon Badge Background)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = themeColor.copy(alpha = 0.08f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text(text = icon, fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Trạng thái Check trực quan
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isOver -> Color(0xFFFFE4E6)
                        percent >= 80 -> Color(0xFFFEF3C7)
                        else -> Color(0xFFD1FAE5)
                    }
                ) {
                    Text(
                        text = "${if (isOver) "✕" else if (percent >= 80) "⚠️" else "✓"} $percent%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = barColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val spentOfBudgetText = if (viewModel.currentLanguage.value == "English") {
                    "$$spent of $$budget"
                } else {
                    "Đã tiêu $$spent trên $$budget"
                }
                Text(
                    text = spentOfBudgetText,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )

                if (isOver) {
                    val overText = if (viewModel.currentLanguage.value == "English") {
                        "-$${(spent - budget).toInt()} over!"
                    } else {
                        "Vượt -$${(spent - budget).toInt()}!"
                    }
                    Text(
                        text = overText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE11D48)
                    )
                } else {
                    Text(
                        text = "$${(budget - spent).toInt()} ${viewModel.getString("remaining").lowercase()}",
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Thanh tiến trình bo tròn mềm mại kiểu dáng Apple Wallet
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = barColor,
                trackColor = Color(0xFFF1F5F9),
                strokeCap = StrokeCap.Round
            )
        }
    }
}