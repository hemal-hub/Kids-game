package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgeMode
import com.example.data.AnimalKind
import com.example.data.FruitKind
import com.example.data.GameMode
import com.example.ui.components.AlphabetObjectSprite
import com.example.ui.components.AnimalSprite
import com.example.ui.components.CurrencyPill
import com.example.ui.components.FruitSprite
import com.example.ui.components.SimpleBackHeader
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SunGold
import com.example.ui.theme.WhiteGlass
import com.example.viewmodel.AppUiState

@Composable
fun WorldSelectScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSelectAgeMode: (AgeMode) -> Unit,
    onSelectMode: (GameMode) -> Unit
) {
    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_home_world_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.25f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimpleBackHeader(
                title = "Choose a World",
                onBack = onBack,
                trailing = {
                    CurrencyPill(
                        stars = uiState.profile.totalStars,
                        coins = uiState.profile.totalCoins
                    )
                }
            )

            // Age Mode Selector Pill
            AgeModeTogglePill(
                selected = uiState.ageMode,
                onSelect = onSelectAgeMode,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
            ) {
                val columns = if (maxWidth >= 600.dp) 2 else 1
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(GameMode.entries, key = { it.id }) { mode ->
                        WorldPortalCard(
                            mode = mode,
                            bestScore = uiState.bestScoreFor(mode),
                            bestStars = uiState.bestStarsFor(mode),
                            onClick = { onSelectMode(mode) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgeModeTogglePill(
    selected: AgeMode,
    onSelect: (AgeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = WhiteGlass,
        shadowElevation = 4.dp,
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AgeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) SkyBright else Color.Transparent)
                        .clickable { onSelect(mode) }
                        .testTag("age_mode_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else InkMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldPortalCard(
    mode: GameMode,
    bestScore: Int,
    bestStars: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(mode.darkAccent)
            .padding(bottom = 6.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(CreamCard)
            .border(3.dp, mode.accent, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.id}")
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(mode.accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                when (mode) {
                    GameMode.FRUIT_CATCHER -> FruitSprite(FruitKind.APPLE, Modifier.size(58.dp))
                    GameMode.MATH_CHALLENGE -> Text(
                        text = "1+2",
                        style = MaterialTheme.typography.headlineMedium,
                        color = mode.darkAccent
                    )
                    GameMode.ANIMAL_QUIZ -> AnimalSprite(AnimalKind.PANDA, Modifier.size(62.dp))
                    GameMode.ALPHABET_ADVENTURE -> AlphabetObjectSprite('A', mode.accent, Modifier.size(58.dp))
                    GameMode.MEMORY_MATCH -> Text(
                        text = "★?",
                        style = MaterialTheme.typography.displaySmall,
                        color = mode.darkAccent
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.worldName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = mode.darkAccent,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark
                )
                Text(
                    text = mode.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMedium
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StarRatingRow(stars = bestStars, starSize = 20.dp)
                    if (bestScore > 0) {
                        Text(
                            text = "Best: $bestScore",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkDark
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = mode.accent
            ) {
                Text(
                    text = "GO",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}
