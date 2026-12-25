package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavingsTileEntity
import com.example.data.local.TileStatus
import com.example.ui.DreamVaultUiState
import com.example.ui.GridFilter
import com.example.ui.components.StatusPill
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralMissed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVault
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SlateDim
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SlateTileBg
import com.example.util.DateUtils
import com.example.util.InrFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridScreen(
    state: DreamVaultUiState,
    onUpdateTileStatus: (Int, TileStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedFilter by remember { mutableStateOf(GridFilter.ALL) }
    var selectedRangeIndex by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTile by remember { mutableStateOf<SavingsTileEntity?>(null) }

    val ranges = listOf(
        "All (365)" to (1..365),
        "₹1–100" to (1..100),
        "₹101–200" to (101..200),
        "₹201–300" to (201..300),
        "₹301–365" to (301..365)
    )

    val filteredTiles = remember(state.tiles, selectedFilter, selectedRangeIndex, searchQuery) {
        val activeRange = ranges[selectedRangeIndex].second
        val numericQuery = searchQuery.trim().toIntOrNull()
        state.tiles.filter { tile ->
            val matchesStatus = when (selectedFilter) {
                GridFilter.ALL -> true
                GridFilter.SAVED -> tile.tileStatus == TileStatus.SAVED
                GridFilter.PENDING -> tile.tileStatus == TileStatus.PENDING
                GridFilter.MISSED -> tile.tileStatus == TileStatus.MISSED
            }
            val matchesRange = if (numericQuery != null) true else tile.dayNumber in activeRange
            val matchesSearch = if (searchQuery.isBlank()) true
            else tile.dayNumber.toString().contains(searchQuery.trim())
            matchesStatus && matchesRange && matchesSearch
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "365-Day Savings Grid",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tap any tile to swap & save out of order",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    label = InrFormatter.format(state.totalSaved),
                    color = MetallicGold,
                    containerColor = MetallicGoldContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { input ->
                    if (input.length <= 3 && input.all { it.isDigit() }) {
                        searchQuery = input
                    }
                },
                placeholder = { Text("Jump to amount (e.g. 350)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search amount",
                        tint = MetallicGold
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = HairlineBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("grid_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GridFilter.entries.forEach { filter ->
                    val label = when (filter) {
                        GridFilter.ALL -> "All (${state.tiles.size})"
                        GridFilter.SAVED -> "Saved (${state.completedDaysCount})"
                        GridFilter.PENDING -> "Pending (${365 - state.completedDaysCount - state.missedDaysCount})"
                        GridFilter.MISSED -> "Missed (${state.missedDaysCount})"
                    }
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(label) },
                        modifier = Modifier.height(48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGoldContainer,
                            selectedLabelColor = MetallicGold,
                            containerColor = ObsidianCard,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = MetallicGold.copy(alpha = 0.6f)
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ranges.forEachIndexed { index, (label, _) ->
                    val isSelected = selectedRangeIndex == index
                    Surface(
                        onClick = { selectedRangeIndex = index },
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) EmeraldContainer else ObsidianCard,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldVault.copy(alpha = 0.55f) else HairlineBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) EmeraldVault else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (filteredTiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tiles match this filter.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 68.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredTiles,
                        key = { it.dayNumber }
                    ) { tile ->
                        SavingsTileCell(
                            tile = tile,
                            isTodayChallenge = tile.dayNumber == state.currentChallengeDay,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTile = tile
                            }
                        )
                    }
                }
            }
        }
    }

    selectedTile?.let { tile ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedTile = null },
            sheetState = sheetState,
            containerColor = ObsidianCard
        ) {
            TileActionSheetContent(
                tile = tile,
                isTodayChallenge = tile.dayNumber == state.currentChallengeDay,
                onMarkSaved = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onUpdateTileStatus(tile.dayNumber, TileStatus.SAVED)
                    selectedTile = null
                },
                onMarkMissed = {
                    onUpdateTileStatus(tile.dayNumber, TileStatus.MISSED)
                    selectedTile = null
                },
                onMarkPending = {
                    onUpdateTileStatus(tile.dayNumber, TileStatus.PENDING)
                    selectedTile = null
                }
            )
        }
    }
}

