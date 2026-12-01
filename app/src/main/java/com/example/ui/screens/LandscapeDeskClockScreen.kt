package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.alarm.AlarmScheduler
import com.example.model.AlarmItem
import com.example.model.LandscapeColorMode
import com.example.model.LandscapeConfig
import com.example.model.LandscapeStyle
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGridBackground
import com.example.ui.components.TimeFormatUtils
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberBorderGrey
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberCyanIce
import com.example.ui.theme.CyberMistGrey
import com.example.ui.theme.CyberSilverGrey
import com.example.ui.theme.CyberSteelGrey
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.CyberWhite
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.ShareTechMonoFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun LandscapeDeskClockScreen(
    nowMillis: Long,
    use24Hour: Boolean,
    alarms: List<AlarmItem>,
    config: LandscapeConfig,
    canExitManually: Boolean,
    onUpdateConfig: ((LandscapeConfig) -> LandscapeConfig) -> Unit,
    onToggle24Hour: () -> Unit,
    onExitManualDeskMode: () -> Unit,
) {
    val context = LocalContext.current
    var showCustomizer by remember { mutableStateOf(false) }
    var lastInteractionMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    if (canExitManually) {
        BackHandler {
            if (showCustomizer) {
                showCustomizer = false
            } else {
                onExitManualDeskMode()
            }
        }
    }

    // Prevent device from locking or dimming + enter immersive full-screen while in Landscape Desk Clock
    DisposableEffect(context) {
        val activity = context.findActivity()
        val window = activity?.window
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Auto-hide customizer after 8 seconds of inactivity
    LaunchedEffect(showCustomizer, lastInteractionMillis) {
        if (showCustomizer) {
            delay(8_000L)
            showCustomizer = false
        }
    }

    val clock = remember(nowMillis / 100L, use24Hour) {
        TimeFormatUtils.formatLocalClock(nowMillis, use24Hour)
    }

    val nextAlarmLabel = remember(alarms, nowMillis / 15_000L, use24Hour) {
        val nextAlarm = alarms
            .filter { it.enabled }
            .minByOrNull { AlarmScheduler.computeNextTriggerMillis(it, nowMillis) }
        if (nextAlarm != null) {
            val trigger = AlarmScheduler.computeNextTriggerMillis(nextAlarm, nowMillis)
            val timeStr = com.example.viewmodel.ClkViewModel.formatAlarmTime(
                nextAlarm.hour,
                nextAlarm.minute,
                use24Hour,
            )
            "$timeStr (${AlarmScheduler.formatTimeUntil(trigger, nowMillis)})"
        } else {
            null
        }
    }

    val accentColor = when (config.colorMode) {
        LandscapeColorMode.ELECTRIC_CYAN -> CyberCyan
        LandscapeColorMode.PURE_WHITE -> CyberWhite
        LandscapeColorMode.ICE_PULSE -> CyberCyanIce
        LandscapeColorMode.STEALTH_GREY -> CyberMistGrey
    }

    val primaryDigitColor = when (config.colorMode) {
        LandscapeColorMode.ELECTRIC_CYAN -> CyberWhite
        LandscapeColorMode.PURE_WHITE -> CyberWhite
        LandscapeColorMode.ICE_PULSE -> CyberCyanBright
        LandscapeColorMode.STEALTH_GREY -> CyberSilverGrey
    }

    val infiniteTransition = rememberInfiniteTransition(label = "desk_clock_anim")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 45_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "oled_drift",
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    val driftX = if (config.oledDrift) (cos(driftPhase.toDouble()) * 4.0).roundToInt() else 0
    val driftY = if (config.oledDrift) (sin(driftPhase.toDouble()) * 3.0).roundToInt() else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                lastInteractionMillis = System.currentTimeMillis()
                showCustomizer = !showCustomizer
            }
            .testTag("landscape_desk_clock_root"),
    ) {
        CyberGridBackground(
            showGrid = config.showGridAndScanlines && config.style != LandscapeStyle.STEALTH_MINIMAL,
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxSize()
                .alpha(config.brightness.coerceIn(0.25f, 1.0f)),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .offset { IntOffset(driftX, driftY) },
            ) {
                val isWide = maxWidth > 540.dp
                val digitSp = when {
                    maxWidth > 760.dp -> 124.sp
                    maxWidth > 600.dp -> 104.sp
                    maxWidth > 460.dp -> 82.sp
                    else -> 64.sp
                }

                when (config.style) {
                    LandscapeStyle.CYBER_HUD -> CyberHudClockLayout(
                        clock = clock,
                        config = config,
                        accentColor = accentColor,
                        digitColor = primaryDigitColor,
                        digitSp = digitSp,
                        nextAlarmLabel = nextAlarmLabel,
                    )

                    LandscapeStyle.NEON_MATRIX -> NeonMatrixClockLayout(
                        clock = clock,
                        config = config,
                        accentColor = accentColor,
                        digitColor = primaryDigitColor,
                        digitSp = digitSp,
                        wavePhase = wavePhase,
                        nextAlarmLabel = nextAlarmLabel,
                    )

                    LandscapeStyle.ORBITAL_CHRONO -> OrbitalChronoClockLayout(
                        clock = clock,
                        config = config,
                        accentColor = accentColor,
                        digitColor = primaryDigitColor,
                        isWide = isWide,
                        nextAlarmLabel = nextAlarmLabel,
                    )

                    LandscapeStyle.STEALTH_MINIMAL -> StealthMinimalClockLayout(
                        clock = clock,
                        config = config,
                        accentColor = accentColor,
                        digitColor = primaryDigitColor,
                        digitSp = digitSp,
                        nextAlarmLabel = nextAlarmLabel,
                    )
                }
            }
        }

        // Top subtle status pill + Tap hint (visible when customizer closed)
        AnimatedVisibility(
            visible = !showCustomizer,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            CyberSurface.copy(alpha = 0.72f),
                            CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                        )
                        .border(
                            1.dp,
                            accentColor.copy(alpha = 0.45f),
                            CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = "Screen Awake Lock Active",
                        tint = accentColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "AWAKE LOCK ON",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                    )
                }

                IconButton(
                    onClick = {
                        lastInteractionMillis = System.currentTimeMillis()
                        showCustomizer = true
                    },
                    modifier = Modifier.testTag("open_landscape_customizer"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Customize Futuristic Clock",
                        tint = accentColor.copy(alpha = 0.85f),
                    )
                }

                if (canExitManually) {
                    IconButton(
                        onClick = onExitManualDeskMode,
                        modifier = Modifier.testTag("exit_desk_mode_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit Desk Mode",
                            tint = CyberSilverGrey,
                        )
                    }
                }
            }
        }

        // Floating Translucent Customization HUD Dock
        AnimatedVisibility(
            visible = showCustomizer,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            LandscapeCustomizationDock(
                config = config,
                use24Hour = use24Hour,
                accentColor = accentColor,
                canExitManually = canExitManually,
                onInteract = { lastInteractionMillis = System.currentTimeMillis() },
                onUpdateConfig = onUpdateConfig,
                onToggle24Hour = onToggle24Hour,
                onClose = { showCustomizer = false },
                onExitDeskMode = onExitManualDeskMode,
            )
        }
    }
}

