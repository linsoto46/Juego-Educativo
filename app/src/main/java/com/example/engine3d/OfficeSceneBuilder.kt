package com.example.engine3d

import com.example.data.MissionRepository

data class BuiltOfficeWorld(
    val staticWorldMesh: LowPolyMesh,
    val crystalMesh: LowPolyMesh,
    val colliders: List<Aabb2D>,
    val roomHalfW: Float,
    val roomHalfD: Float
)

/**
 * Construye el escenario 3D Low Poly completo de las oficinas de MiniCode Developers:
 * - Recepción, puerta de entrada, ventanas panorámicas, sala de trabajo,
 *   escritorios, computadoras, sillas, plantas decorativas y las 5 estaciones educativas.
 */
object OfficeSceneBuilder {

    const val ROOM_HALF_W = 13.5f
    const val ROOM_HALF_D = 9.5f

    fun build(): BuiltOfficeWorld {
        val builder = LowPolyMeshBuilder()
        val colliders = mutableListOf<Aabb2D>()

        // =====================================================================
        // 1. SUELO ARQUITECTÓNICO Y CAMINOS LUMINOSOS
        // =====================================================================
        val tileSize = 2.0f
        val cols = 14
        val rows = 10
        for (ix in -cols / 2 until cols / 2) {
            for (iz in -rows / 2 until rows / 2) {
                val x0 = ix * tileSize
                val z0 = iz * tileSize
                val isAlt = ((ix + iz) and 1) == 0
                val tileColor = if (isAlt) 0xE2E8F0 else 0xCBD5E1
                builder.addQuad(
                    x0, 0f, z0 + tileSize,
                    x0 + tileSize, 0f, z0 + tileSize,
                    x0 + tileSize, 0f, z0,
                    x0, 0f, z0,
                    ((tileColor shr 16) and 0xFF) / 255f,
                    ((tileColor shr 8) and 0xFF) / 255f,
                    (tileColor and 0xFF) / 255f
                )
            }
        }

        // Guías tecnológicas azul/morado en el piso hacia las zonas
        builder.addBox(0f, 0.005f, 3.0f, 0.35f, 0.01f, 11.5f, 0x2563EB)
        builder.addBox(0f, 0.005f, -4.5f, 16.5f, 0.01f, 0.35f, 0x7C3AED)
        builder.addBox(0f, 0.005f, 3.5f, 16.5f, 0.01f, 0.35f, 0x06B6D4)

        // =====================================================================
        // 2. PAREDES PERIMETRALES, VENTANAS PANORÁMICAS Y PUERTA DE ENTRADA
        // =====================================================================
        val wallColor = 0xF8FAFC
        val trimColor = 0x1E293B
        val glassColor = 0x60A5FA

        // Pared trasera (-Z) con gran ventana tecnológica
        builder.addBox(-9.5f, 0f, -9.6f, 8.2f, 4.2f, 0.4f, wallColor)
        builder.addBox(9.5f, 0f, -9.6f, 8.2f, 4.2f, 0.4f, wallColor)
        builder.addBox(0f, 0f, -9.6f, 11.0f, 1.0f, 0.4f, wallColor)
        builder.addBox(0f, 3.4f, -9.6f, 11.0f, 0.8f, 0.4f, wallColor)
        builder.addBox(0f, 1.0f, -9.6f, 10.8f, 2.4f, 0.12f, glassColor) // Ventana trasera
        builder.addBox(0f, 0f, -9.45f, 27.2f, 0.25f, 0.15f, trimColor)

        // Pared izquierda (-X) con ventana lateral
        builder.addBox(-13.6f, 0f, -6.8f, 0.4f, 4.2f, 5.8f, wallColor)
        builder.addBox(-13.6f, 0f, 6.8f, 0.4f, 4.2f, 5.8f, wallColor)
        builder.addBox(-13.6f, 0f, 0f, 0.4f, 1.0f, 7.8f, wallColor)
        builder.addBox(-13.6f, 3.4f, 0f, 0.4f, 0.8f, 7.8f, wallColor)
        builder.addBox(-13.6f, 1.0f, 0f, 0.12f, 2.4f, 7.8f, glassColor)

        // Pared derecha (+X) con ventana lateral
        builder.addBox(13.6f, 0f, -6.8f, 0.4f, 4.2f, 5.8f, wallColor)
        builder.addBox(13.6f, 0f, 6.8f, 0.4f, 4.2f, 5.8f, wallColor)
        builder.addBox(13.6f, 0f, 0f, 0.4f, 1.0f, 7.8f, wallColor)
        builder.addBox(13.6f, 3.4f, 0f, 0.4f, 0.8f, 7.8f, wallColor)
        builder.addBox(13.6f, 1.0f, 0f, 0.12f, 2.4f, 7.8f, glassColor)

        // Pared frontal (+Z) con PUERTA DE ENTRADA central
        builder.addBox(-7.8f, 0f, 9.6f, 11.6f, 4.2f, 0.4f, wallColor)
        builder.addBox(7.8f, 0f, 9.6f, 11.6f, 4.2f, 0.4f, wallColor)
        builder.addBox(0f, 3.0f, 9.6f, 4.2f, 1.2f, 0.4f, 0x1D4ED8) // Dintel entrada MiniCode
        // Marcos y hojas de puerta de cristal
        builder.addBox(-1.9f, 0f, 9.6f, 0.22f, 3.0f, 0.46f, trimColor)
        builder.addBox(1.9f, 0f, 9.6f, 0.22f, 3.0f, 0.46f, trimColor)
        builder.addBox(-0.9f, 0f, 9.6f, 1.7f, 2.95f, 0.10f, 0x93C5FD)
        builder.addBox(0.9f, 0f, 9.6f, 1.7f, 2.95f, 0.10f, 0x93C5FD)
        // Tapete de bienvenida en entrada
        builder.addBox(0f, 0.01f, 8.5f, 3.4f, 0.02f, 1.4f, 0x1E3A8A)

        // Edificios Low-Poly decorativos visibles a través de las ventanas (skyline exterior)
        addCityBuilding(builder, -6.0f, -16.0f, 3.2f, 9.5f, 3.2f, 0x1E293B, 0x38BDF8)
        addCityBuilding(builder, 0.5f, -18.5f, 4.0f, 13.0f, 4.0f, 0x0F172A, 0x7C3AED)
        addCityBuilding(builder, 7.5f, -15.5f, 3.5f, 8.0f, 3.5f, 0x1E293B, 0x2563EB)
        addCityBuilding(builder, -19.0f, -2.0f, 3.4f, 10.0f, 3.4f, 0x1E293B, 0x06B6D4)
        addCityBuilding(builder, 19.0f, 1.5f, 3.4f, 11.0f, 3.4f, 0x0F172A, 0x8B5CF6)

        // =====================================================================
        // 3. RECEPCIÓN DE MINICODE DEVELOPERS (cerca de la entrada)
        // =====================================================================
        addReceptionDesk(builder, colliders, 0f, 5.4f)

        // =====================================================================
        // 4. SALA DE TRABAJO (escritorios, computadoras, sillas y separadores)
        // =====================================================================
        addWorkDesk(builder, colliders, -3.4f, -0.5f, facingZ = 1f)
        addWorkDesk(builder, colliders, 3.4f, -0.5f, facingZ = 1f)
        addWorkDesk(builder, colliders, -3.4f, -2.4f, facingZ = -1f)
        addWorkDesk(builder, colliders, 3.4f, -2.4f, facingZ = -1f)

        // Separador central cristal tech entre escritorios
        builder.addBox(0f, 0f, -1.45f, 9.6f, 1.25f, 0.14f, 0x93C5FD)
        builder.addBox(0f, 0f, -1.45f, 9.7f, 0.25f, 0.2f, 0x334155)
        colliders.add(Aabb2D(-4.9f, 4.9f, -1.65f, -1.25f))

        // =====================================================================
        // 5. PLANTAS DECORATIVAS LOW POLY
        // =====================================================================
        addLowPolyPlant(builder, colliders, -12.2f, 8.2f, scale = 1.15f)
        addLowPolyPlant(builder, colliders, 12.2f, 8.2f, scale = 1.15f)
        addLowPolyPlant(builder, colliders, -12.2f, -8.2f, scale = 1.15f)
        addLowPolyPlant(builder, colliders, 12.2f, -8.2f, scale = 1.15f)
        addLowPolyPlant(builder, colliders, -3.2f, 6.2f, scale = 0.85f)
        addLowPolyPlant(builder, colliders, 3.2f, 6.2f, scale = 0.85f)

        // =====================================================================
        // 6. LAS 5 ESTACIONES EDUCATIVAS INTERACTIVAS
        // =====================================================================
        val missions = MissionRepository.missions
        // Estación 1: Páginas Web (-8.5, 3.5)
        buildWebStation(builder, colliders, missions[0].worldX, missions[0].worldZ)
        // Estación 2: Tiendas Virtuales (-8.5, -4.5)
        buildStoreStation(builder, colliders, missions[1].worldX, missions[1].worldZ)
        // Estación 3: Aplicaciones Móviles (0.0, -6.8)
        buildMobileStation(builder, colliders, missions[2].worldX, missions[2].worldZ)
        // Estación 4: Hosting y Dominios (8.5, -4.5)
        buildHostingStation(builder, colliders, missions[3].worldX, missions[3].worldZ)
        // Estación 5: Software Personalizado (8.5, 3.5)
        buildSoftwareStation(builder, colliders, missions[4].worldX, missions[4].worldZ)

        // Cristal indicador reutilizable para dibujar animado sobre cada estación
        val crystalBuilder = LowPolyMeshBuilder()
        crystalBuilder.addOctahedron(0f, 0f, 0f, radius = 0.34f, heightHalf = 0.52f, colorRgb = 0xFFFFFF)

        return BuiltOfficeWorld(
            staticWorldMesh = builder.build(),
            crystalMesh = crystalBuilder.build(),
            colliders = colliders,
            roomHalfW = ROOM_HALF_W,
            roomHalfD = ROOM_HALF_D
        )
    }

