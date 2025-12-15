package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName


data class Paseador(
    val id: Int,
    val name: String,
    val email: String,
    @SerializedName("price_hour")
    val precioPorHora: String,
    @SerializedName("photo_url")
    val fotoUrl: String?,
    @SerializedName("average_rating")
    val calificacionPromedio: Float?,
    @SerializedName("is_available")
    val estaDisponible: Boolean,
    val latitude: String?,
    val longitude: String?,
    val distance: Float?
)

data class SolicitudUbicacion(
    val latitude: String,
    val longitude: String
)

data class SolicitudDisponibilidad(
    @SerializedName("is_available")
    val estaDisponible: Boolean
)