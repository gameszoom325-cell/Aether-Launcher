package app.aether.feature.widgets

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.component.AetherChip
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherThemeTokens
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
private val DAY_FMT = DateTimeFormatter.ofPattern("EEE d", Locale.getDefault())
private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
private val TIMER_PRESETS = listOf(5, 15, 25)
private val WEEKDAYS = listOf("S", "M", "T", "W", "T", "F", "S")

/**
 * Real, functional Aether Widgets Hub:
 * - Live Device Pulse (RAM used/total, Battery %)
 * - Real interactive Focus Timer with solid cobalt circular progress arc
 * - Interactive current-month mini Calendar with today highlighted
 * - Quick launcher actions
 */
@Composable
fun WidgetsScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onOpenSearch: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val context = LocalContext.current

    val memoryInfo = remember(context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val totalGb = info.totalMem / (1024f * 1024f * 1024f)
        val usedGb = ((info.totalMem - info.availMem).coerceAtLeast(0L)) / (1024f * 1024f * 1024f)
        val ratio = if (info.totalMem > 0L) (usedGb / totalGb).coerceIn(0f, 1f) else 0.4f
        Triple(usedGb, totalGb, ratio)
    }
    val batteryPct = remember(context) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100
    }

    // Real ticking Focus Timer
    var presetMinutes by remember { mutableIntStateOf(25) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0) timerRunning = false
    }

    val totalSeconds = (presetMinutes * 60).coerceAtLeast(1)
    val timerProgress = (secondsLeft.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val mm = secondsLeft / 60
    val ss = secondsLeft % 60

    val today = remember { LocalDate.now() }
    val isResumed = app.aether.core.designsystem.effects.rememberIsLifecycleResumed()
    val previewClockText = remember { mutableStateOf(java.time.LocalTime.now().format(TIME_FMT)) }
    LaunchedEffect(isResumed) {
        while (isResumed) {
            val now = java.time.LocalTime.now()
            previewClockText.value = now.format(TIME_FMT)
            val msToNextMinute = ((60 - now.second) * 1_000L).coerceIn(1_000L, 60_000L)
            delay(msToNextMinute)
        }
    }
    val yearMonth = remember(today) { YearMonth.from(today) }
    val monthHeader = remember(yearMonth) { yearMonth.format(MONTH_FMT) }
    val todayHeader = remember(today) { today.format(DAY_FMT).uppercase() }
    val firstDayOfWeek = remember(yearMonth) { yearMonth.atDay(1).dayOfWeek.value % 7 } // Sun = 0
    val daysInMonth = yearMonth.lengthOfMonth()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            AetherTopBar(
                title = "Widget Canvas",
                onBack = onBack,
                trailingMono = todayHeader,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                // Dotted Widget Canvas Grid Preview matching Stitch reference
                val dotColor = MaterialTheme.colorScheme.outlineVariant
                val accent = AetherThemeTokens.colors.accent
                val surfaceCard = MaterialTheme.colorScheme.surface
                val canvasShape = RoundedCornerShape(16.dp)
                val widgetShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(canvasShape)
                        .background(surfaceCard)
                        .border(1.dp, AetherThemeTokens.colors.divider, canvasShape)
                        .drawWithCache {
                            val step = 20.dp.toPx()
                            val dotR = 1.dp.toPx()
                            onDrawBehind {
                                var y = step
                                while (y < size.height) {
                                    var x = step
                                    while (x < size.width) {
                                        drawCircle(dotColor, radius = dotR, center = Offset(x, y))
                                        x += step
                                    }
                                    y += step
                                }
                            }
                        }
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Home Grid",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Snap 4×4",
                                style = AetherThemeTokens.extraTypography.monoSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(widgetShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, accent, widgetShape)
                                .padding(14.dp),
                        ) {
                            Column {
                                Text(
                                    text = previewClockText.value,
                                    style = AetherThemeTokens.extraTypography.clockDisplayHero.copy(fontSize = 30.sp, lineHeight = 32.sp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "${today.format(DAY_FMT)} · Offline ready",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MiniCanvasTile(
                                title = "MEMORY",
                                value = String.format(Locale.US, "%.1f GB", memoryInfo.first),
                                subtitle = String.format(Locale.US, "of %.0f GB", memoryInfo.second),
                                modifier = Modifier.weight(1f),
                            )
                            MiniCanvasTile(
                                title = "BATTERY",
                                value = "$batteryPct%",
                                subtitle = if (batteryPct <= 20) "Low" else "Healthy",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Linear RAM bar (solid cobalt, zero rainbow gradient)
                AetherSectionHeader(
                    title = "Memory Usage",
                    trailingMono = "${(memoryInfo.third * 100).toInt()}%",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(memoryInfo.third)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(AetherThemeTokens.colors.accent),
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                AetherHairlineDivider()
                Spacer(modifier = Modifier.height(14.dp))

                // Interactive Focus Timer with crisp solid cobalt arc
                AetherSectionHeader(title = "Focus Timer", trailingMono = "${presetMinutes}m")
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val track = MaterialTheme.colorScheme.outlineVariant
                        val arcColor = AetherThemeTokens.colors.accent
                        Spacer(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithCache {
                                    val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                    onDrawBehind {
                                        drawArc(
                                            color = track,
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = stroke,
                                        )
                                        drawArc(
                                            color = arcColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f * timerProgress,
                                            useCenter = false,
                                            style = stroke,
                                        )
                                    }
                                },
                        )
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", mm, ss),
                            style = AetherThemeTokens.extraTypography.monoMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TIMER_PRESETS.forEach { mins ->
                                AetherChip(
                                    label = "${mins}m",
                                    selected = presetMinutes == mins,
                                    onClick = {
                                        presetMinutes = mins
                                        timerRunning = false
                                        secondsLeft = mins * 60
                                    },
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(AetherThemeTokens.colors.accentBrush)
                                    .clickable(role = Role.Button) {
                                        if (secondsLeft == 0) secondsLeft = presetMinutes * 60
                                        timerRunning = !timerRunning
                                    }
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = if (timerRunning) "Pause" else "Start",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) {
                                        timerRunning = false
                                        secondsLeft = presetMinutes * 60
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))
                AetherHairlineDivider()
                Spacer(modifier = Modifier.height(14.dp))

                // 3. Clean open Calendar grid
                AetherSectionHeader(title = monthHeader)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    WEEKDAYS.forEach { d ->
                        Text(
                            text = d,
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val totalCells = firstDayOfWeek + daysInMonth
                val rows = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val cell = r * 7 + c
                                val day = cell - firstDayOfWeek + 1
                                val valid = day in 1..daysInMonth
                                val isToday = valid && day == today.dayOfMonth
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (valid) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isToday) Modifier.background(AetherThemeTokens.colors.accentBrush)
                                                    else Modifier,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                style = AetherThemeTokens.extraTypography.monoSmall.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                                ),
                                                color = if (isToday) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                AetherHairlineDivider()
                Spacer(modifier = Modifier.height(14.dp))

                // 4. Quick Launch pills
                AetherSectionHeader(title = "Quick Access")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AetherChip(label = "Search", selected = true, onClick = onOpenSearch)
                    AetherChip(label = "App Drawer", onClick = onOpenDrawer)
                    AetherChip(label = "Settings", onClick = onOpenSettings)
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun MiniCanvasTile(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val tileShape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(tileShape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, AetherThemeTokens.colors.divider, tileShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = AetherThemeTokens.extraTypography.monoSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
