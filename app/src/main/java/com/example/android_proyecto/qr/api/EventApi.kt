package com.example.android_proyecto.qr.api

import com.example.android_proyecto.qr.model.TicketResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface EventApi {
    @GET("api/event/enter/{hash}")
    suspend fun enterEvent(@Path("hash") hash: String): Response<TicketResponse>

    @GET("api/event/verify/{hash}")
    suspend fun verifyTicket(@Path("hash") hash: String): Response<TicketResponse>
}
