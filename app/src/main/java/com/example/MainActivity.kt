package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.ui.components.AudioSettingsDialog
import com.example.ui.screens.ExplorationScreen
import com.example.ui.screens.FinalRecognitionScreen
import com.example.ui.screens.InstructionsScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MissionSelectScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MisionDigitalTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val progress by viewModel.progress.collectAsStateWithLifecycle()
            val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
            val hudState by viewModel.hudState.collectAsStateWithLifecycle()
            val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
            val isPauseOpen by viewModel.isPauseMenuOpen.collectAsStateWithLifecycle()
            val isAudioSettingsOpen by viewModel.isAudioSettingsOpen.collectAsStateWithLifecycle()
            val lockedHint by viewModel.lockedStationHint.collectAsStateWithLifecycle()
            val pendingFocus by viewModel.pendingFocusMissionId.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> viewModel.onLifecyclePause()
                        Lifecycle.Event.ON_RESUME -> viewModel.onLifecycleResume()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            MisionDigitalTheme {
                when (currentScreen) {
                    AppScreen.Splash -> SplashScreen(
                        onFinished = { viewModel.onSplashFinished() }
                    )
                    AppScreen.MainMenu -> MainMenuScreen(
                        progress = progress,
                        onPlay = { viewModel.onPlayClicked() },
                        onSelectMission = { viewModel.navigateTo(AppScreen.MissionSelect) },
                        onInstructions = { viewModel.navigateTo(AppScreen.Instructions) },
                        onFinalRecognition = { viewModel.navigateTo(AppScreen.FinalRecognition) },
                        onOpenAudioSettings = { viewModel.openAudioSettings() },
                        onToggleMusic = { viewModel.toggleMusic() },
                        onToggleSfx = { viewModel.toggleSfx() }
                    )
                    AppScreen.MissionSelect -> MissionSelectScreen(
                        progress = progress,
                        onBack = { viewModel.navigateTo(AppScreen.MainMenu) },
                        onGoToStation = { missionId ->
                            viewModel.navigateTo(AppScreen.Explore3D, focusMissionId = missionId)
                        }
                    )
                    AppScreen.Instructions -> InstructionsScreen(
                        onBack = { viewModel.navigateTo(AppScreen.MainMenu) },
                        onStartGame = { viewModel.onPlayClicked() }
                    )
                    AppScreen.Explore3D -> ExplorationScreen(
                        progress = progress,
                        hudState = hudState,
                        activeSession = activeSession,
                        isPauseMenuOpen = isPauseOpen,
                        lockedStationHint = lockedHint,
                        pendingFocusMissionId = pendingFocus,
                        onConsumeFocusMission = { viewModel.consumePendingFocusMission() },
                        onUpdateHudState = { viewModel.updateHudState(it) },
                        onFootstep = { running -> viewModel.soundEngine.playFootstep(running) },
                        onDoorOpen = { viewModel.soundEngine.playDoorOpen() },
                        onJumpSound = { viewModel.soundEngine.playJump() },
                        onInteractPressed = { viewModel.onInteractPressed() },
                        onDismissLockedHint = { viewModel.dismissLockedHint() },
                        onOpenPause = { viewModel.openPauseMenu() },
                        onClosePause = { viewModel.closePauseMenu() },
                        onOpenMissionSelect = { viewModel.navigateTo(AppScreen.MissionSelect) },
                        onOpenInstructions = { viewModel.navigateTo(AppScreen.Instructions) },
                        onBackToMenu = { viewModel.navigateTo(AppScreen.MainMenu) },
                        onToggleMusic = { viewModel.toggleMusic() },
                        onToggleSfx = { viewModel.toggleSfx() },
                        onMusicVolumeChange = { vol -> viewModel.setMusicVolume(vol) },
                        onSfxVolumeChange = { vol -> viewModel.setSfxVolume(vol) },
                        onResetProgress = { viewModel.resetProgress() },
                        onStartActivity = { viewModel.startMissionActivity() },
                        onCompleteActivity = { pts -> viewModel.completeMissionActivity(pts) },
                        onSelectAnswer = { idx -> viewModel.selectQuizAnswer(idx) },
                        onAdvanceQuiz = { viewModel.advanceQuizOrFinish() },
                        onCloseSession = { goFinal -> viewModel.closeStationSession(goFinal) }
                    )
                    AppScreen.FinalRecognition -> FinalRecognitionScreen(
                        progress = progress,
                        onContinueExploring = { viewModel.navigateTo(AppScreen.Explore3D) },
                        onMainMenu = { viewModel.navigateTo(AppScreen.MainMenu) }
                    )
                }

                if (isAudioSettingsOpen) {
                    AudioSettingsDialog(
                        progress = progress,
                        onToggleMusic = { viewModel.toggleMusic() },
                        onToggleSfx = { viewModel.toggleSfx() },
                        onMusicVolumeChange = { vol -> viewModel.setMusicVolume(vol) },
                        onSfxVolumeChange = { vol -> viewModel.setSfxVolume(vol) },
                        onTestSfx = { viewModel.soundEngine.playCorrect() },
                        onDismiss = { viewModel.closeAudioSettings() }
                    )
                }
            }
        }
    }
}
