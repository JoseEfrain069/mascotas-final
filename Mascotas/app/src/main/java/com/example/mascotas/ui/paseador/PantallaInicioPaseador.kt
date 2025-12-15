package com.example.mascotas.ui.paseador

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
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
import com.example.mascotas.ui.navigation.Rutas
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun PantallaInicioPaseador(
    navController: NavController,
    viewModel: ViewModelPaseador = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current

    val permisoUbicacion = rememberPermissionState(
        permission = Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(estado.estaDisponible, permisoUbicacion.status.isGranted) {
        if (estado.estaDisponible && permisoUbicacion.status.isGranted) {
            while (true) {
                try {
                    val clienteUbicacion = LocationServices.getFusedLocationProviderClient(contexto)
                    val ubicacion = clienteUbicacion.lastLocation.await()

                    ubicacion?.let {
                        viewModel.enviarUbicacion(it.latitude, it.longitude)
                    }
                } catch (e: Exception) {
                }

                delay(180000)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseo Mascota - Paseador") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { /* Perfil */ }) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Perfil",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (estado.estaDisponible)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (estado.estaDisponible) "Disponible" else "No disponible",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (estado.estaDisponible)
                                "Estás recibiendo solicitudes de paseo"
                            else
                                "Activa para recibir solicitudes",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Switch(
                        checked = estado.estaDisponible,
                        onCheckedChange = { disponible ->
                            if (disponible && !permisoUbicacion.status.isGranted) {
                                permisoUbicacion.launchPermissionRequest()
                            } else {
                                viewModel.cambiarDisponibilidad(disponible)
                            }
                        }
                    )
                }
            }

            if (estado.estaDisponible && !permisoUbicacion.status.isGranted) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "⚠️ Permiso de ubicación necesario",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Necesitas activar la ubicación para recibir solicitudes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Card(
                onClick = { navController.navigate(Rutas.PaseosPaseador.ruta) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Mis Paseos",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Ver solicitudes y paseos activos",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Card(
                onClick = { navController.navigate(Rutas.MisReviews.ruta) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Mis Reviews",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Ver calificaciones de clientes",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}