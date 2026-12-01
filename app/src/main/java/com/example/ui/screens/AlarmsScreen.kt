package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AlarmScheduler
import com.example.model.AlarmItem
import com.example.model.AlertEffect
import com.example.model.CyberSound
import com.example.model.WorldCityCatalog
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberBorderGrey
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberSilverGrey
import com.example.ui.theme.CyberSteelGrey
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.OrbitronFamily
import java.util.Locale
import java.util.UUID

@Composable
fun AlarmsScreen(
    nowMillis: Long,
    use24Hour: Boolean,
    alarms: List<AlarmItem>,
    previewingSound: CyberSound?,
    onToggleAlarm: (String, Boolean) -> Unit,
    onUpsertAlarm: (AlarmItem) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onTestAlarm: (AlarmItem) -> Unit,
    onPreviewSound: (CyberSound) -> Unit,
    onStopPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingAlarm by remember { mutableStateOf<AlarmItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val nextTriggerSummary = remember(alarms, nowMillis / 10_000L) {
        val next = alarms
            .filter { it.enabled }
            .minOfOrNull { AlarmScheduler.computeNextTriggerMillis(it, nowMillis) }
        next?.let { AlarmScheduler.formatTimeUntil(it, nowMillis) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 92.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "alarms_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CYBER ALARMS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CyberWhite,
                    )
                    CyberBadge(
                        text = if (nextTriggerSummary != null) "ARMED" else "STANDBY",
                        highlighted = nextTriggerSummary != null,
                    )
                }
            }

            // Next Alarm Telemetry Card
            item(key = "next_alarm_banner") {
                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlighted = nextTriggerSummary != null,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (nextTriggerSummary != null) CyberCyan else CyberSilverGrey,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (nextTriggerSummary != null) "NEXT ALARM TRIGGER" else "ALL ALARMS DISARMED",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberSilverGrey,
                                )
                                Text(
                                    text = nextTriggerSummary ?: "Enable or create an alarm to arm telemetry",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (nextTriggerSummary != null) CyberCyan else CyberWhite,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "alarms_section") {
                CyberSectionHeader(title = "CONFIGURED PROTOCOLS (${alarms.size})")
            }

            if (alarms.isEmpty()) {
                item(key = "empty_alarms") {
                    CyberCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = CyberCyan.copy(alpha = 0.6f),
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "NO ALARMS ARMED",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberWhite,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap + to create a cyber alarm with custom synthesized audio and visual FX.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberSilverGrey,
                            )
                        }
                    }
                }
            } else {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        use24Hour = use24Hour,
                        onToggle = { enabled -> onToggleAlarm(alarm.id, enabled) },
                        onEdit = {
                            editingAlarm = alarm
                            showEditor = true
                        },
                        onDelete = { onDeleteAlarm(alarm.id) },
                        onTest = { onTestAlarm(alarm) },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingAlarm = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_alarm_fab"),
            shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
            containerColor = CyberCyan,
            contentColor = CyberBlack,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Create New Alarm",
                modifier = Modifier.size(28.dp),
            )
        }
    }

    if (showEditor) {
        AlarmEditorSheet(
            initialAlarm = editingAlarm,
            use24Hour = use24Hour,
            previewingSound = previewingSound,
            onPreviewSound = onPreviewSound,
            onStopPreview = onStopPreview,
            onDismiss = {
                onStopPreview()
                showEditor = false
            },
            onSave = { saved ->
                onStopPreview()
                onUpsertAlarm(saved)
                showEditor = false
            },
        )
    }
}

