package com.example.mascotas.ui.paseador.paseos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.mascotas.ui.common.*
import com.example.mascotas.ui.duenio.paseos.ItemDetalle
import com.example.mascotas.utils.FormateoFecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetallePaseoPaseador(
    navController: NavController,
    paseoId: Int,
    viewModel: ViewModelPaseosPaseador = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()

    val paseo = estado.paseosPendientes.find { it.id == paseoId }
        ?: estado.paseosAceptados.find { it.id == paseoId }
        ?: estado.paseosTodos.find { it.id == paseoId }

    LaunchedEffect(Unit) {
        if (paseo == null) {
            viewModel.cargarPaseos()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paseo") },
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
        if (paseo == null) {
            PantallaCargando()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Estado", style = MaterialTheme.typography.titleMedium)
                        ChipEstado(paseo.status)
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Información de la mascota",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ImagenCircular(
                                url = paseo.pet?.fotoUrl,
                                descripcion = paseo.pet?.name ?: "Mascota",
                                tamano = 80
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = paseo.pet?.name ?: "Sin nombre",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = paseo.pet?.type ?: "Sin tipo",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                paseo.pet?.notes?.let { notas ->
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer
                                        )
                                    ) {
                                        Text(
                                            text = "⚠️ $notas",
                                            modifier = Modifier.padding(8.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Detalles del paseo",
                            style = MaterialTheme.typography.titleMedium
                        )

                        ItemDetalle(
                            icono = Icons.Default.CalendarToday,
                            titulo = "Fecha programada",
                            valor = FormateoFecha.formatearFechaHora(paseo.fechaProgramada)
                        )

                        ItemDetalle(
                            icono = Icons.Default.Schedule,
                            titulo = "Duración",
                            valor = "${paseo.duracionMinutos} minutos"
                        )

                        paseo.notes?.let {
                            ItemDetalle(
                                icono = Icons.Default.Notes,
                                titulo = "Notas del cliente",
                                valor = it
                            )
                        }

                        paseo.iniciadoEn?.let {
                            ItemDetalle(
                                icono = Icons.Default.PlayArrow,
                                titulo = "Iniciado",
                                valor = FormateoFecha.formatearFechaHora(it)
                            )
                        }

                        paseo.finalizadoEn?.let {
                            ItemDetalle(
                                icono = Icons.Default.Stop,
                                titulo = "Finalizado",
                                valor = FormateoFecha.formatearFechaHora(it)
                            )
                        }
                    }
                }

                when (paseo.status) {
                    "pending" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.rechazarPaseo(paseo.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rechazar")
                            }

                            Button(
                                onClick = { viewModel.aceptarPaseo(paseo.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aceptar")
                            }
                        }
                    }
                    "accepted" -> {
                        Button(
                            onClick = { viewModel.iniciarPaseo(paseo.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Iniciar Paseo")
                        }
                    }
                    "in_progress" -> {
                        Button(
                            onClick = { viewModel.finalizarPaseo(paseo.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Stop, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Finalizar Paseo")
                        }
                    }
                }
            }
        }
    }
}