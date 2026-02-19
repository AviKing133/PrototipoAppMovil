package Display.app_display

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.*

class BluetoothConnectionService {

    // El UUID estándar para comunicación serial (SPP)
    private val uuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var socket: BluetoothSocket? = null

    @SuppressLint("MissingPermission")
    suspend fun connect(device: BluetoothDevice): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Creamos el socket
                socket = device.createRfcommSocketToServiceRecord(uuid)
                // Intentamos conectar
                socket?.connect()
                true // Conexión exitosa
            } catch (e: IOException) {
                e.printStackTrace()
                try { socket?.close() } catch (closeException: IOException) {}
                false // Falló la conexión
            }
        }
    }

    fun sendMessage(message: String) {
        try {
            socket?.outputStream?.write(message.toByteArray())
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun disconnect() {
        try { socket?.close() } catch (e: IOException) {}
    }
}