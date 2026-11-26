package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameProgress
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple
import com.example.ui.theme.WarningGold

@Composable
fun MainMenuScreen(
    progress: GameProgress,
    onPlay: () -> Unit,
    onSelectMission: () -> Unit,
    onInstructions: () -> Unit,
    onFinalRecognition: () -> Unit,
    onOpenAudioSettings: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1A2956), TechNavy),
                    radius = 1200f
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Columna Izquierda: Marca, resumen y botones principales
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = TechPurple.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, TechPurple.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Business,
                            contentDescription = "Empresa MiniCode Developers",
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "MiniCode Developers · Videojuego Educativo 3D",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "MISIÓN DIGITAL 3D",
                    style = MaterialTheme.typography.displayLarge,
                    color = CrispWhite
                )
                Text(
                    text = "Aprende tecnología y emprende desde la oficina",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberCyan
                )

                Spacer(Modifier.height(14.dp))

                // Barra compacta de estadísticas locales
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatChip(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "${progress.score} pts",
                        tint = CyberCyan
                    )
                    StatChip(
                        icon = Icons.Rounded.Star,
                        label = "${progress.totalStars}/15",
                        tint = WarningGold
                    )
                    StatChip(
                        icon = Icons.Rounded.Map,
                        label = "${progress.completedMissions.size}/5 Misiones",
                        tint = SuccessGreen
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Botón JUGAR principal grande
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TechBlue,
                        contentColor = CrispWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (progress.completedMissions.isEmpty()) "JUGAR" else "CONTINUAR AVENTURA 3D",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSelectMission,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("missions_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Misiones", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onInstructions,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("instructions_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Controles", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (progress.allMissionsCompleted) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onFinalRecognition,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("diploma_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TechPurple,
                            contentColor = CrispWhite
                        )
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = WarningGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Ver Diploma: Experto Digital", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Columna Derecha: Arte 3D de la oficina + botones rápidos de audio
            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, CrispWhite.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_office_hero),
                    contentDescription = "Oficina Tecnológica 3D de MiniCode Developers",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, TechNavy.copy(alpha = 0.88f))
                            )
                        )
                )

                // Controles rápidos de música y efectos en la esquina superior derecha
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("menu_music_toggle"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = TechNavy.copy(alpha = 0.78f),
                            contentColor = if (progress.musicEnabled) CyberCyan else MutedText
                        )
                    ) {
                        Icon(
                            imageVector = if (progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = if (progress.musicEnabled) "Desactivar música" else "Activar música"
                        )
                    }

                    IconButton(
                        onClick = onToggleSfx,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("menu_sfx_toggle"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = TechNavy.copy(alpha = 0.78f),
                            contentColor = if (progress.sfxEnabled) CyberCyan else MutedText
                        )
                    ) {
                        Icon(
                            imageVector = if (progress.sfxEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (progress.sfxEnabled) "Desactivar efectos" else "Activar efectos"
                        )
                    }

                    IconButton(
                        onClick = onOpenAudioSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("menu_audio_settings_button"),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = TechNavy.copy(alpha = 0.78f),
                            contentColor = CrispWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Configuración de sonido"
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Explora en 3D · 5 Estaciones",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite
                    )
                    Text(
                        text = "Páginas Web · Tiendas Virtuales · Apps Móviles · Hosting · Software a Medida",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color
) {
    Surface(
        color = TechCardDark,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = CrispWhite)
        }
    }
}
