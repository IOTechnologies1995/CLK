package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlertEffect
import com.example.model.CyberSound
import com.example.model.TimerPreset
import com.example.model.TimerStatus
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.TimeFormatUtils
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberBorderGrey
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberCyanDim
import com.example.ui.theme.CyberSilverGrey
import com.example.ui.theme.CyberSteelGrey
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.OrbitronFamily
import com.example.viewmodel.ClkViewModel
import com.example.viewmodel.TimerUiState
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(
    timer: TimerUiState,
    presets: List<TimerPreset>,
    previewingSound: CyberSound?,
    onSetDuration: (Long, String?) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onAddOneMinute: () -> Unit,
    onSelectSound: (CyberSound) -> Unit,
    onSelectEffect: (AlertEffect) -> Unit,
    onPreviewSound: (CyberSound) -> Unit,
    onTestAlert: () -> Unit,
    onSaveCustomPreset: (String, Long) -> Unit,
    onDeletePreset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomPicker by rememberSaveable { mutableStateOf(false) }
    var showFxPanel by rememberSaveable { mutableStateOf(false) }

    val progress = remember(timer.remainingMillis, timer.totalMillis) {
        if (timer.totalMillis <= 0L) 0f
        else (timer.remainingMillis.toFloat() / timer.totalMillis.toFloat()).coerceIn(0f, 1f)
    }

    val (mainDigits, tenths) = remember(timer.remainingMillis) {
        TimeFormatUtils.formatTimerDisplay(timer.remainingMillis)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "timer_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CYBER TIMER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CyberWhite,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onTestAlert,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("test_timer_alert_button"),
                        shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CyberCyanContainer,
                            contentColor = CyberCyan,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Test Timer Alert",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("TEST FX", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Radial Countdown Ring
        item(key = "timer_dial") {
            CyberTimerRing(
                mainDigits = mainDigits,
                tenths = tenths,
                progress = progress,
                status = timer.status,
                label = timer.label,
                onTapDial = {
                    if (timer.status == TimerStatus.IDLE) {
                        showCustomPicker = !showCustomPicker
                    }
                },
            )
        }

        // Inline Custom H:M:S Editor (when IDLE and expanded)
        item(key = "custom_duration_editor") {
            AnimatedVisibility(visible = showCustomPicker && timer.status == TimerStatus.IDLE) {
                val hours = (timer.configuredSeconds / 3600L).toInt()
                val minutes = ((timer.configuredSeconds % 3600L) / 60L).toInt()
                val seconds = (timer.configuredSeconds % 60L).toInt()

                CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlighted = true,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CyberSectionHeader(
                            title = "CUSTOM DURATION",
                            trailing = {
                                OutlinedButton(
                                    onClick = {
                                        onSaveCustomPreset(
                                            ClkViewModel.formatCompactDuration(timer.configuredSeconds),
                                            timer.configuredSeconds,
                                        )
                                    },
                                    modifier = Modifier.height(40.dp),
                                    shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkAdd,
                                        contentDescription = "Save Preset",
                                        tint = CyberCyan,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SAVE PRESET", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                }
                            },
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DurationStepper(
                                value = hours,
                                label = "HRS",
                                onDelta = { d ->
                                    val nextH = (hours + d).coerceIn(0, 23)
                                    val total = nextH * 3600L + minutes * 60L + seconds
                                    onSetDuration(total.coerceAtLeast(1L), "CUSTOM TIMER")
                                },
                            )
                            DurationStepper(
                                value = minutes,
                                label = "MIN",
                                onDelta = { d ->
                                    val nextM = (minutes + d + 60) % 60
                                    val total = hours * 3600L + nextM * 60L + seconds
                                    onSetDuration(total.coerceAtLeast(1L), "CUSTOM TIMER")
                                },
                            )
                            DurationStepper(
                                value = seconds,
                                label = "SEC",
                                onDelta = { d ->
                                    val nextS = (seconds + d + 60) % 60
                                    val total = hours * 3600L + minutes * 60L + nextS
                                    onSetDuration(total.coerceAtLeast(1L), "CUSTOM TIMER")
                                },
                            )
                        }
                    }
                }
            }
        }

        // Primary Timer Controls
        item(key = "timer_controls") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(56.dp)
                        .testTag("timer_reset_button"),
                    shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                    border = BorderStroke(1.dp, CyberBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CyberSurface,
                        contentColor = CyberWhite,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset Timer",
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("RESET", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = {
                        if (timer.status == TimerStatus.RUNNING) onPause() else onStartOrResume()
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(56.dp)
                        .testTag("timer_start_pause_button"),
                    shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timer.status == TimerStatus.RUNNING) CyberWhite else CyberCyan,
                        contentColor = CyberBlack,
                    ),
                ) {
                    Icon(
                        imageVector = if (timer.status == TimerStatus.RUNNING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (timer.status == TimerStatus.RUNNING) "Pause" else "Start",
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (timer.status) {
                            TimerStatus.RUNNING -> "PAUSE"
                            TimerStatus.PAUSED -> "RESUME"
                            TimerStatus.IDLE -> "START"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = onAddOneMinute,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(56.dp)
                        .testTag("timer_plus_one_button"),
                    shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CyberCyanContainer,
                        contentColor = CyberCyan,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add one minute",
                        modifier = Modifier.size(18.dp),
                    )
                    Text("1M", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Quick Presets Section
        item(key = "presets_section") {
            CyberSectionHeader(
                title = "QUICK PRESETS",
                trailing = {
                    if (timer.status == TimerStatus.IDLE) {
                        OutlinedButton(
                            onClick = { showCustomPicker = !showCustomPicker },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("toggle_custom_timer_button"),
                            shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                            border = BorderStroke(1.dp, CyberBorderGrey),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Custom Time",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showCustomPicker) "HIDE DIAL" else "SET TIME",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberWhite,
                            )
                        }
                    }
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.forEach { preset ->
                    val isSelected = timer.configuredSeconds == preset.durationSeconds && timer.status == TimerStatus.IDLE
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .background(
                                color = if (isSelected) CyberCyanContainer else CyberSurface,
                                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) CyberCyan else CyberBorderGrey,
                                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                            )
                            .clickable {
                                onSetDuration(preset.durationSeconds, preset.label)
                            }
                            .padding(start = 12.dp, end = if (preset.id.startsWith("preset_")) 4.dp else 12.dp)
                            .testTag("timer_preset_${preset.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) CyberCyan else CyberWhite,
                        )
                        if (preset.id.startsWith("preset_")) {
                            IconButton(
                                onClick = { onDeletePreset(preset.id) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Delete preset ${preset.label}",
                                    tint = CyberSilverGrey,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Timer Completion Sound & Animation FX Config
        item(key = "timer_fx_card") {
            CyberCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showFxPanel = !showFxPanel },
                highlighted = showFxPanel,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "COMPLETION AUDIO & VISUAL FX",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberSilverGrey,
                                )
                                Text(
                                    text = "${timer.sound.displayName}  •  ${timer.effect.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberWhite,
                                )
                            }
                        }
                        CyberBadge(
                            text = if (showFxPanel) "CLOSE" else "CUSTOMIZE",
                            highlighted = true,
                        )
                    }

                    AnimatedVisibility(visible = showFxPanel) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "SYNTH SOUND",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberSilverGrey,
                            )
                            CyberSound.entries.forEach { sound ->
                                val selected = sound == timer.sound
                                val playing = sound == previewingSound
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = if (selected) CyberCyanContainer else CyberSurfaceElevated,
                                            shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) CyberCyan else CyberBorderGrey,
                                            CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                                        )
                                        .clickable { onSelectSound(sound) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sound.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) CyberCyan else CyberWhite,
                                        )
                                        Text(
                                            text = sound.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberSilverGrey,
                                        )
                                    }
                                    IconButton(onClick = {
                                        onSelectSound(sound)
                                        onPreviewSound(sound)
                                    }) {
                                        Icon(
                                            imageVector = if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = "Preview ${sound.displayName}",
                                            tint = CyberCyan,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "ANIMATION EFFECT",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberSilverGrey,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AlertEffect.entries.forEach { fx ->
                                    val selected = fx == timer.effect
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .background(
                                                color = if (selected) CyberCyan else CyberSurfaceElevated,
                                                shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                                            )
                                            .clickable { onSelectEffect(fx) }
                                            .padding(horizontal = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = fx.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) CyberBlack else CyberWhite,
                                            maxLines = 2,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "timer_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CyberTimerRing(
    mainDigits: String,
    tenths: String,
    progress: Float,
    status: TimerStatus,
    label: String,
    onTapDial: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "timer_ring_anim")
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "timer_radar",
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "timer_pulse",
    )

    CyberCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTapDial),
        highlighted = status == TimerStatus.RUNNING,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(248.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension * 0.47f
                    val trackRadius = size.minDimension * 0.40f

                    if (status == TimerStatus.RUNNING) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    CyberCyan.copy(alpha = 0.14f * pulse),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = outerRadius * 1.05f,
                            ),
                            radius = outerRadius * 1.05f,
                            center = center,
                        )
                        // Active rotating outer reticle
                        for (i in 0 until 3) {
                            drawArc(
                                color = CyberCyan.copy(alpha = 0.45f),
                                startAngle = radarRotation + i * 120f,
                                sweepAngle = 48f,
                                useCenter = false,
                                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                                size = Size(outerRadius * 2f, outerRadius * 2f),
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Butt),
                            )
                        }
                    }

                    // 36 radial ticks
                    for (i in 0 until 36) {
                        val deg = i * 10f - 90f
                        val rad = deg * (PI / 180.0)
                        val inner = trackRadius - 10.dp.toPx()
                        val outer = trackRadius - 5.dp.toPx()
                        val isFilled = (i / 36f) <= progress
                        drawLine(
                            color = if (isFilled) CyberCyan.copy(alpha = 0.55f) else CyberSteelGrey.copy(alpha = 0.35f),
                            start = Offset(
                                center.x + (inner * cos(rad)).toFloat(),
                                center.y + (inner * sin(rad)).toFloat(),
                            ),
                            end = Offset(
                                center.x + (outer * cos(rad)).toFloat(),
                                center.y + (outer * sin(rad)).toFloat(),
                            ),
                            strokeWidth = 1.6.dp.toPx(),
                        )
                    }

                    // Base Track
                    drawCircle(
                        color = CyberBorderGrey,
                        radius = trackRadius,
                        center = center,
                        style = Stroke(width = 5.dp.toPx()),
                    )

                    // Glowing Progress Arc
                    val sweep = progress * 360f
                    if (sweep > 0.5f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                0.0f to CyberCyanDim,
                                0.7f to CyberCyan,
                                1.0f to CyberWhite,
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(center.x - trackRadius, center.y - trackRadius),
                            size = Size(trackRadius * 2f, trackRadius * 2f),
                            style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
                        )

                        val headRad = (sweep - 90f) * (PI / 180.0)
                        val headPos = Offset(
                            center.x + (trackRadius * cos(headRad)).toFloat(),
                            center.y + (trackRadius * sin(headRad)).toFloat(),
                        )
                        drawCircle(
                            color = CyberCyan.copy(alpha = 0.4f),
                            radius = 8.dp.toPx(),
                            center = headPos,
                        )
                        drawCircle(
                            color = CyberWhite,
                            radius = 3.5.dp.toPx(),
                            center = headPos,
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = label.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = mainDigits,
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (mainDigits.length > 5) 28.sp else 40.sp,
                            color = CyberWhite,
                            modifier = Modifier.testTag("timer_display_digits"),
                        )
                        if (status == TimerStatus.RUNNING || status == TimerStatus.PAUSED) {
                            Text(
                                text = tenths,
                                fontFamily = OrbitronFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                color = CyberCyan,
                                modifier = Modifier.padding(bottom = 5.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    CyberBadge(
                        text = when (status) {
                            TimerStatus.RUNNING -> "COUNTDOWN ACTIVE"
                            TimerStatus.PAUSED -> "PAUSED"
                            TimerStatus.IDLE -> "TAP TO EDIT"
                        },
                        highlighted = status == TimerStatus.RUNNING,
                    )
                }
            }
        }
    }
}

@Composable
private fun DurationStepper(
    value: Int,
    label: String,
    onDelta: (Int) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = { onDelta(1) }) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Increase $label",
                tint = CyberCyan,
            )
        }
        Text(
            text = String.format(Locale.US, "%02d", value),
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = CyberWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyberSilverGrey,
        )
        IconButton(onClick = { onDelta(-1) }) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Decrease $label",
                tint = CyberCyan,
            )
        }
    }
}
