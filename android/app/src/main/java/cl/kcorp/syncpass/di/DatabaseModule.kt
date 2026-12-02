package cl.kcorp.syncpass.di

import android.content.Context
import androidx.room.Room
import cl.kcorp.syncpass.data.local.SyncPassDao
import cl.kcorp.syncpass.data.local.SyncPassDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SyncPassDatabase =
        Room.databaseBuilder(
            context,
            SyncPassDatabase::class.java,
            "syncpass.db",
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideDao(database: SyncPassDatabase): SyncPassDao = database.dao()
}