@Composable
private fun SavingsTileCell(
    tile: SavingsTileEntity,
    isTodayChallenge: Boolean,
    onClick: () -> Unit
) {
    val status = tile.tileStatus
    val bgBrush = when (status) {
        TileStatus.SAVED -> Brush.verticalGradient(
            listOf(EmeraldContainer, EmeraldVault.copy(alpha = 0.22f))
        )
        TileStatus.MISSED -> Brush.verticalGradient(
            listOf(CoralContainer, CoralMissed.copy(alpha = 0.16f))
        )
        TileStatus.PENDING -> Brush.verticalGradient(
            listOf(SlateTileBg, SlateTileBg)
        )
    }

    val borderColor = when {
        status == TileStatus.SAVED -> EmeraldVault.copy(alpha = 0.75f)
        status == TileStatus.MISSED -> CoralMissed.copy(alpha = 0.70f)
        isTodayChallenge -> MetallicGold
        else -> SlateDim.copy(alpha = 0.55f)
    }

    val numberColor = when (status) {
        TileStatus.SAVED -> EmeraldVault
        TileStatus.MISSED -> CoralMissed
        TileStatus.PENDING -> if (isTodayChallenge) MetallicGold else MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = Modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(
                width = if (isTodayChallenge && status == TileStatus.PENDING) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp)
            .testTag("tile_${tile.dayNumber}")
    ) {
        if (status == TileStatus.SAVED) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Saved",
                tint = EmeraldVault,
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.TopEnd)
            )
        } else if (status == TileStatus.MISSED) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Missed",
                tint = CoralMissed,
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.TopEnd)
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "₹${tile.dayNumber}",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = numberColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            val subText = when {
                status == TileStatus.SAVED && tile.savedDateEpochDay != null ->
                    DateUtils.formatShortEpochDay(tile.savedDateEpochDay)
                status == TileStatus.MISSED -> "Missed"
                isTodayChallenge -> "Today"
                else -> "Day ${tile.dayNumber}"
            }
            Text(
                text = subText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = when {
                    status == TileStatus.SAVED -> EmeraldVault.copy(alpha = 0.85f)
                    status == TileStatus.MISSED -> CoralMissed.copy(alpha = 0.85f)
                    isTodayChallenge -> MetallicGold
                    else -> SlateMuted
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TileActionSheetContent(
    tile: SavingsTileEntity,
    isTodayChallenge: Boolean,
    onMarkSaved: () -> Unit,
    onMarkMissed: () -> Unit,
    onMarkPending: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Tile #${tile.dayNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = InrFormatter.format(tile.dayNumber),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MetallicGold
                )
            }

            when (tile.tileStatus) {
                TileStatus.SAVED -> StatusPill("SAVED", EmeraldVault, EmeraldContainer)
                TileStatus.MISSED -> StatusPill("MISSED", CoralMissed, CoralContainer)
                TileStatus.PENDING -> StatusPill(
                    if (isTodayChallenge) "TODAY'S TILE" else "PENDING",
                    if (isTodayChallenge) MetallicGold else SlateMuted,
                    if (isTodayChallenge) MetallicGoldContainer else SlateTileBg
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val infoText = when {
            tile.tileStatus == TileStatus.SAVED && tile.savedDateEpochDay != null ->
                "Logged as saved on ${DateUtils.formatEpochDay(tile.savedDateEpochDay)}."
            else ->
                "Flexible Swap: Cut this ₹${tile.dayNumber} tile today regardless of your day number."
        }
        Text(
            text = infoText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onMarkSaved,
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldVault,
                contentColor = ObsidianBlack
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("tile_action_save")
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Mark as Saved Today (${DateUtils.formatShortEpochDay(DateUtils.todayEpochDay())})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onMarkMissed,
                border = BorderStroke(1.dp, CoralMissed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tile_action_missed")
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralMissed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Missed", color = CoralMissed)
            }

            OutlinedButton(
                onClick = onMarkPending,
                border = BorderStroke(1.dp, HairlineBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tile_action_pending")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pending", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