    private fun addCityBuilding(
        builder: LowPolyMeshBuilder,
        x: Float,
        z: Float,
        w: Float,
        h: Float,
        d: Float,
        bodyColor: Int,
        roofGlowColor: Int
    ) {
        builder.addBox(x, -1.0f, z, w, h, d, bodyColor)
        builder.addBox(x, h - 1.0f, z, w * 0.85f, 0.35f, d * 0.85f, roofGlowColor)
    }

    private fun addReceptionDesk(
        builder: LowPolyMeshBuilder,
        colliders: MutableList<Aabb2D>,
        cx: Float,
        cz: Float
    ) {
        // Mostrador principal blanco & azul tech
        builder.addBox(cx, 0f, cz, 3.8f, 1.05f, 1.0f, 0xFFFFFF)
        builder.addBox(cx, 0.25f, cz + 0.51f, 3.4f, 0.55f, 0.06f, 0x2563EB)
        builder.addBox(cx, 1.05f, cz, 3.95f, 0.08f, 1.12f, 0x7C3AED)
        // Monitor en recepción
        builder.addBox(cx - 0.6f, 1.13f, cz, 0.15f, 0.25f, 0.15f, 0x334155)
        builder.addBox(cx - 0.6f, 1.38f, cz, 0.95f, 0.58f, 0.08f, 0x0F172A)
        builder.addBox(cx - 0.6f, 1.41f, cz - 0.05f, 0.85f, 0.48f, 0.02f, 0x38BDF8)
        // Silla detrás
        addChair(builder, cx, cz - 0.95f, 0x2563EB)
        colliders.add(Aabb2D(cx - 2.0f, cx + 2.0f, cz - 1.2f, cz + 0.65f))
    }

