package com.example.mascotas.ui.duenio.paseadores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.example.mascotas.ui.common.ImagenCircular
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mascotas.ui.common.EstrellaCalificacion
import com.example.mascotas.ui.common.PantallaCargando
import com.example.mascotas.ui.common.PantallaVacia
import com.example.mascotas.ui.navigation.Rutas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetallePaseador(
    navController: NavController,
    paseadorId: Int,
    viewModel: ViewModelPaseadores = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(paseadorId) {
        viewModel.cargarPaseador(paseadorId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paseador") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        when {
            estado.estaCargando -> {
                PantallaCargando()
            }
            estado.paseadorSeleccionado == null -> {
                PantallaVacia("Paseador no encontrado")
            }
            else -> {
                val paseador = estado.paseadorSeleccionado!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ImagenCircular(
                        url = paseador.fotoUrl,
                        descripcion = paseador.name ?: "",
                        tamano = 120
                    )

                    Text(
                        text = paseador.name ?: "",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    paseador.calificacionPromedio?.let { rating ->
                        EstrellaCalificacion(calificacion = rating)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.AttachMoney,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = paseador.precioPorHora ?: "",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            paseador.distance?.let { distancia ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (distancia < 1000) {
                                            "${distancia.toInt()} metros de distancia"
                                        } else {
                                            String.format("%.1f km de distancia", distancia / 1000)
                                        },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            navController.navigate(
                                Rutas.SolicitarPaseo.crearRuta(paseadorId)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Pets, "Solicitar")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Solicitar Paseo")
                    }
                }
            }
        }
    }
}
