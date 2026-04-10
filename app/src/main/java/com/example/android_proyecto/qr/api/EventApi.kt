package com.jrlsoftware.de3tac.qr.api

import com.jrlsoftware.de3tac.qr.model.TicketResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface EventApi {
    // Per a verificar dades (Mode Consulta)
    @GET("api/ticket/{hash}")
    suspend fun verifyTicket(@Path("hash") hash: String): Response<TicketResponse>

    // Per a registrar l'entrada (Mode Accés)
    @GET("api/ticket/{hash}/use")
    suspend fun enterEvent(@Path("hash") hash: String): Response<TicketResponse>
}
