package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.GameAudioController
import com.example.data.AgeMode
import com.example.data.FruitKind
import com.example.data.GameMode
import com.example.data.RoundRewardResult
import com.example.ui.components.GameTopHud
import com.example.ui.components.RoundCompleteDialog
import com.example.ui.components.drawBasket
import com.example.ui.components.drawFruit
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.InkDark
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.WhiteGlass
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private data class FallingFruit(
    val id: Int,
    val kind: FruitKind,
    var xNorm: Float, // 0.08..0.92
    var yNorm: Float, // -0.1..1.1
    val speedNorm: Float,
    var rotation: Float,
    val rotSpeed: Float
)

private data class PopText(
    val id: Int,
    val text: String,
    val xNorm: Float,
    val yNorm: Float,
    val color: Color,
    var life: Float = 1f
)

private data class CatchParticle(
    val xNorm: Float,
    val yNorm: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    var life: Float = 1f
)

@Composable
fun FruitCatcherScreen(
    ageMode: AgeMode,
    soundEnabled: Boolean,
    audio: GameAudioController,
    onToggleSound: () -> Unit,
    onHome: () -> Unit,
    onWorlds: () -> Unit,
    onComplete: suspend (score: Int, stars: Int, coins: Int, perfect: Boolean) -> RoundRewardResult
) {
    BackHandler(onBack = onWorlds)

    val roundSeconds = if (ageMode == AgeMode.AGE_4_6) 40 else 45
    val basketWidthNorm = if (ageMode == AgeMode.AGE_4_6) 0.25f else 0.20f

    var gameSessionKey by remember { mutableIntStateOf(0) }
    var score by remember(gameSessionKey) { mutableIntStateOf(0) }
    var combo by remember(gameSessionKey) { mutableIntStateOf(0) }
    var lives by remember(gameSessionKey) { mutableIntStateOf(3) }
    var timeLeft by remember(gameSessionKey) { mutableIntStateOf(roundSeconds) }
    var basketXNorm by remember(gameSessionKey) { mutableFloatStateOf(0.5f) }
    var isGameOver by remember(gameSessionKey) { mutableStateOf(false) }
    var rewardResult by remember(gameSessionKey) { mutableStateOf<RoundRewardResult?>(null) }
    var confettiKey by remember(gameSessionKey) { mutableIntStateOf(0) }
    var caughtHealthy by remember(gameSessionKey) { mutableIntStateOf(0) }
    var caughtRotten by remember(gameSessionKey) { mutableIntStateOf(0) }

    val fruits = remember(gameSessionKey) { mutableStateListOf<FallingFruit>() }
    val popTexts = remember(gameSessionKey) { mutableStateListOf<PopText>() }
    val particles = remember(gameSessionKey) { mutableStateListOf<CatchParticle>() }
    var nextId by remember(gameSessionKey) { mutableIntStateOf(1) }
    var frameTick by remember(gameSessionKey) { mutableLongStateOf(0L) }

    // Countdown timer
    LaunchedEffect(gameSessionKey, isGameOver) {
        if (isGameOver) return@LaunchedEffect
        while (timeLeft > 0 && lives > 0 && !isGameOver) {
            delay(1000L)
            timeLeft--
        }
        if (!isGameOver) {
            isGameOver = true
        }
    }

    // Complete & save reward when game ends
    LaunchedEffect(isGameOver, gameSessionKey) {
        if (isGameOver && rewardResult == null) {
            val stars = when {
                score >= (if (ageMode == AgeMode.AGE_4_6) 90 else 130) -> 3
                score >= (if (ageMode == AgeMode.AGE_4_6) 45 else 70) -> 2
                else -> 1
            }
            val coins = (score / 4).coerceIn(10, 80)
            confettiKey++
            rewardResult = onComplete(score, stars, coins, caughtRotten == 0 && caughtHealthy >= 6)
        }
    }

    // Smooth 60fps Canvas game loop
    LaunchedEffect(gameSessionKey, isGameOver) {
        if (isGameOver) return@LaunchedEffect
        audio.speak("Catch the yummy fruits!")
        var lastNanos = 0L
        var spawnTimer = 0.2f
        val healthyPool = listOf(
            FruitKind.APPLE, FruitKind.BANANA, FruitKind.ORANGE,
            FruitKind.STRAWBERRY, FruitKind.GRAPES, FruitKind.WATERMELON, FruitKind.PEAR
        )
        while (!isGameOver) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                lastNanos = now

                spawnTimer -= dt
                if (spawnTimer <= 0f) {
                    val roll = Random.nextFloat()
                    val rottenChance = if (ageMode == AgeMode.AGE_4_6) 0.16f else 0.25f
                    val kind = when {
                        roll < 0.08f -> FruitKind.GOLDEN_STAR
                        roll < 0.08f + rottenChance -> FruitKind.ROTTEN_APPLE
                        else -> healthyPool[Random.nextInt(healthyPool.size)]
                    }
                    val baseSpeed = if (ageMode == AgeMode.AGE_4_6) 0.24f else 0.34f
                    fruits.add(
                        FallingFruit(
                            id = nextId++,
                            kind = kind,
                            xNorm = 0.10f + Random.nextFloat() * 0.80f,
                            yNorm = -0.06f,
                            speedNorm = baseSpeed + Random.nextFloat() * 0.11f,
                            rotation = Random.nextFloat() * 360f,
                            rotSpeed = (Random.nextFloat() - 0.5f) * 90f
                        )
                    )
                    spawnTimer = if (ageMode == AgeMode.AGE_4_6) {
                        0.85f + Random.nextFloat() * 0.45f
                    } else {
                        0.58f + Random.nextFloat() * 0.35f
                    }
                }

                val basketY = 0.84f
                val iter = fruits.iterator()
                while (iter.hasNext()) {
                    val f = iter.next()
                    f.yNorm += f.speedNorm * dt
                    f.rotation += f.rotSpeed * dt

                    val hitX = abs(f.xNorm - basketXNorm) < (basketWidthNorm * 0.62f)
                    val hitY = f.yNorm in (basketY - 0.045f)..(basketY + 0.055f)
                    if (hitX && hitY) {
                        iter.remove()
                        if (f.kind.isRotten) {
                            combo = 0
                            caughtRotten++
                            lives = (lives - 1).coerceAtLeast(0)
                            score = (score + f.kind.points).coerceAtLeast(0)
                            audio.playRottenBoop()
                            audio.speakRetry()
                            popTexts.add(PopText(nextId++, "Yucky!", f.xNorm, basketY - 0.06f, CoralAlert))
                        } else {
                            combo++
                            caughtHealthy++
                            val bonus = if (combo >= 4) 5 else 0
                            val gained = f.kind.points + bonus
                            score += gained
                            audio.playCatchFruit(f.kind.isGolden)
                            if (f.kind.isGolden || combo % 5 == 0) {
                                audio.speakPraise()
                            }
                            popTexts.add(
                                PopText(
                                    nextId++,
                                    if (f.kind.isGolden) "+$gained ★" else "+$gained",
                                    f.xNorm,
                                    basketY - 0.07f,
                                    if (f.kind.isGolden) Color(0xFFFF9800) else MeadowGreenDark
                                )
                            )
                            val pColor = if (f.kind.isGolden) SunGold else Color(0xFFFF5E8E)
                            repeat(7) {
                                particles.add(
                                    CatchParticle(
                                        xNorm = f.xNorm,
                                        yNorm = basketY,
                                        vx = (Random.nextFloat() - 0.5f) * 0.55f,
                                        vy = -0.18f - Random.nextFloat() * 0.35f,
                                        color = pColor
                                    )
                                )
                            }
                        }
                    } else if (f.yNorm > 1.08f) {
                        iter.remove()
                    }
                }

                // Update pop texts
                val pIter = popTexts.iterator()
                while (pIter.hasNext()) {
                    val p = pIter.next()
                    p.life -= dt * 1.4f
                    if (p.life <= 0f) pIter.remove()
                }
                // Update particles
                val cIter = particles.iterator()
                while (cIter.hasNext()) {
                    val c = cIter.next()
                    c.life -= dt * 2.1f
                    if (c.life <= 0f) cIter.remove()
                }

                if (lives <= 0) {
                    isGameOver = true
                }
                frameTick++
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_forest_orchard_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Interactive Canvas Layer
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isGameOver) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        if (!isGameOver && size.width > 0) {
                            basketXNorm = (basketXNorm + dragAmount / size.width.toFloat())
                                .coerceIn(0.11f, 0.89f)
                        }
                    }
                }
                .pointerInput(isGameOver) {
                    detectTapGestures { offset ->
                        if (!isGameOver && size.width > 0) {
                            basketXNorm = (offset.x / size.width.toFloat()).coerceIn(0.11f, 0.89f)
                        }
                    }
                }
        ) {
            // Reading frameTick triggers smooth 60fps redraw of all moving sprites
            @Suppress("UNUSED_EXPRESSION")
            frameTick
            // Draw falling fruits
            val fruitRadius = size.minDimension * 0.068f
            fruits.forEach { f ->
                val fx = f.xNorm * size.width
                val fy = f.yNorm * size.height
                rotate(f.rotation, Offset(fx, fy)) {
                    drawFruit(f.kind, Offset(fx, fy), fruitRadius)
                }
            }
            // Draw particles
            particles.forEach { p ->
                val px = (p.xNorm + p.vx * (1f - p.life)) * size.width
                val py = (p.yNorm + p.vy * (1f - p.life)) * size.height
                drawCircle(
                    color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                    radius = 12f * p.life.coerceAtLeast(0.2f),
                    center = Offset(px, py)
                )
            }
            // Draw basket
            val bw = size.width * basketWidthNorm
            val bh = bw * 0.56f
            drawBasket(
                center = Offset(basketXNorm * size.width, size.height * 0.84f),
                width = bw,
                height = bh
            )
        }

        // Floating score popups (+10, +35 ★, Yucky!)
        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION")
            frameTick
            val maxW = maxWidth
            val maxH = maxHeight
            popTexts.forEach { pop ->
                val yOffset = maxH * (pop.yNorm - (1f - pop.life) * 0.08f)
                val xOffset = (maxW * pop.xNorm - 36.dp).coerceIn(8.dp, (maxW - 88.dp).coerceAtLeast(8.dp))
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(
                        start = xOffset,
                        top = yOffset.coerceAtLeast(64.dp)
                    )
                ) {
                    Text(
                        text = pop.text,
                        style = MaterialTheme.typography.headlineSmall,
                        color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f))
                    )
                }
            }
        }

        // Top HUD + Lives & Timer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            GameTopHud(
                title = GameMode.FRUIT_CATCHER.title,
                scoreText = "$score",
                soundEnabled = soundEnabled,
                onHome = onHome,
                onRestart = { gameSessionKey++ },
                onToggleSound = onToggleSound,
                trailingBadge = {
                    Surface(shape = CircleShape, color = WhiteGlass, shadowElevation = 3.dp) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, null, tint = InkDark, modifier = Modifier.size(16.dp))
                            Text("${timeLeft}s", style = MaterialTheme.typography.labelLarge, color = InkDark)
                        }
                    }
                }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = WhiteGlass) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        repeat(3) { idx ->
                            Icon(
                                imageVector = if (idx < lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Heart",
                                tint = CoralAlert,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (combo >= 3) {
                    Surface(shape = CircleShape, color = SunGold) {
                        Text(
                            text = "Combo x$combo!",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Bottom helper hint
        if (!isGameOver && caughtHealthy == 0) {
            Surface(
                shape = CircleShape,
                color = WhiteGlass,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 18.dp)
            ) {
                Text(
                    text = "Slide the basket to catch yummy fruits!",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = InkDark,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Round Complete Overlay
        val reward = rewardResult
        if (isGameOver && reward != null) {
            RoundCompleteDialog(
                title = if (lives <= 0) "Great Try!" else "Yummy Harvest!",
                score = score,
                reward = reward,
                subtitle = "You caught $caughtHealthy healthy fruits!",
                onPlayAgain = { gameSessionKey++ },
                onWorlds = onWorlds,
                confettiKey = confettiKey
            )
        }
    }
}