    private fun addWorkDesk(
        builder: LowPolyMeshBuilder,
        colliders: MutableList<Aabb2D>,
        cx: Float,
        cz: Float,
        facingZ: Float
    ) {
        // Tablero y patas
        builder.addBox(cx, 0.72f, cz, 2.3f, 0.09f, 1.05f, 0xFFFFFF)
        builder.addBox(cx - 1.0f, 0f, cz - 0.42f, 0.1f, 0.72f, 0.1f, 0x334155)
        builder.addBox(cx + 1.0f, 0f, cz - 0.42f, 0.1f, 0.72f, 0.1f, 0x334155)
        builder.addBox(cx - 1.0f, 0f, cz + 0.42f, 0.1f, 0.72f, 0.1f, 0x334155)
        builder.addBox(cx + 1.0f, 0f, cz + 0.42f, 0.1f, 0.72f, 0.1f, 0x334155)

        // Dos computadoras de escritorio
        for (dx in listOf(-0.55f, 0.55f)) {
            builder.addBox(cx + dx, 0.81f, cz - 0.2f * facingZ, 0.12f, 0.18f, 0.12f, 0x475569)
            builder.addBox(cx + dx, 0.98f, cz - 0.2f * facingZ, 0.75f, 0.46f, 0.06f, 0x0F172A)
            builder.addBox(cx + dx, 1.01f, cz - 0.16f * facingZ, 0.67f, 0.38f, 0.02f, 0x38BDF8)
            // Teclado
            builder.addBox(cx + dx, 0.81f, cz + 0.18f * facingZ, 0.44f, 0.03f, 0.16f, 0x334155)
            // Silla
            addChair(builder, cx + dx, cz + 0.72f * facingZ, 0x7C3AED)
        }
        colliders.add(Aabb2D(cx - 1.25f, cx + 1.25f, cz - 0.75f, cz + 0.75f))
    }

