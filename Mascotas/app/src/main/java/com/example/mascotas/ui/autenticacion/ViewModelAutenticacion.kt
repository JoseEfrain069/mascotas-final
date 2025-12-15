package com.example.mascotas.ui.autenticacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.repository.RepositorioAutenticacion
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoAutenticacion(
    val estaCargando: Boolean = false,
    val mensajeError: String? = null,
    val loginExitoso: Boolean = false,
    val tipoUsuario: String? = null
)

@HiltViewModel
class ViewModelAutenticacion @Inject constructor(
    private val repositorio: RepositorioAutenticacion
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoAutenticacion())
    val estado: StateFlow<EstadoAutenticacion> = _estado.asStateFlow()

    fun loginDueno(email: String, password: String) {
        viewModelScope.launch {
            repositorio.loginDueno(email, password).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = true,
                            mensajeError = null
                        )
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            loginExitoso = true,
                            tipoUsuario = "dueno"
                        )
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
            }
        }
    }

    fun loginPaseador(email: String, password: String) {
        viewModelScope.launch {
            repositorio.loginPaseador(email, password).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = true,
                            mensajeError = null
                        )
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            loginExitoso = true,
                            tipoUsuario = "paseador"
                        )
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
            }
        }
    }

    fun registroDueno(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            repositorio.registroDueno(nombre, email, password).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = true,
                            mensajeError = null
                        )
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            loginExitoso = true
                        )
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
            }
        }
    }

    fun registroPaseador(
        nombre: String,
        email: String,
        password: String,
        precioPorHora: String
    ) {
        viewModelScope.launch {
            repositorio.registroPaseador(
                nombre,
                email,
                password,
                precioPorHora
            ).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = true,
                            mensajeError = null
                        )
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            loginExitoso = true
                        )
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
            }
        }
    }

    fun limpiarMensajeError() {
        _estado.value = _estado.value.copy(mensajeError = null)
    }

    fun reiniciarEstado() {
        _estado.value = EstadoAutenticacion()
    }
}