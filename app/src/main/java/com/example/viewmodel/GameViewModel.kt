package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicTrack
import com.example.audio.SoundEngine
import com.example.data.MissionRepository
import com.example.data.ProgressRepository
import com.example.model.ActiveStationSession
import com.example.model.AppScreen
import com.example.model.ExploreHudState
import com.example.model.GameProgress
import com.example.model.StationFlowStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val progressRepo = ProgressRepository(application)
    val soundEngine = SoundEngine()

    val progress: StateFlow<GameProgress> = progressRepo.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameProgress()
        )

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveStationSession?>(null)
    val activeSession: StateFlow<ActiveStationSession?> = _activeSession.asStateFlow()

    private val _isPauseMenuOpen = MutableStateFlow(false)
    val isPauseMenuOpen: StateFlow<Boolean> = _isPauseMenuOpen.asStateFlow()

    private val _hudState = MutableStateFlow(ExploreHudState())
    val hudState: StateFlow<ExploreHudState> = _hudState.asStateFlow()

    private val _lockedStationHint = MutableStateFlow<String?>(null)
    val lockedStationHint: StateFlow<String?> = _lockedStationHint.asStateFlow()

    private val _pendingFocusMissionId = MutableStateFlow<Int?>(null)
    val pendingFocusMissionId: StateFlow<Int?> = _pendingFocusMissionId.asStateFlow()

    private val _isAudioSettingsOpen = MutableStateFlow(false)
    val isAudioSettingsOpen: StateFlow<Boolean> = _isAudioSettingsOpen.asStateFlow()

    init {
        viewModelScope.launch {
            progress.collect { p ->
                soundEngine.setAudioPreferences(p.musicEnabled, p.sfxEnabled, p.musicVolume, p.sfxVolume)
            }
        }
    }

    fun onSplashFinished() {
        soundEngine.playMusic(MusicTrack.MENU)
        _currentScreen.value = AppScreen.MainMenu
    }

    fun navigateTo(screen: AppScreen, focusMissionId: Int? = null) {
        soundEngine.playUiClick()
        _isPauseMenuOpen.value = false
        _isAudioSettingsOpen.value = false
        _lockedStationHint.value = null
        if (focusMissionId != null) {
            _pendingFocusMissionId.value = focusMissionId
        }
        when (screen) {
            AppScreen.MainMenu, AppScreen.MissionSelect, AppScreen.Instructions ->
                soundEngine.playMusic(MusicTrack.MENU)
            AppScreen.Explore3D ->
                soundEngine.playMusic(if (_activeSession.value != null) MusicTrack.MISSION_ACTIVE else MusicTrack.OFFICE_EXPLORE)
            AppScreen.FinalRecognition -> {
                soundEngine.playGameVictorySfx()
                soundEngine.playMusic(MusicTrack.VICTORY)
            }
            AppScreen.Splash -> Unit
        }
        _currentScreen.value = screen
    }

    fun consumePendingFocusMission(): Int? {
        val id = _pendingFocusMissionId.value
        _pendingFocusMissionId.value = null
        return id
    }

    fun onPlayClicked() {
        soundEngine.playUiClick()
        soundEngine.playDoorOpen()
        if (!progress.value.hasSeenInstructions) {
            viewModelScope.launch { progressRepo.markInstructionsSeen() }
        }
        soundEngine.playMusic(MusicTrack.OFFICE_EXPLORE)
        _currentScreen.value = AppScreen.Explore3D
    }

    fun openPauseMenu() {
        soundEngine.playUiClick()
        _isPauseMenuOpen.value = true
    }

    fun closePauseMenu() {
        soundEngine.playUiClick()
        _isPauseMenuOpen.value = false
    }

    fun updateHudState(state: ExploreHudState) {
        _hudState.value = state
    }

    fun onInteractPressed() {
        val nearestId = _hudState.value.nearestMissionId ?: return
        val mission = MissionRepository.getMissionById(nearestId) ?: return
        val currentProgress = progress.value

        if (mission.id > currentProgress.unlockedMission) {
            soundEngine.playIncorrect()
            _lockedStationHint.value =
                "Completa primero la Misión ${currentProgress.unlockedMission} para desbloquear ${mission.shortTitle}."
            return
        }

        soundEngine.playInteract()
        soundEngine.playMusic(MusicTrack.MISSION_ACTIVE)
        _lockedStationHint.value = null
        _activeSession.value = ActiveStationSession(mission = mission)
    }

    fun dismissLockedHint() {
        _lockedStationHint.value = null
    }

    fun startMissionActivity() {
        soundEngine.playMissionStart()
        _activeSession.value = _activeSession.value?.copy(step = StationFlowStep.ACTIVITY)
    }

    fun completeMissionActivity(activityPoints: Int) {
        soundEngine.playCorrect()
        _activeSession.value = _activeSession.value?.copy(
            activityCompleted = true,
            activityScore = activityPoints,
            step = StationFlowStep.QUIZ,
            currentQuestionIndex = 0,
            selectedAnswerIndex = null,
            questionAnswered = false
        )
    }

    fun selectQuizAnswer(optionIndex: Int) {
        val session = _activeSession.value ?: return
        if (session.questionAnswered) return
        val question = session.mission.questions[session.currentQuestionIndex]
        val isCorrect = optionIndex == question.correctIndex
        if (isCorrect) soundEngine.playCorrect() else soundEngine.playIncorrect()

        _activeSession.value = session.copy(
            selectedAnswerIndex = optionIndex,
            questionAnswered = true,
            correctAnswersCount = session.correctAnswersCount + if (isCorrect) 1 else 0
        )
    }

    fun advanceQuizOrFinish() {
        val session = _activeSession.value ?: return
        val nextIndex = session.currentQuestionIndex + 1
        if (nextIndex < session.mission.questions.size) {
            soundEngine.playUiClick()
            _activeSession.value = session.copy(
                currentQuestionIndex = nextIndex,
                selectedAnswerIndex = null,
                questionAnswered = false
            )
        } else {
            val stars = when {
                session.correctAnswersCount >= 3 -> 3
                session.correctAnswersCount == 2 -> 2
                else -> 1
            }
            val totalPoints = session.activityScore + session.correctAnswersCount * 50 + stars * 25
            soundEngine.playMissionComplete()
            soundEngine.playStarEarned()

            _activeSession.value = session.copy(
                step = StationFlowStep.RESULT,
                earnedStars = stars,
                totalPointsEarned = totalPoints
            )

            viewModelScope.launch {
                progressRepo.saveMissionResult(
                    missionId = session.mission.id,
                    starsEarned = stars,
                    pointsEarned = totalPoints,
                    badgeId = session.mission.badgeId
                )
            }
        }
    }

    fun closeStationSession(goToFinalIfComplete: Boolean = true) {
        soundEngine.playUiClick()
        val wasMissionFive = _activeSession.value?.mission?.id == 5
        _activeSession.value = null
        if (goToFinalIfComplete && (wasMissionFive || progress.value.allMissionsCompleted)) {
            soundEngine.playGameVictorySfx()
            soundEngine.playMusic(MusicTrack.VICTORY)
            _currentScreen.value = AppScreen.FinalRecognition
        } else {
            soundEngine.playMusic(MusicTrack.OFFICE_EXPLORE)
        }
    }

    fun openAudioSettings() {
        soundEngine.playUiClick()
        _isAudioSettingsOpen.value = true
    }

    fun closeAudioSettings() {
        soundEngine.playUiClick()
        _isAudioSettingsOpen.value = false
    }

    fun toggleMusic() {
        soundEngine.playUiClick()
        val next = !progress.value.musicEnabled
        viewModelScope.launch { progressRepo.setMusicEnabled(next) }
    }

    fun toggleSfx() {
        val next = !progress.value.sfxEnabled
        viewModelScope.launch { progressRepo.setSfxEnabled(next) }
        if (next) soundEngine.playUiClick()
    }

    fun setMusicVolume(volume: Float) {
        viewModelScope.launch { progressRepo.setMusicVolume(volume) }
    }

    fun setSfxVolume(volume: Float) {
        viewModelScope.launch { progressRepo.setSfxVolume(volume) }
    }

    fun resetProgress() {
        soundEngine.playUiClick()
        viewModelScope.launch {
            progressRepo.resetProgress()
            _activeSession.value = null
            _isPauseMenuOpen.value = false
            soundEngine.playMusic(MusicTrack.MENU)
            _currentScreen.value = AppScreen.MainMenu
        }
    }

    fun onLifecyclePause() {
        soundEngine.onAppPause()
    }

    fun onLifecycleResume() {
        soundEngine.onAppResume()
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
