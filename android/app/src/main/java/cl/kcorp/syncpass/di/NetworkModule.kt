package cl.kcorp.syncpass.di

import cl.kcorp.syncpass.BuildConfig
import cl.kcorp.syncpass.data.auth.SessionTokenStore
import cl.kcorp.syncpass.data.remote.BackendConfig
import cl.kcorp.syncpass.data.remote.SupabaseApi
import cl.kcorp.syncpass.data.remote.SupabaseConfig
import cl.kcorp.syncpass.data.remote.SyncPassBackendApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .apply {
                        if (SupabaseConfig.isConfigured) {
                            header("apikey", SupabaseConfig.anonKey)
                            header("Authorization", "Bearer ${SupabaseConfig.anonKey}")
                        }
                    }
                    .build()
                chain.proceed(request)
            }

        if (BuildConfig.DEBUG) {
            // BASIC evita registrar tokens y cuerpos completos en Logcat.
            builder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                },
            )
        }

        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        val baseUrl = SupabaseConfig.url
            .ifBlank { "https://placeholder.invalid" }
            .trimEnd('/') + "/"
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideSupabaseApi(retrofit: Retrofit): SupabaseApi =
        retrofit.create(SupabaseApi::class.java)

    /**
     * Retrofit propio para la API Spring Boot. Usa un cliente separado para no
     * enviar la apikey de Supabase y para adjuntar el token de Cognito de la
     * sesión activa.
     */
    @Provides
    @Singleton
    fun provideSyncPassBackendApi(): SyncPassBackendApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = SessionTokenStore.accessToken
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .apply {
                        if (!token.isNullOrBlank()) {
                            header("Authorization", "Bearer $token")
                        }
                    }
                    .build()
                chain.proceed(request)
            }
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        },
                    )
                }
            }
            .build()

        val baseUrl = BackendConfig.baseUrl
            .ifBlank { "http://localhost" }
            .trimEnd('/') + "/"

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SyncPassBackendApi::class.java)
    }
}
