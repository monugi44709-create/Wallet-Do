package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CreatorTheme
import kotlin.math.max
import kotlin.math.roundToInt

data class ChartPoint(
    val label: String,
    val value: Float
)

data class DonutSegment(
    val label: String,
    val value: Float,
    val color: Color,
    val growthLabel: String = "",
    val valueLabel: String = ""
)

@Composable
fun SmoothAreaLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    showHistogramTicks: Boolean = false,
    yAxisOnRight: Boolean = false,
    valueFormatter: (Float) -> String = { it.roundToInt().toString() },
    chartHeight: Dp = 190.dp
) {
    val ext = CreatorTheme.colors
    val progress = remember(points) { Animatable(0f) }
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(chartHeight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No chart data for this range",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val safePoints = if (points.size == 1) listOf(points.first(), points.first()) else points
    val minVal = (safePoints.minOfOrNull { it.value } ?: 0f).let { if (it > 0f) it * 0.72f else 0f }
    val rawMax = safePoints.maxOfOrNull { it.value } ?: 1f
    val maxVal = max(rawMax * 1.1f, minVal + 1f)
    val span = (maxVal - minVal).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Interactive tooltip row
        val activePoint = selectedIndex?.let { safePoints.getOrNull(it) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activePoint != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(lineColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${activePoint.label}  •  ${valueFormatter(activePoint.value)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = lineColor
                    )
                }
            } else {
                Text(
                    text = "Tap or scrub chart to inspect",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val yLabels = listOf(maxVal, minVal + span * 0.66f, minVal + span * 0.33f, minVal)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!yAxisOnRight) {
                Column(
                    modifier = Modifier
                        .width(42.dp)
                        .fillMaxSize()
                        .padding(bottom = if (showHistogramTicks) 18.dp else 4.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    yLabels.forEach { v ->
                        Text(
                            text = valueFormatter(v),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .pointerInput(safePoints) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width) * (safePoints.size - 1))
                                .roundToInt()
                                .coerceIn(0, safePoints.lastIndex)
                            selectedIndex = idx
                        }
                    }
                    .pointerInput(safePoints) {
                        detectHorizontalDragGestures(
                            onDragEnd = { },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val idx = ((change.position.x / size.width) * (safePoints.size - 1))
                                    .roundToInt()
                                    .coerceIn(0, safePoints.lastIndex)
                                selectedIndex = idx
                            }
                        )
                    }
            ) {
                val w = size.width
                val bottomReserve = if (showHistogramTicks) 22.dp.toPx() else 6.dp.toPx()
                val h = (size.height - bottomReserve).coerceAtLeast(10f)
                val stepX = if (safePoints.size > 1) w / (safePoints.size - 1) else w

                // Dashed horizontal grid lines
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                for (i in 0..3) {
                    val y = (h / 3f) * i
                    drawLine(
                        color = ext.chartGrid,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                val coords = safePoints.mapIndexed { idx, pt ->
                    val x = idx * stepX
                    val norm = ((pt.value - minVal) / span).coerceIn(0f, 1f)
                    val y = h - norm * h
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val ctrlX = (p0.x + p1.x) / 2f
                        cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }

                clipRect(right = w * progress.value) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = if (ext.isDark) 0.34f else 0.24f),
                                lineColor.copy(alpha = 0.02f)
                            ),
                            startY = 0f,
                            endY = h
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Bottom histogram tick strip matching Screenshot 1
                if (showHistogramTicks) {
                    val tickCount = 34
                    val tickWidth = 2.dp.toPx()
                    val tickGap = w / tickCount
                    for (i in 0 until tickCount) {
                        val srcIdx = ((i.toFloat() / tickCount) * safePoints.size)
                            .toInt()
                            .coerceIn(0, safePoints.lastIndex)
                        val norm = ((safePoints[srcIdx].value - minVal) / span).coerceIn(0.18f, 1f)
                        val barH = norm * 14.dp.toPx()
                        val x = i * tickGap + tickGap * 0.3f
                        drawRoundRect(
                            color = if (selectedIndex == srcIdx) lineColor else ext.histogramBar,
                            topLeft = Offset(x, size.height - barH),
                            size = Size(tickWidth, barH),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }

                // Selected inspection dot & vertical guide
                selectedIndex?.let { idx ->
                    val target = coords.getOrNull(idx) ?: return@let
                    drawLine(
                        color = lineColor.copy(alpha = 0.45f),
                        start = Offset(target.x, 0f),
                        end = Offset(target.x, h),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                    )
                    drawCircle(
                        color = lineColor.copy(alpha = 0.25f),
                        radius = 10.dp.toPx(),
                        center = target
                    )
                    drawCircle(
                        color = lineColor,
                        radius = 4.5.dp.toPx(),
                        center = target
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = target
                    )
                }
            }

            if (yAxisOnRight) {
                Column(
                    modifier = Modifier
                        .width(46.dp)
                        .fillMaxSize()
                        .padding(start = 8.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yLabels.forEach { v ->
                        Text(
                            text = valueFormatter(v),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Evenly spaced X-axis labels
        val labelIndices = remember(safePoints.size) {
            val count = minOf(5, safePoints.size)
            if (count <= 1) listOf(0)
            else List(count) { i -> ((i.toFloat() / (count - 1)) * (safePoints.size - 1)).roundToInt() }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (yAxisOnRight) 0.dp else 42.dp,
                    end = if (yAxisOnRight) 46.dp else 0.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labelIndices.forEach { idx ->
                Text(
                    text = safePoints[idx].label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun HeroCircularRingGauge(
    primaryValue: String,
    topLabel: String,
    bottomLabel: String,
    progressFraction: Float,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 230.dp,
    strokeWidth: Dp = 14.dp
) {
    val ext = CreatorTheme.colors
    val animated = remember(progressFraction) { Animatable(0f) }
    LaunchedEffect(progressFraction) {
        animated.snapTo(0f)
        animated.animateTo(
            targetValue = progressFraction.coerceIn(0.05f, 1f),
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val diameter = this.size.minDimension - inset * 2
            val topLeft = Offset(inset, inset)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = ext.cardBorder,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Soft outer halo
            drawArc(
                color = primaryColor.copy(alpha = 0.14f),
                startAngle = -90f,
                sweepAngle = 360f * animated.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx + 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(primaryColor, secondaryColor, primaryColor)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animated.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = topLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bottomLabel,
                style = MaterialTheme.typography.bodySmall,
                color = ext.textMuted
            )
        }
    }
}

@Composable
fun DualDonutChart(
    segments: List<DonutSegment>,
    centerTitle: String,
    centerValue: String,
    modifier: Modifier = Modifier,
    donutSize: Dp = 128.dp
) {
    val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    val animated = remember(segments) { Animatable(0f) }
    LaunchedEffect(segments) {
        animated.snapTo(0f)
        animated.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(donutSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val inset = stroke / 2f + 2.dp.toPx()
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                var startAngle = -90f
                val gap = if (segments.size > 1) 4f else 0f
                segments.forEach { seg ->
                    val sweep = ((seg.value / total) * 360f * animated.value - gap).coerceAtLeast(2f)
                    drawArc(
                        color = seg.color,
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                    startAngle += (seg.value / total) * 360f * animated.value
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            segments.forEach { seg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(seg.color)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = seg.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (seg.valueLabel.isNotEmpty()) {
                            Text(
                                text = seg.valueLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (seg.growthLabel.isNotEmpty()) {
                        Text(
                            text = seg.growthLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = CreatorTheme.colors.positive
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SegmentedProgressBar(
    fraction: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    striped: Boolean = true
) {
    val ext = CreatorTheme.colors
    val animated = remember(fraction) { Animatable(0f) }
    LaunchedEffect(fraction) {
        animated.snapTo(0f)
        animated.animateTo(fraction.coerceIn(0f, 1f), animationSpec = tween(600, easing = FastOutSlowInEasing))
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(ext.chartGrid)
    ) {
        val fillW = size.width * animated.value
        if (fillW <= 0f) return@Canvas
        drawRoundRect(
            color = fillColor,
            topLeft = Offset.Zero,
            size = Size(fillW, size.height),
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
        )
        if (striped) {
            clipRect(right = fillW) {
                val stripeStep = 9.dp.toPx()
                var x = -size.height
                while (x < fillW + size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.16f),
                        start = Offset(x, size.height),
                        end = Offset(x + size.height, 0f),
                        strokeWidth = 2.dp.toPx()
                    )
                    x += stripeStep
                }
            }
        }
    }
}

@Composable
fun SparklineMiniBar(
    values: List<Float>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return
    val maxV = values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
    Row(
        modifier = modifier.height(24.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        values.takeLast(12).forEach { v ->
            val hFrac = (v / maxV).coerceIn(0.16f, 1f)
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp * hFrac)
                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                    .background(barColor.copy(alpha = 0.35f + 0.65f * hFrac))
            )
        }
    }
}

@Composable
fun StyledCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = CreatorTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        content()
    }
}
