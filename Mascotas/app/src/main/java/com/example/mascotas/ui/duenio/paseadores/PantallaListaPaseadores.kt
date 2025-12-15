package com.example.mascotas.ui.duenio.paseadores

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.mascotas.data.api.models.Paseador
import com.example.mascotas.ui.common.*
import com.example.mascotas.ui.navigation.Rutas
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun PantallaListaPaseadores(
    navController: NavController,
    viewModel: ViewModelPaseadores = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current

    val permisoUbicacion = rememberPermissionState(
        permission = Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(permisoUbicacion.status.isGranted) {
        if (permisoUbicacion.status.isGranted) {
            try {
                val clienteUbicacion = LocationServices.getFusedLocationProviderClient(contexto)
                val ubicacion = clienteUbicacion.lastLocation.await()

                ubicacion?.let {
                    viewModel.cargarPaseadoresCercanos(it.latitude, it.longitude)
                }
            } catch (e: Exception) {
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseadores Disponibles") },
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
                    if (permisoUbicacion.status.isGranted) {
                        IconButton(
                            onClick = {
                            }
                        ) {
                            Icon(Icons.Default.Refresh, "Actualizar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            !permisoUbicacion.status.isGranted -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Necesitamos tu ubicación",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Para mostrarte los paseadores cercanos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { permisoUbicacion.launchPermissionRequest() }) {
                        Text("Permitir ubicación")
                    }
                }
            }
            estado.estaCargando -> {
                PantallaCargando()
            }
            estado.mensajeError != null -> {
                PantallaError(
                    mensaje = estado.mensajeError!!,
                    alReintentar = {

                    }
                )
            }
            estado.paseadores.isEmpty() -> {
                PantallaVacia("No hay paseadores disponibles cerca")
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estado.paseadores) { paseador ->
                        TarjetaPaseador(
                            paseador = paseador,
                            onClick = {
                                navController.navigate(
                                    Rutas.DetallePaseador.crearRuta(paseador.id)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPaseador(
    paseador: Paseador,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImagenCircular(
                url = paseador.fotoUrl,
                descripcion = paseador.name,
                tamano = 60
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = paseador.name,
                    style = MaterialTheme.typography.titleMedium
                )

                paseador.calificacionPromedio?.let { rating ->
                    EstrellaCalificacion(calificacion = rating)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = paseador.precioPorHora,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                paseador.distance?.let { distancia ->
                    Text(
                        text = if (distancia < 1000) {
                            "${distancia.toInt()} m"
                        } else {
                            String.format("%.1f km", distancia / 1000)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}