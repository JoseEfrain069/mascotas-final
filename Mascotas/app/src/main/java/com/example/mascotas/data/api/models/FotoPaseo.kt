package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName

data class FotoPaseo(
    val id: Int,
    @SerializedName("walk_id")
    val paseoId: Int,
    @SerializedName("photo_url")
    val fotoUrl: String,
    @SerializedName("uploaded_at")
    val subidaEn: String
)