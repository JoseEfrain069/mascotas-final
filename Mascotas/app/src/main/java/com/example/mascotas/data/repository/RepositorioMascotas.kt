package com.example.mascotas.data.repository

import com.example.mascotas.data.api.ApiService
import com.example.mascotas.data.api.models.Mascota
import com.example.mascotas.data.api.models.SolicitudMascota
import com.example.mascotas.utils.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositorioMascotas @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun obtenerMascotas(): Flow<Resultado<List<Mascota>>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.obtenerMascotas()
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al cargar mascotas"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun crearMascota(
        nombre: String,
        tipo: String,
        notas: String?
    ): Flow<Resultado<Mascota>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.crearMascota(
                SolicitudMascota(nombre, tipo, notas)
            )
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al crear mascota"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun actualizarMascota(
        id: Int,
        nombre: String,
        tipo: String,
        notas: String?
    ): Flow<Resultado<Mascota>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.actualizarMascota(
                id,
                SolicitudMascota(nombre, tipo, notas)
            )
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al actualizar mascota"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun eliminarMascota(id: Int): Flow<Resultado<String>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.eliminarMascota(id)
            if (respuesta.isSuccessful) {
                emit(Resultado.Exito("Mascota eliminada"))
            } else {
                emit(Resultado.Error("Error al eliminar mascota"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun subirFotoMascota(id: Int, photo: MultipartBody.Part): Flow<Resultado<Mascota>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.subirFotoMascota(id, photo)
            if (respuesta.isSuccessful && respuesta.body() != null) {
                emit(Resultado.Exito(respuesta.body()!!))
            } else {
                emit(Resultado.Error("Error al subir foto"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }
}