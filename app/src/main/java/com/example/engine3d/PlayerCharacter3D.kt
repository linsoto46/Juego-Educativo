package com.example.engine3d

import android.opengl.Matrix
import kotlin.math.sin

/**
 * Personaje 3D Low Poly articulado (cabeza con visor tech, torso MiniCode,
 * brazos y piernas animadas al caminar/correr/saltar + sombra en el suelo).
 */
class PlayerCharacter3D {

    private val headMesh: LowPolyMesh
    private val torsoMesh: LowPolyMesh
    private val armMesh: LowPolyMesh
    private val legMesh: LowPolyMesh
    private val shadowMesh: LowPolyMesh

    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    init {
        headMesh = LowPolyMeshBuilder().apply {
            // Cabeza piel estilizada
            addBox(0f, 0f, 0f, 0.42f, 0.42f, 0.42f, 0xFDBA74, centerY = true)
            // Cabello tech oscuro
            addBox(0f, 0.20f, -0.02f, 0.45f, 0.14f, 0.45f, 0x1E293B, centerY = true)
            // Visor digital cian al frente (+Z)
            addBox(0f, 0.03f, 0.21f, 0.34f, 0.12f, 0.04f, 0x06B6D4, centerY = true)
        }.build()

        torsoMesh = LowPolyMeshBuilder().apply {
            // Chaqueta tech azul eléctrico con franja blanca
            addBox(0f, 0f, 0f, 0.48f, 0.56f, 0.28f, 0x2563EB, centerY = true)
            addBox(0f, 0.06f, 0.145f, 0.30f, 0.20f, 0.02f, 0xF8FAFC, centerY = true)
            // Mochila / detalle morado detrás
            addBox(0f, 0.02f, -0.17f, 0.32f, 0.36f, 0.10f, 0x7C3AED, centerY = true)
        }.build()

        armMesh = LowPolyMeshBuilder().apply {
            // Pivote en el hombro (y = 0 hacia abajo)
            addBox(0f, -0.24f, 0f, 0.16f, 0.48f, 0.16f, 0x3B82F6, centerY = true)
            addBox(0f, -0.50f, 0f, 0.14f, 0.10f, 0.14f, 0xFDBA74, centerY = true)
        }.build()

        legMesh = LowPolyMeshBuilder().apply {
            // Pivote en la cadera (y = 0 hacia abajo)
            addBox(0f, -0.25f, 0f, 0.18f, 0.50f, 0.18f, 0x1E293B, centerY = true)
            addBox(0f, -0.52f, 0.04f, 0.19f, 0.10f, 0.26f, 0xF8FAFC, centerY = true)
        }.build()

        shadowMesh = LowPolyMeshBuilder().apply {
            addCylinder(0f, 0.008f, 0f, 0.38f, 0.01f, 10, 0x334155)
        }.build()
    }

    fun draw(
        vpMatrix: FloatArray,
        posX: Float,
        posY: Float,
        posZ: Float,
        yawDeg: Float,
        walkPhase: Float,
        speedRatio: Float, // 0 = quieto, 0.5 = caminando, 1 = corriendo
        isAirborne: Boolean,
        mvpHandle: Int,
        modelHandle: Int,
        posHandle: Int,
        normalHandle: Int,
        colorHandle: Int,
        drawPart: (LowPolyMesh, FloatArray, FloatArray) -> Unit
    ) {
        // Sombra proyectada siempre en el piso (y = 0)
        val shadowScale = (1f - posY * 0.28f).coerceIn(0.45f, 1f)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, posX, 0f, posZ)
        Matrix.scaleM(modelMatrix, 0, shadowScale, 1f, shadowScale)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        drawPart(shadowMesh, mvpMatrix, modelMatrix)

        val bobY = if (isAirborne) 0f else kotlin.math.abs(sin(walkPhase.toDouble())).toFloat() * 0.055f * speedRatio
        val swingAngle = if (isAirborne) 28f else sin(walkPhase.toDouble()).toFloat() * (38f * speedRatio)

        // Torso
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, posX, posY + 0.88f + bobY, posZ)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        if (speedRatio > 0.65f && !isAirborne) {
            Matrix.rotateM(modelMatrix, 0, 8f, 1f, 0f, 0f) // Leve inclinación al correr
        }
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        drawPart(torsoMesh, mvpMatrix, modelMatrix)

        // Cabeza
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, posX, posY + 1.40f + bobY, posZ)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        drawPart(headMesh, mvpMatrix, modelMatrix)

        // Brazo izquierdo (+X local)
        drawLimb(armMesh, vpMatrix, posX, posY + 1.12f + bobY, posZ, yawDeg, 0.33f, -swingAngle, drawPart)
        // Brazo derecho (-X local)
        drawLimb(armMesh, vpMatrix, posX, posY + 1.12f + bobY, posZ, yawDeg, -0.33f, swingAngle, drawPart)

        // Pierna izquierda (+X local)
        drawLimb(legMesh, vpMatrix, posX, posY + 0.58f + bobY, posZ, yawDeg, 0.13f, swingAngle, drawPart)
        // Pierna derecha (-X local)
        drawLimb(legMesh, vpMatrix, posX, posY + 0.58f + bobY, posZ, yawDeg, -0.13f, -swingAngle, drawPart)
    }

    private fun drawLimb(
        mesh: LowPolyMesh,
        vpMatrix: FloatArray,
        px: Float,
        py: Float,
        pz: Float,
        yawDeg: Float,
        localOffsetX: Float,
        swingXDeg: Float,
        drawPart: (LowPolyMesh, FloatArray, FloatArray) -> Unit
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, px, py, pz)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.translateM(modelMatrix, 0, localOffsetX, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, swingXDeg, 1f, 0f, 0f)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        drawPart(mesh, mvpMatrix, modelMatrix)
    }
}
