package com.moneyflowcompose.expensemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moneyflowcompose.expensemanager.ui.Screen
import com.moneyflowcompose.expensemanager.ui.screens.AddExpenseScreen
import com.moneyflowcompose.expensemanager.ui.screens.HomeScreen
import com.moneyflowcompose.expensemanager.ui.screens.TransactionsScreen
import com.moneyflowcompose.expensemanager.ui.screens.BudgetScreen
import com.moneyflowcompose.expensemanager.ui.screens.ProfileScreen
import com.moneyflowcompose.expensemanager.ui.screens.LoginScreen
import com.moneyflowcompose.expensemanager.ui.screens.RegisterScreen
import com.moneyflowcompose.expensemanager.ui.theme.ExpenseManagerTheme
import com.moneyflowcompose.expensemanager.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    private val expenseViewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExpenseManagerTheme {
                MainContainer(viewModel = expenseViewModel)
            }
        }
    }
}

@Composable
fun MainContainer(viewModel: ExpenseViewModel) {
    val navController = rememberNavController()
    val bottomNavigationItems = listOf(Screen.Home, Screen.History, Screen.Budget, Screen.Profile)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Định nghĩa tuyến đường ẩn cho màn hình AddExpense toàn màn hình
    val addExpenseRoute = "add_expense"

    Scaffold(
        bottomBar = {
            // Ẩn thanh bottomBar nếu đang ở màn hình Auth hoặc màn hình nhập chi tiêu full-screen
            if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route && currentRoute != addExpenseRoute) {
                NavigationBar {
                    bottomNavigationItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { screen.icon?.let { Icon(it, contentDescription = screen.title) } },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // Chỉ hiện nút dấu cộng tại các màn hình chính sau khi đăng nhập
            if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route && currentRoute != addExpenseRoute) {
                FloatingActionButton(
                    onClick = { navController.navigate(addExpenseRoute) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Expense")
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Login.route
            ) {
                // --- TUYẾN ĐƯỜNG AUTH (ĐÃ THÊM VIEWMODEL PHÙ HỢP VỚI AUTHSCREENS) ---
                composable(Screen.Login.route) {
                    LoginScreen(
                        viewModel = viewModel, // ĐÃ SỬA: Thêm tham số viewModel vào đây
                        onLoginSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        }
                    )
                }

                composable(Screen.Register.route) {
                    RegisterScreen(
                        viewModel = viewModel, // ĐÃ SỬA: Thêm tham số viewModel vào đây
                        onRegisterSuccess = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Register.route) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.Login.route)
                        }
                    )
                }

                // --- TUYẾN ĐƯỜNG NỘI DUNG CHÍNH ---
                composable(Screen.Home.route) {
                    HomeScreen(viewModel = viewModel)
                }

                // Kết nối màn hình Lịch sử giao dịch thời gian thực
                composable(Screen.History.route) {
                    TransactionsScreen(viewModel = viewModel)
                }

                // Kết nối màn hình Quản lý Ngân sách thời gian thực
                composable(Screen.Budget.route) {
                    BudgetScreen(viewModel = viewModel)
                }

                // Kết nối màn hình Hồ sơ cá nhân
                composable(Screen.Profile.route) {
                    ProfileScreen(viewModel = viewModel)
                }

                // Chức năng điều hướng toàn màn hình Add Expense chuyên nghiệp
                composable(addExpenseRoute) {
                    AddExpenseScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}