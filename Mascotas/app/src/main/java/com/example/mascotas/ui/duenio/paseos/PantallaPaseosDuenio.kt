package com.example.mascotas.ui.duenio.paseos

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
import com.example.mascotas.utils.obtenerTextoEstado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPaseosDuenio(
    navController: NavController,
    viewModel: ViewModelPaseosDuenio = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    var tabSeleccionado by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseos") },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Rutas.ListaPaseadores.ruta) }
            ) {
                Icon(Icons.Default.Add, "Solicitar paseo")
            }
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
                    text = { Text("Actuales") }
                )
                Tab(
                    selected = tabSeleccionado == 1,
                    onClick = { tabSeleccionado = 1 },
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
                    val paseos = if (tabSeleccionado == 0) {
                        estado.paseosActuales
                    } else {
                        estado.paseosHistorial
                    }

                    if (paseos.isEmpty()) {
                        PantallaVacia(
                            if (tabSeleccionado == 0)
                                "No tienes paseos actuales"
                            else
                                "No tienes historial de paseos"
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(paseos) { paseo ->
                                TarjetaPaseo(
                                    paseo = paseo,
                                    onClick = {
                                        navController.navigate(
                                            Rutas.DetallePaseoDueno.crearRuta(paseo.id)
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

@Composable
fun TarjetaPaseo(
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = paseo.pet?.name ?: "Mascota",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = paseo.walker?.name ?: "Paseador",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ChipEstado(paseo.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = FormateoFecha.formatearFechaHora(paseo.fechaProgramada),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${paseo.duracionMinutos} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            paseo.pet?.fotoUrl?.let { fotoUrl ->
                Spacer(modifier = Modifier.height(8.dp))
                ImagenCircular(
                    url = fotoUrl,
                    descripcion = paseo.pet?.name ?: "",
                    tamano = 40
                )
            }
        }
    }
}