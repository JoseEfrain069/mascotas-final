package com.example.mascotas.data.repository

import com.example.mascotas.data.api.ApiService
import com.example.mascotas.data.api.models.FotoPaseo
import com.example.mascotas.data.api.models.Paseo
import com.example.mascotas.data.api.models.Review
import com.example.mascotas.data.api.models.SolicitudPaseo
import com.example.mascotas.data.api.models.SolicitudReview
import com.example.mascotas.utils.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositorioPaseos @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun obtenerPaseos(): Flow<Resultado<List<Paseo>>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerPaseos()
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar paseos"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun obtenerPaseo(id: Int): Flow<Resultado<Paseo>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerPaseo(id)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar paseo"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun crearPaseo(solicitud: SolicitudPaseo): Flow<Resultado<Paseo>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.crearPaseo(solicitud)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al crear paseo"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun obtenerPaseosPendientes(): Flow<Resultado<List<Paseo>>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerPaseosPendientes()
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar paseos"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun obtenerPaseosAceptados(): Flow<Resultado<List<Paseo>>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerPaseosAceptados()
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar paseos"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun aceptarPaseo(id: Int): Flow<Resultado<Paseo>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.aceptarPaseo(id)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al aceptar paseo"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun rechazarPaseo(id: Int): Flow<Resultado<Paseo>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.rechazarPaseo(id)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al rechazar paseo"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun iniciarPaseo(id: Int): Flow<Resultado<Paseo>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.iniciarPaseo(id)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al iniciar paseo"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun finalizarPaseo(id: Int): Flow<Resultado<Paseo>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.finalizarPaseo(id)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al finalizar paseo"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun crearReview(
        paseoId: Int,
        calificacion: Int,
        comentario: String?
    ): Flow<Resultado<Review>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.crearReview(
                paseoId,
                SolicitudReview(calificacion, comentario)
            )
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al crear review"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun obtenerFotosPaseo(paseoId: Int): Flow<Resultado<List<FotoPaseo>>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerFotosPaseo(paseoId)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar fotos"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }
}