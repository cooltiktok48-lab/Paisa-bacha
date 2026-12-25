package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TileStatus
import com.example.ui.DreamVaultUiState
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVault
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.util.InrFormatter
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSaveBottomSheet(
    state: DreamVaultUiState,
    onDismiss: () -> Unit,
    onQuickSaveAmount: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customAmountText by remember { mutableStateOf("") }

    val parsedAmount = customAmountText.toIntOrNull()
    val matchingTile = parsedAmount?.takeIf { it in 1..365 }?.let { amt ->
        state.tiles.firstOrNull { it.dayNumber == amt }
    }
    val nearestAvailable = if (matchingTile != null && matchingTile.tileStatus == TileStatus.SAVED) {
        state.tiles
            .filter { it.tileStatus != TileStatus.SAVED }
            .minByOrNull { abs(it.dayNumber - matchingTile.dayNumber) }
            ?.dayNumber
    } else {
        null
    }

    val presetAmounts = listOf(50, 100, 200, 350).filter { amt ->
        state.tiles.any { it.dayNumber == amt && it.tileStatus != TileStatus.SAVED }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MetallicGoldContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MetallicGold
                        )
                    }
                }
                Column {
                    Text(
                        text = "Quick Save Today",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Cut today's tile or swap any amount ₹1–₹365",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val recommendedAmount = state.todayRecommendedTile
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onQuickSaveAmount(recommendedAmount)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldVault,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quick_save_recommended_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (recommendedAmount == state.currentChallengeDay) {
                        "Save Day ${state.currentChallengeDay} Tile (${InrFormatter.format(recommendedAmount)})"
                    } else {
                        "Save Next Pending Tile (${InrFormatter.format(recommendedAmount)})"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineBorder)
                Text(
                    text = "OR SWAP ANY AMOUNT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineBorder)
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = customAmountText,
                onValueChange = { input ->
                    if (input.length <= 3 && input.all { it.isDigit() }) {
                        customAmountText = input
                    }
                },
                label = { Text("Enter amount (₹1 – ₹365)") },
                prefix = { Text("₹", color = MetallicGold, fontWeight = FontWeight.Bold) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = HairlineBorder,
                    focusedContainerColor = ObsidianBlack.copy(alpha = 0.45f),
                    unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_save_amount_input")
            )

            if (presetAmounts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { preset ->
                        Surface(
                            onClick = { customAmountText = preset.toString() },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianBlack.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = InrFormatter.format(preset),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MetallicGold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (parsedAmount != null) {
                when {
                    parsedAmount !in 1..365 -> {
                        Text(
                            text = "Enter an amount between ₹1 and ₹365 to match a grid tile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    matchingTile != null && matchingTile.tileStatus == TileStatus.SAVED -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MetallicGoldContainer,
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Tile ₹$parsedAmount is already saved!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MetallicGold
                                )
                                if (nearestAvailable != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onQuickSaveAmount(nearestAvailable)
                                            onDismiss()
                                        },
                                        border = BorderStroke(1.dp, EmeraldVault.copy(alpha = 0.6f)),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(
                                            text = "Cut Nearest Pending Tile (₹$nearestAvailable) Instead",
                                            color = EmeraldVault
                                        )
                                    }
                                }
                            }
                        }
                    }

                    matchingTile != null -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldContainer,
                            border = BorderStroke(1.dp, EmeraldVault.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = EmeraldVault)
                                Text(
                                    text = "Tile #${matchingTile.dayNumber} (${InrFormatter.format(matchingTile.dayNumber)}) is available — ready to cut!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldVault
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    val amt = parsedAmount ?: return@Button
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onQuickSaveAmount(amt)
                    onDismiss()
                },
                enabled = parsedAmount != null && parsedAmount in 1..365 && matchingTile?.tileStatus != TileStatus.SAVED,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MetallicGold,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quick_save_custom_confirm")
            ) {
                Text(
                    text = if (parsedAmount != null && parsedAmount in 1..365) {
                        "Cut Tile & Save ${InrFormatter.format(parsedAmount)}"
                    } else {
                        "Cut Matching Tile"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
