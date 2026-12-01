package com.example.ui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberBorderGrey
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberSilverGrey
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    showGrid: Boolean = true,
    accentColor: Color = CyberCyan,
    content: @Composable BoxScope.() -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_bg_scan")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scanline_y",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBlack),
    ) {
        if (showGrid) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Subtle top-center cyan atmosphere glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.09f),
                            accentColor.copy(alpha = 0.02f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.14f),
                        radius = size.maxDimension * 0.65f,
                    ),
                )

                // Hairline tech grid
                val step = 34.dp.toPx()
                val gridColor = accentColor.copy(alpha = 0.045f)
                var x = 0f
                while (x <= size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f,
                    )
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                    y += step
                }

                // Moving horizontal cyber scan beam
                val scanY = size.height * scanProgress
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.06f),
                            Color.Transparent,
                        ),
                        startY = scanY - 48.dp.toPx(),
                        endY = scanY + 48.dp.toPx(),
                    ),
                    topLeft = Offset(0f, scanY - 48.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width, 96.dp.toPx()),
                )
            }
        }
        content()
    }
}

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    accentColor: Color = CyberCyan,
    shape: Shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
    containerColor: Color = if (highlighted) CyberSurfaceElevated else CyberSurface,
    content: @Composable BoxScope.() -> Unit,
) {
    val borderColor = if (highlighted) accentColor.copy(alpha = 0.72f) else CyberBorderGrey
    Surface(
        modifier = modifier.drawWithContent {
            drawContent()
            // Subtle HUD corner brackets on top-right & bottom-left
            val tick = 9.dp.toPx()
            val stroke = 1.6.dp.toPx()
            val bracketColor = if (highlighted) accentColor else accentColor.copy(alpha = 0.35f)
            drawLine(
                color = bracketColor,
                start = Offset(size.width - tick, 1.dp.toPx()),
                end = Offset(size.width - 1.dp.toPx(), 1.dp.toPx()),
                strokeWidth = stroke,
            )
            drawLine(
                color = bracketColor,
                start = Offset(size.width - 1.dp.toPx(), 1.dp.toPx()),
                end = Offset(size.width - 1.dp.toPx(), tick),
                strokeWidth = stroke,
            )
            drawLine(
                color = bracketColor,
                start = Offset(1.dp.toPx(), size.height - tick),
                end = Offset(1.dp.toPx(), size.height - 1.dp.toPx()),
                strokeWidth = stroke,
            )
            drawLine(
                color = bracketColor,
                start = Offset(1.dp.toPx(), size.height - 1.dp.toPx()),
                end = Offset(tick, size.height - 1.dp.toPx()),
                strokeWidth = stroke,
            )
        },
        shape = shape,
        color = containerColor,
        border = BorderStroke(if (highlighted) 1.2.dp else 1.dp, borderColor),
        tonalElevation = if (highlighted) 4.dp else 1.dp,
    ) {
        Box(content = content)
    }
}

@Composable
fun CyberSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(14.dp)
                    .background(CyberCyan),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "// $title",
                style = MaterialTheme.typography.labelLarge,
                color = CyberSilverGrey,
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun CyberBadge(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    accentColor: Color = CyberCyan,
) {
    val bg = if (highlighted) CyberCyanContainer else CyberSurfaceElevated
    val border = if (highlighted) accentColor.copy(alpha = 0.7f) else CyberBorderGrey
    val textColor = if (highlighted) accentColor else CyberWhite.copy(alpha = 0.85f)
    Box(
        modifier = modifier
            .background(bg, CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp))
            .border(1.dp, border, CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
        )
    }
}

object TimeFormatUtils {

    data class FormattedClock(
        val hoursMinutes: String,
        val seconds: String,
        val period: String,
        val dateText: String,
        val zoneTag: String,
        val hour24: Int,
        val minute: Int,
        val second: Int,
        val millis: Int,
    )

    fun formatLocalClock(nowMillis: Long, use24Hour: Boolean): FormattedClock {
        val tz = TimeZone.getDefault()
        return formatZoneClock(nowMillis, tz, use24Hour)
    }

    fun formatZoneClock(nowMillis: Long, tz: TimeZone, use24Hour: Boolean): FormattedClock {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)
        val millis = cal.get(Calendar.MILLISECOND)

        val displayHour = if (use24Hour) {
            hour24
        } else {
            when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
        }
        val period = if (use24Hour) "24H" else if (hour24 < 12) "AM" else "PM"
        val hm = String.format(Locale.US, "%02d:%02d", displayHour, minute)
        val sec = String.format(Locale.US, "%02d", second)

        val dateFmt = SimpleDateFormat("EEE • MMM dd, yyyy", Locale.US).apply { timeZone = tz }
        val offsetMillis = tz.getOffset(nowMillis)
        val offsetHours = offsetMillis / 3_600_000
        val offsetRemMins = abs((offsetMillis % 3_600_000) / 60_000)
        val sign = if (offsetMillis >= 0) "+" else "-"
        val utcStr = if (offsetRemMins == 0) {
            "UTC$sign${abs(offsetHours)}"
        } else {
            String.format(Locale.US, "UTC%s%d:%02d", sign, abs(offsetHours), offsetRemMins)
        }
        val shortName = tz.getDisplayName(tz.inDaylightTime(Date(nowMillis)), TimeZone.SHORT, Locale.US)

        return FormattedClock(
            hoursMinutes = hm,
            seconds = sec,
            period = period,
            dateText = dateFmt.format(Date(nowMillis)).uppercase(Locale.US),
            zoneTag = "$shortName • $utcStr",
            hour24 = hour24,
            minute = minute,
            second = second,
            millis = millis,
        )
    }

    fun formatRelativeZoneDelta(nowMillis: Long, targetZoneId: String): String {
        val localTz = TimeZone.getDefault()
        val targetTz = TimeZone.getTimeZone(targetZoneId)
        val diffMillis = targetTz.getOffset(nowMillis) - localTz.getOffset(nowMillis)
        val diffHours = diffMillis / 3_600_000.0

        val localCal = Calendar.getInstance(localTz).apply { timeInMillis = nowMillis }
        val targetCal = Calendar.getInstance(targetTz).apply { timeInMillis = nowMillis }
        val dayDelta = targetCal.get(Calendar.DAY_OF_YEAR) - localCal.get(Calendar.DAY_OF_YEAR) +
            (targetCal.get(Calendar.YEAR) - localCal.get(Calendar.YEAR)) * 365

        val dayLabel = when {
            dayDelta > 0 -> "TOMORROW"
            dayDelta < 0 -> "YESTERDAY"
            else -> "TODAY"
        }

        val hoursText = when {
            abs(diffHours) < 0.01 -> "LOCAL SYNC"
            diffHours % 1.0 == 0.0 -> {
                val h = diffHours.toInt()
                if (h > 0) "+${h}H" else "${h}H"
            }
            else -> {
                val sign = if (diffHours > 0) "+" else ""
                String.format(Locale.US, "%s%.1fH", sign, diffHours)
            }
        }
        return "$dayLabel • $hoursText"
    }

    fun formatTimerDisplay(millis: Long): Pair<String, String> {
        val clamped = millis.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val tenths = ((clamped % 1000L) / 100L).toInt()
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        val main = if (hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
        return main to ".${tenths}"
    }
}

fun Dp.coerceMinTouchTarget(): Dp = if (this < 48.dp) 48.dp else this
