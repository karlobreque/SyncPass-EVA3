package cl.kcorp.syncpass.data.auth

/**
 * Acceso de demostración sin AWS Cognito ni Supabase.
 *
 * Permite abrir cada panel con las cuentas ficticias sembradas en Room para
 * grabar la demo y probar todos los flujos. No reemplaza al login real: cuando
 * Cognito está disponible se sigue usando el formulario institucional.
 */
object DemoAuth {

    data class DemoAccount(
        val role: Role,
        val email: String,
        val name: String,
        val description: String,
    ) {
        /** Etiqueta ordenada para listar perfiles: "Rol - Nombre Apellido". */
        val displayName: String
            get() = when (role) {
                Role.ADMINISTRADOR -> "Administrador de la Aplicación - $name"
                else -> "${role.label} - $name"
            }
    }

    val accounts: List<DemoAccount> = listOf(
        DemoAccount(
            role = Role.ADMINISTRADOR,
            email = "vicente.rojas@syncpass.cl",
            name = "Vicente Rojas",
            description = "Administrador de la aplicación: ve todos los proyectos y usuarios",
        ),
        DemoAccount(
            role = Role.ADMINISTRADOR,
            email = "camila.fuentes@syncpass.cl",
            name = "Camila Fuentes",
            description = "Coordinación general y supervisión de todos los paneles",
        ),
        DemoAccount(
            role = Role.DOCENTE,
            email = "andres.morales@syncpass.cl",
            name = "Andrés Morales",
            description = "Alfabetización Digital para Vecinos",
        ),
        DemoAccount(
            role = Role.DOCENTE,
            email = "paula.herrera@syncpass.cl",
            name = "Paula Herrera",
            description = "Taller de Huerto Comunitario",
        ),
        DemoAccount(
            role = Role.DOCENTE,
            email = "rodrigo.salinas@syncpass.cl",
            name = "Rodrigo Salinas",
            description = "Talleres Digitales Nocturnos",
        ),
        DemoAccount(
            role = Role.VOLUNTARIO,
            email = "matias.contreras@syncpass.cl",
            name = "Matías Contreras",
            description = "Escáner QR y validación GPS",
        ),
        DemoAccount(
            role = Role.VOLUNTARIO,
            email = "fernanda.rios@syncpass.cl",
            name = "Fernanda Ríos",
            description = "Acreditación de asistentes en terreno",
        ),
        DemoAccount(
            role = Role.VOLUNTARIO,
            email = "javier.pena@syncpass.cl",
            name = "Javier Peña",
            description = "Apoyo en jornadas comunitarias",
        ),
        DemoAccount(
            role = Role.BENEFICIARIO,
            email = "jorge.aquino@syncpass.cl",
            name = "Jorge Aquino",
            description = "Inscripciones, pase QR y encuesta",
        ),
        DemoAccount(
            role = Role.BENEFICIARIO,
            email = "ana.rojas@syncpass.cl",
            name = "Ana Rojas",
            description = "Participante de talleres de alfabetización",
        ),
        DemoAccount(
            role = Role.BENEFICIARIO,
            email = "bruno.silva@syncpass.cl",
            name = "Bruno Silva",
            description = "Participante de talleres de huerto",
        ),
        DemoAccount(
            role = Role.BENEFICIARIO,
            email = "carla.mendez@syncpass.cl",
            name = "Carla Méndez",
            description = "Participante de actividades comunitarias",
        ),
    )

    fun accountsFor(role: Role): List<DemoAccount> = accounts.filter { it.role == role }

    fun session(role: Role): UserSession? =
        accountsFor(role).firstOrNull()?.let(::session)

    fun session(account: DemoAccount): UserSession = UserSession(
        tokens = AuthTokens(
            idToken = "demo-id-token",
            accessToken = "demo-access-token",
            refreshToken = "demo-refresh-token",
            username = account.email,
        ),
        role = account.role,
        email = account.email,
        name = account.name,
    )
}
