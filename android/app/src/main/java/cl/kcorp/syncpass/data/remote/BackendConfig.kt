package cl.kcorp.syncpass.data.remote

import cl.kcorp.syncpass.BuildConfig

/**
 * Configuración de la API REST propia (Spring Boot en EC2 o local).
 *
 * Si no hay URL, la app mantiene el flujo local-first y usa Supabase si está
 * configurado. Cuando hay URL, la sincronización explícita de asistencias y
 * encuestas se envía a este backend.
 */
object BackendConfig {

    val baseUrl: String = BuildConfig.API_BASE_URL.trim().trimEnd('/')

    val isConfigured: Boolean
        get() = baseUrl.isNotBlank()
}
