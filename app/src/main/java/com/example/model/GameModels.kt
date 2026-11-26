package com.example.model

/**
 * Pantallas principales de Misión Digital 3D: Aprende y Emprende.
 */
sealed interface AppScreen {
    data object Splash : AppScreen
    data object MainMenu : AppScreen
    data object MissionSelect : AppScreen
    data object Instructions : AppScreen
    data object Explore3D : AppScreen
    data object FinalRecognition : AppScreen
}

/**
 * Pasos dentro del modal interactivo al visitar una estación 3D.
 */
enum class StationFlowStep {
    EXPLANATION,
    ACTIVITY,
    QUIZ,
    RESULT
}

/**
 * Elemento seleccionable o emparejable para las actividades prácticas.
 */
data class ActivityOption(
    val id: String,
    val label: String,
    val description: String,
    val isEssential: Boolean = true,
    val categoryId: String? = null
)

data class MatchPairItem(
    val id: String,
    val leftText: String,
    val correctRightId: String,
    val rightOptions: List<Pair<String, String>>
)

data class LayoutSlotItem(
    val id: String,
    val title: String,
    val hint: String,
    val correctOrder: Int
)

/**
 * Definición polimórfica de la actividad interactiva única de cada misión.
 */
sealed interface MissionActivity {
    val instruction: String

    /** Misión 1: Seleccionar elementos esenciales de una página web profesional */
    data class WebElementsSelector(
        override val instruction: String,
        val options: List<ActivityOption>
    ) : MissionActivity

    /** Misión 2: Organizar productos de tienda virtual en sus categorías correctas */
    data class StoreCategorizer(
        override val instruction: String,
        val categories: List<Pair<String, String>>,
        val items: List<ActivityOption>
    ) : MissionActivity

    /** Misión 3: Ordenar las 3 zonas clave de una interfaz móvil y elegir funciones nativas */
    data class MobileInterfaceBuilder(
        override val instruction: String,
        val slots: List<LayoutSlotItem>,
        val nativeFeatures: List<ActivityOption>
    ) : MissionActivity

    /** Misión 4: Relacionar dominios web y servicios de hosting con su uso correcto */
    data class DomainHostingMatcher(
        override val instruction: String,
        val pairs: List<MatchPairItem>
    ) : MissionActivity

    /** Misión 5: Analizar casos empresariales y elegir la solución de software adecuada */
    data class SoftwareCaseSolver(
        override val instruction: String,
        val cases: List<MatchPairItem>
    ) : MissionActivity
}

/**
 * Pregunta reutilizable con exactamente 3 opciones y retroalimentación inmediata.
 */
data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>, // Siempre 3 opciones
    val correctIndex: Int,
    val feedbackCorrect: String,
    val feedbackIncorrect: String
)

/**
 * Definición completa de una de las 5 estaciones educativas.
 */
data class MissionDefinition(
    val id: Int,
    val title: String,
    val shortTitle: String,
    val stationName: String,
    val serviceCategory: String,
    val accentColorHex: Long,
    val worldX: Float,
    val worldZ: Float,
    val storyIntro: String,
    val explanationTitle: String,
    val explanationPoints: List<String>,
    val badgeId: String,
    val badgeTitle: String,
    val badgeSubtitle: String,
    val activity: MissionActivity,
    val questions: List<QuizQuestion>
)

/**
 * Progreso persistente guardado localmente de forma automática.
 */
data class GameProgress(
    val score: Int = 0,
    val unlockedMission: Int = 1,
    val completedMissions: Set<Int> = emptySet(),
    val missionStars: Map<Int, Int> = emptyMap(),
    val earnedBadges: Set<String> = emptySet(),
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.75f,
    val sfxVolume: Float = 0.85f,
    val hasSeenInstructions: Boolean = false
) {
    val totalStars: Int get() = missionStars.values.sum()
    val allMissionsCompleted: Boolean get() = completedMissions.size >= 5
}

/**
 * Proyección 2D en pantalla de cada estación 3D para etiquetas flotantes en el HUD.
 */
data class StationHudMarker(
    val missionId: Int,
    val label: String,
    val screenXNorm: Float, // 0..1
    val screenYNorm: Float, // 0..1
    val isVisible: Boolean,
    val distance: Float
)

/**
 * Estado en tiempo real de la escena 3D compartido con la interfaz Compose.
 */
data class ExploreHudState(
    val markers: List<StationHudMarker> = emptyList(),
    val nearestMissionId: Int? = null,
    val nearestDistance: Float = Float.MAX_VALUE,
    val playerSpeed: Float = 0f,
    val isJumping: Boolean = false
)

/**
 * Estado de la sesión activa al interactuar con una estación.
 */
data class ActiveStationSession(
    val mission: MissionDefinition,
    val step: StationFlowStep = StationFlowStep.EXPLANATION,
    val activityCompleted: Boolean = false,
    val activityScore: Int = 0,
    val currentQuestionIndex: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val questionAnswered: Boolean = false,
    val correctAnswersCount: Int = 0,
    val earnedStars: Int = 0,
    val totalPointsEarned: Int = 0
)
