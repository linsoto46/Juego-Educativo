package com.example.data

import com.example.model.ActivityOption
import com.example.model.LayoutSlotItem
import com.example.model.MatchPairItem
import com.example.model.MissionActivity
import com.example.model.MissionDefinition
import com.example.model.QuizQuestion

object MissionRepository {

    val missions: List<MissionDefinition> = listOf(
        // =========================================================================
        // MISIÓN 1: PÁGINAS WEB
        // =========================================================================
        MissionDefinition(
            id = 1,
            title = "Misión 1: Páginas Web",
            shortTitle = "Páginas Web",
            stationName = "Estación 1 · Estudio Web",
            serviceCategory = "Presencia Digital",
            accentColorHex = 0xFF06B6D4,
            worldX = -8.5f,
            worldZ = 3.5f,
            storyIntro = "¡Bienvenido a MiniCode Developers! Un emprendedor local quiere dar a conocer su negocio en internet, pero no sabe por dónde empezar.",
            explanationTitle = "¿Qué es una página web y cómo impulsa un negocio?",
            explanationPoints = listOf(
                "Es la vitrina digital disponible las 24 horas para que clientes de todo el mundo conozcan tus productos y servicios.",
                "Una web profesional se organiza en partes claras: Encabezado con logotipo y menú, Sección Principal con propuesta de valor, Catálogo de servicios y Pie de página con contacto.",
                "Además, necesita diseño adaptable (responsivo) para verse bien en celulares y certificado HTTPS para generar confianza."
            ),
            badgeId = "badge_web",
            badgeTitle = "Arquitecto Web",
            badgeSubtitle = "Dominaste las bases de los sitios web profesionales",
            activity = MissionActivity.WebElementsSelector(
                instruction = "Selecciona los 4 elementos INDISPENSABLES para lanzar la página web profesional de nuestro cliente (evita las malas prácticas):",
                options = listOf(
                    ActivityOption("web_header", "Encabezado y Menú Claro", "Permite navegar rápido a Inicio, Servicios y Contacto.", isEssential = true),
                    ActivityOption("web_popup", "Ventanas Emergentes Molestas", "Bloquean la lectura y hacen que los visitantes salgan.", isEssential = false),
                    ActivityOption("web_catalog", "Sección de Productos/Servicios", "Explica con claridad qué ofrece la empresa.", isEssential = true),
                    ActivityOption("web_contact", "Botón de Contacto Directo", "Facilita que el cliente escriba o pida cotización.", isEssential = true),
                    ActivityOption("web_audio", "Música Fuerte Automática", "Asusta al usuario y consume datos móviles sin permiso.", isEssential = false),
                    ActivityOption("web_ssl", "Candado de Seguridad HTTPS", "Protege los datos y da confianza al visitante.", isEssential = true)
                )
            ),
            questions = listOf(
                QuizQuestion(
                    id = "m1_q1",
                    prompt = "¿Cuál es la función principal del encabezado (Header) en una página web?",
                    options = listOf(
                        "Mostrar la marca y ofrecer enlaces de navegación claros",
                        "Guardar las copias de seguridad del servidor en secreto",
                        "Reproducir anuncios externos antes de cargar el contenido"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Exacto! El encabezado orienta al visitante desde el primer segundo.",
                    feedbackIncorrect = "Recuerda: el encabezado siempre está arriba con el logo y el menú para guiar al usuario."
                ),
                QuizQuestion(
                    id = "m1_q2",
                    prompt = "¿Por qué es clave que una página web tenga diseño responsivo?",
                    options = listOf(
                        "Para cambiar de idioma automáticamente cada minuto",
                        "Para adaptarse cómodamente a celulares, tabletas y computadoras",
                        "Para impedir que la página aparezca en buscadores"
                    ),
                    correctIndex = 1,
                    feedbackCorrect = "¡Muy bien! Hoy la mayoría de clientes navegan desde su teléfono móvil.",
                    feedbackIncorrect = "El diseño responsivo ajusta tamaños y columnas para que se lea perfecto en cualquier pantalla."
                ),
                QuizQuestion(
                    id = "m1_q3",
                    prompt = "¿Qué beneficio directo obtiene una empresa al tener su propia página web?",
                    options = listOf(
                        "Solo funciona dentro de la oficina sin conexión a internet",
                        "Presencia 24/7, credibilidad y captación de nuevos clientes",
                        "Elimina por completo la necesidad de atender a los clientes"
                    ),
                    correctIndex = 1,
                    feedbackCorrect = "¡Excelente! Una buena web trabaja para tu emprendimiento todo el día.",
                    feedbackIncorrect = "Una web profesional brinda visibilidad continua y confianza a posibles compradores."
                )
            )
        ),

        // =========================================================================
        // MISIÓN 2: TIENDAS VIRTUALES
        // =========================================================================
        MissionDefinition(
            id = 2,
            title = "Misión 2: Tiendas Virtuales",
            shortTitle = "Tiendas Virtuales",
            stationName = "Estación 2 · Comercio Electrónico",
            serviceCategory = "E-Commerce",
            accentColorHex = 0xFF7C3AED,
            worldX = -8.5f,
            worldZ = -4.5f,
            storyIntro = "El negocio creció y ahora quiere vender en línea. En MiniCode Developers debemos organizar su catálogo digital.",
            explanationTitle = "¿Cómo funciona una tienda virtual exitosa?",
            explanationPoints = listOf(
                "Una tienda virtual (e-commerce) permite exhibir productos con fotos, precios claros y descripciones organizadas por categorías.",
                "Incluye un carrito de compras para sumar artículos, calcular totales y elegir envío o retiro.",
                "Integra pasarelas de pago seguras para cobrar con tarjeta o transferencia de forma automatizada."
            ),
            badgeId = "badge_store",
            badgeTitle = "Estratega E-Commerce",
            badgeSubtitle = "Organizaste catálogos y flujos de venta digital",
            activity = MissionActivity.StoreCategorizer(
                instruction = "Ayuda a ordenar el catálogo inicial de la tienda virtual asignando cada producto a su categoría correcta:",
                categories = listOf(
                    "tech" to "Tecnología",
                    "home" to "Hogar",
                    "fashion" to "Moda"
                ),
                items = listOf(
                    ActivityOption("p1", "Audífonos Bluetooth", "$35 USD · Alta demanda", categoryId = "tech"),
                    ActivityOption("p2", "Lámpara LED Escritorio", "$24 USD · Iluminación", categoryId = "home"),
                    ActivityOption("p3", "Chaqueta Impermeable", "$48 USD · Temporada", categoryId = "fashion"),
                    ActivityOption("p4", "Teclado Mecánico USB", "$59 USD · Oficina", categoryId = "tech"),
                    ActivityOption("p5", "Mochila Urbana", "$39 USD · Accesorios", categoryId = "fashion"),
                    ActivityOption("p6", "Taza Térmica Inteligente", "$29 USD · Cocina", categoryId = "home")
                )
            ),
            questions = listOf(
                QuizQuestion(
                    id = "m2_q1",
                    prompt = "¿Por qué es tan importante organizar los productos en categorías claras?",
                    options = listOf(
                        "Para que el cliente encuentre rápido lo que busca y compre sin frustrarse",
                        "Para ocultar los precios hasta el final de la compra",
                        "Para que solo el dueño pueda ver el inventario"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Correcto! Un catálogo ordenado mejora la experiencia y aumenta las ventas.",
                    feedbackIncorrect = "Las categorías ayudan al comprador a filtrar y descubrir productos fácilmente."
                ),
                QuizQuestion(
                    id = "m2_q2",
                    prompt = "¿Qué elemento permite al comprador reunir varios artículos antes de pagar?",
                    options = listOf(
                        "El pie de página legal",
                        "El carrito de compras",
                        "El servidor de correo"
                    ),
                    correctIndex = 1,
                    feedbackCorrect = "¡Así es! El carrito calcula cantidades, subtotales y costos de envío.",
                    feedbackIncorrect = "El carrito de compras almacena temporalmente los productos elegidos antes del pago."
                ),
                QuizQuestion(
                    id = "m2_q3",
                    prompt = "¿Qué garantiza una pasarela de pago confiable en una tienda online?",
                    options = listOf(
                        "Que las transacciones con tarjeta se procesen cifradas y seguras",
                        "Que los productos se envíen sin dirección de entrega",
                        "Que la tienda funcione sin conexión eléctrica"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Perfecto! La seguridad al pagar es clave para la confianza del cliente.",
                    feedbackIncorrect = "Las pasarelas de pago cifran la información financiera para proteger cada compra."
                )
            )
        ),

        // =========================================================================
        // MISIÓN 3: APLICACIONES MÓVILES
        // =========================================================================
        MissionDefinition(
            id = 3,
            title = "Misión 3: Aplicaciones Móviles",
            shortTitle = "Apps Móviles",
            stationName = "Estación 3 · Laboratorio Móvil",
            serviceCategory = "Android & UX",
            accentColorHex = 0xFF2563EB,
            worldX = 0f,
            worldZ = -6.8f,
            storyIntro = "Los clientes piden una app en sus teléfonos Android. En el Laboratorio Móvil diseñaremos su pantalla y funciones.",
            explanationTitle = "Anatomía y poder de una aplicación móvil",
            explanationPoints = listOf(
                "Una app móvil vive directamente en el smartphone del usuario, ofreciendo velocidad, fluidez e iconografía táctil.",
                "Su interfaz suele dividirse en: Barra Superior (título y acciones), Contenido Central interactivo y Barra Inferior de navegación rápida.",
                "Aprovecha sensores y funciones del teléfono como notificaciones, cámara, GPS y modo sin conexión."
            ),
            badgeId = "badge_mobile",
            badgeTitle = "Diseñador Móvil",
            badgeSubtitle = "Estructuraste interfaces táctiles y funciones nativas",
            activity = MissionActivity.MobileInterfaceBuilder(
                instruction = "Primero ordena de ARRIBA hacia ABAJO la interfaz móvil (1, 2, 3) y activa las 2 funciones nativas útiles para entregas a domicilio:",
                slots = listOf(
                    LayoutSlotItem("slot_top", "Barra Superior (AppBar)", "Muestra el título y botón de perfil o búsqueda", 1),
                    LayoutSlotItem("slot_mid", "Tarjetas de Contenido", "Zona principal donde el usuario interactúa", 2),
                    LayoutSlotItem("slot_bot", "Barra de Navegación Inferior", "Acceso rápido con el pulgar a Inicio, Pedidos y Perfil", 3)
                ),
                nativeFeatures = listOf(
                    ActivityOption("f_gps", "GPS y Mapa en Tiempo Real", "Permite rastrear dónde viene el pedido.", isEssential = true),
                    ActivityOption("f_notif", "Notificaciones Push", "Avisa al instante cuando el pedido va en camino.", isEssential = true),
                    ActivityOption("f_flash", "Encender Linterna 24h", "Gasta batería sin aportar valor al pedido.", isEssential = false)
                )
            ),
            questions = listOf(
                QuizQuestion(
                    id = "m3_q1",
                    prompt = "¿Dónde conviene colocar los botones principales de navegación en un celular?",
                    options = listOf(
                        "En la barra inferior, al alcance cómodo del pulgar",
                        "Escondidos dentro de los términos y condiciones",
                        "En letras minúsculas en la esquina superior izquierda"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Exacto! Pensar en la ergonomía táctil hace que una app sea intuitiva.",
                    feedbackIncorrect = "Los usuarios sostienen el teléfono con una mano; la zona inferior es más accesible."
                ),
                QuizQuestion(
                    id = "m3_q2",
                    prompt = "¿Qué ventaja especial tiene una app móvil frente a una web tradicional?",
                    options = listOf(
                        "No necesita diseñarse ni probarse antes de publicarse",
                        "Integración directa con GPS, notificaciones push y acceso rápido desde el icono",
                        "Solo puede abrirse una vez al mes"
                    ),
                    correctIndex = 1,
                    feedbackCorrect = "¡Muy bien! Las apps aprovechan el hardware del teléfono y mantienen contacto cercano.",
                    feedbackIncorrect = "Las apps destacan por su rapidez, notificaciones y uso de sensores como cámara o GPS."
                ),
                QuizQuestion(
                    id = "m3_q3",
                    prompt = "¿Qué significa UX (Experiencia de Usuario) al crear una aplicación?",
                    options = listOf(
                        "Que la app sea fácil, clara y agradable de usar para lograr un objetivo",
                        "Poner la mayor cantidad posible de botones en una sola pantalla",
                        "Usar únicamente textos muy largos sin iconos"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Genial! Una gran UX reduce errores y encanta a quien usa la app.",
                    feedbackIncorrect = "La UX busca simplicidad, claridad visual y comodidad en cada interacción."
                )
            )
        ),

        // =========================================================================
        // MISIÓN 4: HOSTING Y DOMINIOS
        // =========================================================================
        MissionDefinition(
            id = 4,
            title = "Misión 4: Hosting y Dominios",
            shortTitle = "Hosting y Dominios",
            stationName = "Estación 4 · Centro de Servidores",
            serviceCategory = "Infraestructura Cloud",
            accentColorHex = 0xFF38BDF8,
            worldX = 8.5f,
            worldZ = -4.5f,
            storyIntro = "¡Ya tenemos web, tienda y app! Pero, ¿dónde viven los archivos en internet y cómo encuentran los clientes la dirección?",
            explanationTitle = "Dominio (tu dirección) vs. Hosting (tu casa digital)",
            explanationPoints = listOf(
                "El DOMINIO es el nombre único y fácil de recordar de tu proyecto en internet, por ejemplo: minicode.com.",
                "El HOSTING es el espacio en un servidor conectado 24/7 donde se guardan el código, imágenes y bases de datos del sitio.",
                "Sin hosting no hay lugar donde guardar la web, y sin dominio los usuarios tendrían que memorizar números IP complejos."
            ),
            badgeId = "badge_hosting",
            badgeTitle = "Ingeniero Cloud",
            badgeSubtitle = "Conectaste dominios y servidores de alto rendimiento",
            activity = MissionActivity.DomainHostingMatcher(
                instruction = "Relaciona cada necesidad digital con la extensión de dominio o recurso de hosting ideal:",
                pairs = listOf(
                    MatchPairItem(
                        id = "h1",
                        leftText = "Empresa comercial global (MiniCode)",
                        correctRightId = "com",
                        rightOptions = listOf("com" to ".com (Comercial)", "edu" to ".edu (Educativa)", "ssd" to "Disco SSD")
                    ),
                    MatchPairItem(
                        id = "h2",
                        leftText = "Universidad o plataforma académica",
                        correctRightId = "edu",
                        rightOptions = listOf("shop" to ".shop (Tienda)", "edu" to ".edu (Educativa)", "ram" to "Memoria RAM")
                    ),
                    MatchPairItem(
                        id = "h3",
                        leftText = "Espacio físico/digital donde viven archivos 24/7",
                        correctRightId = "hosting",
                        rightOptions = listOf("dominio" to "Nombre de Dominio", "hosting" to "Servidor de Hosting", "logo" to "Logotipo Vectorial")
                    ),
                    MatchPairItem(
                        id = "h4",
                        leftText = "Tienda online especializada en ventas",
                        correctRightId = "shop",
                        rightOptions = listOf("shop" to ".shop (Comercio)", "gov" to ".gov (Gobierno)", "cpu" to "Procesador")
                    )
                )
            ),
            questions = listOf(
                QuizQuestion(
                    id = "m4_q1",
                    prompt = "Si comparamos una página web con una tienda física, ¿qué representa el DOMINIO?",
                    options = listOf(
                        "La dirección exacta en el mapa para que los clientes lleguen fácil",
                        "La electricidad que ilumina el edificio",
                        "Las cajas guardadas en la bodega trasera"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Exacto! El dominio es la dirección legible que escribes en el navegador.",
                    feedbackIncorrect = "El dominio funciona como la dirección postal: identifica y ubica tu sitio en la red."
                ),
                QuizQuestion(
                    id = "m4_q2",
                    prompt = "¿Para qué sirve contratar un servicio de HOSTING?",
                    options = listOf(
                        "Para diseñar el logotipo de la empresa en 3D",
                        "Para alojar archivos, bases de datos y mantener el sitio online 24/7",
                        "Para imprimir tarjetas de presentación en papel"
                    ),
                    correctIndex = 1,
                    feedbackCorrect = "¡Correcto! El servidor de hosting entrega tu sitio a cada visitante al instante.",
                    feedbackIncorrect = "El hosting almacena tu sitio web en servidores activos todo el año."
                ),
                QuizQuestion(
                    id = "m4_q3",
                    prompt = "¿Qué ocurre si tienes un dominio registrado, pero NO tienes hosting ni servidor?",
                    options = listOf(
                        "La página muestra un error porque no hay archivos alojados que cargar",
                        "El sitio se descarga automáticamente desde la pantalla",
                        "La tienda cobra el doble a los usuarios"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Muy bien! Dominio y hosting trabajan siempre en equipo.",
                    feedbackIncorrect = "Tener dirección sin casa significa que el visitante llega pero no encuentra contenido."
                )
            )
        ),

        // =========================================================================
        // MISIÓN 5: SOFTWARE PERSONALIZADO
        // =========================================================================
        MissionDefinition(
            id = 5,
            title = "Misión 5: Software Personalizado",
            shortTitle = "Software a Medida",
            stationName = "Estación 5 · Arquitectura Digital",
            serviceCategory = "Soluciones a Medida",
            accentColorHex = 0xFF10B981,
            worldX = 8.5f,
            worldZ = 3.5f,
            storyIntro = "¡Misión Final en MiniCode Developers! Tres empresas tienen retos únicos que no se resuelven con programas genéricos.",
            explanationTitle = "¿Cuándo crear software personalizado?",
            explanationPoints = listOf(
                "El software a medida se diseña específicamente para los procesos, reglas y metas de una organización concreta.",
                "Permite automatizar tareas repetitivas, reducir errores manuales, conectar sucursales y generar reportes en tiempo real.",
                "Antes de programar, un Experto Digital analiza el problema del cliente para proponer la arquitectura más rentable."
            ),
            badgeId = "badge_software",
            badgeTitle = "Experto en Soluciones",
            badgeSubtitle = "Diseñaste software a la medida de necesidades reales",
            activity = MissionActivity.SoftwareCaseSolver(
                instruction = "Analiza cada problema empresarial y elige la solución de software personalizado más efectiva:",
                cases = listOf(
                    MatchPairItem(
                        id = "s1",
                        leftText = "Clínica dental pierde citas por anotarlas en cuadernos de papel",
                        correctRightId = "agenda",
                        rightOptions = listOf(
                            "agenda" to "Sistema de Agenda Médica + Recordatorios WhatsApp/SMS",
                            "juego" to "Videojuego arcade en la sala de espera",
                            "blog" to "Blog de recetas de cocina"
                        )
                    ),
                    MatchPairItem(
                        id = "s2",
                        leftText = "Ferretería con 3 bodegas no sabe cuánto stock real queda al vender",
                        correctRightId = "erp",
                        rightOptions = listOf(
                            "galeria" to "Galería de fotos estáticas",
                            "erp" to "Sistema de Inventario y Facturación en la Nube sincronizado",
                            "pdf" to "Enviar un documento PDF cada viernes"
                        )
                    ),
                    MatchPairItem(
                        id = "s3",
                        leftText = "Academia escolar necesita entregar notas y tareas digitales a familias",
                        correctRightId = "lms",
                        rightOptions = listOf(
                            "lms" to "Portal Académico con roles para docentes, alumnos y padres",
                            "cartel" to "Un cartel impreso en la puerta",
                            "chat_pub" to "Un grupo público abierto sin contraseñas"
                        )
                    )
                )
            ),
            questions = listOf(
                QuizQuestion(
                    id = "m5_q1",
                    prompt = "¿Cuál es la principal ventaja del software personalizado frente a plantillas genéricas?",
                    options = listOf(
                        "Se adapta exactamente al flujo de trabajo y reglas únicas de la empresa",
                        "No requiere analizar las necesidades del cliente",
                        "Funciona únicamente sin teclado ni pantalla"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Exacto! El software a medida encaja como un traje hecho para ese negocio.",
                    feedbackIncorrect = "Su mayor valor es ajustarse con precisión a los procesos propios de cada organización."
                ),
                QuizQuestion(
                    id = "m5_q2",
                    prompt = "¿Qué debe hacer un equipo como MiniCode Developers ANTES de escribir código?",
                    options = listOf(
                        "Analizar el problema del cliente, sus usuarios y objetivos reales",
                        "Elegir los colores al azar sin preguntar qué necesita la empresa",
                        "Publicar la aplicación vacía en internet"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Brillante! Un buen análisis evita retrabajos y garantiza impacto real.",
                    feedbackIncorrect = "Primero se investiga el problema y los requisitos antes de construir la solución."
                ),
                QuizQuestion(
                    id = "m5_q3",
                    prompt = "Al integrar web, tienda, app, hosting y software a medida, ¿qué logra un emprendedor?",
                    options = listOf(
                        "Un ecosistema digital completo, escalable y competitivo",
                        "Depender únicamente de procesos manuales en papel",
                        "Limitar su alcance solo a sus vecinos cercanos"
                    ),
                    correctIndex = 0,
                    feedbackCorrect = "¡Felicidades! Has demostrado pensar como un verdadero Experto Digital.",
                    feedbackIncorrect = "Todas estas tecnologías se complementan para hacer crecer y escalar un negocio."
                )
            )
        )
    )

    fun getMissionById(id: Int): MissionDefinition? = missions.find { it.id == id }
}
