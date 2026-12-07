package com.progr3ss.habittracker.data.remote

import android.content.Context
import android.os.Build
import com.google.gson.GsonBuilder
import com.progr3ss.habittracker.utils.LocalDateTimeAdapter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDateTime

object RetrofitClient {

    // Neither address depends on which network the PC is on. The emulator reaches the PC
    // at 10.0.2.2, a USB phone reaches it at localhost after "adb reverse" (see start-dev.cmd)
    private val BASE_URL =
        if (Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish") {
            "http://10.0.2.2:8080/"
        } else {
            "http://localhost:8080/"
        }

    @Volatile
    private var instance: ApiService? = null

    fun getInstance(context: Context): ApiService {
        return instance ?: synchronized(this) {
            instance ?: createApiService(context).also { instance = it }
        }
    }

    private fun createApiService(context: Context): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor(context))
            .build()

        val gson = GsonBuilder()
            .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
            .create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
