package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioController
import com.example.data.AgeMode
import com.example.data.AlphabetProgressEntity
import com.example.data.AnimalKind
import com.example.data.AppScreen
import com.example.data.BadgeType
import com.example.data.CompanionId
import com.example.data.DailyChallengeEntity
import com.example.data.GameDatabase
import com.example.data.GameMode
import com.example.data.GameRepository
import com.example.data.GameScoreEntity
import com.example.data.PlayerProfileEntity
import com.example.data.RoundRewardResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val scores: List<GameScoreEntity> = emptyList(),
    val badges: Set<BadgeType> = emptySet(),
    val unlockedCompanions: Set<CompanionId> = setOf(CompanionId.SUNNY_BUNNY),
    val alphabetProgress: Map<Char, AlphabetProgressEntity> = emptyMap(),
    val dailyChallenge: DailyChallengeEntity? = null
) {
    val ageMode: AgeMode
        get() = runCatching { AgeMode.valueOf(profile.ageModeName) }.getOrDefault(AgeMode.AGE_4_6)

    val activeCompanion: CompanionId
        get() = runCatching { CompanionId.valueOf(profile.activeCompanionId) }.getOrDefault(CompanionId.SUNNY_BUNNY)

    fun bestScoreFor(mode: GameMode): Int =
        scores.filter { it.modeId == mode.id && it.ageModeName == ageMode.name }.maxOfOrNull { it.bestScore } ?: 0

    fun bestStarsFor(mode: GameMode): Int =
        scores.filter { it.modeId == mode.id && it.ageModeName == ageMode.name }.maxOfOrNull { it.bestStars } ?: 0
}

class MainAppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GameDatabase.getInstance(application)
    private val repository = GameRepository(database.gameDao())
    val audio = GameAudioController(application)

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    private val _screenStack = mutableListOf<AppScreen>()

    val uiState: StateFlow<AppUiState> = combine(
        _currentScreen,
        repository.profileFlow,
        repository.scoresFlow,
        repository.badgesFlow,
        repository.unlockedCompanionsFlow,
        repository.alphabetProgressFlow,
        repository.observeTodayChallenge()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val screen = values[0] as AppScreen
        val profile = values[1] as PlayerProfileEntity
        @Suppress("UNCHECKED_CAST")
        val scores = values[2] as List<GameScoreEntity>
        @Suppress("UNCHECKED_CAST")
        val badges = values[3] as Set<BadgeType>
        @Suppress("UNCHECKED_CAST")
        val companions = values[4] as Set<CompanionId>
        @Suppress("UNCHECKED_CAST")
        val alpha = values[5] as Map<Char, AlphabetProgressEntity>
        val daily = values[6] as DailyChallengeEntity

        audio.applySettings(
            voice = profile.voiceEnabled,
            sfx = profile.sfxEnabled,
            music = profile.musicEnabled,
            rate = profile.speechRate
        )

        AppUiState(
            currentScreen = screen,
            profile = profile,
            scores = scores,
            badges = badges,
            unlockedCompanions = companions,
            alphabetProgress = alpha,
            dailyChallenge = daily
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun navigateTo(screen: AppScreen) {
        audio.playPop()
        if (screen == AppScreen.HOME) {
            _screenStack.clear()
        } else if (_currentScreen.value != screen) {
            _screenStack.add(_currentScreen.value)
        }
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        audio.playPop()
        return if (_screenStack.isNotEmpty()) {
            _currentScreen.value = _screenStack.removeAt(_screenStack.lastIndex)
            true
        } else if (_currentScreen.value != AppScreen.HOME) {
            _currentScreen.value = AppScreen.HOME
            true
        } else {
            false
        }
    }

    fun setAgeMode(ageMode: AgeMode) {
        audio.playPop()
        viewModelScope.launch { repository.updateAgeMode(ageMode) }
    }

    fun toggleSoundMaster() {
        val profile = uiState.value.profile
        val next = !(profile.sfxEnabled || profile.voiceEnabled)
        viewModelScope.launch {
            repository.updateAudioSettings(voiceEnabled = next, sfxEnabled = next)
            if (next) audio.playPop()
        }
    }

    fun toggleMusic() {
        val next = !uiState.value.profile.musicEnabled
        viewModelScope.launch {
            repository.updateAudioSettings(musicEnabled = next)
        }
    }

    fun updateAudioSettings(
        voiceEnabled: Boolean? = null,
        sfxEnabled: Boolean? = null,
        musicEnabled: Boolean? = null,
        speechRate: Float? = null
    ) {
        viewModelScope.launch {
            repository.updateAudioSettings(voiceEnabled, sfxEnabled, musicEnabled, speechRate)
        }
    }

    fun onLetterExplored(letter: Char, word: String, masteredQuiz: Boolean = false) {
        audio.playPop()
        audio.speak("${letter.uppercaseChar()} for $word!")
        viewModelScope.launch {
            repository.recordAlphabetExplored(letter, masteredQuiz)
        }
    }

    fun speakAnimal(animal: AnimalKind) {
        audio.playAnimalSound(animal)
    }

    suspend fun completeRound(
        mode: GameMode,
        score: Int,
        stars: Int,
        coins: Int,
        perfectRun: Boolean = false
    ): RoundRewardResult {
        audio.playWinFanfare()
        audio.speak(if (stars >= 3) "You're a Superstar!" else "Great Job!")
        return repository.recordRoundResult(
            mode = mode,
            ageMode = uiState.value.ageMode,
            score = score,
            stars = stars,
            coins = coins,
            perfectRun = perfectRun
        )
    }

    fun buyOrSelectCompanion(companionId: CompanionId) {
        viewModelScope.launch {
            val ok = repository.buyOrSelectCompanion(companionId)
            if (ok) {
                audio.playCorrectChime()
                audio.speak("Hello! I am ${companionId.displayName}!")
                _feedbackMessage.value = "${companionId.displayName} is ready to play!"
            } else {
                audio.playWrongBoop()
                _feedbackMessage.value = "Play more games to earn ${companionId.costCoins} coins!"
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            audio.playPop()
            _feedbackMessage.value = "Progress has been reset."
        }
    }

    fun onHostResume() {
        audio.onResume()
    }

    fun onHostPause() {
        audio.onPause()
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
