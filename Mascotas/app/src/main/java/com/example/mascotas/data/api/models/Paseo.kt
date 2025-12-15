package com.example.mascotas.data.api.models

import com.google.gson.annotations.SerializedName


data class Paseo(
    val id: Int,
    @SerializedName("walker_id")
    val paseadorId: Int,
    @SerializedName("pet_id")
    val mascotaId: Int,
    @SerializedName("user_address_id")
    val direccionUsuarioId: Int?,
    @SerializedName("scheduled_at")
    val fechaProgramada: String,
    @SerializedName("duration_minutes")
    val duracionMinutos: Int,
    val status: String,
    val notes: String?,
    @SerializedName("started_at")
    val iniciadoEn: String?,
    @SerializedName("ended_at")
    val finalizadoEn: String?,
    @SerializedName("created_at")
    val creadoEn: String,
    val walker: Paseador?,
    val pet: Mascota?,
    val route: List<PuntoRuta>?
)

data class PuntoRuta(
    val latitude: String,
    val longitude: String,
    @SerializedName("recorded_at")
    val registradoEn: String
)

data class SolicitudPaseo(
    @SerializedName("walker_id")
    val paseadorId: Int,
    @SerializedName("pet_id")
    val mascotaId: Int,
    @SerializedName("scheduled_at")
    val fechaProgramada: String,
    @SerializedName("duration_minutes")
    val duracionMinutos: Int,
    @SerializedName("user_address_id")
    val direccionUsuarioId: Int?,
    val notes: String?
)