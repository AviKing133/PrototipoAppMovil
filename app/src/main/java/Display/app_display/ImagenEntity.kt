package Display.app_display

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "imagenes")
data class ImagenEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val rutaLocal: String // Aquí guardaremos dónde está el archivo en el móvil
)