    private fun addChair(builder: LowPolyMeshBuilder, cx: Float, cz: Float, seatColor: Int) {
        builder.addCylinder(cx, 0f, cz, 0.25f, 0.07f, 6, 0x334155)
        builder.addCylinder(cx, 0.07f, cz, 0.06f, 0.38f, 6, 0x475569)
        builder.addBox(cx, 0.45f, cz, 0.48f, 0.08f, 0.46f, seatColor)
        builder.addBox(cx, 0.53f, cz - 0.19f, 0.46f, 0.46f, 0.08f, seatColor)
    }

    private fun addLowPolyPlant(
        builder: LowPolyMeshBuilder,
        colliders: MutableList<Aabb2D>,
        cx: Float,
        cz: Float,
        scale: Float
    ) {
        builder.addCylinder(cx, 0f, cz, 0.34f * scale, 0.52f * scale, 7, 0xF8FAFC)
        builder.addCylinder(cx, 0.48f * scale, cz, 0.28f * scale, 0.06f * scale, 7, 0x78350F)
        builder.addCone(cx, 0.54f * scale, cz, 0.46f * scale, 0.85f * scale, 6, 0x10B981)
        builder.addCone(cx, 0.98f * scale, cz, 0.34f * scale, 0.75f * scale, 6, 0x34D399)
        colliders.add(Aabb2D(cx - 0.42f * scale, cx + 0.42f * scale, cz - 0.42f * scale, cz + 0.42f * scale))
    }

    private fun addStationBasePad(builder: LowPolyMeshBuilder, cx: Float, cz: Float, accentColor: Int) {
        builder.addCylinder(cx, 0f, cz, 1.85f, 0.04f, 8, accentColor)
        builder.addCylinder(cx, 0.04f, cz, 1.65f, 0.04f, 8, 0x0F172A)
    }

    private fun buildWebStation(builder: LowPolyMeshBuilder, colliders: MutableList<Aabb2D>, cx: Float, cz: Float) {
        addStationBasePad(builder, cx, cz, 0x06B6D4)
        // Escritorio futurista
        builder.addBox(cx, 0.08f, cz, 1.9f, 0.92f, 1.05f, 0xFFFFFF)
        builder.addBox(cx, 0.25f, cz, 1.94f, 0.18f, 1.09f, 0x06B6D4)
        // Pantalla ancha de navegador web
        builder.addBox(cx, 1.0f, cz, 0.18f, 0.24f, 0.18f, 0x334155)
        builder.addBox(cx, 1.24f, cz, 1.55f, 0.95f, 0.1f, 0x0F172A)
        // Contenido mockup web en pantalla
        builder.addBox(cx, 1.95f, cz + 0.06f, 1.4f, 0.16f, 0.03f, 0x2563EB)
        builder.addBox(cx - 0.35f, 1.42f, cz + 0.06f, 0.62f, 0.42f, 0.03f, 0x06B6D4)
        builder.addBox(cx + 0.38f, 1.42f, cz + 0.06f, 0.56f, 0.42f, 0.03f, 0xF8FAFC)
        colliders.add(Aabb2D(cx - 1.15f, cx + 1.15f, cz - 0.72f, cz + 0.72f))
    }

    private fun buildStoreStation(builder: LowPolyMeshBuilder, colliders: MutableList<Aabb2D>, cx: Float, cz: Float) {
        addStationBasePad(builder, cx, cz, 0x7C3AED)
        // Mostrador e-commerce + cajas de productos
        builder.addBox(cx, 0.08f, cz, 2.0f, 0.9f, 1.1f, 0xF8FAFC)
        builder.addBox(cx, 0.45f, cz, 2.04f, 0.16f, 1.14f, 0x7C3AED)
        // Cajas de envío y productos
        builder.addBox(cx - 0.58f, 0.98f, cz + 0.15f, 0.42f, 0.38f, 0.42f, 0xF59E0B)
        builder.addBox(cx - 0.48f, 1.36f, cz + 0.15f, 0.28f, 0.26f, 0.28f, 0xA78BFA)
        // Quiosco táctil de tienda
        builder.addBox(cx + 0.38f, 0.98f, cz, 0.16f, 0.3f, 0.16f, 0x334155)
        builder.addBox(cx + 0.38f, 1.28f, cz, 0.85f, 0.85f, 0.12f, 0x1E1B4B)
        builder.addBox(cx + 0.38f, 1.35f, cz + 0.07f, 0.72f, 0.68f, 0.02f, 0xA855F7)
        colliders.add(Aabb2D(cx - 1.15f, cx + 1.15f, cz - 0.72f, cz + 0.72f))
    }

