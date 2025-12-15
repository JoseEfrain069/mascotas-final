package com.example.mascotas.ui.duenio.paseos

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.mascotas.ui.common.PantallaCargando
import com.example.mascotas.ui.common.PantallaError
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMonitoreoPaseo(
    navController: NavController,
    paseoId: Int,
    viewModel: ViewModelDetallePaseo = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val paseo = estado.paseo

    LaunchedEffect(paseoId) {
        viewModel.cargarPaseo(paseoId)
        while (true) {
            delay(60000) // 60 segundos
            viewModel.cargarPaseo(paseoId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monitoreo del Paseo") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { viewModel.cargarPaseo(paseoId) }) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        when {
            estado.estaCargando && paseo == null -> {
                PantallaCargando()
            }
            estado.mensajeError != null && paseo == null -> {
                PantallaError(
                    mensaje = estado.mensajeError!!,
                    alReintentar = { viewModel.cargarPaseo(paseoId) }
                )
            }
            paseo != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Paseo con ${paseo.pet?.name}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Paseador: ${paseo.walker?.name}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (paseo.route != null && paseo.route.isNotEmpty()) {
                        val puntos = paseo.route.map { punto ->
                            LatLng(
                                punto.latitude.toDoubleOrNull() ?: 0.0,
                                punto.longitude.toDoubleOrNull() ?: 0.0
                            )
                        }

                        val posicionCamara = rememberCameraPositionState {
                            position = CameraPosition.fromLatLngZoom(
                                puntos.lastOrNull() ?: LatLng(0.0, 0.0),
                                15f
                            )
                        }

                        GoogleMap(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            cameraPositionState = posicionCamara
                        ) {
                            puntos.lastOrNull()?.let { ultimaPosicion ->
                                Marker(
                                    state = MarkerState(position = ultimaPosicion),
                                    title = "Ubicación actual",
                                    snippet = paseo.walker?.name
                                )
                            }

                            if (puntos.size > 1) {
                                Polyline(
                                    points = puntos,
                                    color = androidx.compose.ui.graphics.Color.Blue,
                                    width = 10f
                                )
                            }

                            puntos.firstOrNull()?.let { primeraPosicion ->
                                Marker(
                                    state = MarkerState(position = primeraPosicion),
                                    title = "Inicio del paseo"
                                )
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Sin datos de ubicación",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "El paseador aún no ha iniciado el recorrido",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Puntos registrados: ${paseo.route?.size ?: 0}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            paseo.route?.lastOrNull()?.registradoEn?.let { ultimaActualizacion ->
                                Text(
                                    text = "Última actualización: $ultimaActualizacion",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "El mapa se actualiza automáticamente cada minuto",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}