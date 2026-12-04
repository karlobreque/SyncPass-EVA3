package cl.kcorp.syncpass.di

import cl.kcorp.syncpass.data.auth.AuthRepository
import cl.kcorp.syncpass.data.auth.DefaultAuthRepository
import cl.kcorp.syncpass.data.remote.BackendSyncDataSource
import cl.kcorp.syncpass.data.remote.DefaultBackendSyncDataSource
import cl.kcorp.syncpass.data.remote.DefaultRemoteAvailability
import cl.kcorp.syncpass.data.remote.DefaultSupabaseDataSource
import cl.kcorp.syncpass.data.remote.RemoteAvailability
import cl.kcorp.syncpass.data.remote.SupabaseDataSource
import cl.kcorp.syncpass.data.repository.DefaultSyncPassRepository
import cl.kcorp.syncpass.domain.repository.SyncPassRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRepository(
        implementation: DefaultSyncPassRepository,
    ): SyncPassRepository

    @Binds
    @Singleton
    abstract fun bindSupabaseDataSource(
        implementation: DefaultSupabaseDataSource,
    ): SupabaseDataSource

    @Binds
    @Singleton
    abstract fun bindBackendSyncDataSource(
        implementation: DefaultBackendSyncDataSource,
    ): BackendSyncDataSource

    @Binds
    @Singleton
    abstract fun bindRemoteAvailability(
        implementation: DefaultRemoteAvailability,
    ): RemoteAvailability

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: DefaultAuthRepository,
    ): AuthRepository
}
