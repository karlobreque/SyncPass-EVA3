package cl.kcorp.syncpass.domain.repository

/**
 * Estado de la fuente remota (API Spring Boot o Supabase).
 *
 * - [ONLINE]: el backend respondió y se puede leer/escribir en él.
 * - [OFFLINE]: hay red, pero el backend no responde; Room pasa a ser la
 *   fuente de datos y las operaciones quedan en el dispositivo.
 * - [LOCAL_ONLY]: no hay backend configurado; la app funciona solo con Room
 *   y los datos ficticios locales.
 */
enum class RemoteStatus {
    ONLINE,
    OFFLINE,
    LOCAL_ONLY,
}
