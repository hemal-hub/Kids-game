package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgeMode
import com.example.ui.components.SimpleBackHeader
import com.example.ui.components.ToyButton
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralAlertDark
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SunGold
import com.example.ui.theme.WhiteGlass
import com.example.viewmodel.AppUiState
import kotlin.random.Random

@Composable
fun ParentSettingsScreen(
    uiState: AppUiState,
    feedbackMessage: String?,
    onBack: () -> Unit,
    onSetAgeMode: (AgeMode) -> Unit,
    onUpdateAudio: (voice: Boolean?, sfx: Boolean?, music: Boolean?, rate: Float?) -> Unit,
    onResetProgress: () -> Unit,
    onDismissFeedback: () -> Unit
) {
    BackHandler(onBack = onBack)

    var gateUnlocked by remember { mutableStateOf(false) }
    var gateA by remember { mutableIntStateOf(Random.nextInt(4, 9)) }
    var gateB by remember { mutableIntStateOf(Random.nextInt(3, 8)) }
    var gateError by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val gateOptions = remember(gateA, gateB) {
        val correct = gateA * gateB
        val set = mutableSetOf(correct)
        while (set.size < 3) {
            set.add((correct + Random.nextInt(-6, 7)).coerceAtLeast(6))
        }
        set.shuffled()
    }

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
                .background(Color.White.copy(alpha = 0.50f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimpleBackHeader(title = "Parents Corner", onBack = onBack)

            if (!gateUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = CreamCard,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .border(3.dp, SkyBright, RoundedCornerShape(32.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(SunGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = InkDark, modifier = Modifier.size(32.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Grown-Ups Only",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkDark
                            )
                            Text(
                                text = "Solve this quick puzzle to open settings:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "$gateA × $gateB = ?",
                                style = MaterialTheme.typography.displayMedium,
                                color = SkyDark
                            )
                            if (gateError) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Oops! Try another answer.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CoralAlert
                                )
                            }
                            Spacer(Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                gateOptions.forEach { option ->
                                    ToyButton(
                                        onClick = {
                                            if (option == gateA * gateB) {
                                                gateUnlocked = true
                                                gateError = false
                                            } else {
                                                gateError = true
                                            }
                                        },
                                        containerColor = SkyBright,
                                        shadowColor = SkyDark,
                                        modifier = Modifier.weight(1f),
                                        testTag = "gate_option_$option"
                                    ) {
                                        Text(
                                            text = "$option",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (feedbackMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MeadowGreen,
                            modifier = Modifier.fillMaxWidth()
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

                    // Age Mode Card
                    Surface(shape = RoundedCornerShape(26.dp), color = WhiteGlass, shadowElevation = 4.dp) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("Learning Level", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                            Text("Adjust difficulty across all five mini-games.", style = MaterialTheme.typography.bodyMedium, color = InkMedium)
                            Spacer(Modifier.height(10.dp))
                            AgeModeTogglePill(
                                selected = uiState.ageMode,
                                onSelect = onSetAgeMode
                            )
                        }
                    }

                    // Audio & Voice Card
                    Surface(shape = RoundedCornerShape(26.dp), color = WhiteGlass, shadowElevation = 4.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Sound & Voice", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                            SettingToggleRow(
                                label = "Voice Encouragement",
                                subtitle = "Spoken praise, ABCs & animal names",
                                checked = uiState.profile.voiceEnabled,
                                onCheckedChange = { onUpdateAudio(it, null, null, null) }
                            )
                            SettingToggleRow(
                                label = "Sound Effects",
                                subtitle = "Playful chimes, pops & animal sounds",
                                checked = uiState.profile.sfxEnabled,
                                onCheckedChange = { onUpdateAudio(null, it, null, null) }
                            )
                            SettingToggleRow(
                                label = "Background Music",
                                subtitle = "Gentle looping music-box melody",
                                checked = uiState.profile.musicEnabled,
                                onCheckedChange = { onUpdateAudio(null, null, it, null) }
                            )
                            Column {
                                Text(
                                    text = "Voice Speed: ${String.format("%.1fx", uiState.profile.speechRate)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark
                                )
                                Slider(
                                    value = uiState.profile.speechRate,
                                    onValueChange = { onUpdateAudio(null, null, null, it) },
                                    valueRange = 0.7f..1.25f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = SkyBright,
                                        activeTrackColor = SkyBright
                                    )
                                )
                            }
                        }
                    }

                    // Privacy & Safety Info
                    Surface(shape = RoundedCornerShape(26.dp), color = WhiteGlass, shadowElevation = 4.dp) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("Safe & Offline", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "All stars, badges, coins, and learning progress stay privately on this device. Zero ads, zero accounts, and zero internet required.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMedium
                            )
                            Spacer(Modifier.height(14.dp))
                            ToyButton(
                                onClick = {
                                    onDismissFeedback()
                                    showResetConfirm = true
                                },
                                containerColor = CoralAlert,
                                shadowColor = CoralAlertDark,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "reset_progress_button"
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Refresh, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text(
                                        text = " Reset All Progress",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset all progress?") },
            text = { Text("This clears all saved stars, coins, badges, unlocked friends, and high scores on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                }) {
                    Text("Reset", color = CoralAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkMedium)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MeadowGreen)
        )
    }
}
