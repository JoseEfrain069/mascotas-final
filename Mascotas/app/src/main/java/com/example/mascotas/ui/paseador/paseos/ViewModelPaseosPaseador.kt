package com.example.mascotas.ui.paseador.paseos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.Paseo
import com.example.mascotas.data.repository.RepositorioPaseos
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoPaseosPaseador(
    val paseosPendientes: List<Paseo> = emptyList(),
    val paseosAceptados: List<Paseo> = emptyList(),
    val paseosTodos: List<Paseo> = emptyList(),
    val estaCargando: Boolean = false,
    val mensajeError: String? = null,
    val operacionExitosa: Boolean = false
)

@HiltViewModel
class ViewModelPaseosPaseador @Inject constructor(
    private val repositorio: RepositorioPaseos
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPaseosPaseador())
    val estado: StateFlow<EstadoPaseosPaseador> = _estado.asStateFlow()

    init {
        cargarPaseos()
    }

    fun cargarPaseos() {
        viewModelScope.launch {
            repositorio.obtenerPaseosPendientes().collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            paseosPendientes = resultado.datos,
                            estaCargando = false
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

        viewModelScope.launch {
            repositorio.obtenerPaseosAceptados().collect { resultado ->
                when (resultado) {
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            paseosAceptados = resultado.datos
                        )
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            repositorio.obtenerPaseos().collect { resultado ->
                when (resultado) {
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            paseosTodos = resultado.datos.filter {
                                it.status in listOf("completed", "rejected")
                            }
                        )
                    }
                    else -> {}
                }
            }
        }
    }

    fun aceptarPaseo(paseoId: Int) {
        viewModelScope.launch {
            repositorio.aceptarPaseo(paseoId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarPaseos()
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

    fun rechazarPaseo(paseoId: Int) {
        viewModelScope.launch {
            repositorio.rechazarPaseo(paseoId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarPaseos()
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

    fun iniciarPaseo(paseoId: Int) {
        viewModelScope.launch {
            repositorio.iniciarPaseo(paseoId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarPaseos()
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

    fun finalizarPaseo(paseoId: Int) {
        viewModelScope.launch {
            repositorio.finalizarPaseo(paseoId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarPaseos()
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

    fun reiniciarOperacionExitosa() {
        _estado.value = _estado.value.copy(operacionExitosa = false)
    }

    fun limpiarMensajeError() {
        _estado.value = _estado.value.copy(mensajeError = null)
    }
}