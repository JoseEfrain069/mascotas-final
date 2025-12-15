package com.example.mascotas.ui.duenio.paseadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.Paseador
import com.example.mascotas.data.repository.RepositorioPaseadores
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoPaseadores(
    val paseadores: List<Paseador> = emptyList(),
    val paseadorSeleccionado: Paseador? = null,
    val estaCargando: Boolean = false,
    val mensajeError: String? = null
)

@HiltViewModel
class ViewModelPaseadores @Inject constructor(
    private val repositorio: RepositorioPaseadores
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPaseadores())
    val estado: StateFlow<EstadoPaseadores> = _estado.asStateFlow()

    fun cargarPaseadoresCercanos(latitud: Double, longitud: Double) {
        viewModelScope.launch {
            repositorio.obtenerPaseadoresCercanos(latitud, longitud).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            paseadores = resultado.datos,
                            estaCargando = false,
                            mensajeError = null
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

    fun cargarPaseador(paseadorId: Int) {
        viewModelScope.launch {
            repositorio.obtenerPaseador(paseadorId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            paseadorSeleccionado = resultado.datos,
                            estaCargando = false,
                            mensajeError = null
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
}