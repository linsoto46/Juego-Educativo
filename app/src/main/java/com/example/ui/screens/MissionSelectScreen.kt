package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MissionRepository
import com.example.model.GameProgress
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.WarningGold

@Composable
fun MissionSelectScreen(
    progress: GameProgress,
    onBack: () -> Unit,
    onGoToStation: (Int) -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF15224A), TechNavy)))
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("missions_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver al menú",
                        tint = CrispWhite
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "RUTA DE MISIONES EDUCATIVAS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = "Desbloquea cada estación completando el desafío anterior",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                }
            }

            StatChip(
                icon = Icons.Rounded.Star,
                label = "${progress.totalStars} / 15 Estrellas",
                tint = WarningGold
            )
        }

        Spacer(Modifier.height(14.dp))

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(MissionRepository.missions, key = { it.id }) { mission ->
                val isUnlocked = mission.id <= progress.unlockedMission
                val isCompleted = progress.completedMissions.contains(mission.id)
                val stars = progress.missionStars[mission.id] ?: 0
                val accent = Color(mission.accentColorHex)

                Surface(
                    color = TechCardDark,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .width(250.dp)
                        .fillMaxHeight()
                        .border(
                            width = 1.5.dp,
                            color = when {
                                isCompleted -> SuccessGreen.copy(alpha = 0.7f)
                                isUnlocked -> accent.copy(alpha = 0.7f)
                                else -> CrispWhite.copy(alpha = 0.1f)
                            },
                            shape = RoundedCornerShape(22.dp)
                        )
                        .testTag("mission_card_${mission.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = accent.copy(alpha = if (isUnlocked) 0.22f else 0.08f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "MISIÓN ${mission.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUnlocked) accent else MutedText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Icon(
                                    imageVector = when {
                                        isCompleted -> Icons.Rounded.CheckCircle
                                        !isUnlocked -> Icons.Rounded.Lock
                                        else -> Icons.Rounded.DirectionsWalk
                                    },
                                    contentDescription = if (isUnlocked) "Disponible" else "Bloqueada",
                                    tint = when {
                                        isCompleted -> SuccessGreen
                                        !isUnlocked -> MutedText
                                        else -> CyberCyan
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = mission.shortTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isUnlocked) CrispWhite else MutedText
                            )
                            Text(
                                text = mission.serviceCategory,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlocked) CyberCyan else MutedText.copy(alpha = 0.7f)
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = mission.storyIntro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispWhite.copy(alpha = if (isUnlocked) 0.85f else 0.45f),
                                maxLines = 4
                            )
                        }

                        Column {
                            // Estrellas obtenidas
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                repeat(3) { index ->
                                    Icon(
                                        imageVector = if (index < stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = if (index < stars) WarningGold else MutedText.copy(alpha = 0.5f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                if (isCompleted) {
                                    Text(
                                        text = mission.badgeTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            Button(
                                onClick = { onGoToStation(mission.id) },
                                enabled = isUnlocked,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("go_mission_${mission.id}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCompleted) SuccessGreen else TechBlue,
                                    contentColor = CrispWhite,
                                    disabledContainerColor = CrispWhite.copy(alpha = 0.08f),
                                    disabledContentColor = MutedText
                                )
                            ) {
                                Text(
                                    text = when {
                                        !isUnlocked -> "Bloqueada"
                                        isCompleted -> "Repetir en 3D"
                                        else -> "Ir a Estación 3D"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
