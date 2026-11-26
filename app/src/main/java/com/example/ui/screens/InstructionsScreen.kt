package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple

@Composable
fun InstructionsScreen(
    onBack: () -> Unit,
    onStartGame: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF15224A), TechNavy)))
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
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
                        .testTag("instructions_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = CrispWhite
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "CÓMO JUGAR EN MINICODE DEVELOPERS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = "Explora la oficina 3D, completa las 5 estaciones y gana tu reconocimiento",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                }
            }

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("instructions_play_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("ENTRAR A LA OFICINA 3D", style = MaterialTheme.typography.labelLarge)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InstructionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Gamepad,
                accent = CyberCyan,
                title = "1. Joystick Izquierdo",
                description = "Desliza suavemente para caminar por la oficina. Lleva el stick hasta el borde para correr más rápido."
            )
            InstructionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PanToolAlt,
                accent = TechPurple,
                title = "2. Cámara Táctil",
                description = "Desliza el dedo sobre la pantalla 3D (lado derecho) para girar y mirar alrededor en tercera persona."
            )
            InstructionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.ArrowUpward,
                accent = TechBlue,
                title = "3. Botón Saltar",
                description = "Usa SALTAR para dar saltos ágiles mientras recorres la recepción y la sala de trabajo."
            )
            InstructionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.TouchApp,
                accent = SuccessGreen,
                title = "4. Botón Interactuar",
                description = "Acércate al cristal luminoso de cada estación y pulsa INTERACTUAR para aprender, practicar y ganar estrellas."
            )
        }
    }
}

@Composable
private fun InstructionCard(
    modifier: Modifier,
    icon: ImageVector,
    accent: Color,
    title: String,
    description: String
) {
    Surface(
        color = TechCardDark,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxSize()
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.18f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.padding(11.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = CrispWhite
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = CrispWhite.copy(alpha = 0.82f)
            )
        }
    }
}
