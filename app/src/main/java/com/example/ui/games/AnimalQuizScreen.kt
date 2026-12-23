package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.GameAudioController
import com.example.data.AgeMode
import com.example.data.AnimalKind
import com.example.data.GameMode
import com.example.data.RoundRewardResult
import com.example.ui.components.AnimalSprite
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GameTopHud
import com.example.ui.components.RoundCompleteDialog
import com.example.ui.components.ToyButton
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SunGold
import com.example.ui.theme.TangerinePlay
import com.example.ui.theme.TangerineShadow
import kotlinx.coroutines.delay

private data class AnimalQuizRound(
    val target: AnimalKind,
    val options: List<AnimalKind>
)

private fun buildAnimalRounds(count: Int): List<AnimalQuizRound> {
    val all = AnimalKind.entries.shuffled()
    return all.take(count).map { target ->
        val distractors = AnimalKind.entries.filter { it != target }.shuffled().take(2)
        AnimalQuizRound(target, (distractors + target).shuffled())
    }
}

@Composable
fun AnimalQuizScreen(
    ageMode: AgeMode,
    soundEnabled: Boolean,
    audio: GameAudioController,
    onToggleSound: () -> Unit,
    onHome: () -> Unit,
    onWorlds: () -> Unit,
    onComplete: suspend (score: Int, stars: Int, coins: Int, perfect: Boolean) -> RoundRewardResult
) {
    BackHandler(onBack = onWorlds)

    val totalRounds = 6
    var sessionKey by remember { mutableIntStateOf(0) }
    val rounds = remember(sessionKey) { buildAnimalRounds(totalRounds) }
    var roundIndex by remember(sessionKey) { mutableIntStateOf(0) }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    var firstTryCorrect by remember(sessionKey) { mutableIntStateOf(0) }
    var hadMistake by remember(sessionKey, roundIndex) { mutableStateOf(false) }
    var picked by remember(sessionKey, roundIndex) { mutableStateOf<AnimalKind?>(null) }
    var solved by remember(sessionKey, roundIndex) { mutableStateOf(false) }
    var confettiKey by remember(sessionKey) { mutableIntStateOf(0) }
    var rewardResult by remember(sessionKey) { mutableStateOf<RoundRewardResult?>(null) }

    val current = rounds[roundIndex]
    val promptText = if (ageMode == AgeMode.AGE_4_6) current.target.promptEasy else current.target.promptHard

    LaunchedEffect(sessionKey, roundIndex) {
        audio.speak(promptText)
    }

    LaunchedEffect(solved, sessionKey, roundIndex) {
        if (!solved) return@LaunchedEffect
        delay(1300L)
        if (roundIndex + 1 < totalRounds) {
            roundIndex++
        } else {
            val stars = when {
                firstTryCorrect >= totalRounds -> 3
                firstTryCorrect >= 4 -> 2
                else -> 1
            }
            val coins = 15 + score / 5
            confettiKey++
            rewardResult = onComplete(score, stars, coins, firstTryCorrect == totalRounds)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_home_world_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.22f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopHud(
                title = GameMode.ANIMAL_QUIZ.title,
                scoreText = "$score",
                soundEnabled = soundEnabled,
                onHome = onHome,
                onRestart = { sessionKey++ },
                onToggleSound = onToggleSound,
                trailingBadge = {
                    Surface(shape = CircleShape, color = CreamCard, shadowElevation = 3.dp) {
                        Text(
                            text = "${roundIndex + 1}/$totalRounds",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = CreamCard,
                    shadowElevation = 9.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(4.dp, MeadowGreen, RoundedCornerShape(32.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        ToyButton(
                            onClick = { audio.playAnimalSound(current.target) },
                            containerColor = TangerinePlay,
                            shadowColor = TangerineShadow,
                            cornerRadius = 24.dp,
                            testTag = "animal_hear_sound_button"
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = Color.White, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Hear Sound!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                        }

                        if (solved) {
                            Spacer(Modifier.height(14.dp))
                            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFE8FCEB)) {
                                Text(
                                    text = "${current.target.displayName} says \"${current.target.soundWord}\" • ${current.target.funFact}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MeadowGreenDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Three big cartoon animal picture cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    current.options.forEach { animal ->
                        val isPicked = picked == animal
                        val isRight = animal == current.target
                        val borderColor = when {
                            solved && isRight -> MeadowGreen
                            isPicked && !isRight -> CoralAlert
                            else -> SkyBright.copy(alpha = 0.6f)
                        }
                        val bg = when {
                            solved && isRight -> Color(0xFFE8FCEB)
                            isPicked && !isRight -> Color(0xFFFFEAEA)
                            else -> CreamCard
                        }
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = bg,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .border(4.dp, borderColor, RoundedCornerShape(26.dp))
                                .clip(RoundedCornerShape(26.dp))
                                .clickable(enabled = !solved) {
                                    picked = animal
                                    if (animal == current.target) {
                                        solved = true
                                        if (!hadMistake) firstTryCorrect++
                                        score += if (!hadMistake) 20 else 10
                                        confettiKey++
                                        audio.playAnimalSound(animal)
                                        audio.playCorrectChime()
                                        audio.speak("Amazing! It's a ${animal.displayName}!", flush = false)
                                    } else {
                                        hadMistake = true
                                        audio.playWrongBoop()
                                        audio.speakRetry()
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AnimalSprite(animal, Modifier.size(84.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = animal.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(triggerKey = confettiKey)

        val reward = rewardResult
        if (reward != null) {
            RoundCompleteDialog(
                title = "Animal Friend!",
                score = score,
                reward = reward,
                subtitle = "You guessed $firstTryCorrect of $totalRounds on the first try!",
                onPlayAgain = { sessionKey++ },
                onWorlds = onWorlds,
                confettiKey = confettiKey
            )
        }
    }
}
