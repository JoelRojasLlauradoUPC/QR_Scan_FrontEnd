package com.example.android_proyecto.qr.model

import com.google.gson.annotations.SerializedName

data class TicketResponse(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("correo_electronico") val correoElectronico: String,
    @SerializedName("tipo") val tipo: Int,
    @SerializedName("pmr") val pmr: Boolean,
    @SerializedName("hash") val hash: String,
    @SerializedName("numero_local") val numeroLocal: Int,
    @SerializedName("consumed") val consumed: Boolean // Nuevo campo añadido
)

enum class TicketType(val id: Int, val label: String) {
    ORGANITZACIO(0, "ORGANITZACIO"),
    PROFESSOR(1, "PROFESSOR"),
    AUTORITAT(2, "AUTORITAT"),
    ESTUDIANT(3, "ESTUDIANT"),
    CONVIDAT(4, "CONVIDAT");

    companion object {
        fun fromId(id: Int) = entries.find { it.id == id } ?: CONVIDAT
    }
}
