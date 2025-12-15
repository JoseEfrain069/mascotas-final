package com.example.mascotas.utils

import com.example.mascotas.data.api.models.Paseo

// Estados de paseo
const val ESTADO_PENDIENTE = "pending"
const val ESTADO_ACEPTADO = "accepted"
const val ESTADO_RECHAZADO = "rejected"
const val ESTADO_EN_CURSO = "in_progress"
const val ESTADO_FINALIZADO = "completed"

fun Paseo.esPendiente() = status == ESTADO_PENDIENTE
fun Paseo.estaAceptado() = status == ESTADO_ACEPTADO
fun Paseo.estaRechazado() = status == ESTADO_RECHAZADO
fun Paseo.estaEnCurso() = status == ESTADO_EN_CURSO
fun Paseo.estaFinalizado() = status == ESTADO_FINALIZADO

fun Paseo.esActual() = status in listOf(
    ESTADO_PENDIENTE,
    ESTADO_ACEPTADO,
    ESTADO_EN_CURSO
)

fun Paseo.obtenerTextoEstado(): String = when (status) {
    ESTADO_PENDIENTE -> "Pendiente"
    ESTADO_ACEPTADO -> "Aceptado"
    ESTADO_RECHAZADO -> "Rechazado"
    ESTADO_EN_CURSO -> "En curso"
    ESTADO_FINALIZADO -> "Finalizado"
    else -> "Desconocido"
}