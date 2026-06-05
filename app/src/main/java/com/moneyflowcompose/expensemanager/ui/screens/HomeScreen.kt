package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(viewModel: ExpenseViewModel) {
    val scrollState = rememberScrollState()

    // Trạng thái kích hoạt hiệu ứng chuyển động khi API đẩy số liệu về
    var isAnimationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(key1 = viewModel.totalMonthExpense.value) {
        delay(120)
        isAnimationTriggered = true
    }

    // Kết nối mượt mà dữ liệu từ API thông qua ViewModel
    val totalExpense = viewModel.totalMonthExpense.value
    val foodSpent = viewModel.foodSpentState.value
    val transportSpent = viewModel.transportSpentState.value
    val shoppingSpent = viewModel.shoppingSpentState.value

    val totalCalculated = foodSpent + transportSpent + shoppingSpent
    val otherSpent = (totalExpense - totalCalculated).coerceAtLeast(0.0)

    val shareFood = if (totalExpense > 0) (foodSpent / totalExpense).toFloat() else 0f
    val shareTransport = if (totalExpense > 0) (transportSpent / totalExpense).toFloat() else 0f
    val shareShopping = if (totalExpense > 0) (shoppingSpent / totalExpense).toFloat() else 0f
    val shareOther = if (totalExpense > 0) (otherSpent / totalExpense).toFloat() else 0f

    val chartProgressAnimation by animateFloatAsState(
        targetValue = if (isAnimationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 1100)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // Nền Slate siêu sạch, tôn thiết kế của các khối chức năng
            .verticalScroll(scrollState)
    ) {
        // --- 1. LUXURY COLD OBSIDIAN HEADER (KHÔNG GIAN NỀN SÂU THẲM) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)) // Mảng màu Obsidian sẫm thanh lịch
                    ),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(top = 28.dp, bottom = 48.dp, start = 20.dp, end = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Welcome back,",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${viewModel.userName.value} 👋",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (viewModel.isPremium) Color(0xFFF59E0B).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.border(
                            0.5.dp,
                            if (viewModel.isPremium) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.2f),
                            RoundedCornerShape(12.dp)
                        )
                    ) {
                        Text(
                            text = if (viewModel.isPremium) "👑 PREMIUM" else "FREE ACCOUNT",
                            color = if (viewModel.isPremium) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.9f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // THẺ HIỂN THỊ SỐ DƯ (ĐÃ ĐƯỢC XÓA SẠCH HỘP ĐEN ẨN, TRONG SUỐT HOÀN HẢO)
                AnimatedVisibility(
                    visible = isAnimationTriggered,
                    enter = fadeIn(animationSpec = tween(500)) + slideInVertically(animationSpec = tween(500), initialOffsetY = { 25 })
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        // containerColor dùng tone trắng pha trong suốt mờ mịn, tuyệt đối không tạo viền đen bên trong chữ
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.07f)),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Transparent) // Ép hàng ngang trong suốt hoàn toàn
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.background(Color.Transparent)) { // Ép cột trong suốt
                                Text(
                                    text = viewModel.getString("total_balance").uppercase(),
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "$${viewModel.totalIncome.value}",
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.background(Color.Transparent) // Xóa bỏ triệt để bóng mờ đen quanh chữ
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(42.dp)
                                    .background(Color.White.copy(alpha = 0.12f))
                            )

                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.background(Color.Transparent)
                            ) {
                                Text(
                                    text = viewModel.getString("expense").uppercase(),
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "$$totalExpense",
                                    color = Color(0xFFFF453A), // Màu đỏ Apple System sắc sảo, tương phản nổi bật trên nền kính mờ
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.background(Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 2. SECTION: RECENT TRANSACTIONS (KHÔNG VỠ CHỮ, CHUẨN KÍCH THƯỚC) ---
        AnimatedVisibility(
            visible = isAnimationTriggered,
            enter = fadeIn(animationSpec = tween(600, delayMillis = 100)) + slideInVertically(animationSpec = tween(600, delayMillis = 100), initialOffsetY = { 35 })
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-24).dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = viewModel.getString("recent_transactions"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier.size(115.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 22f
                                var startAngle = -90f

                                val colors = listOf(Color(0xFF6366F1), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFF94A3B8))
                                val shares = listOf(shareFood, shareTransport, shareShopping, shareOther)

                                for (i in shares.indices) {
                                    val sweepAngle = shares[i] * 360f * chartProgressAnimation
                                    if (sweepAngle > 0) {
                                        drawArc(
                                            color = colors[i],
                                            startAngle = startAngle,
                                            sweepAngle = sweepAngle,
                                            useCenter = false,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                        startAngle += sweepAngle
                                    }
                                }

                                if (totalExpense == 0.0) {
                                    drawArc(
                                        color = Color(0xFFE2E8F0),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Total",
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$${totalExpense.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(20.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            LegendItemRow(color = Color(0xFF6366F1), label = viewModel.getString("cat_food").replace("🍕 ", ""), amount = foodSpent)
                            LegendItemRow(color = Color(0xFF10B981), label = viewModel.getString("cat_transport").replace("🚗 ", ""), amount = transportSpent)
                            LegendItemRow(color = Color(0xFFF59E0B), label = viewModel.getString("cat_shopping").replace("🛍️ ", ""), amount = shoppingSpent)
                            LegendItemRow(color = Color(0xFF94A3B8), label = if (viewModel.currentLanguage.value == "English") "Other" else "Khác", amount = otherSpent)
                        }
                    }
                }
            }
        }

        // --- 3. SECTION: BUDGET SETTINGS (ĐẬM NÉT, RÕ RÀNG) ---
        AnimatedVisibility(
            visible = isAnimationTriggered,
            enter = fadeIn(animationSpec = tween(600, delayMillis = 200)) + slideInVertically(animationSpec = tween(600, delayMillis = 200), initialOffsetY = { 45 })
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = viewModel.getString("budget_settings"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    ModernBudgetItem(
                        icon = "🍕",
                        name = viewModel.getString("cat_food").replace("🍕 ", ""),
                        spent = foodSpent,
                        budget = viewModel.budgetFood.value,
                        color = Color(0xFF6366F1),
                        viewModel = viewModel
                    )

                    ModernBudgetItem(
                        icon = "🚗",
                        name = viewModel.getString("cat_transport").replace("🚗 ", ""),
                        spent = transportSpent,
                        budget = viewModel.budgetTransport.value,
                        color = Color(0xFF10B981),
                        viewModel = viewModel
                    )

                    ModernBudgetItem(
                        icon = "🛍️",
                        name = viewModel.getString("cat_shopping").replace("🛍️ ", ""),
                        spent = shoppingSpent,
                        budget = viewModel.budgetShopping.value,
                        color = Color(0xFFF59E0B),
                        viewModel = viewModel
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun LegendItemRow(color: Color, label: String, amount: Double) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                color = Color(0xFF475569),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "$${amount.toInt()}",
            fontSize = 13.sp,
            color = Color(0xFF0F172A),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun ModernBudgetItem(icon: String, name: String, spent: Double, budget: Double, color: Color, viewModel: ExpenseViewModel) {
    val progress = if (budget > 0) (spent / budget).toFloat() else 0f
    val isOver = spent > budget

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceAtMost(1f),
        animationSpec = tween(durationMillis = 900)
    )

    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = 0.08f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(text = icon, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (viewModel.currentLanguage.value == "English") "$spent of $budget spent" else "Đã tiêu $spent trên $budget",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isOver) Color(0xFFFFE4E6) else Color(0xFFD1FAE5)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isOver) "OVER" else "${(progress * 100).toInt()}%",
                        color = if (isOver) Color(0xFFE11D48) else Color(0xFF059669),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = if (isOver) Color(0xFFE11D48) else color,
            trackColor = Color(0xFFF1F5F9),
            strokeCap = StrokeCap.Round
        )
    }
}