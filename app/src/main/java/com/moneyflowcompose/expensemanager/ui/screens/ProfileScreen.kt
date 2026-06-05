package com.moneyflowcompose.expensemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel

@Composable
fun ProfileScreen(viewModel: ExpenseViewModel) {
    // ... ở trong hàm ProfileScreen
    var showSavingsGoals by remember { mutableStateOf(false) }
    var showPremium by remember { mutableStateOf(false) }

// CHUYỂN DÒNG NÀY LÊN ĐÂY (trước khi dùng trong if)
    val isDarkMode by viewModel.isDarkMode

    if (showPremium) {
        // Bây giờ thì 'isDarkMode' ở đây sẽ không còn báo lỗi nữa
        PremiumScreen(onBack = { showPremium = false }, isDarkMode = isDarkMode)
    } else if (showSavingsGoals) {
        // ...
    } else {
        // ... toàn bộ nội dung Column của bạn vẫn giữ nguyên ở đây
        val scrollState = rememberScrollState()
        val appColor = Color(viewModel.primaryAppColor.value)

        val userName by viewModel.userName
        val userEmail by viewModel.userEmail
        val currentCurrency by viewModel.currentCurrency
        val currentLanguage by viewModel.currentLanguage
        val isDarkMode by viewModel.isDarkMode

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDarkMode) Color(0xFF121212) else Color(0xFFF7F9FC))
                .verticalScroll(scrollState)
        ) {
            // --- 1. HEADER PROFILE ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = appColor,
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(top = 40.dp, bottom = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            modifier = Modifier.size(48.dp),
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = userName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(text = userEmail, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        shape = RoundedCornerShape(50.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Free Plan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            // --- NÚT PREMIUM MỚI ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .clickable { showPremium = true },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Nâng cấp Premium", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Mở khóa toàn bộ tính năng cao cấp", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 2. KHỐI CÀI ĐẶT TÀI KHOẢN (ACCOUNT) ---
            ProfileSectionTitle(title = viewModel.getString("account"), isDarkMode = isDarkMode)
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Default.AccountBox,
                        title = viewModel.getString("edit_profile"),
                        subtitle = viewModel.getString("edit_profile_sub"),
                        isDarkMode = isDarkMode,
                        currentCurrency = currentCurrency
                    ) {}
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

                    ProfileMenuItem(
                        icon = Icons.Default.Refresh,
                        title = viewModel.getString("currency"),
                        subtitle = if (currentCurrency == "USD") "USD - US Dollar" else "VND - Việt Nam Đồng",
                        isDarkMode = isDarkMode,
                        currentCurrency = currentCurrency
                    ) {
                        viewModel.toggleCurrency()
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

                    ProfileMenuItem(
                        icon = Icons.Default.List,
                        title = viewModel.getString("language"),
                        subtitle = "${viewModel.getString("language")}: $currentLanguage",
                        isDarkMode = isDarkMode,
                        currentCurrency = currentCurrency
                    ) {
                        viewModel.toggleLanguage()
                    }
                }
            }

            // --- 3. KHỐI TÙY CHỈNH GIAO DIỆN (APPEARANCE) ---
            ProfileSectionTitle(title = viewModel.getString("appearance"), isDarkMode = isDarkMode)
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(36.dp).background(appColor.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = appColor, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = viewModel.getString("dark_mode"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (isDarkMode) Color.White else Color(0xFF1A1C24))
                                Text(text = viewModel.getString("switch_theme"), fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Switch(checked = isDarkMode, onCheckedChange = { viewModel.isDarkMode.value = it })
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

                    ProfileMenuItem(
                        icon = Icons.Default.Settings,
                        title = viewModel.getString("custom_themes"),
                        subtitle = viewModel.getString("custom_themes_sub"),
                        isDarkMode = isDarkMode,
                        badgeText = "PRO",
                        badgeColor = Color(0xFFE040FB),
                        currentCurrency = currentCurrency
                    ) {
                        viewModel.changeAppColor()
                    }
                }
            }

            // --- 4. KHỐI DỮ LIỆU (DATA) ---
            ProfileSectionTitle(title = viewModel.getString("data"), isDarkMode = isDarkMode)
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White)
            ) {
                Column {
                    ProfileMenuItem(icon = Icons.Default.CheckCircle, title = viewModel.getString("export_data"), subtitle = "CSV, PDF", isDarkMode = isDarkMode, currentCurrency = currentCurrency) {}
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

                    ProfileMenuItem(icon = Icons.Default.Settings, title = viewModel.getString("cloud_backup"), subtitle = viewModel.getString("premium_sub"), isDarkMode = isDarkMode, badgeText = "PRO", badgeColor = Color(0xFF2979FF), currentCurrency = currentCurrency) {}
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))

                    ProfileMenuItem(icon = Icons.Default.Refresh, title = viewModel.getString("restore_backup"), subtitle = "From local storage", isDarkMode = isDarkMode, currentCurrency = currentCurrency) {}
                }
            }

            // --- 5. KHỐI MỞ RỘNG (MORE) ---
            ProfileSectionTitle(title = viewModel.getString("more"), isDarkMode = isDarkMode)
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Default.DateRange,
                        title = viewModel.getString("savings_goals"),
                        subtitle = viewModel.getString("savings_goals_sub"),
                        isDarkMode = isDarkMode,
                        currentCurrency = currentCurrency
                    ) {
                        showSavingsGoals = true
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                    ProfileMenuItem(icon = Icons.Default.Warning, title = viewModel.getString("help_support"), subtitle = "FAQs", isDarkMode = isDarkMode, currentCurrency = currentCurrency) {}
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                    ProfileMenuItem(icon = Icons.Default.Info, title = viewModel.getString("privacy_policy"), subtitle = "Data terms", isDarkMode = isDarkMode, currentCurrency = currentCurrency) {}
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                    ProfileMenuItem(icon = Icons.Default.Clear, title = viewModel.getString("sign_out"), subtitle = viewModel.getString("sign_out_sub"), isDarkMode = isDarkMode, currentCurrency = currentCurrency) {}
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 6. BANNER GO PREMIUM TODAY ---
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4A148C))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.size(40.dp).background(Color.White.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = viewModel.getString("go_premium"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(text = viewModel.getString("unlimited_everything"), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ProfileSectionTitle(title: String, isDarkMode: Boolean) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = if (isDarkMode) Color.LightGray else Color.Gray
    )
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDarkMode: Boolean,
    currentCurrency: String,
    badgeText: String? = null,
    badgeColor: Color = Color.Magenta,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.size(36.dp).background(if (isDarkMode) Color.White.copy(alpha = 0.1f) else Color(0xFFF0F4F8), CircleShape), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = if (isDarkMode) Color.White else Color(0xFF4A5568), modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (isDarkMode) Color.White else Color(0xFF1A1C24))
                Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (title == "Currency" || title == "Tiền tệ") {
                Text(text = currentCurrency, fontSize = 14.sp, color = if (isDarkMode) Color.Gray else Color.LightGray, modifier = Modifier.padding(end = 4.dp))
            }
            if (badgeText != null) {
                Card(shape = RoundedCornerShape(4.dp), colors = CardDefaults.cardColors(containerColor = badgeColor.copy(alpha = 0.15f)), modifier = Modifier.padding(end = 8.dp)) {
                    Text(text = badgeText, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray.copy(alpha = 0.7f))
        }
    }
}

