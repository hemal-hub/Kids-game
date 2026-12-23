package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BadgeType
import com.example.data.CompanionId
import com.example.data.GameMode
import com.example.ui.components.CompanionSprite
import com.example.ui.components.SimpleBackHeader
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SunGold
import com.example.ui.theme.TangerinePlay
import com.example.ui.theme.WhiteGlass
import com.example.viewmodel.AppUiState

@Composable
fun RewardsScreen(
    uiState: AppUiState,
    feedbackMessage: String?,
    onBack: () -> Unit,
    onCompanionClick: (CompanionId) -> Unit,
    onDismissFeedback: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_castle_garden_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.42f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimpleBackHeader(title = "Rewards & Friends", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (feedbackMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MeadowGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDismissFeedback() }
                    ) {
                        Text(
                            text = feedbackMessage,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Progress Dashboard Summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Stars",
                        value = "${uiState.profile.totalStars}",
                        iconColor = SunGold,
                        icon = { Icon(Icons.Rounded.Star, null, tint = SunGold, modifier = Modifier.size(28.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Coins",
                        value = "${uiState.profile.totalCoins}",
                        iconColor = TangerinePlay,
                        icon = { Icon(Icons.Rounded.MonetizationOn, null, tint = TangerinePlay, modifier = Modifier.size(28.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Streak",
                        value = "${uiState.profile.dailyStreak}d",
                        iconColor = Color(0xFFFF5E5E),
                        icon = { Icon(Icons.Rounded.LocalFireDepartment, null, tint = Color(0xFFFF5E5E), modifier = Modifier.size(28.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Cartoon Companions Unlock & Select
                SectionCard(title = "Cartoon Friends") {
                    Text(
                        text = "Use your shiny coins to unlock new adventure buddies!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    CompanionId.entries.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { companion ->
                                val unlocked = companion in uiState.unlockedCompanions
                                val active = uiState.activeCompanion == companion
                                CompanionCard(
                                    companion = companion,
                                    unlocked = unlocked,
                                    active = active,
                                    canAfford = uiState.profile.totalCoins >= companion.costCoins,
                                    onClick = { onCompanionClick(companion) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }

                // Scoreboard
                SectionCard(title = "Scoreboard (${uiState.ageMode.label})") {
                    val exploredLetters = uiState.alphabetProgress.values.count { it.explored }
                    GameMode.entries.forEach { mode ->
                        val best = uiState.bestScoreFor(mode)
                        val stars = uiState.bestStarsFor(mode)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.title, style = MaterialTheme.typography.titleMedium, color = InkDark)
                                Text(
                                    text = if (mode == GameMode.ALPHABET_ADVENTURE) {
                                        "$exploredLetters / 26 letters explored"
                                    } else {
                                        "Best Score: $best"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMedium
                                )
                            }
                            StarRatingRow(stars = stars, starSize = 22.dp)
                        }
                    }
                }

                // Collectible Badges
                SectionCard(title = "Badges (${uiState.badges.size}/${BadgeType.entries.size})") {
                    BadgeType.entries.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { badge ->
                                val earned = badge in uiState.badges
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (earned) badge.color.copy(alpha = 0.16f) else Color(0xFFF2F5F9),
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (earned) 1f else 0.68f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(if (earned) badge.color else Color(0xFFD5DFEC)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkDark,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMedium,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    iconColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = WhiteGlass,
        shadowElevation = 4.dp,
        modifier = modifier.border(2.dp, iconColor.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon()
            Text(value, style = MaterialTheme.typography.headlineMedium, color = InkDark)
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkMedium)
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = WhiteGlass,
        shadowElevation = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = InkDark)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun CompanionCard(
    companion: CompanionId,
    unlocked: Boolean,
    active: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        active -> MeadowGreen
        unlocked -> SkyBright.copy(alpha = 0.5f)
        canAfford -> SunGold
        else -> Color(0xFFD5DFEC)
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CreamCard,
        modifier = modifier
            .border(3.dp, borderColor, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("companion_card_${companion.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .alpha(if (unlocked) 1f else 0.55f),
                contentAlignment = Alignment.Center
            ) {
                CompanionSprite(companion, Modifier.fillMaxSize())
            }
            Text(
                text = companion.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = companion.title,
                style = MaterialTheme.typography.bodySmall,
                color = InkMedium
            )
            Spacer(Modifier.height(6.dp))
            when {
                active -> Surface(shape = CircleShape, color = MeadowGreen) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Active", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                unlocked -> Surface(shape = CircleShape, color = SkyBright) {
                    Text(
                        text = "Pick Me",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                else -> Surface(
                    shape = CircleShape,
                    color = if (canAfford) SunGold else Color(0xFFE5ECF4)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = if (canAfford) InkDark else InkMedium, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${companion.costCoins}", style = MaterialTheme.typography.labelSmall, color = if (canAfford) InkDark else InkMedium)
                    }
                }
            }
        }
    }
}
