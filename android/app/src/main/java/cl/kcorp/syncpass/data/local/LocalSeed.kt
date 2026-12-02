package cl.kcorp.syncpass.data.local

/**
 * Datos de demostración 100% ficticios para poder operar la app en modo local
 * cuando la API/EC2 o Supabase no están disponibles.
 *
 * El seed solo se ejecuta si la base Room está vacía. No contiene datos
 * personales reales: nombres, correos y coordenadas son referenciales.
 *
 * Cada docente demo tiene un proyecto propio, eventos pasados con métricas
 * contrastantes y eventos futuros solo programados. El administrador
 * (super usuario) es el único que ve todo.
 */
object LocalSeed {

    const val DEMO_EVENT_ID = 201
    const val DEMO_PROJECT_ID = 101

    const val HUERTO_PROJECT_ID = 102
    const val NOCTURNO_PROJECT_ID = 103
    const val CIUDADANIA_PROJECT_ID = 104

    suspend fun seedIfEmpty(dao: SyncPassDao) {
        if (dao.countProyectos() > 0 || dao.countUsuarios() > 0) return

        dao.upsertUsuarios(usuarios())
        dao.upsertProyectos(proyectos())
        dao.upsertResponsables(responsables())
        dao.upsertEventos(eventos())
        dao.upsertInscripciones(inscripciones())
        dao.upsertInscritos(inscritos())
    }

    // ------------------------------------------------------------------
    // Usuarios
    // ------------------------------------------------------------------

