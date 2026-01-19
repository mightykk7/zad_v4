package com.example.zad4

import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// Интерфейс API
interface NumbersApi {
    @GET("{number}")
    suspend fun getFact(@Path("number") number: Int): String
}

// Клиент для работы с API
object ApiClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://numbersapi.com/")
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    val api: NumbersApi = retrofit.create(NumbersApi::class.java)
}