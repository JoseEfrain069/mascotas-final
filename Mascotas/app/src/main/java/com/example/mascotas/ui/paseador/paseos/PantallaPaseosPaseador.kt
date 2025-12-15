package com.example.mascotas.ui.paseador.paseos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.mascotas.data.api.models.Paseo
import com.example.mascotas.ui.common.*
import com.example.mascotas.ui.navigation.Rutas
import com.example.mascotas.utils.FormateoFecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPaseosPaseador(
    navController: NavController,
    viewModel: ViewModelPaseosPaseador = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    var tabSeleccionado by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Paseos") },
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
                    IconButton(onClick = { viewModel.cargarPaseos() }) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = tabSeleccionado) {
                Tab(
                    selected = tabSeleccionado == 0,
                    onClick = { tabSeleccionado = 0 },
                    text = { Text("Pendientes") },
                    icon = {
                        Badge {
                            Text("${estado.paseosPendientes.size}")
                        }
                    }
                )
                Tab(
                    selected = tabSeleccionado == 1,
                    onClick = { tabSeleccionado = 1 },
                    text = { Text("Aceptados") }
                )
                Tab(
                    selected = tabSeleccionado == 2,
                    onClick = { tabSeleccionado = 2 },
                    text = { Text("Historial") }
                )
            }

            when {
                estado.estaCargando -> {
                    PantallaCargando()
                }
                estado.mensajeError != null -> {
                    PantallaError(
                        mensaje = estado.mensajeError!!,
                        alReintentar = { viewModel.cargarPaseos() }
                    )
                }
                else -> {
                    val paseos = when (tabSeleccionado) {
                        0 -> estado.paseosPendientes
                        1 -> estado.paseosAceptados
                        else -> estado.paseosTodos
                    }

                    if (paseos.isEmpty()) {
                        PantallaVacia(
                            when (tabSeleccionado) {
                                0 -> "No tienes solicitudes pendientes"
                                1 -> "No tienes paseos aceptados"
                                else -> "No tienes historial"
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(paseos) { paseo ->
                                if (tabSeleccionado == 0) {
                                    TarjetaPaseoPendiente(
                                        paseo = paseo,
                                        alAceptar = { viewModel.aceptarPaseo(paseo.id) },
                                        alRechazar = { viewModel.rechazarPaseo(paseo.id) },
                                        alVerDetalle = {
                                            navController.navigate(
                                                Rutas.DetallePaseoPaseador.crearRuta(paseo.id)
                                            )
                                        }
                                    )
                                } else {
                                    TarjetaPaseoPaseador(
                                        paseo = paseo,
                                        onClick = {
                                            navController.navigate(
                                                Rutas.DetallePaseoPaseador.crearRuta(paseo.id)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPaseoPendiente(
    paseo: Paseo,
    alAceptar: () -> Unit,
    alRechazar: () -> Unit,
    alVerDetalle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImagenCircular(
                    url = paseo.pet?.fotoUrl,
                    descripcion = paseo.pet?.name ?: "Mascota",
                    tamano = 60
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = paseo.pet?.name ?: "Mascota",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = paseo.pet?.type ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    paseo.pet?.notes?.let { notas ->
                        Text(
                            text = "⚠️ $notas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = FormateoFecha.formatearFechaHora(paseo.fechaProgramada),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${paseo.duracionMinutos} min",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            paseo.notes?.let { notas ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notas: $notas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = alRechazar,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Close, "Rechazar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rechazar")
                }

                Button(
                    onClick = alAceptar,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Check, "Aceptar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Aceptar")
                }
            }
        }
    }
}

@Composable
fun TarjetaPaseoPaseador(
    paseo: Paseo,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ImagenCircular(
                        url = paseo.pet?.fotoUrl,
                        descripcion = paseo.pet?.name ?: "Mascota",
                        tamano = 50
                    )

                    Column {
                        Text(
                            text = paseo.pet?.name ?: "Mascota",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = paseo.pet?.type ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                ChipEstado(paseo.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = FormateoFecha.formatearFechaHora(paseo.fechaProgramada),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "${paseo.duracionMinutos} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}