    private fun usuarios(): List<UsuarioEntity> = listOf(
        UsuarioEntity(
            idUsuario = 1,
            idRol = 1,
            nombreUsuario = "vicente.rojas",
            nombreMostrar = "Vicente Rojas",
            correo = "vicente.rojas@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Administrador",
        ),
        // Docente 1: Alfabetización Digital
        UsuarioEntity(
            idUsuario = 2,
            idRol = 2,
            nombreUsuario = "andres.morales",
            nombreMostrar = "Andrés Morales",
            correo = "andres.morales@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Docente",
        ),
        UsuarioEntity(
            idUsuario = 3,
            idRol = 3,
            nombreUsuario = "matias.contreras",
            nombreMostrar = "Matías Contreras",
            correo = "matias.contreras@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Voluntario",
        ),
        UsuarioEntity(
            idUsuario = 4,
            idRol = 4,
            nombreUsuario = "jorge.aquino",
            nombreMostrar = "Jorge Aquino",
            correo = "jorge.aquino@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 5,
            idRol = 4,
            nombreUsuario = "ana.rojas",
            nombreMostrar = "Ana Rojas",
            correo = "ana.rojas@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 6,
            idRol = 4,
            nombreUsuario = "bruno.silva",
            nombreMostrar = "Bruno Silva",
            correo = "bruno.silva@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 7,
            idRol = 4,
            nombreUsuario = "carla.mendez",
            nombreMostrar = "Carla Méndez",
            correo = "carla.mendez@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        // Docente 2: Huerto Comunitario
        UsuarioEntity(
            idUsuario = 8,
            idRol = 2,
            nombreUsuario = "paula.herrera",
            nombreMostrar = "Paula Herrera",
            correo = "paula.herrera@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Docente",
        ),
        // Docente 3: Talleres nocturnos
        UsuarioEntity(
            idUsuario = 9,
            idRol = 2,
            nombreUsuario = "rodrigo.salinas",
            nombreMostrar = "Rodrigo Salinas",
            correo = "rodrigo.salinas@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Docente",
        ),
        UsuarioEntity(
            idUsuario = 10,
            idRol = 3,
            nombreUsuario = "fernanda.rios",
            nombreMostrar = "Fernanda Ríos",
            correo = "fernanda.rios@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Voluntario",
        ),
        UsuarioEntity(
            idUsuario = 11,
            idRol = 3,
            nombreUsuario = "javier.pena",
            nombreMostrar = "Javier Peña",
            correo = "javier.pena@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Voluntario",
        ),
        // Beneficiarios adicionales para poblar listados, asistencias y encuestas
        UsuarioEntity(
            idUsuario = 12,
            idRol = 4,
            nombreUsuario = "diego.fuentes",
            nombreMostrar = "Diego Fuentes",
            correo = "diego.fuentes@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 13,
            idRol = 4,
            nombreUsuario = "elena.castro",
            nombreMostrar = "Elena Castro",
            correo = "elena.castro@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 14,
            idRol = 4,
            nombreUsuario = "felipe.mora",
            nombreMostrar = "Felipe Mora",
            correo = "felipe.mora@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 15,
            idRol = 4,
            nombreUsuario = "gabriela.soto",
            nombreMostrar = "Gabriela Soto",
            correo = "gabriela.soto@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 16,
            idRol = 4,
            nombreUsuario = "hugo.paredes",
            nombreMostrar = "Hugo Paredes",
            correo = "hugo.paredes@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 17,
            idRol = 4,
            nombreUsuario = "isabel.navarro",
            nombreMostrar = "Isabel Navarro",
            correo = "isabel.navarro@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 18,
            idRol = 4,
            nombreUsuario = "jorge.rivera",
            nombreMostrar = "Jorge Rivera",
            correo = "jorge.rivera@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 19,
            idRol = 4,
            nombreUsuario = "karen.vega",
            nombreMostrar = "Karen Vega",
            correo = "karen.vega@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 20,
            idRol = 1,
            nombreUsuario = "camila.fuentes",
            nombreMostrar = "Camila Fuentes",
            correo = "camila.fuentes@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Administrador",
        ),
        UsuarioEntity(
            idUsuario = 21,
            idRol = 4,
            nombreUsuario = "luis.herrera",
            nombreMostrar = "Luis Herrera",
            correo = "luis.herrera@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
        UsuarioEntity(
            idUsuario = 22,
            idRol = 4,
            nombreUsuario = "maria.torres",
            nombreMostrar = "María José Torres",
            correo = "maria.torres@syncpass.cl",
            estado = "ACTIVO",
            rolNombre = "Beneficiario",
        ),
    )

    // ------------------------------------------------------------------
    // Proyectos
    // ------------------------------------------------------------------

    private fun proyectos(): List<ProyectoEntity> = listOf(
        ProyectoEntity(
            idProyecto = DEMO_PROJECT_ID,
            idCoordinador = 2,
            idUnidad = 1,
            idArea = 1,
            titulo = "Alfabetización Digital para Vecinos",
            descripcion = "Talleres prácticos de uso de smartphone y trámites digitales para la comunidad.",
            fechaInicio = "2026-11-01",
            fechaTermino = "2026-12-15",
            estado = "EN_CURSO",
            creadoPor = "Andrés Morales",
            creadoEn = "2026-10-25T09:00:00",
        ),
        ProyectoEntity(
            idProyecto = HUERTO_PROJECT_ID,
            idCoordinador = 8,
            idUnidad = 1,
            idArea = 2,
            titulo = "Taller de Huerto Comunitario",
            descripcion = "Jornadas de cultivo urbano y cuidado de espacios comunitarios.",
            fechaInicio = "2026-11-10",
            fechaTermino = "2026-12-20",
            estado = "EN_CURSO",
            creadoPor = "Paula Herrera",
            creadoEn = "2026-10-28T11:15:00",
        ),
        ProyectoEntity(
            idProyecto = NOCTURNO_PROJECT_ID,
            idCoordinador = 9,
            idUnidad = 1,
            idArea = 1,
            titulo = "Talleres Digitales Nocturnos",
            descripcion = "Alfabetización digital y seguridad en línea para vecinos que trabajan de día.",
            fechaInicio = "2026-11-15",
            fechaTermino = "2026-12-22",
            estado = "EN_CURSO",
            creadoPor = "Rodrigo Salinas",
            creadoEn = "2026-11-02T18:30:00",
        ),
        ProyectoEntity(
            idProyecto = CIUDADANIA_PROJECT_ID,
            idCoordinador = 2,
            idUnidad = 1,
            idArea = 1,
            titulo = "Ciudadanía Digital para Adultos Mayores",
            descripcion = "Proyecto compartido por dos docentes para enseñar trámites y derechos digitales.",
            fechaInicio = "2026-11-05",
            fechaTermino = "2026-12-18",
            estado = "EN_CURSO",
            creadoPor = "Andrés Morales",
            creadoEn = "2026-11-01T09:00:00",
        ),
    )

    // ------------------------------------------------------------------
    // Equipos y responsables
    // ------------------------------------------------------------------

    private data class DocenteDemo(val id: Int, val nombre: String)

    private data class EquipoDemo(
        val docentes: List<DocenteDemo>,
        val voluntarioId: Int,
        val voluntarioNombre: String,
    )

    private fun equipoDe(idProyecto: Int): EquipoDemo = when (idProyecto) {
        DEMO_PROJECT_ID -> EquipoDemo(
            docentes = listOf(DocenteDemo(2, "Andrés Morales")),
            voluntarioId = 3,
            voluntarioNombre = "Matías Contreras",
        )
        HUERTO_PROJECT_ID -> EquipoDemo(
            docentes = listOf(DocenteDemo(8, "Paula Herrera")),
            voluntarioId = 11,
            voluntarioNombre = "Javier Peña",
        )
        NOCTURNO_PROJECT_ID -> EquipoDemo(
            docentes = listOf(DocenteDemo(9, "Rodrigo Salinas")),
            voluntarioId = 10,
            voluntarioNombre = "Fernanda Ríos",
        )
        CIUDADANIA_PROJECT_ID -> EquipoDemo(
            docentes = listOf(
                DocenteDemo(2, "Andrés Morales"),
                DocenteDemo(8, "Paula Herrera"),
            ),
            voluntarioId = 3,
            voluntarioNombre = "Matías Contreras",
        )
        else -> EquipoDemo(
            docentes = emptyList(),
            voluntarioId = 0,
            voluntarioNombre = "",
        )
    }

    private fun responsables(): List<ResponsableEntity> {
        val proyectos = listOf(
            responsable("PROYECTO", DEMO_PROJECT_ID, 2, "DOCENTE", "2026-10-25T09:00:00", "Vicente Rojas"),
            responsable("PROYECTO", DEMO_PROJECT_ID, 3, "VOLUNTARIO", "2026-10-26T10:00:00", "Andrés Morales"),
            responsable("PROYECTO", HUERTO_PROJECT_ID, 8, "DOCENTE", "2026-10-28T11:15:00", "Vicente Rojas"),
            responsable("PROYECTO", HUERTO_PROJECT_ID, 11, "VOLUNTARIO", "2026-10-29T09:00:00", "Paula Herrera"),
            responsable("PROYECTO", NOCTURNO_PROJECT_ID, 9, "DOCENTE", "2026-11-02T18:30:00", "Vicente Rojas"),
            responsable("PROYECTO", NOCTURNO_PROJECT_ID, 10, "VOLUNTARIO", "2026-11-03T19:00:00", "Rodrigo Salinas"),
            // Proyecto 104: dos docentes responsables del mismo proyecto
            responsable("PROYECTO", CIUDADANIA_PROJECT_ID, 2, "DOCENTE", "2026-11-01T09:00:00", "Vicente Rojas"),
            responsable("PROYECTO", CIUDADANIA_PROJECT_ID, 8, "DOCENTE", "2026-11-01T09:05:00", "Vicente Rojas"),
            responsable("PROYECTO", CIUDADANIA_PROJECT_ID, 3, "VOLUNTARIO", "2026-11-02T10:00:00", "Andrés Morales"),
        )
        val eventos = eventosDemo.flatMap { evento ->
            val equipo = equipoDe(evento.idProyecto)
            val docentes = equipo.docentes.map { docente ->
                responsable("EVENTO", evento.id, docente.id, "DOCENTE", evento.creadoEn, docente.nombre)
            }
            val voluntario = responsable(
                "EVENTO",
                evento.id,
                equipo.voluntarioId,
                "VOLUNTARIO",
                evento.creadoEn,
                equipo.docentes.firstOrNull()?.nombre.orEmpty(),
            )
            docentes + voluntario
        }
        return proyectos + eventos
    }

    private fun responsable(
        tipoEntidad: String,
        idEntidad: Int,
        idUsuario: Int,
        rol: String,
        asignadoEn: String,
        asignadoPor: String,
    ) = ResponsableEntity(
        tipoEntidad = tipoEntidad,
        idEntidad = idEntidad,
        idUsuario = idUsuario,
        rol = rol,
        asignadoEn = asignadoEn,
        asignadoPor = asignadoPor,
    )

    // ------------------------------------------------------------------
    // Eventos
    // ------------------------------------------------------------------

    private data class EncuestaDemo(
        val usuario: Int,
        val calificacion: Int,
        val utilidad: String,
        val comentario: String,
    )

    private data class EventoDemo(
        val id: Int,
        val idProyecto: Int,
        val nombre: String,
        val descripcion: String,
        val fechaInicio: String,
        val fechaTermino: String,
        val cupos: Int,
        val recinto: String,
        val direccion: String,
        val comuna: String,
        val latitud: Double?,
        val longitud: Double?,
        val radio: Int,
        val estado: String,
        val creadoEn: String,
        val inscritos: List<Int>,
        val asistentes: List<Int> = emptyList(),
        val encuestas: List<EncuestaDemo> = emptyList(),
    )

    private val eventosDemo: List<EventoDemo> = listOf(
        // Proyecto 101 — evento pasado con métricas muy buenas
        EventoDemo(
            id = 201,
            idProyecto = DEMO_PROJECT_ID,
            nombre = "Taller de Smartphone Básico",
            descripcion = "Uso de cámara, aplicaciones y comunicación con la familia.",
            fechaInicio = "2026-11-06T10:00:00",
            fechaTermino = "2026-11-06T12:00:00",
            cupos = 20,
            recinto = "Sede Vecinal Los Aromos",
            direccion = "Av. Los Aromos 1234, Maipú",
            comuna = "Maipú",
            latitud = -33.5098,
            longitud = -70.7601,
            radio = 120,
            estado = "FINALIZADO",
            creadoEn = "2026-11-02T10:30:00",
            inscritos = listOf(4, 5, 6, 7, 12, 13, 14, 15, 16, 17, 21, 22),
            asistentes = listOf(5, 6, 7, 12, 13, 14, 15, 16, 17, 21, 22),
            encuestas = listOf(
                EncuestaDemo(5, 4, "MUY_UTIL", "Excelente taller, muy claro."),
                EncuestaDemo(6, 4, "MUY_UTIL", "Muy útil, aprendí a usar mi celular."),
                EncuestaDemo(7, 3, "UTIL", "Buen taller, faltó más tiempo."),
                EncuestaDemo(12, 4, "MUY_UTIL", "Muy buen material y paciencia."),
                EncuestaDemo(13, 4, "MUY_UTIL", "Me ayudó a comunicarme con mi familia."),
                EncuestaDemo(14, 3, "UTIL", "Bien, pero el lugar era pequeño."),
                EncuestaDemo(15, 4, "MUY_UTIL", "Muy recomendado."),
                EncuestaDemo(16, 3, "UTIL", "Útil, aunque algo rápido."),
                EncuestaDemo(21, 4, "MUY_UTIL", "Excelente atención."),
                EncuestaDemo(22, 4, "MUY_UTIL", "Aprendí bastante."),
            ),
        ),
        // Proyecto 101 — evento pasado con métricas muy malas
        EventoDemo(
            id = 202,
            idProyecto = DEMO_PROJECT_ID,
            nombre = "Trámites Digitales en Línea",
            descripcion = "Simulación de trámites y uso seguro de plataformas públicas.",
            fechaInicio = "2026-11-13T15:00:00",
            fechaTermino = "2026-11-13T17:00:00",
            cupos = 20,
            recinto = "Biblioteca Comunitaria",
            direccion = "Pasaje Central 456, Maipú",
            comuna = "Maipú",
            latitud = null,
            longitud = null,
            radio = 100,
            estado = "FINALIZADO",
            creadoEn = "2026-11-04T12:10:00",
            inscritos = listOf(4, 5, 6, 7, 12, 13, 14, 18, 19, 21),
            asistentes = listOf(5, 13),
            encuestas = listOf(
                EncuestaDemo(5, 2, "POCO_UTIL", "No se escuchaba bien y empezó tarde."),
                EncuestaDemo(13, 1, "NADA_UTIL", "No entendí los trámites, faltó material."),
            ),
        ),
        // Proyecto 101 — evento futuro solo programado
        EventoDemo(
            id = 207,
            idProyecto = DEMO_PROJECT_ID,
            nombre = "Comunicación con la Familia",
            descripcion = "Videollamadas, mensajería y fotos para mantenerse en contacto.",
            fechaInicio = "2026-11-27T10:00:00",
            fechaTermino = "2026-11-27T12:00:00",
            cupos = 20,
            recinto = "Sede Vecinal Los Aromos",
            direccion = "Av. Los Aromos 1234, Maipú",
            comuna = "Maipú",
            latitud = -33.5098,
            longitud = -70.7601,
            radio = 120,
            estado = "PROGRAMADO",
            creadoEn = "2026-11-06T09:00:00",
            inscritos = listOf(4, 5, 12, 14, 16, 21, 22),
        ),
        // Proyecto 102 — evento pasado con métricas muy malas
        EventoDemo(
            id = 203,
            idProyecto = HUERTO_PROJECT_ID,
            nombre = "Huerto Urbano: Primera Jornada",
            descripcion = "Preparación de almácigos y limpieza del espacio comunitario.",
            fechaInicio = "2026-11-14T09:30:00",
            fechaTermino = "2026-11-14T12:30:00",
            cupos = 20,
            recinto = "Plaza Los Aromos",
            direccion = "Plaza Los Aromos s/n, Maipú",
            comuna = "Maipú",
            latitud = -33.5098,
            longitud = -70.7601,
            radio = 120,
            estado = "FINALIZADO",
            creadoEn = "2026-11-10T09:00:00",
            inscritos = listOf(5, 6, 7, 12, 13, 15, 16, 17, 18, 22),
            asistentes = listOf(6, 13),
            encuestas = listOf(
                EncuestaDemo(6, 2, "POCO_UTIL", "Faltó organización y herramientas."),
                EncuestaDemo(13, 1, "NADA_UTIL", "No hubo materiales para todos."),
            ),
        ),
        // Proyecto 102 — evento pasado con métricas muy buenas
        EventoDemo(
            id = 206,
            idProyecto = HUERTO_PROJECT_ID,
            nombre = "Huerto Urbano: Segunda Jornada",
            descripcion = "Trasplante, riego eficiente y compostaje comunitario.",
            fechaInicio = "2026-11-18T09:30:00",
            fechaTermino = "2026-11-18T12:30:00",
            cupos = 20,
            recinto = "Parque Comunitario La Pintana",
            direccion = "Av. Santa Rosa 12000, La Pintana",
            comuna = "La Pintana",
            latitud = -33.5820,
            longitud = -70.6340,
            radio = 150,
            estado = "FINALIZADO",
            creadoEn = "2026-11-12T09:00:00",
            inscritos = listOf(5, 6, 7, 12, 13, 14, 15, 16, 17, 18, 19, 22),
            asistentes = listOf(6, 7, 12, 13, 14, 15, 16, 17, 18, 19, 22),
            encuestas = listOf(
                EncuestaDemo(6, 4, "MUY_UTIL", "Jornada muy bien organizada."),
                EncuestaDemo(7, 4, "MUY_UTIL", "Excelente, aprendí compostaje."),
                EncuestaDemo(12, 4, "MUY_UTIL", "Muy buena experiencia."),
                EncuestaDemo(13, 3, "UTIL", "Buena, pero hizo mucho calor."),
                EncuestaDemo(14, 4, "MUY_UTIL", "Muy útil para mi huerto."),
                EncuestaDemo(15, 4, "MUY_UTIL", "Gran equipo y materiales."),
                EncuestaDemo(16, 4, "MUY_UTIL", "Muy recomendable."),
                EncuestaDemo(18, 4, "MUY_UTIL", "Me encantó la actividad."),
                EncuestaDemo(22, 4, "MUY_UTIL", "Todo muy claro."),
            ),
        ),
        // Proyecto 102 — evento futuro solo programado
        EventoDemo(
            id = 208,
            idProyecto = HUERTO_PROJECT_ID,
            nombre = "Huerto Urbano: Compostaje Comunitario",
            descripcion = "Taller práctico de compostaje y preparación de sustratos.",
            fechaInicio = "2026-12-05T09:30:00",
            fechaTermino = "2026-12-05T12:30:00",
            cupos = 20,
            recinto = "Parque Comunitario La Pintana",
            direccion = "Av. Santa Rosa 12000, La Pintana",
            comuna = "La Pintana",
            latitud = -33.5820,
            longitud = -70.6340,
            radio = 150,
            estado = "PROGRAMADO",
            creadoEn = "2026-11-15T09:00:00",
            inscritos = listOf(5, 6, 13, 15, 17, 18, 19, 22),
        ),
        // Proyecto 103 — evento pasado con métricas intermedias
        EventoDemo(
            id = 204,
            idProyecto = NOCTURNO_PROJECT_ID,
            nombre = "Taller Nocturno: Correo y Trámites",
            descripcion = "Creación de correo electrónico y uso de servicios del Estado.",
            fechaInicio = "2026-11-17T19:00:00",
            fechaTermino = "2026-11-17T21:00:00",
            cupos = 20,
            recinto = "Sede Social Ñuñoa",
            direccion = "Av. Irarrázaval 3400, Ñuñoa",
            comuna = "Ñuñoa",
            latitud = -33.4560,
            longitud = -70.6000,
            radio = 100,
            estado = "FINALIZADO",
            creadoEn = "2026-11-15T19:00:00",
            inscritos = listOf(4, 5, 7, 12, 14, 15, 16, 19, 21, 22),
            asistentes = listOf(4, 5, 7, 12, 14, 15, 21, 22),
            encuestas = listOf(
                EncuestaDemo(4, 3, "UTIL", "Buen taller, aunque empezó tarde."),
                EncuestaDemo(5, 4, "MUY_UTIL", "Muy útil para hacer trámites."),
                EncuestaDemo(7, 3, "UTIL", "Bien, faltó práctica."),
                EncuestaDemo(12, 4, "MUY_UTIL", "Claro y práctico."),
                EncuestaDemo(14, 2, "POCO_UTIL", "El horario nocturno es cansador."),
                EncuestaDemo(21, 3, "UTIL", "Regular, esperaba más."),
            ),
        ),
        // Proyecto 103 — evento pasado con métricas muy malas
        EventoDemo(
            id = 205,
            idProyecto = NOCTURNO_PROJECT_ID,
            nombre = "Taller Nocturno: Seguridad Digital",
            descripcion = "Contraseñas seguras, estafas telefónicas y respaldo de datos.",
            fechaInicio = "2026-11-19T19:00:00",
            fechaTermino = "2026-11-19T21:00:00",
            cupos = 20,
            recinto = "Centro Cultural La Florida",
            direccion = "Av. Vicuña Mackenna 7100, La Florida",
            comuna = "La Florida",
            latitud = null,
            longitud = null,
            radio = 100,
            estado = "FINALIZADO",
            creadoEn = "2026-11-16T19:00:00",
            inscritos = listOf(4, 6, 7, 13, 14, 17, 18, 19, 21),
            asistentes = listOf(6, 14, 18),
            encuestas = listOf(
                EncuestaDemo(6, 2, "POCO_UTIL", "No se entendió la parte de contraseñas."),
                EncuestaDemo(14, 1, "NADA_UTIL", "Muy desordenado y sin material."),
            ),
        ),
        // Proyecto 103 — evento futuro solo programado
        EventoDemo(
            id = 209,
            idProyecto = NOCTURNO_PROJECT_ID,
            nombre = "Taller Nocturno: Redes Sociales",
            descripcion = "Uso seguro de redes sociales y privacidad de la información.",
            fechaInicio = "2026-12-01T19:00:00",
            fechaTermino = "2026-12-01T21:00:00",
            cupos = 20,
            recinto = "Centro Cultural La Florida",
            direccion = "Av. Vicuña Mackenna 7100, La Florida",
            comuna = "La Florida",
            latitud = -33.5220,
            longitud = -70.5830,
            radio = 150,
            estado = "PROGRAMADO",
            creadoEn = "2026-11-17T19:00:00",
            inscritos = listOf(4, 6, 7, 12, 13, 14, 16, 21, 22),
        ),
        // Proyecto 104 — compartido por Andrés Morales y Paula Herrera
        EventoDemo(
            id = 210,
            idProyecto = CIUDADANIA_PROJECT_ID,
            nombre = "Ciudadanía Digital: Primer Encuentro",
            descripcion = "Uso de servicios públicos digitales y derechos del consumidor.",
            fechaInicio = "2026-11-12T15:00:00",
            fechaTermino = "2026-11-12T17:00:00",
            cupos = 20,
            recinto = "Centro Comunitario La Cisterna",
            direccion = "Av. Américo Vespucio 1500, La Cisterna",
            comuna = "La Cisterna",
            latitud = -33.5280,
            longitud = -70.6650,
            radio = 120,
            estado = "FINALIZADO",
            creadoEn = "2026-11-06T10:00:00",
            inscritos = listOf(4, 5, 6, 7, 12, 14, 21, 22),
            asistentes = listOf(5, 6, 12, 14, 21, 22),
            encuestas = listOf(
                EncuestaDemo(5, 4, "MUY_UTIL", "Muy claro y con ejemplos reales."),
                EncuestaDemo(6, 3, "UTIL", "Buen contenido, faltó práctica."),
                EncuestaDemo(12, 4, "MUY_UTIL", "Excelente para hacer trámites."),
                EncuestaDemo(14, 2, "POCO_UTIL", "El lugar era incómodo y empezó tarde."),
            ),
        ),
        EventoDemo(
            id = 211,
            idProyecto = CIUDADANIA_PROJECT_ID,
            nombre = "Ciudadanía Digital: Trámites y Servicios",
            descripcion = "Paso a paso para usar plataformas públicas y agendar horas.",
            fechaInicio = "2026-11-26T15:00:00",
            fechaTermino = "2026-11-26T17:00:00",
            cupos = 20,
            recinto = "Centro Comunitario La Cisterna",
            direccion = "Av. Américo Vespucio 1500, La Cisterna",
            comuna = "La Cisterna",
            latitud = -33.5280,
            longitud = -70.6650,
            radio = 120,
            estado = "PROGRAMADO",
            creadoEn = "2026-11-10T10:00:00",
            inscritos = listOf(4, 5, 12, 16, 21),
        ),
        EventoDemo(
            id = 212,
            idProyecto = CIUDADANIA_PROJECT_ID,
            nombre = "Ciudadanía Digital: Seguridad y Derechos",
            descripcion = "Protección de datos personales y prevención de fraudes digitales.",
            fechaInicio = "2026-12-10T15:00:00",
            fechaTermino = "2026-12-10T17:00:00",
            cupos = 20,
            recinto = "Centro Comunitario La Cisterna",
            direccion = "Av. Américo Vespucio 1500, La Cisterna",
            comuna = "La Cisterna",
            latitud = null,
            longitud = null,
            radio = 100,
            estado = "PROGRAMADO",
            creadoEn = "2026-11-15T10:00:00",
            inscritos = listOf(6, 7, 13, 17, 22),
        ),
    )

    private fun eventos(): List<EventoEntity> {
        val titulos = proyectos().associate { it.idProyecto to it.titulo }
        return eventosDemo.map { evento ->
            EventoEntity(
                idEvento = evento.id,
                idProyecto = evento.idProyecto,
                nombre = evento.nombre,
                descripcion = evento.descripcion,
                fechaInicio = evento.fechaInicio,
                fechaTermino = evento.fechaTermino,
                cuposMaximos = evento.cupos,
                recinto = evento.recinto,
                direccion = evento.direccion,
                region = "Metropolitana de Santiago",
                comuna = evento.comuna,
                latitud = evento.latitud,
                longitud = evento.longitud,
                radioValidacionMetros = evento.radio,
                estado = evento.estado,
                proyectoTitulo = titulos[evento.idProyecto],
                creadoPor = equipoDe(evento.idProyecto).docentes.firstOrNull()?.nombre.orEmpty(),
                creadoEn = evento.creadoEn,
            )
        }
    }

    // ------------------------------------------------------------------
    // Inscripciones e inscritos
    // ------------------------------------------------------------------

    private fun inscripciones(): List<InscripcionEntity> {
        var siguienteId = 301
        return eventosDemo.flatMap { evento ->
            val equipo = equipoDe(evento.idProyecto)
            evento.inscritos.map { idUsuario ->
                val asistio = idUsuario in evento.asistentes
                val encuesta = evento.encuestas.firstOrNull { it.usuario == idUsuario }
                InscripcionEntity(
                    idInscripcion = siguienteId++,
                    idUsuario = idUsuario,
                    idEvento = evento.id,
                    estado = "INSCRITO",
                    fechaInscripcion = evento.creadoEn,
                    asistenciaEstado = when {
                        !asistio -> null
                        evento.latitud != null && evento.longitud != null -> "VALIDADA"
                        else -> "SIN_VALIDACION"
                    },
                    asistenciaRegistradoPor = if (asistio) equipo.voluntarioNombre else null,
                    asistenciaFecha = if (asistio) evento.fechaInicio else null,
                    encuestaCalificacion = encuesta?.calificacion,
                    encuestaUtilidad = encuesta?.utilidad,
                    encuestaComentarios = encuesta?.comentario,
                )
            }
        }
    }

    private fun inscritos(): List<InscritoEntity> {
        val porId = usuarios().associateBy { it.idUsuario }
        return inscripciones().map { inscripcion ->
            val usuario = porId.getValue(inscripcion.idUsuario)
            InscritoEntity(
                idInscripcion = inscripcion.idInscripcion,
                idEvento = inscripcion.idEvento,
                idUsuario = inscripcion.idUsuario,
                nombre = usuario.nombreMostrar,
                correo = usuario.correo,
                estado = inscripcion.estado,
                asistio = inscripcion.asistenciaEstado != null,
                asistenciaRegistradoPor = inscripcion.asistenciaRegistradoPor,
                asistenciaFecha = inscripcion.asistenciaFecha,
            )
        }
    }
}
