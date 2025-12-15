package com.example.mascotas.ui.duenio.mascotas

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mascotas.data.api.models.Mascota
import com.example.mascotas.data.repository.RepositorioMascotas
import com.example.mascotas.utils.GestorFotos
import com.example.mascotas.utils.Resultado
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoMascotas(
    val mascotas: List<Mascota> = emptyList(),
    val estaCargando: Boolean = false,
    val mensajeError: String? = null,
    val operacionExitosa: Boolean = false
)

@HiltViewModel
class ViewModelMascotas @Inject constructor(
    private val repositorio: RepositorioMascotas
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoMascotas())
    val estado: StateFlow<EstadoMascotas> = _estado.asStateFlow()

    init {
        cargarMascotas()
    }

    fun cargarMascotas() {
        viewModelScope.launch {
            repositorio.obtenerMascotas().collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            mascotas = resultado.datos,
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

    fun crearMascota(nombre: String, tipo: String, notas: String?) {
        viewModelScope.launch {
            repositorio.crearMascota(nombre, tipo, notas).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarMascotas()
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

    fun actualizarMascota(id: Int, nombre: String, tipo: String, notas: String?) {
        viewModelScope.launch {
            repositorio.actualizarMascota(id, nombre, tipo, notas).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarMascotas()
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

    fun eliminarMascota(id: Int) {
        viewModelScope.launch {
            repositorio.eliminarMascota(id).collect { resultado ->
                when (resultado) {
                    is Resultado.Cargando -> {
                        _estado.value = _estado.value.copy(estaCargando = true)
                    }
                    is Resultado.Exito -> {
                        _estado.value = _estado.value.copy(
                            estaCargando = false,
                            operacionExitosa = true
                        )
                        cargarMascotas()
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

    fun subirFotoMascota(mascotaId: Int, uri: Uri, contexto: Context) {
        viewModelScope.launch {
            val multipart = GestorFotos.crearMultipartDesdUri(contexto, uri)

            if (multipart != null) {
                repositorio.subirFotoMascota(mascotaId, multipart).collect { resultado ->
                    when (resultado) {
                        is Resultado.Cargando -> {
                            _estado.value = _estado.value.copy(estaCargando = true)
                        }
                        is Resultado.Exito -> {
                            _estado.value = _estado.value.copy(
                                estaCargando = false,
                                operacionExitosa = true
                            )
                            cargarMascotas() // Recargamos para ver la foto nueva
                        }
                        is Resultado.Error -> {
                            _estado.value = _estado.value.copy(
                                estaCargando = false,
                                mensajeError = resultado.mensaje
                            )
                        }
                    }
                }
            } else {
                _estado.value = _estado.value.copy(
                    mensajeError = "Error al procesar la imagen"
                )
            }
        }
    }

    fun limpiarMensajeError() {
        _estado.value = _estado.value.copy(mensajeError = null)
    }

    fun reiniciarOperacionExitosa() {
        _estado.value = _estado.value.copy(operacionExitosa = false)
    }
}