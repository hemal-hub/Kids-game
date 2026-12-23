package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.GameAudioController
import com.example.data.AlphabetCatalog
import com.example.data.AlphabetEntry
import com.example.data.AlphabetProgressEntity
import com.example.data.GameMode
import com.example.data.RoundRewardResult
import com.example.ui.components.AlphabetObjectSprite
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GameTopHud
import com.example.ui.components.RoundCompleteDialog
import com.example.ui.components.RoundHudIconButton
import com.example.ui.components.ToyButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.WhiteGlass
import kotlinx.coroutines.delay

@Composable
fun AlphabetAdventureScreen(
    soundEnabled: Boolean,
    alphabetProgress: Map<Char, AlphabetProgressEntity>,
    audio: GameAudioController,
    onToggleSound: () -> Unit,
    onHome: () -> Unit,
    onWorlds: () -> Unit,
    onLetterExplored: (Char, String, Boolean) -> Unit,
    onCompleteQuiz: suspend (score: Int, stars: Int, coins: Int, perfect: Boolean) -> RoundRewardResult
) {
    BackHandler(onBack = onWorlds)

    var quizMode by remember { mutableStateOf(false) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val entry = AlphabetCatalog.entries[selectedIdx]

    // Quiz state
    val totalQuiz = 6
    var quizSession by remember { mutableIntStateOf(0) }
    val quizTargets = remember(quizSession) { AlphabetCatalog.entries.shuffled().take(totalQuiz) }
    var quizIndex by remember(quizSession) { mutableIntStateOf(0) }
    var quizScore by remember(quizSession) { mutableIntStateOf(0) }
    var quizCorrectFirst by remember(quizSession) { mutableIntStateOf(0) }
    var quizHadMistake by remember(quizSession, quizIndex) { mutableStateOf(false) }
    var quizPicked by remember(quizSession, quizIndex) { mutableStateOf<Char?>(null) }
    var quizSolved by remember(quizSession, quizIndex) { mutableStateOf(false) }
    var confettiKey by remember(quizSession) { mutableIntStateOf(0) }
    var rewardResult by remember(quizSession) { mutableStateOf<RoundRewardResult?>(null) }

    val quizTarget = quizTargets[quizIndex]
    val quizOptions = remember(quizSession, quizIndex) {
        val distractors = AlphabetCatalog.entries.filter { it.letter != quizTarget.letter }.shuffled().take(2)
        (distractors + quizTarget).shuffled()
    }

    LaunchedEffect(quizMode, quizSession, quizIndex) {
        if (quizMode) {
            audio.speak("Which letter starts the word ${quizTarget.word}?")
        }
    }

    LaunchedEffect(quizSolved, quizMode, quizSession, quizIndex) {
        if (!quizMode || !quizSolved) return@LaunchedEffect
        delay(1000L)
        if (quizIndex + 1 < totalQuiz) {
            quizIndex++
        } else {
            val stars = when {
                quizCorrectFirst >= totalQuiz -> 3
                quizCorrectFirst >= 4 -> 2
                else -> 1
            }
            confettiKey++
            rewardResult = onCompleteQuiz(quizScore, stars, 15 + quizScore / 5, quizCorrectFirst == totalQuiz)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_castle_garden_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.25f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val exploredCount = alphabetProgress.values.count { it.explored }
            GameTopHud(
                title = GameMode.ALPHABET_ADVENTURE.title,
                scoreText = if (quizMode) "$quizScore" else "$exploredCount/26",
                soundEnabled = soundEnabled,
                onHome = onHome,
                onRestart = {
                    if (quizMode) quizSession++ else {
                        selectedIdx = 0
                        onLetterExplored(AlphabetCatalog.entries[0].letter, AlphabetCatalog.entries[0].word, false)
                    }
                },
                onToggleSound = onToggleSound
            )

            // Mode Toggle: Explore A–Z vs Letter Quiz
            Surface(
                shape = CircleShape,
                color = WhiteGlass,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(false to "Explore A–Z", true to "Letter Quiz").forEach { (isQuiz, label) ->
                        val active = quizMode == isQuiz
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(if (active) BerryPurple else Color.Transparent)
                                .clickable {
                                    quizMode = isQuiz
                                    if (isQuiz) quizSession++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else InkMedium
                            )
                        }
                    }
                }
            }

            if (!quizMode) {
                // EXPLORE A–Z SPOTLIGHT
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(36.dp),
                        color = CreamCard,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(5.dp, entry.accent, RoundedCornerShape(36.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${entry.letter}  ${entry.letter.lowercaseChar()}",
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                                    color = entry.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (alphabetProgress[entry.letter]?.explored == true) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = MeadowGreen, modifier = Modifier.size(30.dp))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(CircleShape)
                                    .background(entry.accent.copy(alpha = 0.14f))
                                    .clickable { onLetterExplored(entry.letter, entry.word, false) },
                                contentAlignment = Alignment.Center
                            ) {
                                AlphabetObjectSprite(entry.letter, entry.accent, Modifier.size(116.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "${entry.letter} for ${entry.word}",
                                style = MaterialTheme.typography.displaySmall,
                                color = InkDark
                            )
                            Text(
                                text = "Sound: \"${entry.phonicsHint}\"",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkMedium
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoundHudIconButton(
                                    onClick = {
                                        selectedIdx = (selectedIdx - 1 + 26) % 26
                                        val next = AlphabetCatalog.entries[selectedIdx]
                                        onLetterExplored(next.letter, next.word, false)
                                    },
                                    contentDescription = "Previous letter",
                                    background = SkyBright,
                                    tint = Color.White
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, modifier = Modifier.size(26.dp))
                                }
                                ToyButton(
                                    onClick = { onLetterExplored(entry.letter, entry.word, false) },
                                    containerColor = BerryPurple,
                                    shadowColor = BerryPurpleDark,
                                    cornerRadius = 24.dp,
                                    testTag = "alphabet_speak_button"
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Say It!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    }
                                }
                                RoundHudIconButton(
                                    onClick = {
                                        selectedIdx = (selectedIdx + 1) % 26
                                        val next = AlphabetCatalog.entries[selectedIdx]
                                        onLetterExplored(next.letter, next.word, false)
                                    },
                                    contentDescription = "Next letter",
                                    background = SkyBright,
                                    tint = Color.White
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(26.dp))
                                }
                            }
                        }
                    }
                }

                // Bottom A–Z Scroll Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(AlphabetCatalog.entries) { idx, item ->
                        val isSelected = idx == selectedIdx
                        val seen = alphabetProgress[item.letter]?.explored == true
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) item.accent else CreamCard,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(54.dp)
                                .border(
                                    width = if (seen && !isSelected) 2.5.dp else 0.dp,
                                    color = if (seen && !isSelected) MeadowGreen else Color.Transparent,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    selectedIdx = idx
                                    onLetterExplored(item.letter, item.word, false)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${item.letter}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isSelected) Color.White else InkDark
                                )
                            }
                        }
                    }
                }
            } else {
                // QUIZ MODE: FIND THE LETTER
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(34.dp),
                        color = CreamCard,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(4.dp, BerryPurple, RoundedCornerShape(34.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Letter ${quizIndex + 1} of $totalQuiz",
                                style = MaterialTheme.typography.labelLarge,
                                color = BerryPurple
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Which letter is for ${quizTarget.word}?",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            AlphabetObjectSprite(quizTarget.letter, quizTarget.accent, Modifier.size(124.dp))
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        quizOptions.forEach { opt: AlphabetEntry ->
                            val isPicked = quizPicked == opt.letter
                            val isRight = opt.letter == quizTarget.letter
                            val container = when {
                                quizSolved && isRight -> MeadowGreen
                                isPicked && !isRight -> CoralAlert
                                else -> SkyBright
                            }
                            val shadow = when {
                                quizSolved && isRight -> MeadowGreenDark
                                isPicked && !isRight -> Color(0xFFC62828)
                                else -> SkyDark
                            }
                            ToyButton(
                                onClick = {
                                    if (quizSolved) return@ToyButton
                                    quizPicked = opt.letter
                                    if (opt.letter == quizTarget.letter) {
                                        quizSolved = true
                                        if (!quizHadMistake) quizCorrectFirst++
                                        quizScore += if (!quizHadMistake) 20 else 10
                                        confettiKey++
                                        audio.playCorrectChime()
                                        onLetterExplored(opt.letter, opt.word, true)
                                    } else {
                                        quizHadMistake = true
                                        audio.playWrongBoop()
                                        audio.speakRetry()
                                    }
                                },
                                containerColor = container,
                                shadowColor = shadow,
                                cornerRadius = 28.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                            ) {
                                Text(
                                    text = "${opt.letter}",
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                                    color = Color.White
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
                title = "ABC Superstar!",
                score = quizScore,
                reward = reward,
                subtitle = "You found $quizCorrectFirst of $totalQuiz letters on the first try!",
                onPlayAgain = {
                    rewardResult = null
                    quizSession++
                },
                onWorlds = onWorlds,
                confettiKey = confettiKey
            )
        }
    }
}
