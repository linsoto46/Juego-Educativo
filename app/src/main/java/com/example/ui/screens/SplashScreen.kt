package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MutedText
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.86f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(550))
        scale.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
        delay(1100)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(TechNavy, Color(0xFF141E46), Color(0xFF281B59))
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_office_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.16f)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(24.dp)
        ) {
            Surface(
                color = TechBlue.copy(alpha = 0.18f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.border(1.5.dp, CyberCyan.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = "MiniCode Developers",
                        tint = CyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "MINICODE DEVELOPERS PRESENTA",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberCyan
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "MISIÓN DIGITAL 3D",
                style = MaterialTheme.typography.displayLarge,
                color = CrispWhite
            )
            Text(
                text = "Aprende y Emprende",
                style = MaterialTheme.typography.headlineMedium,
                color = TechPurple.copy(alpha = 0.95f),
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(22.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(220.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyberCyan,
                trackColor = CrispWhite.copy(alpha = 0.15f)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Cargando oficina tecnológica Low Poly...",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText
            )
        }
    }
}