@Composable
private fun AlarmCard(
    alarm: AlarmItem,
    use24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTest: () -> Unit,
) {
    val displayHour = if (use24Hour) {
        alarm.hour
    } else {
        when {
            alarm.hour == 0 -> 12
            alarm.hour > 12 -> alarm.hour - 12
            else -> alarm.hour
        }
    }
    val timeStr = String.format(Locale.US, "%02d:%02d", displayHour, alarm.minute)
    val periodStr = if (use24Hour) "24H" else if (alarm.hour < 12) "AM" else "PM"

    CyberCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("alarm_card_${alarm.id}"),
        highlighted = alarm.enabled,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeStr,
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = if (alarm.enabled) CyberWhite else CyberSilverGrey,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = periodStr,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (alarm.enabled) CyberCyan else CyberSteelGrey,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }

                Switch(
                    checked = alarm.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("alarm_switch_${alarm.id}"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberBlack,
                        checkedTrackColor = CyberCyan,
                        uncheckedThumbColor = CyberSilverGrey,
                        uncheckedTrackColor = CyberSurfaceElevated,
                        uncheckedBorderColor = CyberBorderGrey,
                    ),
                )
            }

            if (alarm.label.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = alarm.label.uppercase(Locale.US),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (alarm.enabled) CyberWhite else CyberSilverGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Repeat day indicators
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (alarm.repeatDays.isEmpty()) {
                    CyberBadge(text = "ONCE", highlighted = alarm.enabled)
                } else {
                    WorldCityCatalog.dayOrder.forEach { (dayConst, letter) ->
                        val active = dayConst in alarm.repeatDays
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = if (active && alarm.enabled) CyberCyanContainer else CyberSurface,
                                    shape = CutCornerShape(topStart = 4.dp, bottomEnd = 4.dp),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (active && alarm.enabled) CyberCyan else CyberBorderGrey,
                                    shape = CutCornerShape(topStart = 4.dp, bottomEnd = 4.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) (if (alarm.enabled) CyberCyan else CyberWhite) else CyberSteelGrey,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sound + Visual FX badges & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CyberBadge(text = alarm.sound.displayName, highlighted = alarm.enabled)
                    CyberBadge(text = alarm.effect.displayName)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onTest,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("test_alarm_${alarm.id}"),
                        shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CyberCyanContainer,
                            contentColor = CyberCyan,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Test Alarm Sound and Animation",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "TEST",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_alarm_${alarm.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Alarm",
                            tint = CyberSilverGrey,
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_alarm_${alarm.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete Alarm",
                            tint = CyberSilverGrey,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmEditorSheet(
    initialAlarm: AlarmItem?,
    use24Hour: Boolean,
    previewingSound: CyberSound?,
    onPreviewSound: (CyberSound) -> Unit,
    onStopPreview: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hour by remember { mutableIntStateOf(initialAlarm?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(initialAlarm?.minute ?: 30) }
    var label by remember { mutableStateOf(initialAlarm?.label ?: "WAKE PROTOCOL") }
    var repeatDays by remember { mutableStateOf(initialAlarm?.repeatDays ?: emptySet()) }
    var selectedSound by remember { mutableStateOf(initialAlarm?.sound ?: CyberSound.CYBER_PULSE) }
    var selectedEffect by remember { mutableStateOf(initialAlarm?.effect ?: AlertEffect.SONIC_RADAR) }
    var vibrate by remember { mutableStateOf(initialAlarm?.vibrate ?: true) }
    var snoozeMinutes by remember { mutableIntStateOf(initialAlarm?.snoozeMinutes ?: 5) }

    DisposableEffect(Unit) {
        onDispose { onStopPreview() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CyberVoid,
        contentColor = CyberWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CyberSectionHeader(
                title = if (initialAlarm == null) "NEW CYBER ALARM" else "EDIT CYBER ALARM",
            )

            // Tactile Cyber Time Picker
            CyberCard(
                modifier = Modifier.fillMaxWidth(),
                highlighted = true,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val displayHour = if (use24Hour) {
                        hour
                    } else {
                        when {
                            hour == 0 -> 12
                            hour > 12 -> hour - 12
                            else -> hour
                        }
                    }

                    TimeNumberStepper(
                        valueText = String.format(Locale.US, "%02d", displayHour),
                        label = "HOUR",
                        onIncrement = { hour = (hour + 1) % 24 },
                        onDecrement = { hour = (hour + 23) % 24 },
                        tagPrefix = "alarm_hour",
                    )

                    Text(
                        text = ":",
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = CyberCyan,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )

                    TimeNumberStepper(
                        valueText = String.format(Locale.US, "%02d", minute),
                        label = "MIN",
                        onIncrement = { minute = (minute + 1) % 60 },
                        onDecrement = { minute = (minute + 59) % 60 },
                        tagPrefix = "alarm_minute",
                    )

                    if (!use24Hour) {
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val isAm = hour < 12
                            PeriodChip(
                                text = "AM",
                                selected = isAm,
                                onClick = { if (!isAm) hour -= 12 },
                            )
                            PeriodChip(
                                text = "PM",
                                selected = !isAm,
                                onClick = { if (isAm) hour += 12 },
                            )
                        }
                    }
                }
            }

            // Label field
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_label_input"),
                singleLine = true,
                label = { Text("ALARM LABEL", style = MaterialTheme.typography.labelMedium) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorderGrey,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = CyberSilverGrey,
                    focusedTextColor = CyberWhite,
                    unfocusedTextColor = CyberWhite,
                    cursorColor = CyberCyan,
                    focusedContainerColor = CyberSurface,
                    unfocusedContainerColor = CyberSurface,
                ),
            )

            // Repeat days selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "REPEAT CYCLE",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberSilverGrey,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    WorldCityCatalog.dayOrder.forEach { (dayConst, letter) ->
                        val selected = dayConst in repeatDays
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    color = if (selected) CyberCyan else CyberSurface,
                                    shape = CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) CyberCyan else CyberBorderGrey,
                                    shape = CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp),
                                )
                                .clickable {
                                    repeatDays = if (selected) repeatDays - dayConst else repeatDays + dayConst
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) CyberBlack else CyberWhite,
                            )
                        }
                    }
                }
            }

            // Custom Cyber Sound Selector with Live Preview
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CUSTOM CYBER AUDIO",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberSilverGrey,
                )
                CyberSound.entries.forEach { sound ->
                    val isSelected = sound == selectedSound
                    val isPlaying = sound == previewingSound
                    CyberCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSound = sound }
                            .testTag("select_sound_${sound.name}"),
                        highlighted = isSelected,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = if (isSelected) CyberCyan else CyberSilverGrey,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = sound.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isSelected) CyberCyan else CyberWhite,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        CyberBadge(text = sound.badge, highlighted = isSelected)
                                    }
                                    Text(
                                        text = sound.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberSilverGrey,
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    selectedSound = sound
                                    onPreviewSound(sound)
                                },
                                modifier = Modifier.testTag("preview_sound_${sound.name}"),
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Stop Sound Preview" else "Preview ${sound.displayName}",
                                    tint = CyberCyan,
                                )
                            }
                        }
                    }
                }
            }

            // Visual Animation Effect Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ALERT VISUAL ANIMATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberSilverGrey,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AlertEffect.entries.forEach { effect ->
                        val isSelected = effect == selectedEffect
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .background(
                                    color = if (isSelected) CyberCyanContainer else CyberSurface,
                                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) CyberCyan else CyberBorderGrey,
                                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                                )
                                .clickable { selectedEffect = effect }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = effect.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) CyberCyan else CyberWhite,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            // Vibration & Snooze Options
            CyberCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "HAPTIC PULSE VIBRATION",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberWhite,
                            )
                        }
                        Switch(
                            checked = vibrate,
                            onCheckedChange = { vibrate = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CyberBlack,
                                checkedTrackColor = CyberCyan,
                                uncheckedThumbColor = CyberSilverGrey,
                                uncheckedTrackColor = CyberSurfaceElevated,
                            ),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SNOOZE INTERVAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberSilverGrey,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(5, 10, 15).forEach { mins ->
                                val selected = snoozeMinutes == mins
                                Box(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .background(
                                            color = if (selected) CyberCyan else CyberSurfaceElevated,
                                            shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                                        )
                                        .clickable { snoozeMinutes = mins }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${mins}M",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) CyberBlack else CyberWhite,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Save / Cancel Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cancel_alarm_button"),
                    shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                    border = BorderStroke(1.dp, CyberBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberWhite),
                ) {
                    Text("CANCEL", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = {
                        onSave(
                            AlarmItem(
                                id = initialAlarm?.id ?: "alarm_${UUID.randomUUID().toString().take(8)}",
                                hour = hour,
                                minute = minute,
                                label = label.trim(),
                                enabled = true,
                                repeatDays = repeatDays,
                                sound = selectedSound,
                                effect = selectedEffect,
                                vibrate = vibrate,
                                snoozeMinutes = snoozeMinutes,
                            ),
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_alarm_button"),
                    shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberBlack,
                    ),
                ) {
                    Text("ARM ALARM", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TimeNumberStepper(
    valueText: String,
    label: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    tagPrefix: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onIncrement,
            modifier = Modifier.testTag("${tagPrefix}_up"),
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Increase $label",
                tint = CyberCyan,
                modifier = Modifier.size(30.dp),
            )
        }
        Text(
            text = valueText,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            color = CyberWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyberSilverGrey,
        )
        IconButton(
            onClick = onDecrement,
            modifier = Modifier.testTag("${tagPrefix}_down"),
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Decrease $label",
                tint = CyberCyan,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun PeriodChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(40.dp)
            .background(
                color = if (selected) CyberCyan else CyberSurface,
                shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
            )
            .border(
                width = 1.dp,
                color = if (selected) CyberCyan else CyberBorderGrey,
                shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CyberBlack else CyberSilverGrey,
        )
    }
}
