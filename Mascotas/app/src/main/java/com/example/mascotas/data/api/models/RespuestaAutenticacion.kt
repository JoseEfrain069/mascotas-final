package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName

data class RespuestaLoginDueno(
    @SerializedName("access_token")
    val token: String,
    @SerializedName("token_type")
    val tipoToken: String = "Bearer"
)

data class RespuestaLoginPaseador(
    val token: String
)

data class SolicitudLogin(
    val email: String,
    val password: String
)

data class SolicitudRegistroDueno(
    val name: String,
    val email: String,
    val password: String
)

data class SolicitudRegistroPaseador(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("price_hour")
    val precioPorHora: String
)