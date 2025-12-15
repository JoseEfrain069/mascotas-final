package com.example.mascotas.data.repository

import com.example.mascotas.data.api.ApiService
import com.example.mascotas.data.api.models.Paseador
import com.example.mascotas.data.api.models.SolicitudDisponibilidad
import com.example.mascotas.data.api.models.SolicitudUbicacion
import com.example.mascotas.utils.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositorioPaseadores @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun obtenerPaseadoresCercanos(
        latitud: Double,
        longitud: Double
    ): Flow<Resultado<List<Paseador>>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerPaseadoresCercanos(
                SolicitudUbicacion(latitud.toString(), longitud.toString())
            )
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar paseadores"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun obtenerPaseador(id: Int): Flow<Resultado<Paseador>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerPaseador(id)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar paseador"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun actualizarDisponibilidad(disponible: Boolean): Flow<Resultado<String>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.actualizarDisponibilidad(
                SolicitudDisponibilidad(disponible)
            )
            if (respuesta.isSuccessful) {
                emit(Resultado.Exito("Disponibilidad actualizada"))
            } else {
                emit(Resultado.Error("Error al actualizar disponibilidad"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun enviarUbicacion(
        latitud: Double,
        longitud: Double
    ): Flow<Resultado<String>> = flow {
        try {
            val respuesta = apiService.enviarUbicacionPaseador(
                SolicitudUbicacion(latitud.toString(), longitud.toString())
            )
            if (respuesta.isSuccessful) {
                emit(Resultado.Exito("Ubicación actualizada"))
            } else {
                emit(Resultado.Error("Error al enviar ubicación"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }
}