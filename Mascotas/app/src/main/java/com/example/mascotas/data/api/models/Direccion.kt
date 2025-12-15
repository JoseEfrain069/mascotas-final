package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName

data class Direccion(
    val id: Int,
    val address: String,
    @SerializedName("is_available")
    val estaDisponible: Boolean
)

data class SolicitudDireccion(
    val address: String,
    @SerializedName("is_available")
    val estaDisponible: Boolean
)