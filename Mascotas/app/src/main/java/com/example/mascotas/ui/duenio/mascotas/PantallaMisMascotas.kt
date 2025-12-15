package com.example.mascotas.ui.duenio.mascotas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.mascotas.data.api.models.Mascota
import com.example.mascotas.ui.common.*
import com.example.mascotas.ui.navigation.Rutas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisMascotas(
    navController: NavController,
    viewModel: ViewModelMascotas = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    var mostrarDialogoEliminar by remember { mutableStateOf<Mascota?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Mascotas") },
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
                onClick = { navController.navigate(Rutas.AgregarMascota.ruta) }
            ) {
                Icon(Icons.Default.Add, "Agregar mascota")
            }
        }
    ) { padding ->
        when {
            estado.estaCargando -> {
                PantallaCargando()
            }
            estado.mensajeError != null -> {
                PantallaError(
                    mensaje = estado.mensajeError!!,
                    alReintentar = { viewModel.cargarMascotas() }
                )
            }
            estado.mascotas.isEmpty() -> {
                PantallaVacia("No tienes mascotas registradas")
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estado.mascotas) { mascota ->
                        ItemMascota(
                            mascota = mascota,
                            alEditar = {
                                navController.navigate(
                                    Rutas.EditarMascota.crearRuta(mascota.id)
                                )
                            },
                            alEliminar = {
                                mostrarDialogoEliminar = mascota
                            }
                        )
                    }
                }
            }
        }
    }

    mostrarDialogoEliminar?.let { mascota ->
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = null },
            title = { Text("Eliminar mascota") },
            text = { Text("¿Estás seguro de eliminar a ${mascota.name}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarMascota(mascota.id)
                        mostrarDialogoEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ItemMascota(
    mascota: Mascota,
    alEditar: () -> Unit,
    alEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ImagenCircular(
                    url = mascota.fotoUrl,
                    descripcion = mascota.name,
                    tamano = 60
                )

                Column {
                    Text(
                        text = mascota.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = mascota.type,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    mascota.notes?.let { notas ->
                        Text(
                            text = notas,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = alEditar) {
                    Icon(Icons.Default.Edit, "Editar")
                }
                IconButton(onClick = alEliminar) {
                    Icon(
                        Icons.Default.Delete,
                        "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}