package com.example.engine3d

import android.opengl.Matrix
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float)

data class Aabb2D(
    val minX: Float,
    val maxX: Float,
    val minZ: Float,
    val maxZ: Float
)

object Math3D {

    fun normalizeAngleDiff(target: Float, current: Float): Float {
        var diff = (target - current) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return diff
    }

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

    fun resolveCircleCollisions(
        posX: Float,
        posZ: Float,
        radius: Float,
        colliders: List<Aabb2D>,
        roomHalfW: Float,
        roomHalfD: Float
    ): Pair<Float, Float> {
        var x = posX.coerceIn(-roomHalfW + radius, roomHalfW - radius)
        var z = posZ.coerceIn(-roomHalfD + radius, roomHalfD - radius)

        // Dos pasadas para deslizar suavemente en esquinas
        repeat(2) {
            for (box in colliders) {
                val closestX = x.coerceIn(box.minX, box.maxX)
                val closestZ = z.coerceIn(box.minZ, box.maxZ)
                val dx = x - closestX
                val dz = z - closestZ
                val distSq = dx * dx + dz * dz
                if (distSq < radius * radius) {
                    val dist = sqrt(distSq)
                    if (dist > 0.0001f) {
                        val push = radius - dist
                        x += (dx / dist) * push
                        z += (dz / dist) * push
                    } else {
                        // Dentro de la caja: empujar hacia el borde más cercano
                        val leftPen = x - box.minX
                        val rightPen = box.maxX - x
                        val topPen = z - box.minZ
                        val botPen = box.maxZ - z
                        val minPen = minOf(leftPen, rightPen, topPen, botPen)
                        when (minPen) {
                            leftPen -> x = box.minX - radius
                            rightPen -> x = box.maxX + radius
                            topPen -> z = box.minZ - radius
                            else -> z = box.maxZ + radius
                        }
                    }
                }
            }
            x = x.coerceIn(-roomHalfW + radius, roomHalfW - radius)
            z = z.coerceIn(-roomHalfD + radius, roomHalfD - radius)
        }
        return x to z
    }

    /**
     * Proyecta coordenadas 3D del mundo a coordenadas normalizadas [0..1] de pantalla.
     * Retorna Triple(screenXNorm, screenYNorm, isVisibleInFront).
     */
    fun projectWorldToScreen(
        wx: Float,
        wy: Float,
        wz: Float,
        vpMatrix: FloatArray
    ): Triple<Float, Float, Boolean> {
        val worldVec = floatArrayOf(wx, wy, wz, 1f)
        val clipVec = FloatArray(4)
        Matrix.multiplyMV(clipVec, 0, vpMatrix, 0, worldVec, 0)
        val w = clipVec[3]
        if (w <= 0.1f) {
            return Triple(0f, 0f, false)
        }
        val ndcX = clipVec[0] / w
        val ndcY = clipVec[1] / w
        val ndcZ = clipVec[2] / w
        val visible = ndcZ in -1f..1f && ndcX in -1.15f..1.15f && ndcY in -1.15f..1.15f
        val sx = (ndcX + 1f) * 0.5f
        val sy = (1f - ndcY) * 0.5f
        return Triple(sx, sy, visible)
    }

    fun dist2D(x1: Float, z1: Float, x2: Float, z2: Float): Float = hypot(x2 - x1, z2 - z1)

    fun radToDeg(rad: Float): Float = (rad * 180.0 / PI).toFloat()

    fun degToRad(deg: Float): Float = (deg * PI / 180.0).toFloat()

    fun sinDeg(deg: Float): Float = sin(degToRad(deg))
    fun cosDeg(deg: Float): Float = cos(degToRad(deg))

    fun atan2Deg(dx: Float, dz: Float): Float = radToDeg(atan2(dx.toDouble(), dz.toDouble()).toFloat())
}
