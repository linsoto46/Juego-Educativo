package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.model.GameProgress
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple
import com.example.ui.theme.WarningGold

@Composable
fun FinalRecognitionScreen(
    progress: GameProgress,
    onContinueExploring: () -> Unit,
    onMainMenu: () -> Unit
) {
    BackHandler { onMainMenu() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(TechNavy, Color(0xFF1B194B), Color(0xFF132A5E)))
            )
            .safeDrawingPadding()
            .padding(horizontal = 28.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Trofeo Low-Poly generado
            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight(0.88f)
                    .clip(RoundedCornerShape(26.dp))
                    .border(2.dp, WarningGold.copy(alpha = 0.65f), RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_trophy_badge),
                    contentDescription = "Trofeo de Experto Digital",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Certificado y colección de insignias
            Column(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = WarningGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, WarningGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "RECONOCIMIENTO OFICIAL · MINICODE DEVELOPERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "¡ERES UN EXPERTO DIGITAL!",
                    style = MaterialTheme.typography.displayLarge,
                    color = CrispWhite
                )
                Text(
                    text = "Completaste las 5 misiones educativas de tecnología y emprendimiento.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CyberCyan
                )

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatChip(Icons.Rounded.EmojiEvents, "${progress.score} Puntos Totales", CyberCyan)
                    StatChip(Icons.Rounded.Star, "${progress.totalStars} / 15 Estrellas", WarningGold)
                }

                Spacer(Modifier.height(12.dp))

                // Insignias desbloqueadas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MissionRepository.missions.forEach { mission ->
                        val earned = progress.earnedBadges.contains(mission.badgeId)
                        Surface(
                            color = TechCardDark,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    if (earned) SuccessGreen.copy(alpha = 0.6f) else CrispWhite.copy(alpha = 0.1f),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = mission.badgeTitle,
                                    tint = if (earned) SuccessGreen else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = mission.badgeTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onContinueExploring,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("final_explore_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
                    ) {
                        Icon(Icons.Rounded.Explore, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Seguir Explorando 3D", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onMainMenu,
                        modifier = Modifier
                            .weight(0.8f)
                            .height(50.dp)
                            .testTag("final_menu_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Menú Principal", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
