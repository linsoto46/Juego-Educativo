package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.MissionRepository
import com.example.engine3d.OfficeGLRenderer
import com.example.engine3d.OfficeGLSurfaceView
import com.example.model.ActiveStationSession
import com.example.model.ExploreHudState
import com.example.model.GameProgress
import com.example.ui.components.VirtualJoystick
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple
import com.example.ui.theme.WarningGold
import kotlin.math.roundToInt

@Composable
fun ExplorationScreen(
    progress: GameProgress,
    hudState: ExploreHudState,
    activeSession: ActiveStationSession?,
    isPauseMenuOpen: Boolean,
    lockedStationHint: String?,
    pendingFocusMissionId: Int?,
    onConsumeFocusMission: () -> Int?,
    onUpdateHudState: (ExploreHudState) -> Unit,
    onFootstep: (Boolean) -> Unit,
    onDoorOpen: () -> Unit,
    onJumpSound: () -> Unit,
    onInteractPressed: () -> Unit,
    onDismissLockedHint: () -> Unit,
    onOpenPause: () -> Unit,
    onClosePause: () -> Unit,
    onOpenMissionSelect: () -> Unit,
    onOpenInstructions: () -> Unit,
    onBackToMenu: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onResetProgress: () -> Unit,
    onStartActivity: () -> Unit,
    onCompleteActivity: (Int) -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onCloseSession: (Boolean) -> Unit
) {
    val context = LocalContext.current

    BackHandler {
        when {
            activeSession != null -> onCloseSession(false)
            isPauseMenuOpen -> onClosePause()
            else -> onOpenPause()
        }
    }

    val renderer = remember {
        OfficeGLRenderer(
            onHudUpdate = onUpdateHudState,
            onFootstep = onFootstep,
            onDoorOpen = onDoorOpen
        )
    }
    val glView = remember { OfficeGLSurfaceView(context, renderer) }

    LaunchedEffect(progress) {
        renderer.updateProgress(progress)
    }

    LaunchedEffect(isPauseMenuOpen, activeSession) {
        renderer.isPaused = isPauseMenuOpen || activeSession != null
    }

    LaunchedEffect(pendingFocusMissionId) {
        val targetId = onConsumeFocusMission()
        if (targetId != null) {
            renderer.focusOnMissionStation(targetId)
        }
    }

    DisposableEffect(glView) {
        glView.onResume()
        onDispose {
            glView.onPause()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Escena 3D Low Poly en OpenGL ES 2.0
        AndroidView(
            factory = { glView },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Etiquetas 3D proyectadas sobre cada estación de MiniCode
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            if (activeSession == null && !isPauseMenuOpen) {
                hudState.markers.forEach { marker ->
                    if (marker.isVisible) {
                        val isCompleted = progress.completedMissions.contains(marker.missionId)
                        val isUnlocked = marker.missionId <= progress.unlockedMission
                        val isNear = hudState.nearestMissionId == marker.missionId
                        val px = (marker.screenXNorm * widthPx).roundToInt()
                        val py = (marker.screenYNorm * heightPx).roundToInt()

                        Surface(
                            color = when {
                                isNear && isUnlocked -> TechBlue.copy(alpha = 0.92f)
                                isCompleted -> SuccessGreen.copy(alpha = 0.85f)
                                isUnlocked -> TechNavy.copy(alpha = 0.82f)
                                else -> TechNavy.copy(alpha = 0.62f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .offset { IntOffset(px - 115, py - 32) }
                                .border(
                                    1.dp,
                                    if (isNear) CyberCyan else CrispWhite.copy(alpha = 0.25f),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCompleted -> Icons.Rounded.CheckCircle
                                        !isUnlocked -> Icons.Rounded.Lock
                                        else -> Icons.Rounded.TouchApp
                                    },
                                    contentDescription = null,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "${marker.missionId}. ${marker.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. HUD Superior de Exploración
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Barra de progreso y objetivo actual
                Surface(
                    color = TechNavy.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.border(1.dp, CyberCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Column {
                            val nextMission = MissionRepository.getMissionById(progress.unlockedMission)
                            Text(
                                text = if (progress.allMissionsCompleted) {
                                    "¡Oficina MiniCode completada!"
                                } else {
                                    "Objetivo: Estación ${progress.unlockedMission} · ${nextMission?.shortTitle.orEmpty()}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = CrispWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { progress.completedMissions.size / 5f },
                                    modifier = Modifier
                                        .width(140.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = SuccessGreen,
                                    trackColor = CrispWhite.copy(alpha = 0.16f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${progress.completedMissions.size}/5",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                        }

                        Spacer(Modifier.width(16.dp))

                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${progress.score}", style = MaterialTheme.typography.titleMedium, color = CrispWhite)

                        Spacer(Modifier.width(12.dp))

                        Icon(Icons.Rounded.Star, contentDescription = null, tint = WarningGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${progress.totalStars}/15", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                    }
                }

                // Botones de Mapa, Audio y Pausa
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenMissionSelect,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_map_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = TechNavy.copy(alpha = 0.84f),
                            contentColor = CyberCyan
                        )
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = "Mapa de misiones")
                    }

                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_music_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = TechNavy.copy(alpha = 0.84f),
                            contentColor = if (progress.musicEnabled) CyberCyan else MutedText
                        )
                    ) {
                        Icon(
                            imageVector = if (progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "Alternar música"
                        )
                    }

                    Button(
                        onClick = onOpenPause,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pause_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TechNavy.copy(alpha = 0.88f),
                            contentColor = CrispWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Pause, contentDescription = "Pausa")
                        Spacer(Modifier.width(6.dp))
                        Text("PAUSA", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Aviso si intenta abrir una estación bloqueada
            AnimatedVisibility(
                visible = lockedStationHint != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 66.dp)
            ) {
                Surface(
                    color = ErrorCoral.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(14.dp),
                    onClick = onDismissLockedHint
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = lockedStationHint.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispWhite
                        )
                    }
                }
            }

            // Controles táctiles inferiores (solo visibles durante exploración libre)
            if (activeSession == null && !isPauseMenuOpen) {
                // Izquierda: Joystick virtual
                Column(
                    modifier = Modifier.align(Alignment.BottomStart),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    VirtualJoystick(
                        onMove = { jx, jy ->
                            renderer.joyX = jx
                            renderer.joyY = jy
                        }
                    )
                    Text(
                        text = if (hudState.playerSpeed >= 0.65f) "CORRIENDO" else "MOVER",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite.copy(alpha = 0.78f)
                    )
                }

                // Derecha: Botón de Salto y Botón de Interacción contextual
                Row(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val nearestMission = hudState.nearestMissionId?.let { MissionRepository.getMissionById(it) }
                    val canInteract = nearestMission != null

                    Button(
                        onClick = onInteractPressed,
                        enabled = canInteract,
                        modifier = Modifier
                            .height(62.dp)
                            .testTag("interact_button"),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canInteract) TechPurple else TechNavy.copy(alpha = 0.55f),
                            contentColor = CrispWhite,
                            disabledContainerColor = TechNavy.copy(alpha = 0.45f),
                            disabledContentColor = MutedText
                        )
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("INTERACTUAR", style = MaterialTheme.typography.labelLarge)
                            if (nearestMission != null) {
                                Text(
                                    text = nearestMission.shortTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (renderer.requestJump()) {
                                onJumpSound()
                            }
                        },
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("jump_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TechBlue.copy(alpha = 0.90f),
                            contentColor = CrispWhite
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Saltar", modifier = Modifier.size(24.dp))
                            Text("SALTAR", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // 4. Panel de Pausa
        if (isPauseMenuOpen) {
            PauseOverlay(
                progress = progress,
                onResume = onClosePause,
                onOpenMissions = onOpenMissionSelect,
                onOpenInstructions = onOpenInstructions,
                onToggleMusic = onToggleMusic,
                onToggleSfx = onToggleSfx,
                onMusicVolumeChange = onMusicVolumeChange,
                onSfxVolumeChange = onSfxVolumeChange,
                onResetProgress = onResetProgress,
                onMainMenu = onBackToMenu
            )
        }

        // 5. Modal Interactivo de Estación (Explicación, Actividad, Preguntas, Resultados)
        if (activeSession != null) {
            MissionFlowDialog(
                session = activeSession,
                onStartActivity = onStartActivity,
                onCompleteActivity = onCompleteActivity,
                onSelectAnswer = onSelectAnswer,
                onAdvanceQuiz = onAdvanceQuiz,
                onClose = onCloseSession
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    progress: GameProgress,
    onResume: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenInstructions: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onResetProgress: () -> Unit,
    onMainMenu: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TechNavy.copy(alpha = 0.80f))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = TechCardDark,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .width(480.dp)
                .border(1.5.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "JUEGO EN PAUSA · SONIDO",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispWhite
                )

                // Controles de audio reales con deslizadores de volumen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = null,
                            tint = CyberCyan
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Música (${(progress.musicVolume * 100).roundToInt()}%)", style = MaterialTheme.typography.bodyLarge, color = CrispWhite)
                    }
                    Switch(checked = progress.musicEnabled, onCheckedChange = { onToggleMusic() })
                }
                Slider(
                    value = progress.musicVolume,
                    onValueChange = onMusicVolumeChange,
                    enabled = progress.musicEnabled,
                    colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = TechBlue)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (progress.sfxEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = TechPurple
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Efectos (${(progress.sfxVolume * 100).roundToInt()}%)", style = MaterialTheme.typography.bodyLarge, color = CrispWhite)
                    }
                    Switch(checked = progress.sfxEnabled, onCheckedChange = { onToggleSfx() })
                }
                Slider(
                    value = progress.sfxVolume,
                    onValueChange = onSfxVolumeChange,
                    enabled = progress.sfxEnabled,
                    colors = SliderDefaults.colors(thumbColor = TechPurple, activeTrackColor = TechPurple)
                )

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_resume_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("CONTINUAR EXPLORANDO", style = MaterialTheme.typography.labelLarge)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenMissions,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Misiones")
                    }
                    OutlinedButton(
                        onClick = onOpenInstructions,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                    ) {
                        Text("Controles")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onMainMenu,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Menú")
                    }

                    OutlinedButton(
                        onClick = {
                            if (confirmReset) onResetProgress() else confirmReset = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (confirmReset) ErrorCoral else MutedText
                        )
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (confirmReset) "¿Confirmar?" else "Reiniciar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
