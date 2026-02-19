package Display.app_display

import android.Manifest
import android.annotation.SuppressLint // IMPORT CORRECTO
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Surface ayuda a que el fondo y los colores se vean bien
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colors.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen(vm: BluetoothViewModel = viewModel()) {
    val context = LocalContext.current

    // Selector de imágenes
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { vm.guardarImagen("Img_${System.currentTimeMillis()}", it.toString()) }
    }

    // Gestor de permisos
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) vm.fetchPairedDevices(context)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Estado: ${if (vm.isConnected) "🟢 Conectado" else "🔴 Desconectado"}",
            style = MaterialTheme.typography.h6
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    permissionLauncher.launch(arrayOf(
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ))
                } else {
                    vm.fetchPairedDevices(context)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buscar Dispositivos")
        }

        // Mostrar lista de dispositivos si no está conectado
        if (!vm.isConnected) {
            vm.pairedDevices.forEach { device ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { vm.connectToDevice(device) },
                    elevation = 2.dp
                ) {
                    @SuppressLint("MissingPermission")
                    Text(
                        text = device.name ?: "Dispositivo desconocido",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Mis Imágenes",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.h6
            )
            Button(onClick = { imagePicker.launch("image/*") }) {
                Text("Añadir")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Cuadrícula de fotos
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp)
        ) {
            items(vm.imagenesGuardadas) { imagen ->
                Card(
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable { vm.sendImageCommand(imagen.nombre) },
                    elevation = 4.dp
                ) {
                    Column {
                        AsyncImage(
                            model = imagen.rutaLocal,
                            contentDescription = null,
                            modifier = Modifier
                                .height(120.dp)
                                .fillMaxWidth(),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = imagen.nombre,
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.caption,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}