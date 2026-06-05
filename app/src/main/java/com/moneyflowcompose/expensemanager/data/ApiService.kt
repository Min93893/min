package com.moneyflowcompose.expensemanager.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    // 1. Chuyển sang suspend fun để đồng bộ với các hàm login/register bên dưới
    @GET("get_dashboard.php")
    suspend fun getDashboardData(): Response<DashboardResponse>

    @POST("add_expense.php")
    suspend fun addExpense(@Body expense: ExpenseRequest): Response<ApiResponse>

    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("register.php")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
}