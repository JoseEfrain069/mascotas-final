package com.example.mascotas.ui.duenio.paseos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.FotoPaseo
import com.example.mascotas.data.api.models.Paseo
import com.example.mascotas.data.repository.RepositorioPaseos
import com.example.mascotas.utils.Resultado
import com.example.mascotas.utils.esActual
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoPaseosDuenio(
    val paseos: List<Paseo> = emptyList(),
    val paseosActuales: List<Paseo> = emptyList(),
    val paseosHistorial: List<Paseo> = emptyList(),
    val estaCargando: Boolean = false,
    val mensajeError: String? = null
)

@HiltViewModel
class ViewModelPaseosDuenio @Inject constructor(
    private val repositorio: RepositorioPaseos
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPaseosDuenio())
    val estado: StateFlow<EstadoPaseosDuenio> = _estado.asStateFlow()

    init {
        cargarPaseos()
    }

    fun cargarPaseos() {
        viewModelScope.launch {
            repositorio.obtenerPaseos().collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        val paseos = resultado.datos
                        _estado.value = _estado.value.copy(
                            paseos = paseos,
                            paseosActuales = paseos.filter { it.esActual() },
                            paseosHistorial = paseos.filter { !it.esActual() },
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