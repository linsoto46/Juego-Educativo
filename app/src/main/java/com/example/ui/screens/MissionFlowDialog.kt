package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActiveStationSession
import com.example.model.MissionActivity
import com.example.model.StationFlowStep
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechCardDark
import com.example.ui.theme.TechNavy
import com.example.ui.theme.TechPurple
import com.example.ui.theme.TechSlateDark
import com.example.ui.theme.WarningGold

@Composable
fun MissionFlowDialog(
    session: ActiveStationSession,
    onStartActivity: () -> Unit,
    onCompleteActivity: (Int) -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onClose: (Boolean) -> Unit
) {
    val mission = session.mission
    val accent = Color(mission.accentColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TechNavy.copy(alpha = 0.84f))
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = TechSlateDark,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.94f)
                .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Cabecera común de la estación
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TechCardDark)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = mission.stationName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = mission.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StepBadge("1. Aprende", session.step == StationFlowStep.EXPLANATION, accent)
                        Spacer(Modifier.width(6.dp))
                        StepBadge("2. Practica", session.step == StationFlowStep.ACTIVITY, accent)
                        Spacer(Modifier.width(6.dp))
                        StepBadge("3. Reto", session.step == StationFlowStep.QUIZ || session.step == StationFlowStep.RESULT, accent)
                        Spacer(Modifier.width(12.dp))
                        IconButton(
                            onClick = { onClose(false) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_station_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar estación", tint = CrispWhite)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    when (session.step) {
                        StationFlowStep.EXPLANATION -> ExplanationStep(
                            missionTitle = mission.explanationTitle,
                            story = mission.storyIntro,
                            points = mission.explanationPoints,
                            accent = accent,
                            onBegin = onStartActivity
                        )
                        StationFlowStep.ACTIVITY -> ActivityStep(
                            activity = mission.activity,
                            accent = accent,
                            onCompleted = onCompleteActivity
                        )
                        StationFlowStep.QUIZ -> QuizStep(
                            session = session,
                            accent = accent,
                            onSelectAnswer = onSelectAnswer,
                            onAdvance = onAdvanceQuiz
                        )
                        StationFlowStep.RESULT -> ResultStep(
                            session = session,
                            accent = accent,
                            onFinish = { onClose(true) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepBadge(text: String, active: Boolean, accent: Color) {
    Surface(
        color = if (active) accent.copy(alpha = 0.25f) else CrispWhite.copy(alpha = 0.06f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(
            1.dp,
            if (active) accent else Color.Transparent,
            RoundedCornerShape(10.dp)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) CrispWhite else MutedText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ExplanationStep(
    missionTitle: String,
    story: String,
    points: List<String>,
    accent: Color,
    onBegin: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.25f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = story,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CrispWhite,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = missionTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = CrispWhite
            )

            points.forEachIndexed { idx, point ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TechNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CrispWhite.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.75f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = TechCardDark,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CrispWhite.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tu Desafío en esta Estación", style = MaterialTheme.typography.titleMedium, color = CyberCyan)
                    Spacer(Modifier.height(8.dp))
                    Text("1. Completa la actividad práctica.", style = MaterialTheme.typography.bodyMedium, color = CrispWhite)
                    Spacer(Modifier.height(4.dp))
                    Text("2. Responde 3 preguntas rápidas.", style = MaterialTheme.typography.bodyMedium, color = CrispWhite)
                    Spacer(Modifier.height(4.dp))
                    Text("3. Gana hasta 3 estrellas y tu insignia.", style = MaterialTheme.typography.bodyMedium, color = WarningGold)
                }
            }

            Button(
                onClick = onBegin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_activity_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("COMENZAR ACTIVIDAD", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ActivityStep(
    activity: MissionActivity,
    accent: Color,
    onCompleted: (Int) -> Unit
) {
    when (activity) {
        is MissionActivity.WebElementsSelector -> WebSelectorActivityUi(activity, accent, onCompleted)
        is MissionActivity.StoreCategorizer -> StoreCategorizerActivityUi(activity, accent, onCompleted)
        is MissionActivity.MobileInterfaceBuilder -> MobileBuilderActivityUi(activity, accent, onCompleted)
        is MissionActivity.DomainHostingMatcher -> PairMatcherActivityUi(activity.instruction, activity.pairs, accent, onCompleted)
        is MissionActivity.SoftwareCaseSolver -> PairMatcherActivityUi(activity.instruction, activity.cases, accent, onCompleted)
    }
}

@Composable
private fun WebSelectorActivityUi(
    activity: MissionActivity.WebElementsSelector,
    accent: Color,
    onCompleted: (Int) -> Unit
) {
    val selected = remember { mutableStateMapOf<String, Boolean>() }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Text(activity.instruction, style = MaterialTheme.typography.titleMedium, color = CrispWhite)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.3f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activity.options.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { opt ->
                            val isSelected = selected[opt.id] == true
                            Surface(
                                color = if (isSelected) TechBlue.copy(alpha = 0.28f) else TechCardDark,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.5.dp,
                                        if (isSelected) CyberCyan else CrispWhite.copy(alpha = 0.14f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        selected[opt.id] = !isSelected
                                        feedback = null
                                    }
                                    .testTag("activity_opt_${opt.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(opt.label, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                    Text(opt.description, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                }
                            }
                        }
                    }
                }
            }

            // Vista previa en vivo del wireframe web
            Surface(
                color = TechCardDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxHeight()
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Vista Previa Web", style = MaterialTheme.typography.labelLarge, color = accent)
                    val chosen = activity.options.filter { selected[it.id] == true }
                    if (chosen.isEmpty()) {
                        Text("Selecciona tarjetas a la izquierda para construir el sitio.", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                    } else {
                        chosen.forEach { item ->
                            Surface(
                                color = TechBlue.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✓ ${item.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        ActivityFooterBar(
            feedback = feedback,
            canVerify = selected.values.any { it },
            onVerify = {
                val chosenIds = selected.filterValues { it }.keys
                val requiredIds = activity.options.filter { it.isEssential }.map { it.id }.toSet()
                if (chosenIds == requiredIds) {
                    onCompleted(60)
                } else {
                    val hasBad = activity.options.any { !it.isEssential && chosenIds.contains(it.id) }
                    feedback = false to if (hasBad) {
                        "Quitaste confianza con elementos molestos (ventanas emergentes o música automática). ¡Desactívalos!"
                    } else {
                        "Faltan elementos indispensables. Asegúrate de incluir los 4 pilares esenciales."
                    }
                }
            }
        )
    }
}

@Composable
private fun StoreCategorizerActivityUi(
    activity: MissionActivity.StoreCategorizer,
    accent: Color,
    onCompleted: (Int) -> Unit
) {
    val assignments = remember { mutableStateMapOf<String, String>() }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Text(activity.instruction, style = MaterialTheme.typography.titleMedium, color = CrispWhite)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activity.items.forEach { item ->
                val currentCat = assignments[item.id]
                Surface(
                    color = TechCardDark,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.label, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                            Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            activity.categories.forEach { (catId, catName) ->
                                val active = currentCat == catId
                                Surface(
                                    color = if (active) accent else CrispWhite.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clickable {
                                            assignments[item.id] = catId
                                            feedback = null
                                        }
                                        .testTag("cat_${item.id}_$catId")
                                ) {
                                    Text(
                                        text = catName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CrispWhite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ActivityFooterBar(
            feedback = feedback,
            canVerify = assignments.size == activity.items.size,
            onVerify = {
                val allCorrect = activity.items.all { assignments[it.id] == it.categoryId }
                if (allCorrect) {
                    onCompleted(60)
                } else {
                    feedback = false to "Algunos productos están en una categoría equivocada. ¡Revisa cada artículo!"
                }
            }
        )
    }
}

@Composable
private fun MobileBuilderActivityUi(
    activity: MissionActivity.MobileInterfaceBuilder,
    accent: Color,
    onCompleted: (Int) -> Unit
) {
    // El usuario asigna orden 1, 2, 3 a los slots y marca 2 funciones nativas
    val slotOrders = remember { mutableStateMapOf<String, Int>() }
    val selectedFeatures = remember { mutableStateMapOf<String, Boolean>() }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Text(activity.instruction, style = MaterialTheme.typography.titleMedium, color = CrispWhite)

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Orden de Pantalla (1=Arriba, 2=Centro, 3=Abajo)", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
                activity.slots.forEach { slot ->
                    val chosenOrder = slotOrders[slot.id]
                    Surface(color = TechCardDark, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(slot.title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                                Text(slot.hint, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1, 2, 3).forEach { num ->
                                    Surface(
                                        color = if (chosenOrder == num) TechBlue else CrispWhite.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.clickable {
                                            slotOrders[slot.id] = num
                                            feedback = null
                                        }
                                    ) {
                                        Text(
                                            text = "$num",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CrispWhite,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Funciones del Teléfono para Entregas", style = MaterialTheme.typography.labelLarge, color = accent)
                activity.nativeFeatures.forEach { feat ->
                    val active = selectedFeatures[feat.id] == true
                    Surface(
                        color = if (active) TechPurple.copy(alpha = 0.28f) else TechCardDark,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (active) TechPurple else Color.Transparent, RoundedCornerShape(14.dp))
                            .clickable {
                                selectedFeatures[feat.id] = !active
                                feedback = null
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(feat.label, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                            Text(feat.description, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                        }
                    }
                }
            }
        }

        ActivityFooterBar(
            feedback = feedback,
            canVerify = slotOrders.size == activity.slots.size && selectedFeatures.values.any { it },
            onVerify = {
                val orderOk = activity.slots.all { slotOrders[it.id] == it.correctOrder }
                val chosenFeat = selectedFeatures.filterValues { it }.keys
                val requiredFeat = activity.nativeFeatures.filter { it.isEssential }.map { it.id }.toSet()
                if (orderOk && chosenFeat == requiredFeat) {
                    onCompleted(60)
                } else {
                    feedback = false to if (!orderOk) {
                        "Revisa el orden vertical: 1 Barra Superior, 2 Tarjetas Centrales, 3 Navegación Inferior."
                    } else {
                        "Elige solo GPS y Notificaciones Push; la linterna no ayuda a las entregas."
                    }
                }
            }
        )
    }
}

@Composable
private fun PairMatcherActivityUi(
    instruction: String,
    pairs: List<com.example.model.MatchPairItem>,
    accent: Color,
    onCompleted: (Int) -> Unit
) {
    val selections = remember { mutableStateMapOf<String, String>() }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Text(instruction, style = MaterialTheme.typography.titleMedium, color = CrispWhite)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pairs.forEach { pair ->
                val selectedRight = selections[pair.id]
                Surface(color = TechCardDark, shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(pair.leftText, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.rightOptions.forEach { (optId, optText) ->
                                val active = selectedRight == optId
                                Surface(
                                    color = if (active) accent.copy(alpha = 0.35f) else CrispWhite.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, if (active) accent else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable {
                                            selections[pair.id] = optId
                                            feedback = null
                                        }
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CrispWhite,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ActivityFooterBar(
            feedback = feedback,
            canVerify = selections.size == pairs.size,
            onVerify = {
                val allOk = pairs.all { selections[it.id] == it.correctRightId }
                if (allOk) {
                    onCompleted(60)
                } else {
                    feedback = false to "Hay una o más asociaciones incorrectas. Analiza cada caso y vuelve a intentar."
                }
            }
        )
    }
}

@Composable
private fun ActivityFooterBar(
    feedback: Pair<Boolean, String>?,
    canVerify: Boolean,
    onVerify: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (feedback != null) {
                Surface(
                    color = ErrorCoral.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, ErrorCoral, RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = feedback.second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Button(
            onClick = onVerify,
            enabled = canVerify,
            modifier = Modifier
                .height(48.dp)
                .testTag("verify_activity_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = TechNavy)
        ) {
            Text("COMPROBAR ACTIVIDAD", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun QuizStep(
    session: ActiveStationSession,
    accent: Color,
    onSelectAnswer: (Int) -> Unit,
    onAdvance: () -> Unit
) {
    val question = session.mission.questions[session.currentQuestionIndex]
    val totalQ = session.mission.questions.size

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pregunta ${session.currentQuestionIndex + 1} de $totalQ",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                LinearProgressIndicator(
                    progress = { (session.currentQuestionIndex + 1f) / totalQ },
                    modifier = Modifier
                        .width(180.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = CrispWhite.copy(alpha = 0.14f)
                )
            }

            Text(
                text = question.prompt,
                style = MaterialTheme.typography.headlineMedium,
                color = CrispWhite
            )

            // Siempre 3 opciones grandes y claras
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { idx, optionText ->
                    val isSelected = session.selectedAnswerIndex == idx
                    val isCorrect = idx == question.correctIndex
                    val bgColor = when {
                        !session.questionAnswered -> TechCardDark
                        isCorrect -> SuccessGreen.copy(alpha = 0.25f)
                        isSelected && !isCorrect -> ErrorCoral.copy(alpha = 0.25f)
                        else -> TechCardDark.copy(alpha = 0.6f)
                    }
                    val borderColor = when {
                        !session.questionAnswered -> CrispWhite.copy(alpha = 0.15f)
                        isCorrect -> SuccessGreen
                        isSelected && !isCorrect -> ErrorCoral
                        else -> Color.Transparent
                    }

                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                            .clickable(enabled = !session.questionAnswered) { onSelectAnswer(idx) }
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = listOf("A", "B", "C")[idx],
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                modifier = Modifier.width(28.dp)
                            )
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CrispWhite
                            )
                        }
                    }
                }
            }
        }

        if (session.questionAnswered) {
            val wasCorrect = session.selectedAnswerIndex == question.correctIndex
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (wasCorrect) SuccessGreen.copy(alpha = 0.18f) else ErrorCoral.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, if (wasCorrect) SuccessGreen else ErrorCoral, RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = if (wasCorrect) question.feedbackCorrect else question.feedbackIncorrect,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Button(
                    onClick = onAdvance,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("quiz_next_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
                ) {
                    Text(
                        text = if (session.currentQuestionIndex + 1 < totalQ) "SIGUIENTE" else "VER RESULTADO",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStep(
    session: ActiveStationSession,
    accent: Color,
    onFinish: () -> Unit
) {
    val mission = session.mission
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = "Misión completada",
            tint = SuccessGreen,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text("¡MISIÓN COMPLETADA!", style = MaterialTheme.typography.headlineLarge, color = CrispWhite)
        Text(mission.title, style = MaterialTheme.typography.titleMedium, color = accent)

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { idx ->
                Icon(
                    imageVector = if (idx < session.earnedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = null,
                    tint = WarningGold,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatChip(Icons.Rounded.EmojiEvents, "+${session.totalPointsEarned} pts", CyberCyan)
            StatChip(Icons.Rounded.CheckCircle, "${session.correctAnswersCount}/3 Aciertos", SuccessGreen)
            StatChip(Icons.Rounded.Verified, "Insignia: ${mission.badgeTitle}", WarningGold)
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onFinish,
            modifier = Modifier
                .height(52.dp)
                .testTag("finish_mission_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TechBlue, contentColor = CrispWhite)
        ) {
            Text(
                text = if (mission.id == 5) "VER RECONOCIMIENTO FINAL" else "CONTINUAR EN LA OFICINA 3D",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
