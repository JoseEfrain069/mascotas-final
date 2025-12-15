package com.example.mascotas.ui.paseador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.repository.RepositorioPaseadores
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoPaseador(
    val estaDisponible: Boolean = false,
    val estaCargando: Boolean = false,
    val mensajeError: String? = null,
    val ubicacionEnviada: Boolean = false
)

@HiltViewModel
class ViewModelPaseador @Inject constructor(
    private val repositorio: RepositorioPaseadores
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPaseador())
    val estado: StateFlow<EstadoPaseador> = _estado.asStateFlow()

    fun cambiarDisponibilidad(disponible: Boolean) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(estaDisponible = disponible)

            repositorio.actualizarDisponibilidad(disponible).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            mensajeError = null
                        )
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(
                            estaDisponible = !disponible,
                            estaCargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
            }
        }
    }

    fun enviarUbicacion(latitud: Double, longitud: Double) {
        viewModelScope.launch {
            repositorio.enviarUbicacion(latitud, longitud).collect { resultado ->
                when (resultado) {
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(ubicacionEnviada = true)
                    }
                    is Resultado.Error -> {
                    }
                    else -> {}
                }
            }
        }
    }

    fun limpiarMensajeError() {
        _estado.value = _estado.value.copy(mensajeError = null)
    }
}