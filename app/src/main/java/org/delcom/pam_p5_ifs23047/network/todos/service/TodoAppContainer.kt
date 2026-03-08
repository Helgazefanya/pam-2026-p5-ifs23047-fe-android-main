package org.delcom.pam_p5_ifs23047.network.todos.service

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import org.delcom.pam_p5_ifs23047.BuildConfig
import java.util.concurrent.TimeUnit

class TodoAppContainer : ITodoAppContainer {

    // 1. Konfigurasi JSON (Penting: ignoreUnknownKeys agar tidak crash jika BE kirim data baru)
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    // 2. Logging Interceptor untuk debug API di Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // 3. OkHttpClient dengan Timeout 2 menit (aman untuk upload file)
    private val okHttpClient = OkHttpClient.Builder().apply {
        if (BuildConfig.DEBUG) {
            addInterceptor(loggingInterceptor)
        }
        connectTimeout(2, TimeUnit.MINUTES)
        readTimeout(2, TimeUnit.MINUTES)
        writeTimeout(2, TimeUnit.MINUTES)
    }.build()

    // 4. Retrofit Builder menggunakan Kotlinx Serialization
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .client(okHttpClient)
        .build()

    // 5. Inisialisasi Service (Hanya dibuat saat dibutuhkan)
    private val retrofitService: TodoApiService by lazy {
        retrofit.create(TodoApiService::class.java)
    }

    // 6. Implementasi Repository yang akan dipakai oleh ViewModel
    override val repository: ITodoRepository by lazy {
        TodoRepository(retrofitService)
    }
}