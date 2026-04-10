package com.jrlsoftware.de3tac.qr.api

import com.jrlsoftware.de3tac.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private var baseUrl: String = "http://localhost/"
    
    // Solo mostramos logs detallados en modo DEBUG (desarrollo)
    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private var _eventApi: EventApi? = null

    fun updateBaseUrl(newUrl: String) {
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
