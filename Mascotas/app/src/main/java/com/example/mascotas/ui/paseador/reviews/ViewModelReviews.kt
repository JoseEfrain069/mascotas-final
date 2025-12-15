package com.example.mascotas.ui.paseador.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.Review
import com.example.mascotas.data.api.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoReviews(
    val reviews: List<Review> = emptyList(),
    val estaCargando: Boolean = false,
    val mensajeError: String? = null
)

@HiltViewModel
class ViewModelReviews @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoReviews())
    val estado: StateFlow<EstadoReviews> = _estado.asStateFlow()

    init {
        cargarReviews()
    }

    fun cargarReviews() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(estaCargando = true)
            try {
                val respuesta = apiService.obtenerReviews()
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    _estado.value = _estado.value.copy(
                        reviews = respuesta.body()!!.sortedByDescending { it.creadoEn },
                        estaCargando = false,
                        mensajeError = null
                    )
                } else {
                    _estado.value = _estado.value.copy(
                        estaCargando = false,
                        mensajeError = "Error al cargar reviews"
                    )
                }
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    estaCargando = false,
                    mensajeError = e.message ?: "Error de conexión"
                )
            }
        }
    }
}