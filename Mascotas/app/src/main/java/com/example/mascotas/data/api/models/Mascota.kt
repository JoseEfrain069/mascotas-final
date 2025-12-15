package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName


data class Mascota(
    val id: Int,
    val name: String,
    val type: String,
    val notes: String?,
    @SerializedName("photo_url")
    val fotoUrl: String?
)

data class SolicitudMascota(
    val name: String,
    val type: String,
    val notes: String?
)