// ==============================================================
// --- 2. MÀN HÌNH SAVINGS GOALS DÙNG CHUNG ĐA NGÔN NGỮ ĐỘNG ---
// ==============================================================
@Composable
fun SavingsGoalsScreen(viewModel: ExpenseViewModel, onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    val currency by viewModel.currentCurrency
    val isDarkMode by viewModel.isDarkMode

    val japanSaved by viewModel.japanVacationSaved
    val emergencySaved by viewModel.emergencyFundSaved
    val macbookSaved by viewModel.macbookProSaved
    val courseSaved by viewModel.onlineCourseSaved

    val japanGoal by viewModel.japanVacationGoal
    val emergencyGoal by viewModel.emergencyFundGoal
    val macbookGoal by viewModel.macbookProGoal
    val courseGoal by viewModel.onlineCourseGoal

    val totalSavedAll = (japanSaved + emergencySaved + macbookSaved + courseSaved).toInt()

    val currencySymbol = if (currency == "USD") "$" else ""
    val currencySuffix = if (currency == "VND") " VND" else ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkMode) Color(0xFF121212) else Color(0xFFF7F9FC))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDarkMode) Color.White else Color.Black
                    )
                }
                Text(
                    text = viewModel.getString("savings_goals"),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color.White else Color(0xFF0F172A)
                )
            }

            Button(
                onClick = { viewModel.transferRemainingBudgetToSavings() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = viewModel.getString("lock_month"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(scrollState)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF059669))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = viewModel.getString("total_saved"), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$currencySymbol$totalSavedAll$currencySuffix",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = "🏆", fontSize = 44.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Đã sửa dấu hai chấm chuẩn xác cho các tham số ở đây
            GoalItem(
                icon = "✈️",
                title = viewModel.getString("japan_vacation"),
                subtitle = "Target: Dec 2026",
                saved = japanSaved.toInt(),
                goal = japanGoal.toInt(),
                currencySymbol = currencySymbol,
                currencySuffix = currencySuffix,
                savedText = viewModel.getString("saved_status"),
                goalText = viewModel.getString("goal_status"),
                progressColor = Color(0xFF6366F1),
                isDarkMode = isDarkMode
            )
            GoalItem(
                icon = "🏠",
                title = viewModel.getString("emergency_fund"),
                subtitle = viewModel.getString("ongoing"),
                saved = emergencySaved.toInt(),
                goal = emergencyGoal.toInt(),
                currencySymbol = currencySymbol,
                currencySuffix = currencySuffix,
                savedText = viewModel.getString("saved_status"),
                goalText = viewModel.getString("goal_status"),
                progressColor = Color(0xFF10B981),
                isDarkMode = isDarkMode
            )
            GoalItem(
                icon = "💻",
                title = viewModel.getString("macbook_target"),
                subtitle = "Target: Jun 2026",
                saved = macbookSaved.toInt(),
                goal = macbookGoal.toInt(),
                currencySymbol = currencySymbol,
                currencySuffix = currencySuffix,
                savedText = viewModel.getString("saved_status"),
                goalText = viewModel.getString("goal_status"),
                progressColor = Color(0xFFF59E0B),
                isDarkMode = isDarkMode
            )
            GoalItem(
                icon = "🎓",
                title = viewModel.getString("online_course"),
                subtitle = "Target: Apr 2026",
                saved = courseSaved.toInt(),
                goal = courseGoal.toInt(),
                currencySymbol = currencySymbol,
                currencySuffix = currencySuffix,
                savedText = viewModel.getString("saved_status"),
                goalText = viewModel.getString("goal_status"),
                progressColor = Color(0xFFA855F7),
                isDarkMode = isDarkMode
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// SỬA CHÍNH XÁC: Đổi toàn bộ dấu '=' thành dấu ':' cho kiểu dữ liệu tham số đầu vào hàm
@Composable
fun GoalItem(
    icon: String,
    title: String,
    subtitle: String,
    saved: Int,
    goal: Int,
    currencySymbol: String,
    currencySuffix: String,
    savedText: String,
    goalText: String,
    progressColor: Color,
    isDarkMode: Boolean
) {
    val progress = if (goal > 0) saved.toFloat() / goal.toFloat() else 0f
    val percentage = (progress * 100).coerceIn(0f, 100f).toInt()

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).background(progressColor.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = icon, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.White else Color(0xFF0F172A))
                        Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Text(text = "$percentage%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = progressColor)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "$currencySymbol$saved$currencySuffix $savedText", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (isDarkMode) Color.LightGray else Color(0xFF334155))
                Text(text = "$goalText $currencySymbol$goal$currencySuffix", fontSize = 13.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50.dp)),
                color = progressColor,
                trackColor = if (isDarkMode) Color(0xFF333333) else Color(0xFFE2E8F0)
            )
        }
    }
}
