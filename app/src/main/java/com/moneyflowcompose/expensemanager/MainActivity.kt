package com.moneyflowcompose.expensemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
            // [GIỮ NGUYÊN] Ẩn thanh bottomBar nếu đang ở màn hình Auth hoặc màn hình nhập chi tiêu full-screen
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
            // [GIỮ NGUYÊN] Chỉ hiện nút dấu cộng tại các màn hình chính sau khi đăng nhập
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
                // =======================================================================
                // --- 1. TUYẾN ĐƯỜNG AUTH (HIỆU ỨNG TAN BIẾN ĐIỆN ẢNH) ---
                // =======================================================================
                composable(
                    route = Screen.Login.route,
                    exitTransition = {
                        // Khi Login xong đi vào Home: Phóng nhẹ lên và mờ dần cực sang
                        scaleOut(animationSpec = tween(350, easing = FastOutSlowInEasing), targetScale = 1.05f) +
                                fadeOut(animationSpec = tween(350))
                    },
                    popEnterTransition = {
                        // Khi từ Register quay lại Login
                        scaleIn(animationSpec = tween(350, easing = FastOutSlowInEasing), initialScale = 0.95f) +
                                fadeIn(animationSpec = tween(350))
                    }
                ) {
                    LoginScreen(
                        viewModel = viewModel,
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

                composable(
                    route = Screen.Register.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = { fadeOut(animationSpec = tween(300)) }
                ) {
                    RegisterScreen(
                        viewModel = viewModel,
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

                // =======================================================================
                // --- 2. TUYẾN ĐƯỜNG TAB BOTTOMBAR (HIỆU ỨNG MỜ HÒA QUYỆN) ---
                // =======================================================================
                composable(
                    route = Screen.Home.route,
                    enterTransition = {
                        scaleIn(animationSpec = tween(400, easing = FastOutSlowInEasing), initialScale = 0.95f) +
                                fadeIn(animationSpec = tween(400))
                    },
                    exitTransition = { fadeOut(animationSpec = tween(250)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(300)) }
                ) {
                    HomeScreen(viewModel = viewModel)
                }

                composable(
                    route = Screen.History.route,
                    enterTransition = { fadeIn(animationSpec = tween(250)) },
                    exitTransition = { fadeOut(animationSpec = tween(250)) }
                ) {
                    TransactionsScreen(viewModel = viewModel)
                }

                composable(
                    route = Screen.Budget.route,
                    enterTransition = { fadeIn(animationSpec = tween(250)) },
                    exitTransition = { fadeOut(animationSpec = tween(250)) }
                ) {
                    BudgetScreen(viewModel = viewModel)
                }

                composable(
                    route = Screen.Profile.route,
                    enterTransition = { fadeIn(animationSpec = tween(250)) },
                    exitTransition = { fadeOut(animationSpec = tween(250)) }
                ) {
                    ProfileScreen(viewModel = viewModel)
                }

                // =======================================================================
                // --- 3. MÀN HÌNH THÊM CHI TIÊU (HIỆU ỨNG TRƯỢT BOTTOM-SHEET CAO CẤP) ---
                // =======================================================================
                composable(
                    route = addExpenseRoute,
                    enterTransition = {
                        // Trượt vút thẳng đứng từ dưới đáy máy lên trên kịch trần
                        slideInVertically(animationSpec = tween(400, easing = FastOutSlowInEasing), initialOffsetY = { it }) +
                                fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        // Trượt ngược trả về đáy màn hình khi đóng
                        slideOutVertically(animationSpec = tween(350, easing = FastOutSlowInEasing), targetOffsetY = { it }) +
                                fadeOut(animationSpec = tween(300))
                    },
                    popExitTransition = {
                        // Đảm bảo nút back hệ thống cũng kích hoạt trượt xuống hạ màn
                        slideOutVertically(animationSpec = tween(350, easing = FastOutSlowInEasing), targetOffsetY = { it }) +
                                fadeOut(animationSpec = tween(300))
                    }
                ) {
                    AddExpenseScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}