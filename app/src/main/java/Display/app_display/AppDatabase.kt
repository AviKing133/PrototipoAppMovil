package Display.app_display

import androidx.room.Database
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.Room

// Aquí registramos la entidad ImagenEntity y definimos la versión de la base de datos
@Database(entities = [ImagenEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Función abstracta que devuelve el DAO que creamos en el paso anterior
    abstract fun imagenDao(): ImagenDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Patrón Singleton para asegurar que solo exista una instancia de la base de datos
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kiosko_database" // Nombre del archivo de la base de datos
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}