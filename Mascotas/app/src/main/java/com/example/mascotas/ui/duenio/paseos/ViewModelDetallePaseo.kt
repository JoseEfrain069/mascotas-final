package com.example.mascotas.ui.duenio.paseos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.FotoPaseo
import com.example.mascotas.data.api.models.Paseo
import com.example.mascotas.data.repository.RepositorioPaseos
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoDetallePaseo(
    val paseo: Paseo? = null,
    val fotos: List<FotoPaseo> = emptyList(),
    val estaCargando: Boolean = false,
    val estaCargandoFotos: Boolean = false,
    val mensajeError: String? = null,
    val reviewEnviado: Boolean = false
)

@HiltViewModel
class ViewModelDetallePaseo @Inject constructor(
    private val repositorio: RepositorioPaseos
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDetallePaseo())
    val estado: StateFlow<EstadoDetallePaseo> = _estado.asStateFlow()

    fun cargarPaseo(paseoId: Int) {
        viewModelScope.launch {
            repositorio.obtenerPaseo(paseoId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            paseo = resultado.datos,
                            estaCargando = false,
                            mensajeError = null
                        )
                        if (resultado.datos.status in listOf("accepted", "in_progress", "completed")) {
                            cargarFotos(paseoId)
                        }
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

    fun cargarFotos(paseoId: Int) {
        viewModelScope.launch {
            repositorio.obtenerFotosPaseo(paseoId).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargandoFotos = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            fotos = resultado.datos,
                            estaCargandoFotos = false
                        )
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(estaCargandoFotos = false)
                    }
                }
            }
        }
    }

    fun enviarReview(paseoId: Int, calificacion: Int, comentario: String?) {
        viewModelScope.launch {
            repositorio.crearReview(paseoId, calificacion, comentario).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            reviewEnviado = true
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

    fun reiniciarReviewEnviado() {
        _estado.value = _estado.value.copy(reviewEnviado = false)
    }
}
