package cl.kcorp.syncpass.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProyectoEntity::class,
        ResponsableEntity::class,
        ResponsableHistorialEntity::class,
        EventoEntity::class,
        InscripcionEntity::class,
        InscritoEntity::class,
        UsuarioEntity::class,
        PendingActionEntity::class,
    ],
    version = 10,
    exportSchema = false,
)
abstract class SyncPassDatabase : RoomDatabase() {

    abstract fun dao(): SyncPassDao
}
