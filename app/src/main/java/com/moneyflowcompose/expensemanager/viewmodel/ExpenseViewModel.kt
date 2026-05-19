package com.moneyflowcompose.expensemanager.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.moneyflowcompose.expensemanager.data.Expense

class ExpenseViewModel : ViewModel() {
    val expenses = mutableStateListOf<Expense>()

    // Dữ liệu giả lập tổng thu nhập
    val totalIncome = mutableStateOf(5200.0)

    // Hạn mức ngân sách (Budget)
    var budgetFood = mutableStateOf(800.0)
    var budgetTransport = mutableStateOf(400.0)
    var budgetShopping = mutableStateOf(500.0)

    // ==============================================================
    // TRẠNG THÁI MỤC TIÊU TIẾT KIỆM (SAVINGS GOALS)
    // ==============================================================
    val japanVacationSaved = mutableStateOf(3100.0)
    val emergencyFundSaved = mutableStateOf(8300.0)
    val macbookProSaved = mutableStateOf(925.0)
    val onlineCourseSaved = mutableStateOf(450.0)

    var japanVacationGoal = mutableStateOf(5000.0)
    var emergencyFundGoal = mutableStateOf(10000.0)
    var macbookProGoal = mutableStateOf(2500.0)
    var onlineCourseGoal = mutableStateOf(500.0)

    // ==============================================================
    // TRẠNG THÁI HỆ THỐNG PHỤC VỤ CHO MÀN HÌNH PROFILE
    // ==============================================================
    // ĐÃ SỬA: Chuyển thành var để cho phép ghi đè từ màn hình đăng nhập/đăng ký
    var userName = mutableStateOf("Guest")
        private set
    var userEmail = mutableStateOf("guest@gmail.com")
        private set

    val isDarkMode = mutableStateOf(false)
    val currentLanguage = mutableStateOf("English") // "English" hoặc "Tiếng Việt"
    val currentCurrency = mutableStateOf("USD")
    val primaryAppColor = mutableStateOf(0xFF6200EE)

    // ĐÃ THÊM: Hàm cập nhật thông tin tài khoản động sau khi đăng nhập thành công
    fun updateCurrentUser(name: String, email: String? = null) {
        if (name.isNotBlank()) {
            userName.value = name
            // Nếu không truyền email, tự động tạo email theo tên tài khoản vừa đăng nhập
            userEmail.value = email ?: "${name.lowercase().replace(" ", "")}@gmail.com"
        }
    }

    // --- BỘ TỪ ĐIỂN ĐA NGÔN NGỮ ĐỘNG (DÙNG CHO TOÀN ỨNG DỤNG) ---
    private val englishStrings = mapOf(
        // Màn hình Profile
        "profile" to "Profile",
        "account" to "ACCOUNT",
        "edit_profile" to "Edit Profile",
        "edit_profile_sub" to "Name, email, avatar",
        "currency" to "Currency",
        "language" to "Language",
        "appearance" to "APPEARANCE",
        "dark_mode" to "Dark Mode",
        "switch_theme" to "Switch theme",
        "custom_themes" to "Custom Themes",
        "custom_themes_sub" to "Tap to change primary theme color",
        "data" to "DATA",
        "export_data" to "Export Data",
        "cloud_backup" to "Cloud Backup",
        "restore_backup" to "Restore Backup",
        "premium_sub" to "Premium feature",
        "more" to "MORE",
        "help_support" to "Help & Support",
        "privacy_policy" to "Privacy Policy",
        "sign_out" to "Sign Out",
        "sign_out_sub" to "Exit your account securely",
        "go_premium" to "Go Premium Today",
        "unlimited_everything" to "Unlimited everything. Starting $4.99/mo",

        // Màn hình Savings Goals
        "savings_goals" to "Savings Goals",
        "savings_goals_sub" to "Track your saving plans",
        "add_goal" to "+ Add Goal",
        "total_saved" to "Total Saved",
        "saved_status" to "saved",
        "goal_status" to "Goal:",
        "lock_month" to "Chốt Tháng 💰",
        "japan_vacation" to "Japan Vacation",
        "emergency_fund" to "Emergency Fund",
        "macbook_target" to "New MacBook Pro",
        "online_course" to "Online Course Fund",
        "ongoing" to "Ongoing",

        // MÀN HÌNH CHÍNH (HOME) & NGÂN SÁCH (BUDGET) - THÊM MỚI
        "home" to "Home",
        "budget" to "Budget",
        "stats" to "Statistics",
        "total_balance" to "Total Balance",
        "income" to "Income",
        "expense" to "Expense",
        "recent_transactions" to "Recent Transactions",
        "budget_settings" to "Budget Settings",
        "remaining" to "Remaining",
        "spent" to "Spent",
        "add_transaction" to "Add Transaction",
        "edit_transaction" to "Edit Transaction",
        "delete_transaction" to "Delete",
        "title" to "Title",
        "amount" to "Amount",
        "date" to "Date",
        "category" to "Category",
        "save" to "Save",
        "cancel" to "Cancel",

        // Danh mục chi tiêu (Categories)
        "cat_food" to "🍕 Food & Dining",
        "cat_transport" to "🚗 Transportation",
        "cat_shopping" to "🛍️ Shopping"
    )

