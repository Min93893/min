package com.moneyflowcompose.expensemanager.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Đã sửa: Thay bằng IP 192.168.1.5 của máy tính Anh Kiệt
// Đổi từ IP 192.168.1.5 thành localhost của môi trường giả lập/cáp USB
    private const val BASE_URL = "http://192.168.1.18/moneyflow_api/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}