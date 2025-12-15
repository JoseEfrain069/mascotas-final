package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName

data class Review(
    val id: Int,
    @SerializedName("walk_id")
    val paseoId: Int,
    val rating: Int,
    val comment: String?,
    @SerializedName("created_at")
    val creadoEn: String,
    val walk: Paseo?
)

data class SolicitudReview(
    val rating: Int,
    val comment: String?
)