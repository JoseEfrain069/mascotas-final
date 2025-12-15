package com.example.mascotas.data.api.models

data class RespuestaExito(
    val message: String
)

data class RespuestaError(
    val message: String,
    val errors: Map<String, List<String>>?
)