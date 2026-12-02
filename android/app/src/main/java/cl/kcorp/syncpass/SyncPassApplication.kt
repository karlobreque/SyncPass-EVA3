package cl.kcorp.syncpass

import android.app.Application
import cl.kcorp.syncpass.data.local.LocalSeed
import cl.kcorp.syncpass.data.local.SyncPassDatabase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltAndroidApp
class SyncPassApplication : Application() {

    @Inject
    lateinit var database: SyncPassDatabase

    override fun onCreate() {
        super.onCreate()
        // Datos ficticios para operar sin EC2/Supabase. Solo se insertan si
        // la base local está vacía.
        runBlocking { LocalSeed.seedIfEmpty(database.dao()) }
    }
}