    private val vietnameseStrings = mapOf(
        // Màn hình Profile
        "profile" to "Cá nhân",
        "account" to "TÀI KHOẢN",
        "edit_profile" to "Chỉnh sửa hồ sơ",
        "edit_profile_sub" to "Tên, email, ảnh đại diện",
        "currency" to "Tiền tệ",
        "language" to "Ngôn ngữ",
        "appearance" to "GIAO DIỆN",
        "dark_mode" to "Chế độ tối",
        "switch_theme" to "Thay đổi giao diện sáng/tối",
        "custom_themes" to "Màu chủ đạo",
        "custom_themes_sub" to "Nhấn để đổi màu sắc ứng dụng",
        "data" to "DỮ LIỆU",
        "export_data" to "Xuất dữ liệu",
        "cloud_backup" to "Sao lưu đám mây",
        "restore_backup" to "Khôi phục dữ liệu",
        "premium_sub" to "Tính năng cao cấp",
        "more" to "MỞ RỘNG",
        "help_support" to "Hỗ trợ & Trợ giúp",
        "privacy_policy" to "Chính sách bảo mật",
        "sign_out" to "Đăng xuất",
        "sign_out_sub" to "Thoát tài khoản an toàn",
        "go_premium" to "Nâng cấp Premium ngay",
        "unlimited_everything" to "Không giới hạn tính năng. Chỉ từ $4.99/tháng",

        // Màn hình Savings Goals
        "savings_goals" to "Mục tiêu tiết kiệm",
        "savings_goals_sub" to "Theo dõi các kế hoạch tích lũy",
        "add_goal" to "+ Thêm mục tiêu",
        "total_saved" to "Tổng tiền tiết kiệm",
        "saved_status" to "đã tiết kiệm",
        "goal_status" to "Mục tiêu:",
        "lock_month" to "Chốt Tháng 💰",
        "japan_vacation" to "Du lịch Nhật Bản",
        "emergency_fund" to "Quỹ khẩn cấp",
        "macbook_target" to "Mua MacBook Pro mới",
        "online_course" to "Quỹ học Online",
        "ongoing" to "Đang thực hiện",

        // MÀN HÌNH CHÍNH (HOME) & NGÂN SÁCH (BUDGET) - THÊM MỚI
        "home" to "Trang chủ",
        "budget" to "Ngân sách",
        "stats" to "Thống kê",
        "total_balance" to "Tổng số dư",
        "income" to "Thu nhập",
        "expense" to "Chi tiêu",
        "recent_transactions" to "Giao dịch gần đây",
        "budget_settings" to "Cài đặt ngân sách",
        "remaining" to "Còn lại",
        "spent" to "Đã tiêu",
        "add_transaction" to "Thêm giao dịch",
        "edit_transaction" to "Sửa giao dịch",
        "delete_transaction" to "Xóa",
        "title" to "Tiêu đề",
        "amount" to "Số tiền",
        "date" to "Ngày tháng",
        "category" to "Danh mục",
        "save" to "Lưu lại",
        "cancel" to "Hủy bỏ",

        // Danh mục chi tiêu (Categories)
        "cat_food" to "🍕 Ăn uống",
        "cat_transport" to "🚗 Di chuyển",
        "cat_shopping" to "🛍️ Mua sắm"
    )

