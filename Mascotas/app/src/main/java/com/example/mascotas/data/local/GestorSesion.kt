package com.example.mascotas.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion_usuario")

@Singleton
class GestorSesion @Inject constructor(
    @ApplicationContext private val contexto: Context
) {
    private object Llaves {
        val TOKEN = stringPreferencesKey("token")
        val TIPO_USUARIO = stringPreferencesKey("tipo_usuario")
        val ID_USUARIO = stringPreferencesKey("id_usuario")
        val NOMBRE_USUARIO = stringPreferencesKey("nombre_usuario")
        val EMAIL_USUARIO = stringPreferencesKey("email_usuario")
        val FOTO_URL = stringPreferencesKey("foto_url")
    }

    suspend fun guardarToken(token: String) {
        contexto.dataStore.edit { preferencias ->
            preferencias[Llaves.TOKEN] = token
        }
    }

    fun obtenerToken(): Flow<String?> {
        return contexto.dataStore.data.map { preferencias ->
            preferencias[Llaves.TOKEN]
        }
    }

    fun obtenerTokenSincrono(): String? {
        return runBlocking {
            contexto.dataStore.data.first()[Llaves.TOKEN]
        }
    }

    suspend fun eliminarToken() {
        contexto.dataStore.edit { preferencias ->
            preferencias.remove(Llaves.TOKEN)
        }
    }

    suspend fun guardarTipoUsuario(tipo: String) {
        contexto.dataStore.edit { preferencias ->
            preferencias[Llaves.TIPO_USUARIO] = tipo
        }
    }

    fun obtenerTipoUsuario(): Flow<String?> {
        return contexto.dataStore.data.map { preferencias ->
            preferencias[Llaves.TIPO_USUARIO]
        }
    }

    suspend fun guardarDatosUsuario(
        id: Int,
        nombre: String,
        email: String,
        fotoUrl: String?
    ) {
        contexto.dataStore.edit { preferencias ->
            preferencias[Llaves.ID_USUARIO] = id.toString()
            preferencias[Llaves.NOMBRE_USUARIO] = nombre
            preferencias[Llaves.EMAIL_USUARIO] = email
            fotoUrl?.let { preferencias[Llaves.FOTO_URL] = it }
        }
    }

    fun estaSesionIniciada(): Flow<Boolean> {
        return contexto.dataStore.data.map { preferencias ->
            preferencias[Llaves.TOKEN] != null
        }
    }
}

data class DatosUsuario(
    val id: Int,
    val nombre: String,
    val email: String,
    val fotoUrl: String?
)