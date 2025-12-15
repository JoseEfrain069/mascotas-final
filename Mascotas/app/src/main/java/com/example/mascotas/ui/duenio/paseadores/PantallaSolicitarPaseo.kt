package com.example.mascotas.ui.duenio.paseadores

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
import com.example.mascotas.utils.FormateoFecha
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSolicitarPaseo(
    navController: NavController,
    paseadorId: Int,
    viewModel: ViewModelSolicitarPaseo = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()

    var mascotaSeleccionadaId by remember { mutableStateOf<Int?>(null) }
    var mascotaExpandida by remember { mutableStateOf(false) }
    var fechaSeleccionada by remember { mutableStateOf(Date()) }
    var duracion by remember { mutableStateOf("30") }
    var notas by remember { mutableStateOf("") }

    val duracionesComunes = listOf("15", "30", "45", "60", "90", "120")
    var duracionExpandida by remember { mutableStateOf(false) }

    LaunchedEffect(estado.paseoCreado) {
        if (estado.paseoCreado) {
            navController.popBackStack(navController.graph.startDestinationId, false)
            viewModel.reiniciarPaseoCreado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitar Paseo") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Completa los datos del paseo",
                style = MaterialTheme.typography.titleLarge
            )

            ExposedDropdownMenuBox(
                expanded = mascotaExpandida,
                onExpandedChange = { mascotaExpandida = !mascotaExpandida }
            ) {
                OutlinedTextField(
                    value = estado.mascotas.find { it.id == mascotaSeleccionadaId }?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Selecciona tu mascota") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = mascotaExpandida)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )

                ExposedDropdownMenu(
                    expanded = mascotaExpandida,
                    onDismissRequest = { mascotaExpandida = false }
                ) {
                    estado.mascotas.forEach { mascota ->
                        DropdownMenuItem(
                            text = { Text("${mascota.name} (${mascota.type})") },
                            onClick = {
                                mascotaSeleccionadaId = mascota.id
                                mascotaExpandida = false
                            }
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Fecha y hora programada",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Por ahora: ${FormateoFecha.obtenerFechaParaApi(fechaSeleccionada)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "(Implementar DateTimePicker)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = duracionExpandida,
                onExpandedChange = { duracionExpandida = !duracionExpandida }
            ) {
                OutlinedTextField(
                    value = "$duracion minutos",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Duración del paseo") },
                    leadingIcon = { Icon(Icons.Default.Schedule, "Duración") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = duracionExpandida)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )

                ExposedDropdownMenu(
                    expanded = duracionExpandida,
                    onDismissRequest = { duracionExpandida = false }
                ) {
                    duracionesComunes.forEach { dur ->
                        DropdownMenuItem(
                            text = { Text("$dur minutos") },
                            onClick = {
                                duracion = dur
                                duracionExpandida = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas adicionales (opcional)") },
                placeholder = { Text("Instrucciones especiales para el paseador") },
                leadingIcon = { Icon(Icons.Default.Notes, "Notas") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4
            )

            estado.mensajeError?.let { mensaje ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    mascotaSeleccionadaId?.let { mascotaId ->
                        viewModel.crearPaseo(
                            paseadorId = paseadorId,
                            mascotaId = mascotaId,
                            fechaProgramada = FormateoFecha.obtenerFechaParaApi(fechaSeleccionada),
                            duracionMinutos = duracion.toIntOrNull() ?: 30,
                            direccionId = null,
                            notas = notas.ifBlank { null }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !estado.estaCargando && mascotaSeleccionadaId != null
            ) {
                if (estado.estaCargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Send, "Enviar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Solicitar Paseo")
                }
            }
        }
    }
}