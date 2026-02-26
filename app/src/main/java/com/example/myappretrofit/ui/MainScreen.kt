package com.example.myappretrofit.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myappretrofit.model.Device
import com.example.myappretrofit.model.DeviceData
import com.example.myappretrofit.viewmodel.DeviceViewModel
import com.example.myappretrofit.viewmodel.UiState

/**
 * Pantalla principal que muestra la lista de dispositivos y maneja los diálogos de creación/edición.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: DeviceViewModel) {
    // Escuchamos el estado del ViewModel (StateFlow)
    val uiState by viewModel.uiState.collectAsState()

    // Controladores de estado para los diálogos gráficos
    var showDialog by remember { mutableStateOf(false) }
    var deviceToEdit by remember { mutableStateOf<Device?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ejemplo CRUD Retrofit") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                deviceToEdit = null // Significa que vamos a "Crear" no a "Editar"
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Crear Dispositivo")
            }
        }
    ) { paddingValues ->
        
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            
            // Indicador de origen de datos para los estudiantes
            Text(
                text = "Datos desde: https://api.restful-api.dev",
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            // Manejo de Estados de UI (Empty, Loading, Error, Success)
            when (uiState) {
                is UiState.Idle -> {
                    // Estado inicial
                }
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    val errorMessage = (uiState as UiState.Error).message
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error: $errorMessage", color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Success -> {
                    val items = (uiState as UiState.Success).items
                    if (items.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay dispositivos.")
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(items) { device ->
                                DeviceItem(
                                    device = device,
                                    onEdit = {
                                        deviceToEdit = device
                                        showDialog = true
                                    },
                                    onDelete = {
                                        device.id?.let { id -> viewModel.deleteDevice(id) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Si showDialog es true, mostramos la ventana modal de formulario
        if (showDialog) {
            DeviceDialog(
                device = deviceToEdit,
                onDismiss = { showDialog = false },
                onSave = { newDevice ->
                    if (deviceToEdit == null) {
                        // CREATE
                        viewModel.createDevice(newDevice)
                    } else {
                        // UPDATE (Si deviceToEdit.id no es nulo)
                        deviceToEdit?.id?.let { id ->
                            viewModel.updateDevice(id, newDevice)
                        }
                    }
                    showDialog = false
                }
            )
        }
    }
}

/**
 * Componente (Tarjeta) de cada elemento en la lista (READ / LIST).
 */
@Composable
fun DeviceItem(device: Device, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onEdit() }, // Al hacer clic en la tarjeta, edita
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = device.name, fontWeight = FontWeight.Bold)
                Text(text = "ID: ${device.id ?: "Generando..."}", style = MaterialTheme.typography.bodySmall)
                device.data?.let { data ->
                    data.color?.let { Text(text = "Color: $it", style = MaterialTheme.typography.bodySmall) }
                    data.price?.let { Text(text = "Precio: $$it", style = MaterialTheme.typography.bodySmall) }
                }
            }
            // Botón de eliminar directo en la tarjeta (DELETE)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/**
 * Diálogo tipo Formulario para Crear / Editar Dispositivos (CREATE / UPDATE).
 */
@Composable
fun DeviceDialog(device: Device?, onDismiss: () -> Unit, onSave: (Device) -> Unit) {
    // Si viene un device (Editar), rellenamos los campos iniciales
    var name by remember { mutableStateOf(device?.name ?: "") }
    var color by remember { mutableStateOf(device?.data?.color ?: "") }
    var priceStr by remember { mutableStateOf(device?.data?.price?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (device == null) "Nuevo Dispositivo" else "Editar Dispositivo") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre (Ej. iPhone 15)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("Color (Ej. Negro)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Precio Numérico (Ej. 999.99)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val priceNum = priceStr.toDoubleOrNull() ?: 0.0
                // Creamos el nuevo objeto que será pasado al onSave
                // NO mandamos el ID porque:
                // Si es CREATE, la API nos lo genera.
                // Si es UPDATE, el ViewModel ya tiene el ID registrado del objeto viejo al llamar updateDevice.
                val newData = DeviceData(color = color, price = priceNum)
                val newDevice = Device(
                    id = device?.id, // Conservamos el ID original si es que existe
                    name = name, 
                    data = newData
                )
                onSave(newDevice)
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
