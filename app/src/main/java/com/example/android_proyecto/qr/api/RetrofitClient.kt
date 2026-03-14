package com.example.android_proyecto.qr.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private var baseUrl: String = "http://localhost/" // URL por defecto (se cambiará)
    
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private var _eventApi: EventApi? = null

    fun updateBaseUrl(newUrl: String) {
        // Asegurar que la URL termine en /
        val formattedUrl = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        baseUrl = formattedUrl
        
        _eventApi = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(EventApi::class.java)
    }

    val eventApi: EventApi
        get() = _eventApi ?: throw IllegalStateException("Debes configurar la URL de la API primero")
}
