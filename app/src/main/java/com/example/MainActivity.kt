package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppScreen
import com.example.data.GameMode
import com.example.ui.games.AlphabetAdventureScreen
import com.example.ui.games.AnimalQuizScreen
import com.example.ui.games.FruitCatcherScreen
import com.example.ui.games.MathChallengeScreen
import com.example.ui.games.MemoryMatchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParentSettingsScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.WorldSelectScreen
import com.example.ui.theme.HappyKidsTheme
import com.example.viewmodel.MainAppViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainAppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HappyKidsTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
                val soundOn = uiState.profile.sfxEnabled || uiState.profile.voiceEnabled

                AnimatedContent(
                    targetState = uiState.currentScreen,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240)))
                            .togetherWith(fadeOut(tween(180)))
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            uiState = uiState,
                            onPlayClick = { viewModel.navigateTo(AppScreen.WORLD_SELECT) },
                            onOpenDaily = { mode -> viewModel.navigateTo(mode.screen) },
                            onOpenRewards = { viewModel.navigateTo(AppScreen.REWARDS) },
                            onOpenParents = { viewModel.navigateTo(AppScreen.PARENT_SETTINGS) },
                            onToggleSound = { viewModel.toggleSoundMaster() },
                            onToggleMusic = { viewModel.toggleMusic() }
                        )

                        AppScreen.WORLD_SELECT -> WorldSelectScreen(
                            uiState = uiState,
                            onBack = { viewModel.navigateTo(AppScreen.HOME) },
                            onSelectAgeMode = { viewModel.setAgeMode(it) },
                            onSelectMode = { viewModel.navigateTo(it.screen) }
                        )

                        AppScreen.REWARDS -> RewardsScreen(
                            uiState = uiState,
                            feedbackMessage = feedbackMessage,
                            onBack = { viewModel.navigateBack() },
                            onCompanionClick = { viewModel.buyOrSelectCompanion(it) },
                            onDismissFeedback = { viewModel.clearFeedback() }
                        )

                        AppScreen.PARENT_SETTINGS -> ParentSettingsScreen(
                            uiState = uiState,
                            feedbackMessage = feedbackMessage,
                            onBack = { viewModel.navigateBack() },
                            onSetAgeMode = { viewModel.setAgeMode(it) },
                            onUpdateAudio = { voice, sfx, music, rate ->
                                viewModel.updateAudioSettings(voice, sfx, music, rate)
                            },
                            onResetProgress = { viewModel.resetProgress() },
                            onDismissFeedback = { viewModel.clearFeedback() }
                        )

                        AppScreen.FRUIT_CATCHER -> FruitCatcherScreen(
                            ageMode = uiState.ageMode,
                            soundEnabled = soundOn,
                            audio = viewModel.audio,
                            onToggleSound = { viewModel.toggleSoundMaster() },
                            onHome = { viewModel.navigateTo(AppScreen.HOME) },
                            onWorlds = { viewModel.navigateTo(AppScreen.WORLD_SELECT) },
                            onComplete = { score, stars, coins, perfect ->
                                viewModel.completeRound(GameMode.FRUIT_CATCHER, score, stars, coins, perfect)
                            }
                        )

                        AppScreen.MATH_CHALLENGE -> MathChallengeScreen(
                            ageMode = uiState.ageMode,
                            soundEnabled = soundOn,
                            audio = viewModel.audio,
                            onToggleSound = { viewModel.toggleSoundMaster() },
                            onHome = { viewModel.navigateTo(AppScreen.HOME) },
                            onWorlds = { viewModel.navigateTo(AppScreen.WORLD_SELECT) },
                            onComplete = { score, stars, coins, perfect ->
                                viewModel.completeRound(GameMode.MATH_CHALLENGE, score, stars, coins, perfect)
                            }
                        )

                        AppScreen.ANIMAL_QUIZ -> AnimalQuizScreen(
                            ageMode = uiState.ageMode,
                            soundEnabled = soundOn,
                            audio = viewModel.audio,
                            onToggleSound = { viewModel.toggleSoundMaster() },
                            onHome = { viewModel.navigateTo(AppScreen.HOME) },
                            onWorlds = { viewModel.navigateTo(AppScreen.WORLD_SELECT) },
                            onComplete = { score, stars, coins, perfect ->
                                viewModel.completeRound(GameMode.ANIMAL_QUIZ, score, stars, coins, perfect)
                            }
                        )

                        AppScreen.ALPHABET_ADVENTURE -> AlphabetAdventureScreen(
                            soundEnabled = soundOn,
                            alphabetProgress = uiState.alphabetProgress,
                            audio = viewModel.audio,
                            onToggleSound = { viewModel.toggleSoundMaster() },
                            onHome = { viewModel.navigateTo(AppScreen.HOME) },
                            onWorlds = { viewModel.navigateTo(AppScreen.WORLD_SELECT) },
                            onLetterExplored = { letter, word, mastered ->
                                viewModel.onLetterExplored(letter, word, mastered)
                            },
                            onCompleteQuiz = { score, stars, coins, perfect ->
                                viewModel.completeRound(GameMode.ALPHABET_ADVENTURE, score, stars, coins, perfect)
                            }
                        )

                        AppScreen.MEMORY_MATCH -> MemoryMatchScreen(
                            ageMode = uiState.ageMode,
                            soundEnabled = soundOn,
                            audio = viewModel.audio,
                            onToggleSound = { viewModel.toggleSoundMaster() },
                            onHome = { viewModel.navigateTo(AppScreen.HOME) },
                            onWorlds = { viewModel.navigateTo(AppScreen.WORLD_SELECT) },
                            onComplete = { score, stars, coins, perfect ->
                                viewModel.completeRound(GameMode.MEMORY_MATCH, score, stars, coins, perfect)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onHostResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onHostPause()
    }
}