    private fun buildMobileStation(builder: LowPolyMeshBuilder, colliders: MutableList<Aabb2D>, cx: Float, cz: Float) {
        addStationBasePad(builder, cx, cz, 0x2563EB)
        // Pedestal central del laboratorio móvil
        builder.addCylinder(cx, 0.08f, cz, 0.95f, 0.85f, 8, 0xFFFFFF)
        builder.addCylinder(cx, 0.85f, cz, 1.0f, 0.1f, 8, 0x2563EB)
        // Escultura de Smartphone Android gigante
        builder.addBox(cx, 0.95f, cz, 0.82f, 1.48f, 0.14f, 0x0F172A)
        builder.addBox(cx, 1.05f, cz + 0.08f, 0.70f, 1.24f, 0.02f, 0x3B82F6)
        // Tarjetas UI dentro del smartphone
        builder.addBox(cx, 1.88f, cz + 0.10f, 0.56f, 0.24f, 0.02f, 0xFFFFFF)
        builder.addBox(cx, 1.48f, cz + 0.10f, 0.56f, 0.30f, 0.02f, 0x06B6D4)
        builder.addBox(cx, 1.15f, cz + 0.10f, 0.56f, 0.14f, 0.02f, 0x7C3AED)
        colliders.add(Aabb2D(cx - 1.1f, cx + 1.1f, cz - 1.1f, cz + 1.1f))
    }

    private fun buildHostingStation(builder: LowPolyMeshBuilder, colliders: MutableList<Aabb2D>, cx: Float, cz: Float) {
        addStationBasePad(builder, cx, cz, 0x38BDF8)
        // Dos torres de servidores Cloud
        for (dx in listOf(-0.6f, 0.6f)) {
            builder.addBox(cx + dx, 0.08f, cz, 0.78f, 2.1f, 0.82f, 0x0F172A)
            builder.addBox(cx + dx, 0.35f, cz + 0.42f, 0.58f, 0.10f, 0.03f, 0x38BDF8)
            builder.addBox(cx + dx, 0.80f, cz + 0.42f, 0.58f, 0.10f, 0.03f, 0x7C3AED)
            builder.addBox(cx + dx, 1.25f, cz + 0.42f, 0.58f, 0.10f, 0.03f, 0x38BDF8)
            builder.addBox(cx + dx, 1.70f, cz + 0.42f, 0.58f, 0.10f, 0.03f, 0x10B981)
        }
        // Pedestal central de dominio/red
        builder.addCylinder(cx, 0.08f, cz + 0.35f, 0.32f, 0.95f, 6, 0xFFFFFF)
        builder.addOctahedron(cx, 1.32f, cz + 0.35f, 0.28f, 0.28f, 0x38BDF8)
        colliders.add(Aabb2D(cx - 1.15f, cx + 1.15f, cz - 0.65f, cz + 0.85f))
    }

    private fun buildSoftwareStation(builder: LowPolyMeshBuilder, colliders: MutableList<Aabb2D>, cx: Float, cz: Float) {
        addStationBasePad(builder, cx, cz, 0x10B981)
        // Mesa de arquitectura de software
        builder.addBox(cx, 0.08f, cz, 2.1f, 0.92f, 1.1f, 0xFFFFFF)
        builder.addBox(cx, 0.28f, cz, 2.14f, 0.16f, 1.14f, 0x10B981)
        // Tres monitores de ingeniería
        builder.addBox(cx, 1.0f, cz - 0.1f, 0.82f, 0.62f, 0.08f, 0x0F172A)
        builder.addBox(cx, 1.05f, cz - 0.05f, 0.72f, 0.50f, 0.02f, 0x10B981)
        builder.addBox(cx - 0.72f, 1.0f, cz + 0.05f, 0.55f, 0.52f, 0.08f, 0x0F172A)
        builder.addBox(cx - 0.72f, 1.04f, cz + 0.10f, 0.47f, 0.42f, 0.02f, 0x2563EB)
        builder.addBox(cx + 0.72f, 1.0f, cz + 0.05f, 0.55f, 0.52f, 0.08f, 0x0F172A)
        builder.addBox(cx + 0.72f, 1.04f, cz + 0.10f, 0.47f, 0.42f, 0.02f, 0x7C3AED)
        colliders.add(Aabb2D(cx - 1.2f, cx + 1.2f, cz - 0.72f, cz + 0.72f))
    }
}
