package com.example.mascotas.data.repository

import com.example.mascotas.data.api.ApiService
import com.example.mascotas.data.api.models.*
import com.example.mascotas.data.local.GestorSesion
import com.example.mascotas.utils.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositorioAutenticacion @Inject constructor(
    private val apiService: ApiService,
    private val gestorSesion: GestorSesion
) {
    suspend fun loginDueno(email: String, password: String): Flow<Resultado<String>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.loginDueno(SolicitudLogin(email, password))
            if (respuesta.isSuccessful && respuesta.body() != null) {
                val token = respuesta.body()!!.token
                gestorSesion.guardarToken(token)
                gestorSesion.guardarTipoUsuario("dueno")
                emit(Resultado.Exito(token))
            } else {
                emit(Resultado.Error("Credenciales incorrectas"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun loginPaseador(email: String, password: String): Flow<Resultado<String>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.loginPaseador(SolicitudLogin(email, password))
            if (respuesta.isSuccessful && respuesta.body() != null) {
                val token = respuesta.body()!!.token
                gestorSesion.guardarToken(token)
                gestorSesion.guardarTipoUsuario("paseador")
                emit(Resultado.Exito(token))
            } else {
                emit(Resultado.Error("Credenciales incorrectas"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun registroDueno(
        nombre: String,
        email: String,
        password: String
    ): Flow<Resultado<String>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.registroDueno(
                SolicitudRegistroDueno(nombre, email, password)
            )
            if (respuesta.isSuccessful) {
                emit(Resultado.Exito("Registro exitoso"))
            } else {
                emit(Resultado.Error("Error al registrarse"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    suspend fun registroPaseador(
        nombre: String,
        email: String,
        password: String,
        precioPorHora: String
    ): Flow<Resultado<String>> = flow {
        emit(Resultado.Cargando)
        try {
            val respuesta = apiService.registroPaseador(
                SolicitudRegistroPaseador(nombre, email, password, precioPorHora)
            )
            if (respuesta.isSuccessful) {
                emit(Resultado.Exito("Registro exitoso"))
            } else {
                emit(Resultado.Error("Error al registrarse"))
            }
        } catch (e: Exception) {
            emit(Resultado.Error(e.message ?: "Error de conexión"))
        }
    }

    fun estaSesionIniciada(): Flow<Boolean> = gestorSesion.estaSesionIniciada()

    fun obtenerTipoUsuario(): Flow<String?> = gestorSesion.obtenerTipoUsuario()
}