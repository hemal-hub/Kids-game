package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.GameAudioController
import com.example.data.AgeMode
import com.example.data.AnimalKind
import com.example.data.GameMode
import com.example.data.MemoryDifficulty
import com.example.data.RoundRewardResult
import com.example.ui.components.AnimalSprite
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GameTopHud
import com.example.ui.components.RoundCompleteDialog
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.OceanTealDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.WhiteGlass
import kotlinx.coroutines.delay

private data class MemoryCard(
    val id: Int,
    val animal: AnimalKind,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

private fun buildMemoryDeck(difficulty: MemoryDifficulty): List<MemoryCard> {
    val chosen = AnimalKind.entries.shuffled().take(difficulty.pairs)
    return (chosen + chosen).shuffled().mapIndexed { index, animal ->
        MemoryCard(id = index, animal = animal)
    }
}

@Composable
fun MemoryMatchScreen(
    ageMode: AgeMode,
    soundEnabled: Boolean,
    audio: GameAudioController,
    onToggleSound: () -> Unit,
    onHome: () -> Unit,
    onWorlds: () -> Unit,
    onComplete: suspend (score: Int, stars: Int, coins: Int, perfect: Boolean) -> RoundRewardResult
) {
    BackHandler(onBack = onWorlds)

    var difficulty by remember {
        mutableStateOf(if (ageMode == AgeMode.AGE_4_6) MemoryDifficulty.EASY else MemoryDifficulty.MEDIUM)
    }
    var sessionKey by remember { mutableIntStateOf(0) }
    var cards by remember(sessionKey, difficulty) { mutableStateOf(buildMemoryDeck(difficulty)) }
    var firstFlippedIndex by remember(sessionKey, difficulty) { mutableStateOf<Int?>(null) }
    var secondFlippedIndex by remember(sessionKey, difficulty) { mutableStateOf<Int?>(null) }
    var checkingPair by remember(sessionKey, difficulty) { mutableStateOf(false) }
    var moves by remember(sessionKey, difficulty) { mutableIntStateOf(0) }
    var matchedPairs by remember(sessionKey, difficulty) { mutableIntStateOf(0) }
    var confettiKey by remember(sessionKey) { mutableIntStateOf(0) }
    var rewardResult by remember(sessionKey, difficulty) { mutableStateOf<RoundRewardResult?>(null) }

    // Evaluate flipped pair
    LaunchedEffect(checkingPair, firstFlippedIndex, secondFlippedIndex) {
        if (!checkingPair) return@LaunchedEffect
        val i1 = firstFlippedIndex ?: return@LaunchedEffect
        val i2 = secondFlippedIndex ?: return@LaunchedEffect
        val c1 = cards[i1]
        val c2 = cards[i2]
        delay(580L)
        if (c1.animal == c2.animal) {
            cards = cards.mapIndexed { idx, card ->
                if (idx == i1 || idx == i2) card.copy(isMatched = true, isFaceUp = true) else card
            }
            matchedPairs++
            audio.playCorrectChime()
            if (matchedPairs == difficulty.pairs) {
                audio.speak("You're a Superstar!")
            } else {
                audio.speakPraise()
            }
        } else {
            audio.playWrongBoop()
            cards = cards.mapIndexed { idx, card ->
                if (idx == i1 || idx == i2) card.copy(isFaceUp = false) else card
            }
        }
        firstFlippedIndex = null
        secondFlippedIndex = null
        checkingPair = false
    }

    // Complete round when all pairs match
    LaunchedEffect(matchedPairs, sessionKey, difficulty) {
        if (matchedPairs == difficulty.pairs && rewardResult == null) {
            val par = difficulty.pairs + 2
            val stars = when {
                moves <= par -> 3
                moves <= par + 4 -> 2
                else -> 1
            }
            val score = (difficulty.pairs * 30 - (moves - difficulty.pairs).coerceAtLeast(0) * 5).coerceAtLeast(25)
            val coins = 15 + difficulty.pairs * 5 + stars * 5
            confettiKey++
            rewardResult = onComplete(score, stars, coins, moves <= par)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_underwater_world_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopHud(
                title = GameMode.MEMORY_MATCH.title,
                scoreText = "$matchedPairs/${difficulty.pairs}",
                soundEnabled = soundEnabled,
                onHome = onHome,
                onRestart = { sessionKey++ },
                onToggleSound = onToggleSound,
                trailingBadge = {
                    Surface(shape = CircleShape, color = WhiteGlass, shadowElevation = 3.dp) {
                        Text(
                            text = "$moves moves",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            )

            // Difficulty Selector Pills
            Surface(
                shape = CircleShape,
                color = WhiteGlass,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MemoryDifficulty.entries.forEach { level ->
                        val active = difficulty == level
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(if (active) OceanTeal else Color.Transparent)
                                .clickable {
                                    difficulty = level
                                    sessionKey++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else InkMedium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(difficulty.columns),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(cards, key = { _, card -> card.id }) { idx, card ->
                        MemoryFlipCard(
                            card = card,
                            onClick = {
                                if (checkingPair || card.isFaceUp || card.isMatched) return@MemoryFlipCard
                                audio.playCardFlip()
                                cards = cards.mapIndexed { i, c ->
                                    if (i == idx) c.copy(isFaceUp = true) else c
                                }
                                if (firstFlippedIndex == null) {
                                    firstFlippedIndex = idx
                                } else {
                                    secondFlippedIndex = idx
                                    moves++
                                    checkingPair = true
                                }
                            }
                        )
                    }
                }
            }
        }

        ConfettiOverlay(triggerKey = confettiKey)

        val reward = rewardResult
        if (reward != null) {
            val score = (difficulty.pairs * 30 - (moves - difficulty.pairs).coerceAtLeast(0) * 5).coerceAtLeast(25)
            RoundCompleteDialog(
                title = "Memory Master!",
                score = score,
                reward = reward,
                subtitle = "Matched all ${difficulty.pairs} pairs in $moves moves!",
                onPlayAgain = { sessionKey++ },
                onWorlds = onWorlds,
                confettiKey = confettiKey
            )
        }
    }
}

@Composable
private fun MemoryFlipCard(
    card: MemoryCard,
    onClick: () -> Unit
) {
    val shown = card.isFaceUp || card.isMatched
    val rotation by animateFloatAsState(
        targetValue = if (shown) 180f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "card_flip"
    )
    val showFront = rotation >= 90f

    Box(
        modifier = Modifier
            .aspectRatio(0.84f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .background(if (showFront) CreamCard else OceanTeal)
            .border(
                width = 3.dp,
                color = when {
                    card.isMatched -> MeadowGreen
                    showFront -> SunGold
                    else -> Color.White.copy(alpha = 0.85f)
                },
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(enabled = !shown, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (showFront) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimalSprite(animalKind = card.animal, modifier = Modifier.fillMaxSize())
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OceanTealDark.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Hidden card",
                    tint = SunGold,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}