@Composable
private fun CyberHudClockLayout(
    clock: TimeFormatUtils.FormattedClock,
    config: LandscapeConfig,
    accentColor: Color,
    digitColor: Color,
    digitSp: androidx.compose.ui.unit.TextUnit,
    nextAlarmLabel: String?,
) {
    val secFraction = (clock.second + clock.millis / 1000f) / 60f

    Box(modifier = Modifier.fillMaxSize()) {
        // Futuristic corner HUD frame drawn behind
        Canvas(modifier = Modifier.fillMaxSize()) {
            val corner = 26.dp.toPx()
            val stroke = 2.dp.toPx()
            val col = accentColor.copy(alpha = 0.65f)
            // Top-Left
            drawLine(col, Offset(0f, 0f), Offset(corner, 0f), stroke)
            drawLine(col, Offset(0f, 0f), Offset(0f, corner), stroke)
            // Top-Right
            drawLine(col, Offset(size.width - corner, 0f), Offset(size.width, 0f), stroke)
            drawLine(col, Offset(size.width, 0f), Offset(size.width, corner), stroke)
            // Bottom-Left
            drawLine(col, Offset(0f, size.height - corner), Offset(0f, size.height), stroke)
            drawLine(col, Offset(0f, size.height), Offset(corner, size.height), stroke)
            // Bottom-Right
            drawLine(col, Offset(size.width - corner, size.height), Offset(size.width, size.height), stroke)
            drawLine(col, Offset(size.width, size.height - corner), Offset(size.width, size.height), stroke)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (config.showDateAndAlarm) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "CLK // ${clock.dateText}",
                        fontFamily = ShareTechMonoFamily,
                        fontSize = 14.sp,
                        letterSpacing = 2.sp,
                        color = accentColor,
                    )
                    Text(
                        text = clock.zoneTag,
                        fontFamily = ShareTechMonoFamily,
                        fontSize = 13.sp,
                        color = CyberSilverGrey,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = clock.hoursMinutes,
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = digitSp,
                    letterSpacing = 4.sp,
                    color = digitColor,
                    modifier = Modifier.testTag("landscape_clock_digits"),
                )
                if (config.showSeconds) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.padding(bottom = 14.dp),
                    ) {
                        Text(
                            text = clock.period,
                            fontFamily = ShareTechMonoFamily,
                            fontSize = 18.sp,
                            color = CyberSilverGrey,
                        )
                        Text(
                            text = ":${clock.seconds}",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (digitSp.value * 0.36f).sp,
                            color = accentColor,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = clock.period,
                        fontFamily = ShareTechMonoFamily,
                        fontSize = 20.sp,
                        color = accentColor,
                        modifier = Modifier.padding(bottom = 18.dp),
                    )
                }
            }

            // Segmented Cyber Seconds Telemetry Bar
            if (config.showSeconds) {
                Spacer(modifier = Modifier.height(10.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .height(10.dp),
                ) {
                    val segments = 30
                    val gap = 4.dp.toPx()
                    val segW = (size.width - gap * (segments - 1)) / segments
                    for (i in 0 until segments) {
                        val active = (i.toFloat() / segments) <= secFraction
                        drawRect(
                            color = if (active) accentColor else CyberBorderGrey.copy(alpha = 0.55f),
                            topLeft = Offset(i * (segW + gap), 0f),
                            size = Size(segW, size.height),
                        )
                    }
                }
            }

            if (config.showDateAndAlarm && nextAlarmLabel != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NEXT ALARM  $nextAlarmLabel",
                        fontFamily = ShareTechMonoFamily,
                        fontSize = 13.sp,
                        letterSpacing = 1.4.sp,
                        color = CyberWhite.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonMatrixClockLayout(
    clock: TimeFormatUtils.FormattedClock,
    config: LandscapeConfig,
    accentColor: Color,
    digitColor: Color,
    digitSp: androidx.compose.ui.unit.TextUnit,
    wavePhase: Float,
    nextAlarmLabel: String?,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (config.showDateAndAlarm) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "MATRIX_SYNC // ${clock.dateText}",
                    fontFamily = ShareTechMonoFamily,
                    fontSize = 13.sp,
                    color = accentColor,
                )
                if (nextAlarmLabel != null) {
                    Text(
                        text = "ALM $nextAlarmLabel",
                        fontFamily = ShareTechMonoFamily,
                        fontSize = 13.sp,
                        color = CyberSilverGrey,
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Layered Glowing Digits
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (config.showSeconds) "${clock.hoursMinutes}:${clock.seconds}" else clock.hoursMinutes,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (config.showSeconds) (digitSp.value * 0.78f).sp else digitSp,
                letterSpacing = 3.sp,
                color = accentColor.copy(alpha = 0.25f),
                modifier = Modifier.offset(x = 3.dp, y = 3.dp),
            )
            Text(
                text = if (config.showSeconds) "${clock.hoursMinutes}:${clock.seconds}" else clock.hoursMinutes,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (config.showSeconds) (digitSp.value * 0.78f).sp else digitSp,
                letterSpacing = 3.sp,
                color = digitColor,
                modifier = Modifier.testTag("landscape_clock_digits"),
            )
        }

        // Animated Cyber Oscilloscope Pulse Bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(34.dp),
        ) {
            val barCount = 42
            val gap = 4.dp.toPx()
            val barW = (size.width - gap * (barCount - 1)) / barCount
            for (i in 0 until barCount) {
                val norm = i.toFloat() / barCount
                val wave = 0.22f + 0.78f * kotlin.math.abs(
                    sin(wavePhase + norm * 6.5f + clock.second * 0.2f),
                ).toFloat()
                val h = size.height * wave
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(CyberWhite, accentColor, accentColor.copy(alpha = 0.25f)),
                        startY = size.height - h,
                        endY = size.height,
                    ),
                    topLeft = Offset(i * (barW + gap), size.height - h),
                    size = Size(barW, h),
                )
            }
        }
    }
}

