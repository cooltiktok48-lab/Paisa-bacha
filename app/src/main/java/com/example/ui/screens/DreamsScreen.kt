package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.preferences.ReminderMode
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderEngine
import com.example.ui.DreamProgressItem
import com.example.ui.DreamVaultUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.IconCatalog
import com.example.ui.components.LinearGlowProgressBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatPercent
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralMissed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVault
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.util.DateUtils
import com.example.util.InrFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamsScreen(
    state: DreamVaultUiState,
    onAddDream: (String, Long, String, String?, Boolean) -> Unit,
    onSetActiveDream: (Long) -> Unit,
    onDeleteDream: (Long) -> Unit,
    onSetDeadlineTime: (Int, Int) -> Unit,
    onSetReminderMode: (ReminderMode) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSimulateReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDreamDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            onSetNotificationsEnabled(granted)
            if (granted) {
                onSimulateReminder()
            }
        }
    )

    val quickDreamTemplates = listOf(
        Triple("iPhone 17 Pro", 80_000L, "iphone"),
        Triple("Setup Upgrade", 45_000L, "setup"),
        Triple("Goa Trip", 25_000L, "travel")
    )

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dreams & Reminders",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Your vault fuels what matters most",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { showAddDreamDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MetallicGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_dream_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Dream", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                ReminderControlCard(
                    state = state,
                    onPickTime = { showTimePicker = true },
                    onSetMode = onSetReminderMode,
                    onToggleNotifications = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSetNotificationsEnabled(enabled)
                        }
                    },
                    onSimulate = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSimulateReminder()
                        }
                    }
                )
            }

            item {
                Text(
                    text = "Your Dream Vaults (${state.dreams.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.dreams.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Add a personal dream with your target ₹ amount. We'll track how close your saved vault is to unlocking it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickDreamTemplates.forEach { (name, target, iconKey) ->
                                Surface(
                                    onClick = { onAddDream(name, target, iconKey, null, true) },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MetallicGoldContainer,
                                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = IconCatalog.dreamIconFor(iconKey),
                                            contentDescription = null,
                                            tint = MetallicGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "$name (${InrFormatter.format(target)})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MetallicGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = state.dreams,
                    key = { it.dream.id }
                ) { item ->
                    DreamGoalCard(
                        item = item,
                        onSetActive = { onSetActiveDream(item.dream.id) },
                        onDelete = { onDeleteDream(item.dream.id) }
                    )
                }
            }
        }
    }

    if (showAddDreamDialog) {
        AddDreamDialog(
            onDismiss = { showAddDreamDialog = false },
            onConfirm = { name, amount, iconKey, imageUri ->
                onAddDream(name, amount, iconKey, imageUri, true)
                showAddDreamDialog = false
            }
        )
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = state.preferences.deadlineHour,
            initialMinute = state.preferences.deadlineMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = ObsidianCard,
            title = { Text("Set Daily Saving Deadline", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                TimePicker(
                    state = pickerState,
                    colors = TimePickerDefaults.colors(
                        selectorColor = MetallicGold,
                        clockDialSelectedContentColor = ObsidianBlack,
                        periodSelectorSelectedContainerColor = MetallicGoldContainer,
                        periodSelectorSelectedContentColor = MetallicGold
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetDeadlineTime(pickerState.hour, pickerState.minute)
                        showTimePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = ObsidianBlack)
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ReminderControlCard(
    state: DreamVaultUiState,
    onPickTime: () -> Unit,
    onSetMode: (ReminderMode) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSimulate: () -> Unit
) {
    val isSavage = state.preferences.reminderMode == ReminderMode.SAVAGE_DESI
    val preview = ReminderEngine.buildMessage(
        mode = state.preferences.reminderMode,
        dreamName = state.activeDream?.dream?.name,
        deadlineHour = state.preferences.deadlineHour,
        deadlineMinute = state.preferences.deadlineMinute
    )

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isSavage) CoralMissed.copy(alpha = 0.35f) else EmeraldVault.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Deadline & Roast Engine",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Triggers if no tile is saved by deadline",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = state.preferences.notificationsEnabled,
                onCheckedChange = onToggleNotifications,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBlack,
                    checkedTrackColor = MetallicGold
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { onSetMode(ReminderMode.SAVAGE_DESI) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mode_savage_button"),
                shape = RoundedCornerShape(14.dp),
                color = if (isSavage) CoralContainer else ObsidianBlack.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, if (isSavage) CoralMissed else HairlineBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (isSavage) CoralMissed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Savage Desi",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSavage) CoralMissed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                onClick = { onSetMode(ReminderMode.CHILL) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mode_chill_button"),
                shape = RoundedCornerShape(14.dp),
                color = if (!isSavage) EmeraldContainer else ObsidianBlack.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, if (!isSavage) EmeraldVault else HairlineBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SelfImprovement,
                        contentDescription = null,
                        tint = if (!isSavage) EmeraldVault else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Chill Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!isSavage) EmeraldVault else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            onClick = onPickTime,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("pick_deadline_time"),
            shape = RoundedCornerShape(16.dp),
            color = ObsidianBlack.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MetallicGold)
                    Text(
                        text = "Daily Deadline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = DateUtils.formatTime12Hour(
                        state.preferences.deadlineHour,
                        state.preferences.deadlineMinute
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MetallicGold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianBlack.copy(alpha = 0.55f))
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "LIVE REMINDER PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSavage) CoralMissed else EmeraldVault
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${preview.body}\"",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSimulate,
            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("simulate_reminder_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = MetallicGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Simulate Deadline Alert & Notification",
                color = MetallicGold,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DreamGoalCard(
    item: DreamProgressItem,
    onSetActive: () -> Unit,
    onDelete: () -> Unit
) {
    val dream = item.dream
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = when {
            item.isUnlocked -> EmeraldVault.copy(alpha = 0.55f)
            dream.isActive -> MetallicGold.copy(alpha = 0.5f)
            else -> null
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!dream.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = dream.imageUri,
                    contentDescription = dream.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MetallicGoldContainer,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.35f)),
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconCatalog.dreamIconFor(dream.iconKey),
                            contentDescription = dream.name,
                            tint = MetallicGold,
                            modifier = Modifier.size(28.dp)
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
                        text = dream.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.isUnlocked) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Unlocked",
                            tint = EmeraldVault,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "Target: ${InrFormatter.format(dream.targetAmount)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete dream",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${InrFormatter.format(item.currentSaved)} saved",
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = if (item.isUnlocked) EmeraldVault else MetallicGold
            )
            Text(
                text = formatPercent(item.progressFraction),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearGlowProgressBar(progress = item.progressFraction)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (item.isUnlocked) "Unlocked! Ready to claim"
                else "${InrFormatter.format(item.remainingAmount)} remaining",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = if (item.isUnlocked) EmeraldVault else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (dream.isActive) {
                StatusPill("Active Focus", MetallicGold, MetallicGoldContainer)
            } else {
                Surface(
                    onClick = onSetActive,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianBlack.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MetallicGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Set Active",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddDreamDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Long, String, String?) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("iphone") }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                selectedImageUri = uri.toString()
            }
        }
    )

    val parsedAmount = targetText.toLongOrNull() ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Add New Dream", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Dream name (e.g. iPhone)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = HairlineBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dream_name_input")
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 8) {
                            targetText = input
                        }
                    },
                    label = { Text("Target Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = HairlineBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dream_amount_input")
                )

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = MetallicGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedImageUri != null) "Photo Attached ✓" else "Optional Photo (Photo Picker)",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconCatalog.dreamIcons.forEach { (key, icon) ->
                        val isSelected = selectedIcon == key
                        Surface(
                            onClick = { selectedIcon = key },
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MetallicGoldContainer else ObsidianBlack,
                            border = BorderStroke(1.dp, if (isSelected) MetallicGold else HairlineBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = key,
                                    tint = if (isSelected) MetallicGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && parsedAmount > 0L) {
                        onConfirm(name, parsedAmount, selectedIcon, selectedImageUri)
                    }
                },
                enabled = name.isNotBlank() && parsedAmount > 0L,
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("save_dream_confirm")
            ) {
                Text("Save Dream")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
