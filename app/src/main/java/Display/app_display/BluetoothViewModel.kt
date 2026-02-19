package Display.app_display

import android.annotation.SuppressLint
import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// Cambiamos a AndroidViewModel para tener acceso a 'application'
class BluetoothViewModel(application: Application) : AndroidViewModel(application) {

    private val bluetoothService = BluetoothConnectionService()

    // 1. Inicialización de Base de Datos
    private val database = AppDatabase.getDatabase(application)
    private val imagenDao = database.imagenDao()

    // 2. Estados de Bluetooth
    private val _pairedDevices = mutableStateListOf<BluetoothDevice>()
    val pairedDevices: List<BluetoothDevice> = _pairedDevices

    var isConnected by mutableStateOf(false)
        private set

    // 3. Estado de Imágenes (Lista que viene de la DB)
    val imagenesGuardadas = mutableStateListOf<ImagenEntity>()

    init {
        // Al arrancar, cargamos las imágenes guardadas automáticamente
        cargarImagenesDesdeDB()
    }

    // --- LÓGICA DE BASE DE DATOS ---

    private fun cargarImagenesDesdeDB() {
        viewModelScope.launch {
            // Room nos devuelve un Flow, lo "escuchamos" para actualizar la UI siempre
            imagenDao.getAllImagenes().collectLatest { lista ->
                imagenesGuardadas.clear()
                imagenesGuardadas.addAll(lista)
            }
        }
    }

    fun guardarImagen(nombre: String, ruta: String) {
        viewModelScope.launch {
            val nuevaImagen = ImagenEntity(nombre = nombre, rutaLocal = ruta)
            imagenDao.insertarImagen(nuevaImagen)
        }
    }

    fun eliminarImagen(imagen: ImagenEntity) {
        viewModelScope.launch {
            imagenDao.eliminarImagen(imagen)
        }
    }

    // --- LÓGICA DE BLUETOOTH ---

    @SuppressLint("MissingPermission")
    fun fetchPairedDevices(context: Context) {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled) {
            _pairedDevices.clear()
            _pairedDevices.addAll(bluetoothAdapter.bondedDevices)
        }
    }

    fun connectToDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            val success = bluetoothService.connect(device)
            isConnected = success
        }
    }

    fun sendImageCommand(imageName: String) {
        if (isConnected) {
            bluetoothService.sendMessage(imageName)
        }
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothService.disconnect()
    }
}