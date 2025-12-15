package com.example.mascotas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.mascotas.ui.theme.MascotasTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.mascotas.ui.navigation.Navegacion
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MascotasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: ViewModelPrincipal = hiltViewModel()

                    val sesionIniciada by viewModel.sesionIniciada.collectAsState(initial = false)
                    val tipoUsuario by viewModel.tipoUsuario.collectAsState(initial = null)

                    Navegacion(
                        navController = navController,
                        sesionIniciada = sesionIniciada,
                        tipoUsuario = tipoUsuario
                    )
                }
            }
        }
    }
}