package com.example.mascotas.ui.duenio.paseadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.Mascota
import com.example.mascotas.data.api.models.SolicitudPaseo
import com.example.mascotas.data.repository.RepositorioMascotas
import com.example.mascotas.data.repository.RepositorioPaseos
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoSolicitarPaseo(
    val mascotas: List<Mascota> = emptyList(),
    val estaCargando: Boolean = false,
    val mensajeError: String? = null,
    val paseoCreado: Boolean = false
)

@HiltViewModel
class ViewModelSolicitarPaseo @Inject constructor(
    private val repositorioPaseos: RepositorioPaseos,
    private val repositorioMascotas: RepositorioMascotas
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoSolicitarPaseo())
    val estado: StateFlow<EstadoSolicitarPaseo> = _estado.asStateFlow()

    init {
        cargarMascotas()
    }

    private fun cargarMascotas() {
        viewModelScope.launch {
            repositorioMascotas.obtenerMascotas().collect { resultado ->
                when (resultado) {
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(mascotas = resultado.datos)
                    }
                    is Resultado.Error -> {
                        _estado.value = _estado.value.copy(
                            mensajeError = resultado.mensaje
                        )
                    }
                    else -> {}
                }
            }
        }
    }

    fun crearPaseo(
        paseadorId: Int,
        mascotaId: Int,
        fechaProgramada: String,
        duracionMinutos: Int,
        direccionId: Int?,
        notas: String?
    ) {
        viewModelScope.launch {
            val solicitud = SolicitudPaseo(
                paseadorId = paseadorId,
                mascotaId = mascotaId,
                fechaProgramada = fechaProgramada,
                duracionMinutos = duracionMinutos,
                direccionUsuarioId = direccionId,
                notes = notas
            )

            repositorioPaseos.crearPaseo(solicitud).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            paseoCreado = true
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

    fun reiniciarPaseoCreado() {
        _estado.value = _estado.value.copy(paseoCreado = false)
    }
}