    // Hàm lấy chuỗi ký tự theo ngôn ngữ hiện tại
    fun getString(key: String): String {
        return if (currentLanguage.value == "English") {
            englishStrings[key] ?: key
        } else {
            vietnameseStrings[key] ?: key
        }
    }

    init {
        expenses.add(Expense(title = "Ăn tối BBQ", amount = 680.0, category = "🍕 Ăn uống", date = "15/05/2026"))
        expenses.add(Expense(title = "Đổ xăng ô tô", amount = 210.0, category = "🚗 Di chuyển", date = "16/05/2026"))
        expenses.add(Expense(title = "Mua quần áo", amount = 520.0, category = "🛍️ Mua sắm", date = "17/05/2026"))
    }

    fun getTotalExpense(): Double = expenses.sumOf { it.amount }

    // ĐÃ TỐI ƯU: Loại bỏ emoji hoặc khoảng trống dư thừa khi tìm kiếm để tránh lỗi không khớp danh mục
    fun getExpenseByCategory(categoryKeyword: String): Double {
        val cleanKeyword = categoryKeyword.replace("🍕", "").replace("🚗", "").replace("🛍️", "").trim()
        return expenses.filter {
            it.category.contains(cleanKeyword, ignoreCase = true)
        }.sumOf { it.amount }
    }

    fun addExpense(title: String, amount: Double, category: String, date: String) {
        if (title.isNotBlank() && amount > 0) {
            expenses.add(Expense(title = title, amount = amount, category = category, date = date))
        }
    }

    fun deleteExpense(expense: Expense) = expenses.remove(expense)

    fun transferRemainingBudgetToSavings() {
        val spentFood = getExpenseByCategory("Ăn uống")
        val spentTransport = getExpenseByCategory("Di chuyển")
        val spentShopping = getExpenseByCategory("Mua sắm")

        val remainingFood = (budgetFood.value - spentFood).coerceAtLeast(0.0)
        val remainingTransport = (budgetTransport.value - spentTransport).coerceAtLeast(0.0)
        val remainingShopping = (budgetShopping.value - spentShopping).coerceAtLeast(0.0)

        val totalRemaining = remainingFood + remainingTransport + remainingShopping

        if (totalRemaining > 0) {
            japanVacationSaved.value += totalRemaining
            expenses.clear()
        }
    }

    fun toggleCurrency() {
        if (currentCurrency.value == "USD") {
            currentCurrency.value = "VND"
            val updatedList = expenses.map { it.copy(amount = it.amount * 25000) }
            expenses.clear()
            expenses.addAll(updatedList)

            totalIncome.value *= 25000
            budgetFood.value *= 25000
            budgetTransport.value *= 25000
            budgetShopping.value *= 25000

            japanVacationSaved.value *= 25000
            emergencyFundSaved.value *= 25000
            macbookProSaved.value *= 25000
            onlineCourseSaved.value *= 25000

            japanVacationGoal.value *= 25000
            emergencyFundGoal.value *= 25000
            macbookProGoal.value *= 25000
            onlineCourseGoal.value *= 25000
        } else {
            currentCurrency.value = "USD"
            val updatedList = expenses.map { it.copy(amount = it.amount / 25000) }
            expenses.clear()
            expenses.addAll(updatedList)

            totalIncome.value /= 25000
            budgetFood.value /= 25000
            budgetTransport.value /= 25000
            budgetShopping.value /= 25000

            japanVacationSaved.value /= 25000
            emergencyFundSaved.value /= 25000
            macbookProSaved.value /= 25000
            onlineCourseSaved.value /= 25000

            japanVacationGoal.value /= 25000
            emergencyFundGoal.value /= 25000
            macbookProGoal.value /= 25000
            onlineCourseGoal.value /= 25000
        }
    }

    // Hàm đổi ngôn ngữ
    fun toggleLanguage() {
        currentLanguage.value = if (currentLanguage.value == "English") "Tiếng Việt" else "English"
    }

    fun changeAppColor() {
        primaryAppColor.value = when (primaryAppColor.value) {
            0xFF6200EE -> 0xFF2196F3
            0xFF2196F3 -> 0xFF4CAF50
            else -> 0xFF6200EE
        }
    }
}