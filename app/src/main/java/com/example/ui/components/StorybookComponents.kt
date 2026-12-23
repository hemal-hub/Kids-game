package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BadgeType
import com.example.data.RoundRewardResult
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblePink
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.OverlayScrim
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.TangerinePlay
import com.example.ui.theme.TangerineShadow
import com.example.ui.theme.WhiteGlass
import kotlin.random.Random

/**
 * Tactile chunky toy-style button with bottom 3D extrusion and spring bounce.
 */
@Composable
fun ToyButton(
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    enabled: Boolean = true,
    testTag: String = "",
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "toy_btn_scale"
    )
    val baseColor = if (enabled) containerColor else containerColor.copy(alpha = 0.5f)
    val lipColor = if (enabled) shadowColor else shadowColor.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .scale(scale)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(cornerRadius))
            .background(lipColor)
            .padding(bottom = if (pressed) 2.dp else 6.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .background(baseColor)
            .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(cornerRadius))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.4f)),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun CurrencyPill(
    stars: Int,
    coins: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(WhiteGlass)
            .border(2.dp, Color.White, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Stars",
                tint = SunGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$stars",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Coins",
                tint = TangerinePlay,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$coins",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun GameTopHud(
    title: String,
    scoreText: String,
    soundEnabled: Boolean,
    onHome: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
    trailingBadge: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundHudIconButton(
                onClick = onHome,
                contentDescription = stringResource(R.string.cd_home_button),
                background = WhiteGlass,
                tint = SkyDark,
                testTag = "hud_home_button"
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(24.dp))
            }
            RoundHudIconButton(
                onClick = onRestart,
                contentDescription = stringResource(R.string.cd_restart_button),
                background = WhiteGlass,
                tint = TangerineShadow,
                testTag = "hud_restart_button"
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(24.dp))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
                maxLines = 1
            )
            Surface(
                shape = CircleShape,
                color = CreamCard,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = SunGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (trailingBadge != null) {
                trailingBadge()
            }
            RoundHudIconButton(
                onClick = onToggleSound,
                contentDescription = stringResource(R.string.cd_sound_toggle),
                background = if (soundEnabled) WhiteGlass else Color(0xFFFFE5E5),
                tint = if (soundEnabled) MeadowGreenDark else Color(0xFFD32F2F),
                testTag = "hud_sound_button"
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun RoundHudIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    background: Color,
    tint: Color,
    testTag: String = "",
    icon: @Composable () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = background,
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        IconButton(onClick = onClick) {
            Box(contentAlignment = Alignment.Center) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides tint
                ) {
                    icon()
                }
            }
        }
    }
}

@Composable
fun SimpleBackHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        RoundHudIconButton(
            onClick = onBack,
            contentDescription = stringResource(R.string.cd_back_button),
            background = WhiteGlass,
            tint = InkDark,
            testTag = "back_button"
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(24.dp))
        }
        Surface(
            shape = CircleShape,
            color = WhiteGlass,
            shadowElevation = 4.dp
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }
        if (trailing != null) {
            trailing()
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = if (i <= stars) "Earned star" else "Empty star",
                tint = if (i <= stars) SunGold else Color(0xFFD5DFEC),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val rotation: Float,
    val rotSpeed: Float
)

@Composable
fun ConfettiOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0) return
    val colors = remember { listOf(SunGold, TangerinePlay, BubblePink, SkyBright, MeadowGreen, BerryPurple) }
    val pieces = remember(triggerKey) {
        List(56) {
            val rnd = Random(triggerKey * 1000 + it)
            ConfettiPiece(
                x = rnd.nextFloat(),
                y = -rnd.nextFloat() * 0.25f,
                vx = (rnd.nextFloat() - 0.5f) * 0.22f,
                vy = 0.28f + rnd.nextFloat() * 0.48f,
                size = 10f + rnd.nextFloat() * 14f,
                color = colors[it % colors.size],
                rotation = rnd.nextFloat() * 360f,
                rotSpeed = (rnd.nextFloat() - 0.5f) * 320f
            )
        }
    }
    var elapsed by remember(triggerKey) { mutableFloatStateOf(0f) }

    LaunchedEffect(triggerKey) {
        var last = 0L
        while (elapsed < 3.4f) {
            withFrameNanos { now ->
                if (last != 0L) {
                    elapsed += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                last = now
            }
        }
    }

    if (elapsed < 3.4f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val alpha = (1f - ((elapsed - 2.3f) / 1.1f)).coerceIn(0f, 1f)
            pieces.forEach { p ->
                val px = (p.x + p.vx * elapsed) * size.width
                val py = (p.y + p.vy * elapsed) * size.height
                if (py in -30f..(size.height + 30f)) {
                    rotate(p.rotation + p.rotSpeed * elapsed, Offset(px, py)) {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(px - p.size / 2f, py - p.size / 3f),
                            size = androidx.compose.ui.geometry.Size(p.size, p.size * 0.65f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoundCompleteDialog(
    title: String,
    score: Int,
    reward: RoundRewardResult,
    subtitle: String,
    onPlayAgain: () -> Unit,
    onWorlds: () -> Unit,
    confettiKey: Int
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OverlayScrim),
        contentAlignment = Alignment.Center
    ) {
        ConfettiOverlay(triggerKey = confettiKey)
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = CreamCard,
            shadowElevation = 12.dp,
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .border(4.dp, SunGold, RoundedCornerShape(32.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall,
                    color = InkDark,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                StarRatingRow(stars = reward.earnedStars, starSize = 46.dp)
                Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFFFF4D6)) {
                        Text(
                            text = "Score: $score",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFE8FCEB)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = TangerinePlay, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "+${reward.earnedCoins + reward.bonusDailyCoins}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MeadowGreenDark
                            )
                        }
                    }
                }

                if (reward.bonusDailyCoins > 0) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Daily Adventure Bonus: +${reward.bonusDailyCoins} coins!",
                        style = MaterialTheme.typography.labelLarge,
                        color = BubblePink
                    )
                }

                if (reward.newlyUnlockedBadges.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "New Badge: ${reward.newlyUnlockedBadges.joinToString { it.title }}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BerryPurple,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToyButton(
                        onClick = onWorlds,
                        containerColor = SkyBright,
                        shadowColor = SkyDark,
                        modifier = Modifier.weight(1f),
                        testTag = "result_worlds_button"
                    ) {
                        Text(
                            text = stringResource(R.string.action_worlds),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = Color.White
                        )
                    }
                    ToyButton(
                        onClick = onPlayAgain,
                        containerColor = MeadowGreen,
                        shadowColor = MeadowGreenDark,
                        modifier = Modifier.weight(1f),
                        testTag = "result_play_again_button"
                    ) {
                        Text(
                            text = stringResource(R.string.action_play_again),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
