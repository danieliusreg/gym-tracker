package com.example.sporto_programele.ui.progress

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.Format
import com.example.sporto_programele.domain.WeekStats
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.Dates
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.components.workoutsText
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular

private enum class ChartMetric { Volume, Workouts }

/** Simple bar chart of the last weeks. Tap a bar to see its value. Drawn on Canvas, no chart library. */
@Composable
fun WeeklyChartCard(weeks: List<WeekStats>, modifier: Modifier = Modifier) {
    if (weeks.isEmpty()) return
    val locale = currentLocale()
    var metric by rememberSaveable { mutableStateOf(ChartMetric.Volume) }
    var selected by rememberSaveable { mutableIntStateOf(weeks.lastIndex) }
    if (selected > weeks.lastIndex) selected = weeks.lastIndex

    val values = weeks.map { if (metric == ChartMetric.Volume) it.volume.toFloat() else it.workouts.toFloat() }
    val max = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    val week = weeks[selected]
    val valueText = if (metric == ChartMetric.Volume) {
        stringResource(R.string.unit_kg, Format.volume(week.volume, locale))
    } else workoutsText(week.workouts)

    val inPreview = LocalInspectionMode.current
    val growth = remember { Animatable(if (inPreview) 1f else 0f) }
    LaunchedEffect(metric) {
        if (inPreview) return@LaunchedEffect
        growth.snapTo(0f)
        growth.animateTo(1f, tween(450))
    }

    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val baseline = MaterialTheme.colorScheme.outline
    val metricLabel = stringResource(if (metric == ChartMetric.Volume) R.string.chart_volume else R.string.chart_workouts)
    val chartDescription = stringResource(R.string.chart_description, metricLabel) + ": " +
        weeks.joinToString("; ") { w ->
            Dates.dayMonth(w.weekStart, locale) + " " +
                if (metric == ChartMetric.Volume) Format.volume(w.volume, locale) + " kg" else "${w.workouts}"
        }

    AppCard(modifier = modifier) {
        Text(
            stringResource(R.string.last_8_weeks),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Spacing.sm))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ChartMetric.entries.forEachIndexed { index, m ->
                SegmentedButton(
                    selected = metric == m,
                    onClick = { metric = m },
                    shape = SegmentedButtonDefaults.itemShape(index, ChartMetric.entries.size, MaterialTheme.shapes.small),
                    icon = {}
                ) {
                    Text(stringResource(if (m == ChartMetric.Volume) R.string.chart_volume else R.string.chart_workouts))
                }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(valueText, style = MaterialTheme.typography.headlineSmall.tabular())
        Text(
            stringResource(R.string.chart_selected_week, Dates.dayMonth(week.weekStart, locale)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Spacing.lg))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .semantics { contentDescription = chartDescription }
                .pointerInput(weeks.size) {
                    detectTapGestures { offset ->
                        val slot = size.width / weeks.size
                        selected = (offset.x / slot).toInt().coerceIn(0, weeks.lastIndex)
                    }
                }
        ) {
            val slot = size.width / weeks.size
            val barWidth = slot * 0.56f
            val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            val baselineWidth = 1.dp.toPx()
            val chartHeight = size.height - baselineWidth
            // A zero week is only the baseline, so it never looks like a full bar.
            drawLine(
                color = baseline,
                start = Offset(0f, size.height - baselineWidth / 2),
                end = Offset(size.width, size.height - baselineWidth / 2),
                strokeWidth = baselineWidth
            )
            values.forEachIndexed { i, v ->
                if (v <= 0f) return@forEachIndexed
                val left = i * slot + (slot - barWidth) / 2
                // Small weeks stay visible: at least the corner radius high.
                val h = ((v / max) * chartHeight).coerceAtLeast(radius.y * 2) * growth.value
                drawRoundRect(
                    color = if (i == selected) primary else muted,
                    topLeft = Offset(left, chartHeight - h),
                    size = Size(barWidth, h),
                    cornerRadius = radius
                )
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            weeks.forEachIndexed { i, w ->
                Text(
                    Dates.dayMonth(w.weekStart, locale),
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = if (i == selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
