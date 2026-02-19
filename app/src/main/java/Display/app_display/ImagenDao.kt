package Display.app_display

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ImagenDao {
    // Obtiene todas las imágenes y nos avisa automáticamente si hay cambios (Flow)
    @Query("SELECT * FROM imagenes")
    fun getAllImagenes(): Flow<List<ImagenEntity>>

    // Inserta una nueva imagen. Si el ID ya existe, lo reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarImagen(imagen: ImagenEntity)

    // Borra una imagen específica
    @Delete
    suspend fun eliminarImagen(imagen: ImagenEntity)
}