@Composable
private fun OrbitalChronoClockLayout(
    clock: TimeFormatUtils.FormattedClock,
    config: LandscapeConfig,
    accentColor: Color,
    digitColor: Color,
    isWide: Boolean,
    nextAlarmLabel: String?,
) {
    val exactSec = clock.second + clock.millis / 1000f
    val sweep = (exactSec / 60f) * 360f

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        // Left Holographic Orbital Dial
        Box(
            modifier = Modifier.size(if (isWide) 220.dp else 160.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.44f
                drawCircle(
                    color = CyberBorderGrey,
                    radius = r,
                    center = c,
                    style = Stroke(width = 3.dp.toPx()),
                )
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                )

                // Hour & minute cyber hands
                val minAngle = ((clock.minute + clock.second / 60f) * 6f - 90f) * (PI / 180.0)
                val hrAngle = (((clock.hour24 % 12) + clock.minute / 60f) * 30f - 90f) * (PI / 180.0)

                drawLine(
                    color = CyberWhite,
                    start = c,
                    end = Offset(
                        c.x + (r * 0.52f * cos(hrAngle)).toFloat(),
                        c.y + (r * 0.52f * sin(hrAngle)).toFloat(),
                    ),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = accentColor,
                    start = c,
                    end = Offset(
                        c.x + (r * 0.74f * cos(minAngle)).toFloat(),
                        c.y + (r * 0.74f * sin(minAngle)).toFloat(),
                    ),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(color = CyberWhite, radius = 4.dp.toPx(), center = c)
            }
        }

        // Right Digital Telemetry Stack
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            if (config.showDateAndAlarm) {
                Text(
                    text = clock.dateText,
                    fontFamily = ShareTechMonoFamily,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    color = accentColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = clock.hoursMinutes,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isWide) 84.sp else 58.sp,
                color = digitColor,
                modifier = Modifier.testTag("landscape_clock_digits"),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (config.showSeconds) {
                    Text(
                        text = "SEC :${clock.seconds}",
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 22.sp,
                        color = accentColor,
                    )
                }
                CyberBadge(text = clock.period, highlighted = true, accentColor = accentColor)
            }
            if (config.showDateAndAlarm && nextAlarmLabel != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "ALARM // $nextAlarmLabel",
                    fontFamily = ShareTechMonoFamily,
                    fontSize = 13.sp,
                    color = CyberSilverGrey,
                )
            }
        }
    }
}

