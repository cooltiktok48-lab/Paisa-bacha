package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.preferences.ReminderMode
import com.example.ui.DreamVaultUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingVaultRing
import com.example.ui.components.IconCatalog
import com.example.ui.components.LinearGlowProgressBar
import com.example.ui.components.StatBadgeRow
import com.example.ui.components.StatusPill
import com.example.ui.components.formatPercent
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralMissed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVault
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SlateMuted
import com.example.util.DateUtils
import com.example.util.InrFormatter
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: DreamVaultUiState,
    onOpenQuickSave: () -> Unit,
    onNavigateToGrid: () -> Unit,
    onNavigateToRoutines: () -> Unit,
    onNavigateToDreams: () -> Unit,
    onToggleRoutine: (Long, Boolean) -> Unit,
    onDismissBanner: () -> Unit,
    onUpdateChallengeDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showDayAdjustDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeHeader(
                    challengeDay = state.currentChallengeDay,
                    reminderMode = state.preferences.reminderMode,
                    hasSavedToday = state.hasSavedToday,
                    onDayChipClick = { showDayAdjustDialog = true },
                    onModeChipClick = onNavigateToDreams
                )
            }

            item {
                AnimatedVisibility(
                    visible = state.showDeadlineBanner && state.activeBannerMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    state.activeBannerMessage?.let { msg ->
                        DeadlineAlertBanner(
                            headline = msg.headline,
                            body = msg.body,
                            isSavage = state.preferences.reminderMode == ReminderMode.SAVAGE_DESI,
                            onSaveNow = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenQuickSave()
                            },
                            onDismiss = onDismissBanner
                        )
                    }
                }
            }

            item {
                VaultHeroCard(
                    state = state,
                    onOpenGrid = onNavigateToGrid,
                    onOpenQuickSave = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenQuickSave()
                    }
                )
            }

            item {
                ActiveDreamSpotlightCard(
                    state = state,
                    onNavigateToDreams = onNavigateToDreams
                )
            }

            item {
                TodayRoutinePulseCard(
                    state = state,
                    onToggleRoutine = { id, checked ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleRoutine(id, checked)
                    },
                    onNavigateToRoutines = onNavigateToRoutines
                )
            }

            item {
                FlexibleSwapInfoCard(
                    recommendedTile = state.todayRecommendedTile,
                    onOpenGrid = onNavigateToGrid,
                    onOpenQuickSave = onOpenQuickSave
                )
            }
        }
    }

    if (showDayAdjustDialog) {
        AdjustChallengeDayDialog(
            currentDay = state.currentChallengeDay,
            onDismiss = { showDayAdjustDialog = false },
            onConfirm = { newDay ->
                onUpdateChallengeDay(newDay)
                showDayAdjustDialog = false
            }
        )
    }
}

@Composable
private fun HomeHeader(
    challengeDay: Int,
    reminderMode: ReminderMode,
    hasSavedToday: Boolean,
    onDayChipClick: () -> Unit,
    onModeChipClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "DreamVault",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (hasSavedToday) "Vault secured for today" else "365-Day Wealth & Routine Tracker",
                style = MaterialTheme.typography.bodyMedium,
                color = if (hasSavedToday) EmeraldVault else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onModeChipClick,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (reminderMode == ReminderMode.SAVAGE_DESI) CoralContainer else EmeraldContainer,
                border = BorderStroke(
                    1.dp,
                    if (reminderMode == ReminderMode.SAVAGE_DESI) CoralMissed.copy(alpha = 0.45f)
                    else EmeraldVault.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Reminder mode",
                        tint = if (reminderMode == ReminderMode.SAVAGE_DESI) CoralMissed else EmeraldVault,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (reminderMode == ReminderMode.SAVAGE_DESI) "Savage" else "Chill",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (reminderMode == ReminderMode.SAVAGE_DESI) CoralMissed else EmeraldVault
                    )
                }
            }

            Surface(
                onClick = onDayChipClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("day_badge_button"),
                shape = RoundedCornerShape(16.dp),
                color = MetallicGoldContainer,
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Day $challengeDay",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MetallicGold
                    )
                }
            }
        }
    }
}

