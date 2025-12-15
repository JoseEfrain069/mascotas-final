package com.example.mascotas.utils

import java.text.SimpleDateFormat
import java.util.*

object FormateoFecha {
    private val formatoApi = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val formatoMostrar = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val formatoHora = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    fun formatearFechaHora(fechaApi: String?): String {
        if (fechaApi.isNullOrBlank()) return ""
        return try {
            val fecha = formatoApi.parse(fechaApi)
            fecha?.let { formatoMostrar.format(it) } ?: fechaApi
        } catch (e: Exception) {
            fechaApi
        }
    }

    fun formatearSoloHora(fechaApi: String?): String {
        if (fechaApi.isNullOrBlank()) return ""
        return try {
            val fecha = formatoApi.parse(fechaApi)
            fecha?.let { formatoHora.format(it) } ?: fechaApi
        } catch (e: Exception) {
            fechaApi
        }
    }

    fun formatearSoloFecha(fechaApi: String?): String {
        if (fechaApi.isNullOrBlank()) return ""
        return try {
            val fecha = formatoApi.parse(fechaApi)
            fecha?.let { formatoFecha.format(it) } ?: fechaApi
        } catch (e: Exception) {
            fechaApi
        }
    }

    fun obtenerFechaParaApi(fecha: Date): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(fecha)
    }
}