package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppScreen
import com.example.data.GameMode
import com.example.ui.components.CompanionSprite
import com.example.ui.components.CurrencyPill
import com.example.ui.components.RoundHudIconButton
import com.example.ui.components.ToyButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.BubblePink
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.TangerinePlay
import com.example.ui.theme.TangerineShadow
import com.example.ui.theme.WhiteGlass
import com.example.viewmodel.AppUiState

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onPlayClick: () -> Unit,
    onOpenDaily: (GameMode) -> Unit,
    onOpenRewards: () -> Unit,
    onOpenParents: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "home_idle")
    val bobOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "mascot_bob"
    )
    val playPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "play_pulse"
    )

    val soundOn = uiState.profile.sfxEnabled || uiState.profile.voiceEnabled
    val musicOn = uiState.profile.musicEnabled
    val dailyMode = GameMode.entries.firstOrNull { it.id == uiState.dailyChallenge?.modeId } ?: GameMode.FRUIT_CATCHER
    val dailyDone = uiState.dailyChallenge?.completed == true

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_home_world_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Soft sunlit scrim for crisp text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.25f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Stars/Coins + Sound/Music quick toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CurrencyPill(
                    stars = uiState.profile.totalStars,
                    coins = uiState.profile.totalCoins
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundHudIconButton(
                        onClick = onToggleMusic,
                        contentDescription = stringResource(R.string.cd_music_toggle),
                        background = if (musicOn) WhiteGlass else Color(0xFFFFE7E7),
                        tint = if (musicOn) BerryPurpleDark else Color(0xFFC62828),
                        testTag = "home_music_button"
                    ) {
                        Icon(
                            imageVector = if (musicOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = null,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    RoundHudIconButton(
                        onClick = onToggleSound,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        background = if (soundOn) WhiteGlass else Color(0xFFFFE7E7),
                        tint = if (soundOn) MeadowGreenDark else Color(0xFFC62828),
                        testTag = "home_sound_button"
                    ) {
                        Icon(
                            imageVector = if (soundOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = null,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Storybook Title Card
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = WhiteGlass,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .border(3.dp, Color.White, RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.app_full_title),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 31.sp, lineHeight = 36.sp),
                        color = InkDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = SunGold
                    ) {
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Friendly floating active companion
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .offset(y = bobOffset.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.72f))
                        .border(4.dp, Color.White, CircleShape)
                )
                CompanionSprite(
                    companionId = uiState.activeCompanion,
                    modifier = Modifier.size(152.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = WhiteGlass,
                shadowElevation = 3.dp
            ) {
                Text(
                    text = "Hi! I'm ${uiState.activeCompanion.displayName} • ${uiState.ageMode.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            // Giant Bouncy PLAY Button
            ToyButton(
                onClick = onPlayClick,
                containerColor = TangerinePlay,
                shadowColor = TangerineShadow,
                cornerRadius = 32.dp,
                testTag = "play_button",
                modifier = Modifier
                    .scale(playPulse)
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(78.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_play),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, letterSpacing = 1.5.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Daily Adventure Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = WhiteGlass,
                shadowElevation = 5.dp,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .border(2.dp, if (dailyDone) MeadowGreen else SunGold, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onOpenDaily(dailyMode) }
                    .testTag("daily_challenge_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (dailyDone) MeadowGreen else SunGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = if (dailyDone) Color.White else InkDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (dailyDone) "Daily Adventure Done!" else "Daily Adventure",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                            color = InkDark
                        )
                        Text(
                            text = if (dailyDone) {
                                "Streak: ${uiState.profile.dailyStreak} day${if (uiState.profile.dailyStreak == 1) "" else "s"} • Come back tomorrow!"
                            } else {
                                "Play ${dailyMode.title} for +${uiState.dailyChallenge?.bonusCoins ?: 45} coins!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMedium
                        )
                    }
                    if (!dailyDone) {
                        Surface(shape = CircleShape, color = BubblePink) {
                            Text(
                                text = "GO",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Secondary navigation buttons: Rewards & Parents
            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToyButton(
                    onClick = onOpenRewards,
                    containerColor = BerryPurple,
                    shadowColor = BerryPurpleDark,
                    cornerRadius = 24.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "rewards_button"
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, null, tint = SunGold, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_rewards),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                            color = Color.White
                        )
                    }
                }
                ToyButton(
                    onClick = onOpenParents,
                    containerColor = SkyBright,
                    shadowColor = SkyDark,
                    cornerRadius = 24.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "parents_button"
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.Settings, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_settings),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
