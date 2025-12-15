package com.example.mascotas

import androidx.lifecycle.ViewModel
import com.example.mascotas.data.repository.RepositorioAutenticacion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ViewModelPrincipal @Inject constructor(
    private val repositorioAuth: RepositorioAutenticacion
) : ViewModel() {

    val sesionIniciada: Flow<Boolean> = repositorioAuth.estaSesionIniciada()
    val tipoUsuario: Flow<String?> = repositorioAuth.obtenerTipoUsuario()
}