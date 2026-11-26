package com.example.engine3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.MissionRepository
import com.example.model.ExploreHudState
import com.example.model.GameProgress
import com.example.model.StationHudMarker
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

class OfficeGLRenderer(
    private val onHudUpdate: (ExploreHudState) -> Unit,
    private val onFootstep: (Boolean) -> Unit,
    private val onDoorOpen: () -> Unit = {}
) : GLSurfaceView.Renderer {

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val identityModel = FloatArray(16).apply { Matrix.setIdentityM(this, 0) }
    private val tempModel = FloatArray(16)
    private val tempMvp = FloatArray(16)

    private var programId = 0
    private var uMvpHandle = 0
    private var uModelHandle = 0
    private var uTintHandle = 0
    private var uLightDirHandle = 0
    private var aPosHandle = 0
    private var aNormalHandle = 0
    private var aColorHandle = 0

    private lateinit var world: BuiltOfficeWorld
    private lateinit var playerMesh: PlayerCharacter3D

    // Estado físico del jugador (inicia cerca de recepción viendo hacia la oficina)
    private var playerX = 0f
    private var playerY = 0f
    private var playerZ = 7.2f
    private var playerVy = 0f
    private var playerYawDeg = 180f // Mirando hacia -Z (hacia el interior de la oficina)
    private var walkPhase = 0f
    private var isGrounded = true

    // Cámara en tercera persona (órbita detrás del jugador)
    private var camYawDeg = 180f
    private var camPitchDeg = 22f
    private var camPosX = 0f
    private var camPosY = 3.2f
    private var camPosZ = 11.5f

    // Entradas táctiles volátiles desde hilo UI
    @Volatile var joyX = 0f
    @Volatile var joyY = 0f
    @Volatile var isPaused = false
    @Volatile private var jumpQueued = false
    @Volatile private var pendingTargetTeleport: Pair<Float, Float>? = null

    @Volatile private var progressSnapshot = GameProgress()

    private var lastFrameNs = System.nanoTime()
    private var elapsedSec = 0f
    private var hudPublishAccum = 0f

    fun updateProgress(progress: GameProgress) {
        progressSnapshot = progress
    }

    fun requestJump(): Boolean {
        if (isGrounded && !isPaused) {
            jumpQueued = true
            return true
        }
        return false
    }

    fun rotateCamera(deltaYawDeg: Float, deltaPitchDeg: Float) {
        camYawDeg = (camYawDeg + deltaYawDeg) % 360f
        camPitchDeg = (camPitchDeg + deltaPitchDeg).coerceIn(10f, 52f)
    }

    /**
     * Orienta y acerca suavemente al jugador frente a la estación seleccionada desde el mapa.
     */
    fun focusOnMissionStation(missionId: Int) {
        val m = MissionRepository.getMissionById(missionId) ?: return
        // Posicionar a 2.2m hacia el centro desde la estación
        val dirX = -m.worldX
        val dirZ = -m.worldZ
        val len = hypot(dirX, dirZ).coerceAtLeast(0.01f)
        val spawnX = m.worldX + (dirX / len) * 2.25f
        val spawnZ = m.worldZ + (dirZ / len) * 2.25f
        pendingTargetTeleport = spawnX to spawnZ
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Cielo azul tecnológico limpio visible por las ventanas
        GLES20.glClearColor(0.06f, 0.11f, 0.24f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        programId = createShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        uMvpHandle = GLES20.glGetUniformLocation(programId, "uMVPMatrix")
        uModelHandle = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uTintHandle = GLES20.glGetUniformLocation(programId, "uTintColor")
        uLightDirHandle = GLES20.glGetUniformLocation(programId, "uLightDir")
        aPosHandle = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalHandle = GLES20.glGetAttribLocation(programId, "aNormal")
        aColorHandle = GLES20.glGetAttribLocation(programId, "aColor")

        world = OfficeSceneBuilder.build()
        playerMesh = PlayerCharacter3D()
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 52f, ratio, 0.2f, 80f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs

        if (!isPaused) {
            elapsedSec += dt
            stepPhysics(dt)
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(programId)

        // Luz direccional cálida-tecnológica desde arriba-frente
        GLES20.glUniform3f(uLightDirHandle, 0.45f, 0.82f, 0.35f)

        // Calcular matriz View de tercera persona
        val camDist = 5.4f
        val yawRad = Math3D.degToRad(camYawDeg)
        val pitchRad = Math3D.degToRad(camPitchDeg)
        val horizDist = camDist * kotlin.math.cos(pitchRad)
        val desiredCamX = (playerX - kotlin.math.sin(yawRad) * horizDist).coerceIn(-12.6f, 12.6f)
        val desiredCamZ = (playerZ - kotlin.math.cos(yawRad) * horizDist).coerceIn(-8.6f, 8.6f)
        val desiredCamY = (playerY + 1.4f + camDist * kotlin.math.sin(pitchRad)).coerceIn(1.3f, 7.5f)

        val smoothT = (dt * 10f).coerceIn(0f, 1f)
        camPosX = Math3D.lerp(camPosX, desiredCamX, smoothT)
        camPosY = Math3D.lerp(camPosY, desiredCamY, smoothT)
        camPosZ = Math3D.lerp(camPosZ, desiredCamZ, smoothT)

        Matrix.setLookAtM(
            viewMatrix, 0,
            camPosX, camPosY, camPosZ,
            playerX, playerY + 1.15f, playerZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // 1. Dibujar oficina estática
        GLES20.glUniform4f(uTintHandle, 1f, 1f, 1f, 1f)
        GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, vpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelHandle, 1, false, identityModel, 0)
        world.staticWorldMesh.draw(aPosHandle, aNormalHandle, aColorHandle)

        // 2. Dibujar cristales animados sobre las 5 estaciones
        val progress = progressSnapshot
        val markers = ArrayList<StationHudMarker>(5)
        var nearestId: Int? = null
        var nearestDist = Float.MAX_VALUE

        for (mission in MissionRepository.missions) {
            val isCompleted = progress.completedMissions.contains(mission.id)
            val isUnlocked = mission.id <= progress.unlockedMission

            val bob = sin((elapsedSec * 2.6f + mission.id).toDouble()).toFloat() * 0.16f
            val spin = (elapsedSec * 65f + mission.id * 40f) % 360f
            val crystalY = 2.75f + bob

            Matrix.setIdentityM(tempModel, 0)
            Matrix.translateM(tempModel, 0, mission.worldX, crystalY, mission.worldZ)
            Matrix.rotateM(tempModel, 0, spin, 0f, 1f, 0f)
            Matrix.multiplyMM(tempMvp, 0, vpMatrix, 0, tempModel, 0)

            // Color dinámico según estado de desbloqueo
            when {
                isCompleted -> GLES20.glUniform4f(uTintHandle, 0.15f, 0.92f, 0.55f, 1f) // Verde esmeralda
                isUnlocked -> {
                    val pulse = 0.85f + 0.15f * sin((elapsedSec * 4.5f).toDouble()).toFloat()
                    val r = (((mission.accentColorHex shr 16) and 0xFF) / 255f) * pulse
                    val g = (((mission.accentColorHex shr 8) and 0xFF) / 255f) * pulse
                    val b = ((mission.accentColorHex and 0xFF) / 255f) * pulse
                    GLES20.glUniform4f(uTintHandle, r, g, b, 1f)
                }
                else -> GLES20.glUniform4f(uTintHandle, 0.45f, 0.50f, 0.60f, 1f) // Gris bloqueado
            }

            GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, tempMvp, 0)
            GLES20.glUniformMatrix4fv(uModelHandle, 1, false, tempModel, 0)
            world.crystalMesh.draw(aPosHandle, aNormalHandle, aColorHandle)

            val dist = Math3D.dist2D(playerX, playerZ, mission.worldX, mission.worldZ)
            if (dist < nearestDist) {
                nearestDist = dist
                if (dist <= 3.0f) {
                    nearestId = mission.id
                }
            }

            val (sx, sy, vis) = Math3D.projectWorldToScreen(
                mission.worldX,
                3.45f + bob,
                mission.worldZ,
                vpMatrix
            )
            markers.add(
                StationHudMarker(
                    missionId = mission.id,
                    label = mission.shortTitle,
                    screenXNorm = sx,
                    screenYNorm = sy,
                    isVisible = vis && dist < 17f,
                    distance = dist
                )
            )
        }

        // 3. Dibujar personaje 3D articulado
        GLES20.glUniform4f(uTintHandle, 1f, 1f, 1f, 1f)
        val inputMag = hypot(joyX, joyY).coerceIn(0f, 1f)
        playerMesh.draw(
            vpMatrix = vpMatrix,
            posX = playerX,
            posY = playerY,
            posZ = playerZ,
            yawDeg = playerYawDeg,
            walkPhase = walkPhase,
            speedRatio = inputMag,
            isAirborne = !isGrounded,
            mvpHandle = uMvpHandle,
            modelHandle = uModelHandle,
            posHandle = aPosHandle,
            normalHandle = aNormalHandle,
            colorHandle = aColorHandle
        ) { mesh, mvp, model ->
            GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, mvp, 0)
            GLES20.glUniformMatrix4fv(uModelHandle, 1, false, model, 0)
            mesh.draw(aPosHandle, aNormalHandle, aColorHandle)
        }

        hudPublishAccum += dt
        if (hudPublishAccum >= 0.032f) { // ~30Hz actualización HUD para fluidez sin saturar Compose
            hudPublishAccum = 0f
            onHudUpdate(
                ExploreHudState(
                    markers = markers,
                    nearestMissionId = nearestId,
                    nearestDistance = nearestDist,
                    playerSpeed = inputMag,
                    isJumping = !isGrounded
                )
            )
        }
    }

    private fun stepPhysics(dt: Float) {
        pendingTargetTeleport?.let { (tx, tz) ->
            pendingTargetTeleport = null
            val resolved = Math3D.resolveCircleCollisions(tx, tz, 0.45f, world.colliders, world.roomHalfW, world.roomHalfD)
            playerX = resolved.first
            playerZ = resolved.second
            playerY = 0f
            playerVy = 0f
            isGrounded = true
            camYawDeg = Math3D.atan2Deg(-playerX, -playerZ)
            playerYawDeg = camYawDeg
        }

        val inputMag = hypot(joyX, joyY).coerceIn(0f, 1f)
        if (inputMag > 0.08f) {
            // Dirección relativa a la cámara (joyY positivo = hacia adelante de la cámara)
            val camForwardX = Math3D.sinDeg(camYawDeg)
            val camForwardZ = Math3D.cosDeg(camYawDeg)
            val camRightX = -camForwardZ
            val camRightZ = camForwardX

            val worldMoveX = camForwardX * joyY + camRightX * joyX
            val worldMoveZ = camForwardZ * joyY + camRightZ * joyX
            val moveLen = hypot(worldMoveX, worldMoveZ).coerceAtLeast(0.001f)
            val dirX = worldMoveX / moveLen
            val dirZ = worldMoveZ / moveLen

            // Caminar (<0.6) vs Correr (>=0.6)
            val maxSpeed = if (inputMag >= 0.65f) 5.6f else 3.2f
            val speed = maxSpeed * inputMag

            val nextX = playerX + dirX * speed * dt
            val nextZ = playerZ + dirZ * speed * dt
            val (resolvedX, resolvedZ) = Math3D.resolveCircleCollisions(
                nextX, nextZ, 0.42f, world.colliders, world.roomHalfW, world.roomHalfD
            )
            playerX = resolvedX
            playerZ = resolvedZ

            val targetYaw = Math3D.atan2Deg(dirX, dirZ)
            val diff = Math3D.normalizeAngleDiff(targetYaw, playerYawDeg)
            playerYawDeg = (playerYawDeg + diff * (dt * 12f).coerceIn(0f, 1f)) % 360f

            walkPhase += dt * (if (inputMag >= 0.65f) 13f else 8.5f)
            if (isGrounded) {
                onFootstep(inputMag >= 0.65f)
            }
            checkEntranceDoorZone()
        } else {
            walkPhase = 0f
        }

        // Salto y gravedad
        if (jumpQueued && isGrounded) {
            jumpQueued = false
            playerVy = 5.8f
            isGrounded = false
        }
        if (!isGrounded) {
            playerVy -= 15.5f * dt
            playerY += playerVy * dt
            if (playerY <= 0f) {
                playerY = 0f
                playerVy = 0f
                isGrounded = true
            }
        }
    }

    private var wasInsideDoorZone = false

    private fun checkEntranceDoorZone() {
        val insideDoor = playerZ >= 8.0f && abs(playerX) <= 2.1f
        if (insideDoor && !wasInsideDoorZone) {
            onDoorOpen()
        }
        wasInsideDoorZone = insideDoor
    }

    private fun createShaderProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSource)
        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
        }
    }

    private fun compileShader(type: Int, source: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
        }
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec3 aColor;
            varying vec3 vNormalWorld;
            varying vec3 vColor;
            void main() {
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vNormalWorld = normalize(mat3(uModelMatrix) * aNormal);
                vColor = aColor;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uLightDir;
            uniform vec4 uTintColor;
            varying vec3 vNormalWorld;
            varying vec3 vColor;
            void main() {
                vec3 n = normalize(vNormalWorld);
                float diff = max(dot(n, normalize(uLightDir)), 0.0);
                float hemi = 0.50 + 0.16 * n.y;
                vec3 litColor = vColor * uTintColor.rgb * (hemi + diff * 0.62);
                gl_FragColor = vec4(litColor, uTintColor.a);
            }
        """
    }
}