@Composable
private fun DeadlineAlertBanner(
    headline: String,
    body: String,
    isSavage: Boolean,
    onSaveNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (isSavage) CoralMissed else MetallicGold
    val bg = if (isSavage) CoralContainer else MetallicGoldContainer

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss alert",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSaveNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Save Today's Amount Now",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun VaultHeroCard(
    state: DreamVaultUiState,
    onOpenGrid: () -> Unit,
    onOpenQuickSave: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vault_hero_1798206214529)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(ObsidianCard)
    ) {
        AsyncImage(
            model = R.drawable.img_vault_hero_1798206214529,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.32f)
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBlack.copy(alpha = 0.35f),
                            ObsidianBlack.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            borderColor = MetallicGold.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StatusPill(
                        label = if (state.hasSavedToday) "SAVED TODAY: ${InrFormatter.format(state.todaySavedAmount)}"
                        else "SUGGESTED TODAY: ${InrFormatter.format(state.todayRecommendedTile)}",
                        color = if (state.hasSavedToday) EmeraldVault else MetallicGold,
                        containerColor = if (state.hasSavedToday) EmeraldContainer else MetallicGoldContainer
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Total Vault Saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = InrFormatter.format(state.totalSaved),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MetallicGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "of ${InrFormatter.format(state.totalGoal)} goal",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                GlowingVaultRing(
                    progress = state.progressFraction,
                    size = 124.dp,
                    strokeWidth = 10.dp,
                    centerTopLabel = formatPercent(state.progressFraction),
                    centerBottomLabel = "${state.completedDaysCount}/365"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearGlowProgressBar(progress = state.progressFraction, height = 8.dp)

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBadgeRow(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Completed",
                    value = "${state.completedDaysCount} days",
                    accent = EmeraldVault,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeRow(
                    icon = Icons.Rounded.Schedule,
                    label = "Remaining",
                    value = "${state.remainingDaysCount} days",
                    accent = MetallicGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBadgeRow(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Current Streak",
                    value = "${state.currentStreak} days",
                    accent = MetallicGold,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeRow(
                    icon = Icons.Rounded.ErrorOutline,
                    label = "Missed Tiles",
                    value = "${state.missedDaysCount} tiles",
                    accent = CoralMissed,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenQuickSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MetallicGold,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_quick_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Quick Save",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onOpenGrid,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_open_grid_button")
                ) {
                    Text(
                        text = "365 Grid",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MetallicGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveDreamSpotlightCard(
    state: DreamVaultUiState,
    onNavigateToDreams: () -> Unit
) {
    val active = state.activeDream
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_dream_spotlight"),
        onClick = onNavigateToDreams
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active Dream Goal",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Manage",
                style = MaterialTheme.typography.labelMedium,
                color = MetallicGold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (active == null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MetallicGoldContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconCatalog.dreamIconFor("sparkles"),
                            contentDescription = null,
                            tint = MetallicGold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "No Dream Added Yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Add a goal like iPhone or Setup Upgrade to fuel your Desi Savage reminders.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!active.dream.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = active.dream.imageUri,
                        contentDescription = active.dream.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MetallicGoldContainer,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f)),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IconCatalog.dreamIconFor(active.dream.iconKey),
                                contentDescription = active.dream.name,
                                tint = MetallicGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = active.dream.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (active.isUnlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Unlocked",
                                tint = EmeraldVault,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "${InrFormatter.format(active.currentSaved)} / ${InrFormatter.format(active.dream.targetAmount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = formatPercent(active.progressFraction),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (active.isUnlocked) EmeraldVault else MetallicGold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            LinearGlowProgressBar(
                progress = active.progressFraction,
                startColor = MetallicGold,
                endColor = EmeraldVault
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (active.isUnlocked) "Vault unlocked! You can afford ${active.dream.name}!"
                else "${InrFormatter.format(active.remainingAmount)} more to unlock ${active.dream.name}",
                style = MaterialTheme.typography.labelMedium,
                color = if (active.isUnlocked) EmeraldVault else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayRoutinePulseCard(
    state: DreamVaultUiState,
    onToggleRoutine: (Long, Boolean) -> Unit,
    onNavigateToRoutines: () -> Unit
) {
    val doneCount = state.todayRoutines.count { it.completedToday }
    val totalCount = state.todayRoutines.size

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Today's Duties",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = DateUtils.formatEpochDay(DateUtils.todayEpochDay()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                onClick = onNavigateToRoutines,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = if (totalCount > 0 && doneCount == totalCount) EmeraldContainer else ObsidianBlack.copy(alpha = 0.45f)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (totalCount == 0) "Add Duties" else "$doneCount / $totalCount Done",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (totalCount > 0 && doneCount == totalCount) EmeraldVault else MetallicGold
                    )
                }
            }
        }

        if (state.todayRoutines.isEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Build daily discipline alongside your savings. Tap Add Duties to start your checklist.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            state.todayRoutines.take(4).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleRoutine(item.routine.id, !item.completedToday) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (item.completedToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (item.completedToday) "Completed" else "Pending",
                        tint = if (item.completedToday) EmeraldVault else SlateMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = item.routine.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (item.completedToday) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (state.todayRoutines.size > 4) {
                TextButton(
                    onClick = onNavigateToRoutines,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("View all ${state.todayRoutines.size} duties", color = MetallicGold)
                }
            }
        }
    }
}

@Composable
private fun FlexibleSwapInfoCard(
    recommendedTile: Int,
    onOpenGrid: () -> Unit,
    onOpenQuickSave: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = EmeraldVault.copy(alpha = 0.25f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldContainer,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = EmeraldVault
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Flexible Swap System",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Got ₹350 today instead of ${InrFormatter.format(recommendedTile)}? Cut ₹350 now and come back for smaller tiles anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onOpenGrid,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldVault.copy(alpha = 0.45f))
            ) {
                Text("Browse 365 Tiles", color = EmeraldVault)
            }
            OutlinedButton(
                onClick = onOpenQuickSave,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
            ) {
                Text("Enter Amount", color = MetallicGold)
            }
        }
    }
}

@Composable
private fun AdjustChallengeDayDialog(
    currentDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var sliderValue by remember(currentDay) { mutableFloatStateOf(currentDay.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Set Current Challenge Day", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                Text(
                    text = "Day ${sliderValue.roundToInt()} of 365 (${InrFormatter.format(sliderValue.roundToInt())})",
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    color = MetallicGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Already mid-way through your 365-day challenge? Sync your current day number here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 1f..365f,
                    colors = SliderDefaults.colors(
                        thumbColor = MetallicGold,
                        activeTrackColor = MetallicGold
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(sliderValue.roundToInt()) },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = ObsidianBlack)
            ) {
                Text("Save Day")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
