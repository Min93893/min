package com.moneyflowcompose.expensemanager.viewmodel
import android.util.Log
import com.moneyflowcompose.expensemanager.data.RetrofitClient
import com.moneyflowcompose.expensemanager.data.ApiService
import com.moneyflowcompose.expensemanager.data.ExpenseRequest
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneyflowcompose.expensemanager.data.Expense
import com.moneyflowcompose.expensemanager.data.LoginRequest
import com.moneyflowcompose.expensemanager.data.RegisterRequest
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class ExpenseViewModel : ViewModel() {
    val expenses = mutableStateListOf<Expense>()

    // Dữ liệu giả lập tổng thu nhập
    val totalIncome = mutableStateOf(5200.0)

    // Hạn mức ngân sách (Budget)
    var budgetFood = mutableStateOf(800.0)
    var budgetTransport = mutableStateOf(400.0)
    var budgetShopping = mutableStateOf(500.0)
    var totalMonthExpense = mutableStateOf(0.0)
    var budgetHealth = mutableStateOf(600.0)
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
    var userName = mutableStateOf("Guest")

        private set

    var userEmail = mutableStateOf("guest@gmail.com")
        private set
    var isPremium by mutableStateOf(false)
    private val database = FirebaseDatabase.getInstance()
    private val userRef = database.getReference("users/user_kiet/isPremium")

    val isDarkMode = mutableStateOf(false)
    val currentLanguage = mutableStateOf("English") // "English" hoặc "Tiếng Việt"
    val currentCurrency = mutableStateOf("USD")
    val primaryAppColor = mutableStateOf(0xFF6200EE)

    // ĐÃ THÊM: Cập nhật thông tin tài khoản động sau khi đăng nhập thành công
    fun updateCurrentUser(name: String, email: String? = null) {
        if (name.isNotBlank()) {
            userName.value = name
            userEmail.value = email ?: "${name.lowercase().replace(" ", "")}@gmail.com"
        }
    }

    // ==============================================================
    // KẾT NỐI API BACKEND PHP & MYSQL THỜI GIAN THỰC
    // ==============================================================

    // --- HÀM XỬ LÝ ĐĂNG NHẬP QUA SERVER ---
    fun loginUser(
        usernameOrEmail: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.login(LoginRequest(usernameOrEmail, password))
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    if (authResponse.success) {
                        // Đăng nhập thành công -> Cập nhật tên và Email thật của User lên hệ thống Profile
                        updateCurrentUser(
                            name = authResponse.user?.username ?: usernameOrEmail,
                            email = authResponse.user?.email
                        )
                        onResult(true, authResponse.message)
                    } else {
                        onResult(false, authResponse.message)
                    }
                } else {
                    onResult(false, "Lỗi kết nối Server: Không phản hồi!")
                }
            } catch (e: Exception) {
                onResult(false, "Không thể kết nối mạng: ${e.localizedMessage}")
            }
        }
    }

    // --- HÀM XỬ LÝ ĐĂNG KÝ TÀI KHOẢN QUA SERVER ---
    fun registerUser(
        username: String,
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    )

    {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.register(RegisterRequest(username, email, password))
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    if (authResponse.success) {
                        // Đăng ký thành công -> Lưu giữ cấu trúc hiển thị Profile tạm thời trước khi quay về Login
                        updateCurrentUser(name = username, email = email)
                        onResult(true, authResponse.message)
                    } else {
                        onResult(false, authResponse.message)
                    }
                } else {
                    onResult(false, "Lỗi kết nối Server: Không phản hồi!")
                }
            } catch (e: Exception) {
                onResult(false, "Không thể kết nối mạng: ${e.localizedMessage}")
            }
        }
    }
    val foodSpentState = mutableStateOf(0.0)
    val transportSpentState = mutableStateOf(0.0)
    val shoppingSpentState = mutableStateOf(0.0)
    // --- HÀM LẤY TỔNG CHI TIÊU THÁNG TỪ SERVER ---
    fun fetchDashboardData() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getDashboardData()
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    // 1. Cập nhật tổng chi tiêu tháng lấy từ MySQL Server
                    totalMonthExpense.value = data.total_month

                    // 2. Tính toán tổng số tiền đã tiêu theo từng danh mục (đồng bộ theo cả Icon và Chữ)
                    foodSpentState.value = expenses.filter { it.category.contains("🍕") || it.category.contains("Ăn uống") || it.category.contains("Food") }.sumOf { it.amount }
                    transportSpentState.value = expenses.filter { it.category.contains("🚗") || it.category.contains("Di chuyển") || it.category.contains("Transport") }.sumOf { it.amount }
                    shoppingSpentState.value = expenses.filter { it.category.contains("🛍️") || it.category.contains("Mua sắm") || it.category.contains("Shopping") }.sumOf { it.amount }

                    // THÊM DÒNG NÀY: Gom dữ liệu chi tiêu cho mục Sức khỏe (Health)
                    budgetHealth.value = expenses.filter { it.category.contains("💊") || it.category.contains("Sức khỏe") || it.category.contains("Health") }.sumOf { it.amount }

                    Log.d("DEBUG_BUDGET", "Đã đồng bộ ngân sách: Food=${foodSpentState.value}, Shopping=${shoppingSpentState.value}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- BỘ TỪ ĐIỂN ĐA NGÔN NGỮ ĐỘNG (DÙNG CHO TOÀN ỨNG DỤNG) ---
    private val englishStrings = mapOf(
        "profile" to "Profile", "account" to "ACCOUNT", "edit_profile" to "Edit Profile",
        "edit_profile_sub" to "Name, email, avatar", "currency" to "Currency", "language" to "Language",
        "appearance" to "APPEARANCE", "dark_mode" to "Dark Mode", "switch_theme" to "Switch theme",
        "custom_themes" to "Custom Themes", "custom_themes_sub" to "Tap to change primary theme color",
        "data" to "DATA", "export_data" to "Export Data", "cloud_backup" to "Cloud Backup",
        "restore_backup" to "Restore Backup", "premium_sub" to "Premium feature", "more" to "MORE",
        "help_support" to "Help & Support", "privacy_policy" to "Privacy Policy", "sign_out" to "Sign Out",
        "sign_out_sub" to "Exit your account securely", "go_premium" to "Go Premium Today",
        "unlimited_everything" to "Unlimited everything. Starting $4.99/mo",
        "savings_goals" to "Savings Goals", "savings_goals_sub" to "Track your saving plans",
        "add_goal" to "+ Add Goal", "total_saved" to "Total Saved", "saved_status" to "saved",
        "goal_status" to "Goal:", "lock_month" to "Chốt Tháng 💰", "japan_vacation" to "Japan Vacation",
        "emergency_fund" to "Emergency Fund", "macbook_target" to "New MacBook Pro",
        "online_course" to "Online Course Fund", "ongoing" to "Ongoing",
        "home" to "Home", "budget" to "Budget", "stats" to "Statistics", "total_balance" to "Total Balance",
        "income" to "Income", "expense" to "Expense", "recent_transactions" to "Recent Transactions",
        "budget_settings" to "Budget Settings", "remaining" to "Remaining", "spent" to "Spent",
        "add_transaction" to "Add Transaction", "edit_transaction" to "Edit Transaction",
        "delete_transaction" to "Delete", "title" to "Title", "amount" to "Amount", "date" to "Date",
        "category" to "Category", "save" to "Save", "cancel" to "Cancel",
        "cat_food" to "🍕 Food & Dining", "cat_transport" to "🚗 Transportation", "cat_shopping" to "🛍️ Shopping"
    )

    private val vietnameseStrings = mapOf(
        "profile" to "Cá nhân", "account" to "TÀI KHOẢN", "edit_profile" to "Chỉnh sửa hồ sơ",
        "edit_profile_sub" to "Tên, email, ảnh đại diện", "currency" to "Tiền tệ", "language" to "Ngôn ngữ",
        "appearance" to "GIAO DIỆN", "dark_mode" to "Chế độ tối", "switch_theme" to "Thay đổi giao diện sáng/tối",
        "custom_themes" to "Màu chủ đạo", "custom_themes_sub" to "Nhấn để đổi màu sắc ứng dụng",
        "data" to "DỮ LIỆU", "export_data" to "Xuất dữ liệu", "cloud_backup" to "Sao lưu đám mây",
        "restore_backup" to "Khôi phục dữ liệu", "premium_sub" to "Tính năng cao cấp", "more" to "MỞ RỘNG",
        "help_support" to "Hỗ trợ & Trợ giúp", "privacy_policy" to "Chính sách bảo mật", "sign_out" to "Đăng xuất",
        "sign_out_sub" to "Thoát tài khoản an toàn", "go_premium" to "Nâng cấp Premium ngay",
        "unlimited_everything" to "Không giới hạn tính năng. Chỉ từ $4.99/tháng",
        "savings_goals" to "Mục tiêu tiết kiệm", "savings_goals_sub" to "Theo dõi các kế hoạch tích lũy",
        "add_goal" to "+ Thêm mục tiêu", "total_saved" to "Tổng tiền tiết kiệm", "saved_status" to "đã tiết kiệm",
        "goal_status" to "Mục tiêu:", "lock_month" to "Chốt Tháng 💰", "japan_vacation" to "Du lịch Nhật Bản",
        "emergency_fund" to "Quỹ khẩn cấp", "macbook_target" to "Mua MacBook Pro mới",
        "online_course" to "Quỹ học Online", "ongoing" to "Đang thực hiện",
        "home" to "Trang chủ", "budget" to "Ngân sách", "stats" to "Thống kê", "total_balance" to "Tổng số dư",
        "income" to "Thu nhập", "expense" to "Chi tiêu", "recent_transactions" to "Giao dịch gần đây",
        "budget_settings" to "Cài đặt ngân sách", "remaining" to "Còn lại", "spent" to "Đã tiêu",
        "add_transaction" to "Thêm giao dịch", "edit_transaction" to "Sửa giao dịch", "delete_transaction" to "Xóa",
        "title" to "Tiêu đề", "amount" to "Số tiền", "date" to "Ngày tháng", "category" to "Danh mục",
        "save" to "Lưu lại", "cancel" to "Hủy bỏ",
        "cat_food" to "🍕 Ăn uống", "cat_transport" to "🚗 Di chuyển", "cat_shopping" to "🛍️ Mua sắm"
    )

    fun getString(key: String): String {
        return if (currentLanguage.value == "English") {
            englishStrings[key] ?: key
        } else {
            vietnameseStrings[key] ?: key
        }
    }

    init {
        fetchDashboardData()
        userRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                isPremium = snapshot.getValue(Boolean::class.java) ?: false
            }
            override fun onCancelled(error: DatabaseError) {}
        })
        expenses.add(Expense(title = "Ăn tối BBQ", amount = 680.0, category = "🍕 Ăn uống", date = "15/05/2026"))
        expenses.add(Expense(title = "Đổ xăng ô tô", amount = 210.0, category = "🚗 Di chuyển", date = "16/05/2026"))
        expenses.add(Expense(title = "Mua quần áo", amount = 520.0, category = "🛍️ Mua sắm", date = "17/05/2026"))
    }
    fun upgradeToPremium() {
        userRef.setValue(true)
    }
    fun getTotalExpense(): Double = expenses.sumOf { it.amount }

    fun getExpenseByCategory(categoryKeyword: String): Double {
        val cleanKeyword = categoryKeyword.replace("🍕", "").replace("🚗", "").replace("🛍️", "").trim()
        return expenses.filter {
            it.category.contains(cleanKeyword, ignoreCase = true)
        }.sumOf { it.amount }
    }

    fun addExpenseToServer(amount: Double, category: String, note: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.addExpense(ExpenseRequest(amount, category, note))

                if (response.isSuccessful && response.body()?.status == "success") {
                    // TỰ ĐỘNG THÊM VÀO LIST TRONG RAM ĐỂ HỆ THỐNG TÍNH TOÁN LẠI NGÂN SÁCH ĐỒNG BỘ
                    val newExpense = Expense(
                        title = if (note.isNotBlank()) note else category,
                        amount = amount,
                        category = category, // Nhận chuỗi chứa icon được chọn từ màn hình thêm
                        date = "01/06/2026"
                    )
                    expenses.add(newExpense)

                    // Gọi lại hàm cập nhật để tính toán lại lượng phần trăm đã tiêu (%)
                    fetchDashboardData()
                    onResult(true)
                } else {
                    onResult(false)
                }
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }


    fun deleteExpense(expense: Expense) {
        expenses.remove(expense) // Xóa khỏi danh sách hiển thị trên History
        fetchDashboardData()     // Ép biểu đồ tròn và thanh Budget tự động trừ tiền đi ngay lập tức!
    }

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