@Composable
private fun StealthMinimalClockLayout(
    clock: TimeFormatUtils.FormattedClock,
    config: LandscapeConfig,
    accentColor: Color,
    digitColor: Color,
    digitSp: androidx.compose.ui.unit.TextUnit,
    nextAlarmLabel: String?,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = clock.hoursMinutes,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Medium,
                fontSize = digitSp,
                letterSpacing = 6.sp,
                color = digitColor,
                modifier = Modifier.testTag("landscape_clock_digits"),
            )
            if (config.showSeconds) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = clock.seconds,
                    fontFamily = ShareTechMonoFamily,
                    fontSize = (digitSp.value * 0.34f).sp,
                    color = accentColor.copy(alpha = 0.75f),
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.45f)
                .height(1.dp)
                .background(accentColor.copy(alpha = 0.45f)),
        )

        if (config.showDateAndAlarm) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = buildString {
                    append(clock.dateText)
                    append("  •  ")
                    append(clock.period)
                    if (nextAlarmLabel != null) {
                        append("  •  ALM ")
                        append(nextAlarmLabel)
                    }
                },
                fontFamily = ShareTechMonoFamily,
                fontSize = 13.sp,
                letterSpacing = 1.6.sp,
                color = CyberSilverGrey,
            )
        }
    }
}

