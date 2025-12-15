package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName


data class UsuarioActual(
    val id: Int,
    val name: String,
    val email: String,
    @SerializedName("photo_url")
    val fotoUrl: String?,
    val type: String
)