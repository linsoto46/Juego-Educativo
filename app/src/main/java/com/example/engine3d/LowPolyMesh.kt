package com.example.engine3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Constructor de mallas Low-Poly 3D con normales planas por cara
 * para lograr el estilo facetado característico de videojuegos Low Poly.
 */
class LowPolyMeshBuilder {

    private val floats = ArrayList<Float>(8192)

    fun addTriangle(
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        r: Float, g: Float, b: Float
    ) {
        val ux = bx - ax
        val uy = by - ay
        val uz = bz - az
        val vx = cx - ax
        val vy = cy - ay
        val vz = cz - az

        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt(nx * nx + ny * ny + nz * nz)
        if (len > 1e-6f) {
            nx /= len
            ny /= len
            nz /= len
        } else {
            nx = 0f; ny = 1f; nz = 0f
        }

        appendVertex(ax, ay, az, nx, ny, nz, r, g, b)
        appendVertex(bx, by, bz, nx, ny, nz, r, g, b)
        appendVertex(cx, cy, cz, nx, ny, nz, r, g, b)
    }

    private fun appendVertex(
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float
    ) {
        floats.add(x); floats.add(y); floats.add(z)
        floats.add(nx); floats.add(ny); floats.add(nz)
        floats.add(r); floats.add(g); floats.add(b)
    }

    /**
     * Agrega un quad definido por 4 vértices en orden antihorario visto desde afuera.
     */
    fun addQuad(
        ax: Float, ay: Float, az: Float,
        bx: Float, by: Float, bz: Float,
        cx: Float, cy: Float, cz: Float,
        dx: Float, dy: Float, dz: Float,
        r: Float, g: Float, b: Float
    ) {
        addTriangle(ax, ay, az, bx, by, bz, cx, cy, cz, r, g, b)
        addTriangle(ax, ay, az, cx, cy, cz, dx, dy, dz, r, g, b)
    }

    /**
     * Caja 3D centrada en X/Z con base en baseY (o centro Y si centerY = true).
     */
    fun addBox(
        cx: Float,
        baseY: Float,
        cz: Float,
        width: Float,
        height: Float,
        depth: Float,
        colorRgb: Int,
        centerY: Boolean = false
    ) {
        val r = ((colorRgb shr 16) and 0xFF) / 255f
        val g = ((colorRgb shr 8) and 0xFF) / 255f
        val b = (colorRgb and 0xFF) / 255f

        val hw = width * 0.5f
        val hd = depth * 0.5f
        val y0 = if (centerY) baseY - height * 0.5f else baseY
        val y1 = if (centerY) baseY + height * 0.5f else baseY + height

        val x0 = cx - hw; val x1 = cx + hw
        val z0 = cz - hd; val z1 = cz + hd

        // Front (+Z)
        addQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b)
        // Back (-Z)
        addQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b)
        // Right (+X)
        addQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b)
        // Left (-X)
        addQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b)
        // Top (+Y)
        addQuad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b)
        // Bottom (-Y)
        addQuad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b)
    }

    /**
     * Prisma / cilindro Low Poly vertical.
     */
    fun addCylinder(
        cx: Float,
        baseY: Float,
        cz: Float,
        radius: Float,
        height: Float,
        segments: Int,
        colorRgb: Int
    ) {
        val r = ((colorRgb shr 16) and 0xFF) / 255f
        val g = ((colorRgb shr 8) and 0xFF) / 255f
        val b = (colorRgb and 0xFF) / 255f
        val y0 = baseY
        val y1 = baseY + height

        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cx + cos(a0) * radius
            val z0 = cz + sin(a0) * radius
            val x1 = cx + cos(a1) * radius
            val z1 = cz + sin(a1) * radius

            // Cara lateral (sentido antihorario visto desde afuera)
            addQuad(x1, y0, z1, x0, y0, z0, x0, y1, z0, x1, y1, z1, r, g, b)
            // Tapa superior
            addTriangle(cx, y1, cz, x1, y1, z1, x0, y1, z0, r, g, b)
        }
    }

    /**
     * Cono Low Poly (ideal para plantas decorativas y árboles estilizados).
     */
    fun addCone(
        cx: Float,
        baseY: Float,
        cz: Float,
        radius: Float,
        height: Float,
        segments: Int,
        colorRgb: Int
    ) {
        val r = ((colorRgb shr 16) and 0xFF) / 255f
        val g = ((colorRgb shr 8) and 0xFF) / 255f
        val b = (colorRgb and 0xFF) / 255f
        val topY = baseY + height

        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cx + cos(a0) * radius
            val z0 = cz + sin(a0) * radius
            val x1 = cx + cos(a1) * radius
            val z1 = cz + sin(a1) * radius

            addTriangle(x1, baseY, z1, x0, baseY, z0, cx, topY, cz, r, g, b)
            addTriangle(cx, baseY, cz, x0, baseY, z0, x1, baseY, z1, r, g, b)
        }
    }

    /**
     * Octaedro / diamante Low Poly flotante para los indicadores de estación.
     */
    fun addOctahedron(
        cx: Float,
        cy: Float,
        cz: Float,
        radius: Float,
        heightHalf: Float,
        colorRgb: Int
    ) {
        val r = ((colorRgb shr 16) and 0xFF) / 255f
        val g = ((colorRgb shr 8) and 0xFF) / 255f
        val b = (colorRgb and 0xFF) / 255f

        val pts = arrayOf(
            floatArrayOf(cx + radius, cy, cz),
            floatArrayOf(cx, cy, cz + radius),
            floatArrayOf(cx - radius, cy, cz),
            floatArrayOf(cx, cy, cz - radius)
        )
        for (i in 0 until 4) {
            val p0 = pts[i]
            val p1 = pts[(i + 1) % 4]
            // Mitad superior
            addTriangle(p0[0], p0[1], p0[2], p1[0], p1[1], p1[2], cx, cy + heightHalf, cz, r, g, b)
            // Mitad inferior
            addTriangle(p1[0], p1[1], p1[2], p0[0], p0[1], p0[2], cx, cy - heightHalf, cz, r, g, b)
        }
    }

    fun build(): LowPolyMesh {
        val array = floats.toFloatArray()
        val buffer = ByteBuffer
            .allocateDirect(array.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        buffer.put(array)
        buffer.position(0)
        return LowPolyMesh(buffer, array.size / STRIDE_FLOATS)
    }

    companion object {
        const val STRIDE_FLOATS = 9
        const val STRIDE_BYTES = STRIDE_FLOATS * 4
    }
}

class LowPolyMesh(
    private val vertexBuffer: FloatBuffer,
    val vertexCount: Int
) {
    fun draw(
        posHandle: Int,
        normalHandle: Int,
        colorHandle: Int
    ) {
        vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, LowPolyMeshBuilder.STRIDE_BYTES, vertexBuffer)

        vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(normalHandle)
        GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, LowPolyMeshBuilder.STRIDE_BYTES, vertexBuffer)

        vertexBuffer.position(6)
        GLES20.glEnableVertexAttribArray(colorHandle)
        GLES20.glVertexAttribPointer(colorHandle, 3, GLES20.GL_FLOAT, false, LowPolyMeshBuilder.STRIDE_BYTES, vertexBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }
}