@Composable
private fun LandscapeCustomizationDock(
    config: LandscapeConfig,
    use24Hour: Boolean,
    accentColor: Color,
    canExitManually: Boolean,
    onInteract: () -> Unit,
    onUpdateConfig: ((LandscapeConfig) -> LandscapeConfig) -> Unit,
    onToggle24Hour: () -> Unit,
    onClose: () -> Unit,
    onExitDeskMode: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = CyberVoid.copy(alpha = 0.94f),
                shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.65f),
                shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onInteract() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CUSTOMIZE FUTURISTIC HUD",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberWhite,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canExitManually) {
                    OutlinedButton(
                        onClick = onExitDeskMode,
                        modifier = Modifier.height(40.dp),
                        shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                        border = BorderStroke(1.dp, CyberBorderGrey),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Text("EXIT HUD", style = MaterialTheme.typography.labelSmall, color = CyberWhite)
                    }
                }
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.height(40.dp),
                    shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                    border = BorderStroke(1.dp, accentColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CyberCyanContainer,
                        contentColor = accentColor,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text("DONE", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Style & Color Selectors side by side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CLOCK STYLE", style = MaterialTheme.typography.labelSmall, color = CyberSilverGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LandscapeStyle.entries.forEach { style ->
                        val selected = style == config.style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .background(
                                    if (selected) accentColor else CyberSurface,
                                    CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
                                )
                                .border(
                                    1.dp,
                                    if (selected) accentColor else CyberBorderGrey,
                                    CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
                                )
                                .clickable {
                                    onInteract()
                                    onUpdateConfig { it.copy(style = style) }
                                }
                                .testTag("landscape_style_${style.name}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = style.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) CyberBlack else CyberWhite,
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("COLOR THEME", style = MaterialTheme.typography.labelSmall, color = CyberSilverGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LandscapeColorMode.entries.forEach { mode ->
                        val selected = mode == config.colorMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .background(
                                    if (selected) accentColor else CyberSurface,
                                    CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
                                )
                                .border(
                                    1.dp,
                                    if (selected) accentColor else CyberBorderGrey,
                                    CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
                                )
                                .clickable {
                                    onInteract()
                                    onUpdateConfig { it.copy(colorMode = mode) }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) CyberBlack else CyberWhite,
                            )
                        }
                    }
                }
            }
        }

        // Quick Feature Toggles + Brightness Dimmer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HudToggleChip("SEC", config.showSeconds, accentColor) {
                onInteract()
                onUpdateConfig { it.copy(showSeconds = !it.showSeconds) }
            }
            HudToggleChip("DATE", config.showDateAndAlarm, accentColor) {
                onInteract()
                onUpdateConfig { it.copy(showDateAndAlarm = !it.showDateAndAlarm) }
            }
            HudToggleChip("GRID", config.showGridAndScanlines, accentColor) {
                onInteract()
                onUpdateConfig { it.copy(showGridAndScanlines = !it.showGridAndScanlines) }
            }
            HudToggleChip(if (use24Hour) "24H" else "12H", use24Hour, accentColor) {
                onInteract()
                onToggle24Hour()
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Rounded.Brightness6,
                contentDescription = "HUD Brightness",
                tint = accentColor,
                modifier = Modifier.size(18.dp),
            )
            Slider(
                value = config.brightness,
                onValueChange = { v ->
                    onInteract()
                    onUpdateConfig { it.copy(brightness = v) }
                },
                valueRange = 0.25f..1.0f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = CyberSurfaceElevated,
                ),
            )
        }
    }
}

@Composable
private fun HudToggleChip(
    label: String,
    active: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(38.dp)
            .background(
                if (active) CyberCyanContainer else CyberSurface,
                CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
            )
            .border(
                1.dp,
                if (active) accentColor else CyberBorderGrey,
                CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) accentColor else CyberSilverGrey,
        )
    }
}
