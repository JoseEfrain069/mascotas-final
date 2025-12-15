package com.example.mascotas.ui.duenio.paseos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.mascotas.ui.common.*
import com.example.mascotas.ui.navigation.Rutas
import com.example.mascotas.utils.FormateoFecha
import com.example.mascotas.utils.estaFinalizado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetallePaseoDuenio(
    navController: NavController,
    paseoId: Int,
    viewModel: ViewModelDetallePaseo = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(paseoId) {
        viewModel.cargarPaseo(paseoId)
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
        when {
            estado.estaCargando -> {
                PantallaCargando()
            }
            estado.mensajeError != null -> {
                PantallaError(
                    mensaje = estado.mensajeError!!,
                    alReintentar = { viewModel.cargarPaseo(paseoId) }
                )
            }
            estado.paseo == null -> {
                PantallaVacia("Paseo no encontrado")
            }
            else -> {
                val paseo = estado.paseo!!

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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estado del paseo",
                                style = MaterialTheme.typography.titleMedium
                            )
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
                                text = "Mascota",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ImagenCircular(
                                    url = paseo.pet?.fotoUrl,
                                    descripcion = paseo.pet?.name ?: "Mascota",
                                    tamano = 50
                                )
                                Column {
                                    Text(
                                        text = paseo.pet?.name ?: "Sin nombre",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = paseo.pet?.type ?: "Sin tipo",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Paseador",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ImagenCircular(
                                    url = paseo.walker?.fotoUrl,
                                    descripcion = paseo.walker?.name ?: "Paseador",
                                    tamano = 50
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = paseo.walker?.name ?: "Sin nombre",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    paseo.walker?.calificacionPromedio?.let { rating ->
                                        EstrellaCalificacion(calificacion = rating)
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
                                text = "Detalles",
                                style = MaterialTheme.typography.titleMedium
                            )

                            ItemDetalle(
                                icono = Icons.Default.CalendarToday,
                                titulo = "Fecha y hora",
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
                                    titulo = "Notas",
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

                    if (estado.fotos.isNotEmpty()) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Fotos del paseo",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(estado.fotos) { foto ->
                                        AsyncImage(
                                            model = foto.fotoUrl,
                                            contentDescription = "Foto del paseo",
                                            modifier = Modifier
                                                .size(120.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (paseo.estaFinalizado()) {
                        Button(
                            onClick = {
                                navController.navigate(
                                    Rutas.DejarReview.crearRuta(paseo.id)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Star, "Review")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dejar calificación")
                        }
                    }

                    if (paseo.status == "in_progress") {
                        Button(
                            onClick = {
                                navController.navigate(
                                    Rutas.MonitoreoPaseo.crearRuta(paseo.id)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Map, "Mapa")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ver en mapa")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemDetalle(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    valor: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}