package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.GameProgress
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple
import kotlin.math.roundToInt

/**
 * Menú de configuración de sonido con activación y control deslizante de volumen
 * independiente para música y efectos de sonido.
 */
@Composable
fun AudioSettingsDialog(
    progress: GameProgress,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onTestSfx: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TechNavy.copy(alpha = 0.82f))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = TechCardDark,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .width(480.dp)
                .border(1.5.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONFIGURACIÓN DE SONIDO",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_audio_settings_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = CrispWhite)
                    }
                }

                // Sección Música
                Surface(
                    color = TechNavy.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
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
                                Text("Música de fondo", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                            }
                            Switch(
                                checked = progress.musicEnabled,
                                onCheckedChange = { onToggleMusic() },
                                modifier = Modifier.testTag("settings_music_switch")
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Volumen: ${(progress.musicVolume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText,
                                modifier = Modifier.width(105.dp)
                            )
                            Slider(
                                value = progress.musicVolume,
                                onValueChange = onMusicVolumeChange,
                                enabled = progress.musicEnabled,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_music_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = CyberCyan,
                                    activeTrackColor = TechBlue
                                )
                            )
                        }
                    }
                }

                // Sección Efectos de Sonido
                Surface(
                    color = TechNavy.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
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
                                Text("Efectos de sonido (SFX)", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                            }
                            Switch(
                                checked = progress.sfxEnabled,
                                onCheckedChange = { onToggleSfx() },
                                modifier = Modifier.testTag("settings_sfx_switch")
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Volumen: ${(progress.sfxVolume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText,
                                modifier = Modifier.width(105.dp)
                            )
                            Slider(
                                value = progress.sfxVolume,
                                onValueChange = onSfxVolumeChange,
                                enabled = progress.sfxEnabled,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_sfx_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = TechPurple,
                                    activeTrackColor = TechPurple
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onTestSfx,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("test_sfx_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan)
                    ) {
                        Text("Probar Efecto", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_audio_settings_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
                    ) {
                        Text("Listo", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
