package com.example.mascotas.ui.paseador.reviews

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.mascotas.data.api.models.Review
import com.example.mascotas.ui.common.*
import com.example.mascotas.utils.FormateoFecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisReviews(
    navController: NavController,
    viewModel: ViewModelReviews = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()

    val promedioCalificacion = if (estado.reviews.isNotEmpty()) {
        estado.reviews.map { it.rating }.average().toFloat()
    } else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Reviews") },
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
                    IconButton(onClick = { viewModel.cargarReviews() }) {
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
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format("%.1f", promedioCalificacion),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${estado.reviews.size} calificaciones",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            when {
                estado.estaCargando -> {
                    PantallaCargando()
                }
                estado.mensajeError != null -> {
                    PantallaError(
                        mensaje = estado.mensajeError!!,
                        alReintentar = { viewModel.cargarReviews() }
                    )
                }
                estado.reviews.isEmpty() -> {
                    PantallaVacia("Aún no tienes reviews")
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estado.reviews) { review ->
                            TarjetaReview(review)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaReview(review: Review) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = if (index < review.rating)
                                Icons.Filled.Star
                            else
                                Icons.Outlined.Star,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (index < review.rating)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = FormateoFecha.formatearSoloFecha(review.creadoEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            review.comment?.let { comentario ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = comentario,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            review.walk?.pet?.let { mascota ->
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ImagenCircular(
                        url = mascota.fotoUrl,
                        descripcion = mascota.name,
                        tamano = 30
                    )
                    Text(
                        text = "Paseo con ${mascota.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}