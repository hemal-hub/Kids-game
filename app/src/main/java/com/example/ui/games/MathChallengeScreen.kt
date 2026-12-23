package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.AgeMode
import com.example.data.FruitKind
import com.example.data.GameMode
import com.example.data.RoundRewardResult
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.FruitSprite
import com.example.ui.components.GameTopHud
import com.example.ui.components.RoundCompleteDialog
import com.example.ui.components.ToyButton
import com.example.ui.theme.BubblePink
import com.example.ui.theme.BubblePinkDark
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralAlertDark
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.TangerinePlay
import com.example.ui.theme.TangerineShadow
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class MathQuestion(
    val a: Int,
    val b: Int,
    val isAddition: Boolean,
    val correct: Int,
    val options: List<Int>
)

private fun generateMathQuestion(ageMode: AgeMode): MathQuestion {
    val isAddition = Random.nextBoolean()
    val maxVal = if (ageMode == AgeMode.AGE_4_6) 9 else 30
    val a: Int
    val b: Int
    val correct: Int
    if (isAddition) {
        a = Random.nextInt(1, maxVal)
        b = Random.nextInt(1, if (ageMode == AgeMode.AGE_4_6) (10 - a).coerceAtLeast(2) else 20)
        correct = a + b
    } else {
        a = Random.nextInt(if (ageMode == AgeMode.AGE_4_6) 3 else 10, maxVal + 6)
        b = Random.nextInt(1, a)
        correct = a - b
    }
    val opts = mutableSetOf(correct)
    while (opts.size < 3) {
        val delta = Random.nextInt(1, 5) * if (Random.nextBoolean()) 1 else -1
        val candidate = (correct + delta).coerceAtLeast(0)
        opts.add(candidate)
    }
    return MathQuestion(a, b, isAddition, correct, opts.shuffled())
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathChallengeScreen(
    ageMode: AgeMode,
    soundEnabled: Boolean,
    audio: GameAudioController,
    onToggleSound: () -> Unit,
    onHome: () -> Unit,
    onWorlds: () -> Unit,
    onComplete: suspend (score: Int, stars: Int, coins: Int, perfect: Boolean) -> RoundRewardResult
) {
    BackHandler(onBack = onWorlds)

    val totalQuestions = 6
    var sessionKey by remember { mutableIntStateOf(0) }
    var qIndex by remember(sessionKey) { mutableIntStateOf(0) }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    var correctCount by remember(sessionKey) { mutableIntStateOf(0) }
    var mistakesOnCurrent by remember(sessionKey) { mutableIntStateOf(0) }
    var question by remember(sessionKey, qIndex) { mutableStateOf(generateMathQuestion(ageMode)) }
    var selectedAnswer by remember(sessionKey, qIndex) { mutableStateOf<Int?>(null) }
    var feedbackLabel by remember(sessionKey, qIndex) { mutableStateOf<String?>(null) }
    var locked by remember(sessionKey, qIndex) { mutableStateOf(false) }
    var confettiKey by remember(sessionKey) { mutableIntStateOf(0) }
    var rewardResult by remember(sessionKey) { mutableStateOf<RoundRewardResult?>(null) }
    var pendingAdvance by remember(sessionKey, qIndex) { mutableStateOf(false) }

    LaunchedEffect(question) {
        val op = if (question.isAddition) "plus" else "minus"
        audio.speak("What is ${question.a} $op ${question.b}?")
    }

    LaunchedEffect(pendingAdvance) {
        if (!pendingAdvance) return@LaunchedEffect
        delay(950L)
        if (qIndex + 1 < totalQuestions) {
            qIndex++
            mistakesOnCurrent = 0
            pendingAdvance = false
        } else {
            val stars = when {
                correctCount >= totalQuestions -> 3
                correctCount >= 4 -> 2
                else -> 1
            }
            val coins = 15 + score / 5
            confettiKey++
            rewardResult = onComplete(score, stars, coins, correctCount == totalQuestions && score >= totalQuestions * 15)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_castle_garden_bg),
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
                title = GameMode.MATH_CHALLENGE.title,
                scoreText = "$score",
                soundEnabled = soundEnabled,
                onHome = onHome,
                onRestart = { sessionKey++ },
                onToggleSound = onToggleSound,
                trailingBadge = {
                    Surface(shape = CircleShape, color = CreamCard, shadowElevation = 3.dp) {
                        Text(
                            text = "${qIndex + 1}/$totalQuestions",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            )

            LinearProgressIndicator(
                progress = { (qIndex.toFloat() + (if (pendingAdvance) 1f else 0f)) / totalQuestions.toFloat() },
                color = MeadowGreen,
                trackColor = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp)
                    .height(12.dp)
                    .clip(CircleShape)
            )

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
                        .border(4.dp, SkyBright, RoundedCornerShape(34.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (question.isAddition) "Add the numbers!" else "Subtract the numbers!",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        val symbol = if (question.isAddition) "+" else "−"
                        Text(
                            text = "${question.a}  $symbol  ${question.b}  =  ?",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                            color = InkDark,
                            textAlign = TextAlign.Center
                        )

                        // Visual counting fruit dots for Sprout Mode (Ages 4–6)
                        if (ageMode == AgeMode.AGE_4_6 && question.a <= 9 && question.b <= 9) {
                            Spacer(Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FlowRow(
                                    maxItemsInEachRow = 3,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    repeat(question.a) {
                                        FruitSprite(FruitKind.APPLE, Modifier.size(22.dp))
                                    }
                                }
                                Text(symbol, style = MaterialTheme.typography.headlineMedium, color = SkyDark)
                                FlowRow(
                                    maxItemsInEachRow = 3,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    repeat(question.b) {
                                        FruitSprite(
                                            if (question.isAddition) FruitKind.ORANGE else FruitKind.PEAR,
                                            Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (feedbackLabel != null) {
                            Spacer(Modifier.height(12.dp))
                            val bg by animateColorAsState(
                                if (selectedAnswer == question.correct) MeadowGreen else TangerinePlay,
                                label = "math_fb_bg"
                            )
                            Surface(shape = CircleShape, color = bg) {
                                Text(
                                    text = feedbackLabel!!,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Three giant colorful answer buttons
                val buttonPalettes = listOf(
                    SkyBright to SkyDark,
                    BubblePink to BubblePinkDark,
                    TangerinePlay to TangerineShadow
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    question.options.forEachIndexed { idx, opt ->
                        val (baseColor, darkColor) = buttonPalettes[idx % buttonPalettes.size]
                        val isPicked = selectedAnswer == opt
                        val isRight = opt == question.correct
                        val container = when {
                            isPicked && isRight -> MeadowGreen
                            isPicked && !isRight -> CoralAlert
                            else -> baseColor
                        }
                        val shadow = when {
                            isPicked && isRight -> MeadowGreenDark
                            isPicked && !isRight -> CoralAlertDark
                            else -> darkColor
                        }
                        ToyButton(
                            onClick = {
                                if (locked || pendingAdvance) return@ToyButton
                                selectedAnswer = opt
                                if (opt == question.correct) {
                                    locked = true
                                    correctCount++
                                    score += if (mistakesOnCurrent == 0) 20 else 10
                                    feedbackLabel = "Great Job! ★"
                                    confettiKey++
                                    audio.playCorrectChime()
                                    audio.speakPraise()
                                    pendingAdvance = true
                                } else {
                                    mistakesOnCurrent++
                                    feedbackLabel = "Try Again!"
                                    audio.playWrongBoop()
                                    audio.speakRetry()
                                }
                            },
                            containerColor = container,
                            shadowColor = shadow,
                            cornerRadius = 28.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp),
                            testTag = "math_option_$idx"
                        ) {
                            Text(
                                text = "$opt",
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        ConfettiOverlay(triggerKey = confettiKey)

        val reward = rewardResult
        if (reward != null) {
            RoundCompleteDialog(
                title = "Math Superstar!",
                score = score,
                reward = reward,
                subtitle = "You solved $correctCount of $totalQuestions puzzles!",
                onPlayAgain = { sessionKey++ },
                onWorlds = onWorlds,
                confettiKey = confettiKey
            )
        }
    }
}
