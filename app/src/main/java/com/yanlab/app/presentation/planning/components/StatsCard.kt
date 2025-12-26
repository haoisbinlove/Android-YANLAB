//package com.yanlab.app.presentation.planning.components
//
//import androidx.compose.foundation.Canvas
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.BoxWithConstraints
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.aspectRatio
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.fillMaxHeight
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.offset
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.sizeIn
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.layout.IntrinsicSize
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.material3.VerticalDivider
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.geometry.Size
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.drawscope.DrawScope
//import androidx.compose.ui.platform.LocalDensity
//import androidx.compose.ui.text.AnnotatedString
//import androidx.compose.ui.text.ExperimentalTextApi
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.rememberTextMeasurer
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.Constraints
//import androidx.compose.ui.unit.Dp
//import androidx.compose.ui.unit.IntOffset
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.yanlab.app.presentation.planning.FocusBreakdownItem
//import kotlin.math.cos
//import kotlin.math.min
//import kotlin.math.roundToInt
//import kotlin.math.sin
//
//@Composable
//fun StatsCard(
//    title: String,
//    value: String,
//    description: String? = null,
//    icon: @Composable (() -> Unit)? = null,
//    modifier: Modifier = Modifier
//) {
//    Card(
//        modifier = modifier,
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.primaryContainer
//        )
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = title,
//                    style = MaterialTheme.typography.labelMedium,
//                    color = MaterialTheme.colorScheme.onPrimaryContainer
//                )
//                icon?.invoke()
//            }
//            Text(
//                text = value,
//                style = MaterialTheme.typography.headlineMedium,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.onPrimaryContainer
//            )
//            description?.let {
//                Text(
//                    text = it,
//                    style = MaterialTheme.typography.bodySmall,
//                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun TodayStatsSection(
//    totalPlans: Int,
//    completedPlans: Int,
//    totalTimeText: String,
//    completionRateText: String,
//    focusBreakdown: List<FocusBreakdownItem>,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier.padding(16.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//        Text(
//            text = "\u4eca\u65e5\u7edf\u8ba1",
//            style = MaterialTheme.typography.titleLarge
//        )
//        val statItems = listOf(
//            TodayStatDisplay(
//                topLabel = "\u4eca\u65e5\u5b8c\u6210",
//                value = "$completedPlans/$totalPlans",
//                bottomLabel = "\u5b8c\u6210\u8ba1\u5212"
//            ),
//            TodayStatDisplay(
//                topLabel = "\u7d2f\u8ba1\u4e13\u6ce8",
//                value = totalTimeText,
//                bottomLabel = "\u4e13\u6ce8\u65f6\u957f"
//            ),
//            TodayStatDisplay(
//                topLabel = "\u5e73\u5747\u5b8c\u6210\u7387",
//                value = completionRateText,
//                bottomLabel = "\u5b8c\u6210\u7387"
//            )
//        )
//
//        Card(
//            modifier = Modifier.fillMaxWidth(),
//            shape = RoundedCornerShape(16.dp),
//            colors = CardDefaults.cardColors(
//                containerColor = MaterialTheme.colorScheme.primaryContainer
//            )
//        ) {
//            TodayStatsGrid(
//                stats = statItems,
//                dividerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
//                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
//            )
//        }
//        FocusBreakdownChart(
//            breakdown = focusBreakdown,
//            modifier = Modifier.fillMaxWidth()
//        )
//    }
//}
//
//private data class TodayStatDisplay(
//    val topLabel: String,
//    val value: String,
//    val bottomLabel: String
//)
//
//@Composable
//private fun TodayStatsGrid(
//    stats: List<TodayStatDisplay>,
//    dividerColor: Color,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier.fillMaxWidth(),
//        verticalArrangement = Arrangement.spacedBy(8.dp)
//    ) {
//        StatsRow(
//            stats = stats,
//            dividerColor = dividerColor,
//            textProvider = { it.topLabel },
//            textStyle = MaterialTheme.typography.bodyMedium,
//            fontWeight = FontWeight.Medium,
//            alpha = 0.85f
//        )
//        StatsRow(
//            stats = stats,
//            dividerColor = dividerColor,
//            textProvider = { it.value },
//            textStyle = MaterialTheme.typography.titleLarge,
//            fontWeight = FontWeight.Bold
//        )
//        StatsRow(
//            stats = stats,
//            dividerColor = dividerColor,
//            textProvider = { it.bottomLabel },
//            textStyle = MaterialTheme.typography.bodyMedium,
//            fontWeight = FontWeight.Medium,
//            alpha = 0.8f
//        )
//    }
//}
//
//@Composable
//private fun StatsRow(
//    stats: List<TodayStatDisplay>,
//    dividerColor: Color,
//    textProvider: (TodayStatDisplay) -> String,
//    textStyle: androidx.compose.ui.text.TextStyle,
//    fontWeight: FontWeight? = null,
//    alpha: Float = 1f
//) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(IntrinsicSize.Min),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        stats.forEachIndexed { index, stat ->
//            Box(
//                modifier = Modifier
//                    .weight(1f)
//                    .padding(horizontal = 4.dp),
//                contentAlignment = Alignment.Center
//            ) {
//                Text(
//                    text = textProvider(stat),
//                    style = textStyle,
//                    fontWeight = fontWeight,
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis,
//                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = alpha),
//                    textAlign = TextAlign.Center
//                )
//            }
//            if (index < stats.lastIndex) {
//                VerticalDivider(
//                    modifier = Modifier
//                        .fillMaxHeight()
//                        .padding(horizontal = 4.dp),
//                    color = dividerColor
//                )
//            }
//        }
//    }
//}
//
//@Composable
//private fun FocusBreakdownChart(
//    breakdown: List<FocusBreakdownItem>,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier.padding(top = 8.dp),
//        verticalArrangement = Arrangement.spacedBy(6.dp),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text(
//            text = "\u4e13\u6ce8\u5206\u5e03",
//            style = MaterialTheme.typography.titleMedium,
//            color = MaterialTheme.colorScheme.onBackground
//        )
//        if (breakdown.isEmpty()) {
//            Text(
//                text = "\u6682\u65e0\u5df2\u5b8c\u6210\u8ba1\u5212",
//                style = MaterialTheme.typography.bodyMedium,
//                color = MaterialTheme.colorScheme.onSurfaceVariant
//            )
//        } else {
//            val chartColors = remember {
//                listOf(
//                    Color(0xFFB79CED),
//                    Color(0xFF82B0FF),
//                    Color(0xFFFFB6B9),
//                    Color(0xFFFFD97D),
//                    Color(0xFF7BC9A4)
//                )
//            }
//            val segments = breakdown.mapIndexed { index, item ->
//                PieSegment(
//                    label = item.label,
//                    minutes = item.minutes,
//                    color = chartColors[index % chartColors.size]
//                )
//            }
//            val totalMinutes = segments.sumOf { it.minutes }
//            if (totalMinutes == 0) {
//                Text(
//                    text = "\u6682\u65e0\u4e13\u6ce8\u65f6\u957f\u6570\u636e",
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            } else {
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(vertical = 6.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    PieChartWithLabels(
//                        modifier = Modifier
//                            .fillMaxWidth(0.75f)
//                            .aspectRatio(1f)
//                            .sizeIn(
//                                minWidth = 200.dp,
//                                minHeight = 200.dp,
//                                maxWidth = 300.dp,
//                                maxHeight = 300.dp
//                            ),
//                        segments = segments,
//                        totalMinutes = totalMinutes
//                    )
//                }
//            }
//        }
//    }
//}
//
//private data class PieSegment(
//    val label: String,
//    val minutes: Int,
//    val color: Color
//)
//
//@Composable
//@OptIn(ExperimentalTextApi::class)
//private fun PieChartWithLabels(
//    modifier: Modifier,
//    segments: List<PieSegment>,
//    totalMinutes: Int
//) {
//    BoxWithConstraints(modifier = modifier) {
//        val density = LocalDensity.current
//        val boxSize = if (maxWidth < maxHeight) maxWidth else maxHeight
//        val chartSizePx = with(density) { boxSize.toPx() }
//        val center = Offset(chartSizePx / 2f, chartSizePx / 2f)
//        val chartRatio = 0.62f
//        val chartDiameterPx = chartSizePx * chartRatio
//        val chartRadiusPx = chartDiameterPx / 2f
//        val connectorStart = chartRadiusPx + with(density) { 6.dp.toPx() }
//        val connectorEnd = chartRadiusPx + with(density) { 24.dp.toPx() }
//        val connectorHorizontal = with(density) { 26.dp.toPx() }
//        val labelHorizontalPaddingPx = with(density) { 6.dp.toPx() }
//        val labelLineLengthPx = with(density) { 24.dp.toPx() }
//        val minLabelWidthPx = with(density) { 140.dp.toPx() }
//        val maxLabelWidthPx = with(density) { 320.dp.toPx() }
//        val labelFontSizePx = with(density) { 13.sp.toPx() }
//        val labelLineHeightPx = labelFontSizePx * 1.4f
//        val labelMaxHeightPx = labelLineHeightPx * 3f
//        val edgeMarginPx = with(density) { 12.dp.toPx() }
//        val innerLabelWidth = 60.dp
//        val innerLabelWidthPx = with(density) { innerLabelWidth.toPx() }
//        val innerLabelHalfWidthPx = innerLabelWidthPx / 2f
//        val innerLabelHalfHeightPx = with(density) { 10.dp.toPx() }
//
//        val sliceData = remember(segments, totalMinutes) {
//            var startAngle = -90f
//            segments.map { segment ->
//                val sweep = 360f * (segment.minutes / totalMinutes.toFloat())
//                val data = SliceData(
//                    segment = segment,
//                    startAngle = startAngle,
//                    sweepAngle = sweep
//                )
//                startAngle += sweep
//                data
//            }
//        }
//
//        val labelInfos = remember(sliceData, chartSizePx) {
//            sliceData.filter { it.sweepAngle > 0f }.map { slice ->
//                val middleAngle = slice.startAngle + slice.sweepAngle / 2f
//                val radians = Math.toRadians(middleAngle.toDouble())
//                val dirX = cos(radians).toFloat()
//                val dirY = sin(radians).toFloat()
//                val start = Offset(
//                    x = center.x + dirX * connectorStart,
//                    y = center.y + dirY * connectorStart
//                )
//                val mid = Offset(
//                    x = center.x + dirX * connectorEnd,
//                    y = center.y + dirY * connectorEnd
//                )
//                val end = Offset(
//                    x = mid.x + if (dirX >= 0f) connectorHorizontal else -connectorHorizontal,
//                    y = mid.y
//                )
//                LabelInfo(
//                    slice = slice.segment,
//                    startPoint = start,
//                    midPoint = mid,
//                    endPoint = end
//                )
//            }
//        }
//
//        val textMeasurer = rememberTextMeasurer()
//        val labelTextStyle = MaterialTheme.typography.bodySmall.copy(
//            fontSize = 13.sp,
//            color = MaterialTheme.colorScheme.onSurface
//        )
//
//        val labelPlacements = labelInfos.mapNotNull { info ->
//            val isRight = info.midPoint.x >= center.x
//            val anchorX = info.midPoint.x
//            val availableWidth = if (isRight) {
//                chartSizePx - edgeMarginPx - anchorX - labelHorizontalPaddingPx
//            } else {
//                anchorX - edgeMarginPx - labelHorizontalPaddingPx
//            }
//            if (availableWidth <= 12f) return@mapNotNull null
//            val labelBoxWidth = availableWidth
//                .coerceAtMost(maxLabelWidthPx)
//                .coerceAtLeast(minLabelWidthPx.coerceAtMost(availableWidth))
//            val textLayout = textMeasurer.measure(
//                text = AnnotatedString(info.slice.label),
//                style = labelTextStyle,
//                maxLines = 3,
//                overflow = TextOverflow.Ellipsis,
//                constraints = Constraints(maxWidth = labelBoxWidth.roundToInt())
//            )
//            val textHeight = textLayout.size.height
//                .takeIf { it > 0 }
//                ?.toFloat()
//                ?.coerceAtLeast(labelLineHeightPx)
//                ?: labelLineHeightPx
//            val minTextY = edgeMarginPx
//            val maxTextY = chartSizePx - edgeMarginPx - textHeight
//            val textY = (info.midPoint.y - textHeight / 2f)
//                .coerceIn(minTextY, maxTextY)
//            val adjustedCenterY = textY + textHeight / 2f
//            val desiredTextX = if (isRight) {
//                anchorX + labelLineLengthPx + labelHorizontalPaddingPx
//            } else {
//                anchorX - labelLineLengthPx - labelHorizontalPaddingPx - labelBoxWidth
//            }
//            val textX = if (isRight) {
//                desiredTextX.coerceAtMost(chartSizePx - edgeMarginPx - labelBoxWidth)
//            } else {
//                desiredTextX.coerceAtLeast(edgeMarginPx)
//            }
//            val lineEndX = if (isRight) {
//                minOf(anchorX + labelLineLengthPx, textX - labelHorizontalPaddingPx)
//            } else {
//                maxOf(anchorX - labelLineLengthPx, textX + labelBoxWidth + labelHorizontalPaddingPx)
//            }
//
//            LabelPlacement(
//                slice = info.slice,
//                startPoint = info.startPoint,
//                cornerPoint = info.midPoint,
//                alignPoint = Offset(info.midPoint.x, adjustedCenterY),
//                lineEndPoint = Offset(lineEndX, adjustedCenterY),
//                textOffset = IntOffset(textX.roundToInt(), textY.roundToInt()),
//                textWidthDp = with(density) { labelBoxWidth.toDp() },
//                textWidthPx = labelBoxWidth,
//                isRightSide = isRight
//            )
//        }
//
//        val innerMinutes = remember(sliceData, chartRadiusPx) {
//            sliceData.mapNotNull { slice ->
//                if (slice.segment.minutes <= 0 || slice.sweepAngle < 12f) return@mapNotNull null
//                val middleAngle = slice.startAngle + slice.sweepAngle / 2f
//                val radians = Math.toRadians(middleAngle.toDouble())
//                val distance = chartRadiusPx * 0.45f
//                InnerLabelInfo(
//                    slice = slice.segment,
//                    position = Offset(
//                        x = center.x + cos(radians).toFloat() * distance,
//                        y = center.y + sin(radians).toFloat() * distance
//                    )
//                )
//            }
//        }
//
//        Box(modifier = Modifier.size(boxSize)) {
//            Canvas(modifier = Modifier.matchParentSize()) {
//                val actualDiameter = size.minDimension * chartRatio
//                val topLeft = Offset(
//                    (size.width - actualDiameter) / 2f,
//                    (size.height - actualDiameter) / 2f
//                )
//                val chartSize = Size(actualDiameter, actualDiameter)
//                sliceData.forEach { slice ->
//                    drawArc(
//                        color = slice.segment.color,
//                        startAngle = slice.startAngle,
//                        sweepAngle = slice.sweepAngle,
//                        useCenter = true,
//                        topLeft = topLeft,
//                        size = chartSize
//                    )
//                }
//                labelPlacements.forEach { drawConnector(it) }
//            }
//
//            labelPlacements.forEach { placement ->
//                Text(
//                    text = placement.slice.label,
//                    style = labelTextStyle,
//                    textAlign = if (placement.isRightSide) TextAlign.Start else TextAlign.End,
//                    maxLines = 3,
//                    overflow = TextOverflow.Ellipsis,
//                    modifier = Modifier
//                        .offset {
//                            IntOffset(
//                                placement.textOffset.x,
//                                placement.textOffset.y
//                            )
//                        }
//                        .width(placement.textWidthDp)
//                )
//            }
//
//            innerMinutes.forEach { info ->
//                Text(
//                    text = "${info.slice.minutes}\u5206\u949f",
//                    style = MaterialTheme.typography.labelSmall.copy(
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.SemiBold
//                    ),
//                    color = Color.White,
//                    textAlign = TextAlign.Center,
//                    modifier = Modifier
//                        .offset {
//                            IntOffset(
//                                (info.position.x - innerLabelHalfWidthPx).roundToInt(),
//                                (info.position.y - innerLabelHalfHeightPx).roundToInt()
//                            )
//                        }
//                        .width(innerLabelWidth)
//                )
//            }
//        }
//    }
//}
//
//private data class SliceData(
//    val segment: PieSegment,
//    val startAngle: Float,
//    val sweepAngle: Float
//)
//
//private data class LabelInfo(
//    val slice: PieSegment,
//    val startPoint: Offset,
//    val midPoint: Offset,
//    val endPoint: Offset
//)
//
//private data class LabelPlacement(
//    val slice: PieSegment,
//    val startPoint: Offset,
//    val cornerPoint: Offset,
//    val alignPoint: Offset,
//    val lineEndPoint: Offset,
//    val textOffset: IntOffset,
//    val textWidthDp: Dp,
//    val textWidthPx: Float,
//    val isRightSide: Boolean
//)
//
//private data class InnerLabelInfo(
//    val slice: PieSegment,
//    val position: Offset
//)
//
//private fun DrawScope.drawConnector(placement: LabelPlacement) {
//    val strokeWidth = 2.dp.toPx()
//    drawLine(
//        color = placement.slice.color,
//        start = placement.startPoint,
//        end = placement.cornerPoint,
//        strokeWidth = strokeWidth
//    )
//    if (placement.cornerPoint != placement.alignPoint) {
//        drawLine(
//            color = placement.slice.color,
//            start = placement.cornerPoint,
//            end = placement.alignPoint,
//            strokeWidth = strokeWidth
//        )
//    }
//    drawLine(
//        color = placement.slice.color,
//        start = placement.alignPoint,
//        end = placement.lineEndPoint,
//        strokeWidth = strokeWidth
//    )
//}


package com.yanlab.app.presentation.planning.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yanlab.app.presentation.planning.FocusBreakdownItem
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StatsCard(
    title: String,
    value: String,
    description: String? = null,
    icon: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                icon?.invoke()
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun TodayStatsSection(
    totalPlans: Int,
    completedPlans: Int,
    totalTimeText: String,
    completionRateText: String,
    focusBreakdown: List<FocusBreakdownItem>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "📊 今日统计",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        val statItems = listOf(
            TodayStatDisplay(
                topLabel = "今日完成",
                value = "$completedPlans/$totalPlans",
                bottomLabel = "完成计划"
            ),
            TodayStatDisplay(
                topLabel = "累计专注",
                value = totalTimeText,
                bottomLabel = "专注时长"
            ),
            TodayStatDisplay(
                topLabel = "平均完成率",
                value = completionRateText,
                bottomLabel = "完成率"
            )
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statItems.forEachIndexed { index, item ->
                    val weight = if (index == 1) 1.4f else 1f
                    TodayStatItem(
                        title = item.topLabel,
                        value = item.value,
                        description = item.bottomLabel,
                        modifier = Modifier.weight(weight)
                    )
                    if (index < statItems.lastIndex) {
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }

        FocusBreakdownChart(
            breakdown = focusBreakdown,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TodayStatItem(
    title: String,
    value: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}

private data class TodayStatDisplay(
    val topLabel: String,
    val value: String,
    val bottomLabel: String
)


@Composable
private fun FocusBreakdownChart(
    breakdown: List<FocusBreakdownItem>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(top = 8.dp, start = 16.dp, end = 16.dp), // 增大左右内边距
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "专注分布",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (breakdown.isEmpty()) {
            Text(
                text = "暂无已完成计划",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val chartColors = remember {
                listOf(
                    Color(0xFFB79CED),
                    Color(0xFF82B0FF),
                    Color(0xFFFFB6B9),
                    Color(0xFFFFD97D),
                    Color(0xFF7BC9A4)
                )
            }
            val segments = breakdown.mapIndexed { index, item ->
                PieSegment(
                    label = item.label,
                    minutes = item.minutes,
                    color = chartColors[index % chartColors.size]
                )
            }
            val totalMinutes = segments.sumOf { it.minutes }
            if (totalMinutes == 0) {
                Text(
                    text = "暂无专注时长数据",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PieChartWithLabels(
                        modifier = Modifier
                            .fillMaxWidth(0.8f) // 缩小饼图宽度占比，给左右标签留更多空间
                            .aspectRatio(1f)
                            .sizeIn(
                                minWidth = 220.dp,
                                minHeight = 220.dp,
                                maxWidth = 400.dp,
                                maxHeight = 400.dp
                            ),
                        segments = segments,
                        totalMinutes = totalMinutes
                    )
                }
            }
        }
    }
}

private data class PieSegment(
    val label: String,
    val minutes: Int,
    val color: Color
)

@Composable
@OptIn(ExperimentalTextApi::class)
private fun PieChartWithLabels(
    modifier: Modifier,
    segments: List<PieSegment>,
    totalMinutes: Int
) {
    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val boxSize = if (maxWidth < maxHeight) maxWidth else maxHeight
        val chartSizePx = with(density) { boxSize.toPx() }
        val center = Offset(chartSizePx / 2f, chartSizePx / 2f)
        val chartRatio = 0.55f // 进一步缩小饼图，增加标签可用空间
        val chartDiameterPx = chartSizePx * chartRatio
        val chartRadiusPx = chartDiameterPx / 2f

        // 固定折线长度（统一较短，12dp）
        val fixedLineLength = with(density) { 12.dp.toPx() }
        val connectorEnd = chartRadiusPx + fixedLineLength // 折线终点 = 饼图半径 + 固定长度

        // 文字布局参数
        val maxTextWidth = chartSizePx * 0.4f // 增大文字最大宽度（占饼图区域40%）
        val textPadding = with(density) { 8.dp.toPx() } // 文字与折线的间距（统一）
        val innerLabelWidth = 60.dp
        val innerLabelWidthPx = with(density) { innerLabelWidth.toPx() }
        val innerLabelHalfWidthPx = innerLabelWidthPx / 2f
        val innerLabelHalfHeightPx = with(density) { 10.dp.toPx() }

        // 计算扇区数据
        val sliceData = remember(segments, totalMinutes) {
            var startAngle = -90f
            segments.map { segment ->
                val sweep = 360f * (segment.minutes / totalMinutes.toFloat())
                SliceData(
                    segment = segment,
                    startAngle = startAngle,
                    sweepAngle = sweep
                ).also { startAngle += sweep }
            }
        }

        // 计算标签基础信息（含方向）
        val labelInfos = remember(sliceData) {
            sliceData.filter { it.sweepAngle > 0f }.map { slice ->
                val middleAngle = slice.startAngle + slice.sweepAngle / 2f
                val radians = Math.toRadians(middleAngle.toDouble())
                val dirX = cos(radians).toFloat()
                val dirY = sin(radians).toFloat()
                val normalizedAngle = ((middleAngle % 360f) + 360f) % 360f
                LabelInfo(
                    slice = slice.segment,
                    lineStart = Offset(center.x + dirX * chartRadiusPx, center.y + dirY * chartRadiusPx),
                    lineEnd = Offset(center.x + dirX * connectorEnd, center.y + dirY * connectorEnd),
                    dirX = dirX,
                    dirY = dirY,
                    angleDegrees = normalizedAngle
                )
            }
        }

        // 文字测量器与样式
        val textMeasurer = rememberTextMeasurer()
        val labelTextStyle = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        val labelLineHeightPx = with(density) { labelTextStyle.fontSize.toPx() * 1.4f }
        val textSafeMarginPx = with(density) { 8.dp.toPx() }
        val labelVerticalLiftPx = with(density) { 6.dp.toPx() }
        val labelHorizontalLiftPx = with(density) { 6.dp.toPx() }
        val angleBucketSize = 12f
        val angleSeparationThreshold = 10f
        val angleSeparationBoostPx = labelLineHeightPx * 0.65f
        val edgeAnchorWidthThresholdPx = with(density) { 110.dp.toPx() }
        val verticalEdgeThreshold = 0.45f
        val edgeVerticalBoostPx = with(density) { 6.dp.toPx() }

        // 计算标签位置与布局（修复左侧标签坐标）
        val rawPlacements = remember(labelInfos, maxTextWidth) {
            labelInfos.mapNotNull { info ->
                val isRight = info.dirX >= 0f
                val textLayout = textMeasurer.measure(
                    text = AnnotatedString(info.slice.label),
                    style = labelTextStyle,
                    constraints = Constraints(maxWidth = maxTextWidth.roundToInt())
                )
                val textWidth = textLayout.size.width.toFloat()
                val textHeight = textLayout.size.height
                    .takeIf { it > 0 }
                    ?.toFloat()
                    ?.coerceAtLeast(labelLineHeightPx)
                    ?: labelLineHeightPx
                val textHeightInt = textHeight.roundToInt()
                val baseTextStartX = if (isRight) {
                    info.lineEnd.x + textPadding
                } else {
                    info.lineEnd.x - textPadding - textWidth
                }
                val shiftedTextStartX = baseTextStartX + if (isRight) {
                    labelHorizontalLiftPx
                } else {
                    -labelHorizontalLiftPx
                }
                val edgeTargetX = if (isRight) {
                    chartSizePx - textSafeMarginPx - textWidth
                } else {
                    textSafeMarginPx
                }
                val shouldAnchorToEdge = textWidth >= edgeAnchorWidthThresholdPx ||
                    abs(info.dirY) <= verticalEdgeThreshold
                val edgeAdjustedX = if (isRight) {
                    maxOf(shiftedTextStartX, edgeTargetX)
                } else {
                    minOf(shiftedTextStartX, edgeTargetX)
                }
                val finalTextStartX = if (shouldAnchorToEdge) edgeAdjustedX else shiftedTextStartX
                val angleBucketIndex = (info.angleDegrees / angleBucketSize).toInt()
                val bucketPolarity = if (angleBucketIndex % 2 == 0) -1f else 1f
                val angleBiasY = bucketPolarity * labelLineHeightPx * 0.35f
                var textStartY = info.lineEnd.y - textHeight / 2f
                textStartY -= labelVerticalLiftPx
                textStartY += angleBiasY
                if (shouldAnchorToEdge) {
                    textStartY += info.dirY * edgeVerticalBoostPx
                }
                val minTextY = textSafeMarginPx
                val maxTextY = chartSizePx - textSafeMarginPx - textHeight
                textStartY = textStartY.coerceIn(minTextY, maxTextY)
                LabelPlacement(
                    slice = info.slice,
                    lineStart = info.lineStart,
                    lineEnd = info.lineEnd,
                    angleDegrees = info.angleDegrees,
                    textOffset = IntOffset(finalTextStartX.roundToInt(), textStartY.roundToInt()),
                    textWidth = textLayout.size.width,
                    textHeight = textHeightInt,
                    isRightSide = isRight
                )
            }
        }
        val labelPlacements = remember(rawPlacements) {
            val adjusted = rawPlacements.map { it.copy() }.toMutableList()
            listOf(true, false).forEach { side ->
                val sameSide = adjusted.filter { it.isRightSide == side }
                    .sortedBy { it.textOffset.y }
                var lastBottom = Float.NEGATIVE_INFINITY
                var lastAngle = Float.NaN
                sameSide.forEach { placement ->
                    val maxY = chartSizePx - textSafeMarginPx - placement.textHeight
                    var offsetY = placement.textOffset.y.toFloat()
                    if (!lastAngle.isNaN()) {
                        val angleDelta = angleDifferenceDegrees(placement.angleDegrees, lastAngle)
                        if (angleDelta < angleSeparationThreshold) {
                            val direction = if (placement.textOffset.y < center.y) -1f else 1f
                            offsetY += direction * angleSeparationBoostPx
                        }
                    }
                    if (offsetY < lastBottom + labelLineHeightPx) {
                        offsetY = lastBottom + labelLineHeightPx
                    }
                    offsetY = offsetY.coerceIn(textSafeMarginPx, maxY)
                    lastBottom = offsetY + placement.textHeight
                    placement.adjustedOffset = IntOffset(
                        placement.textOffset.x,
                        offsetY.roundToInt()
                    )
                    lastAngle = placement.angleDegrees
                }
            }
            adjusted
        }
        // 内部分钟数标签
        val innerMinutes = remember(sliceData, chartRadiusPx) {
            sliceData.mapNotNull { slice ->
                if (slice.segment.minutes <= 0 || slice.sweepAngle < 12f) return@mapNotNull null
                val middleAngle = slice.startAngle + slice.sweepAngle / 2f
                val radians = Math.toRadians(middleAngle.toDouble())
                val distance = chartRadiusPx * 0.45f
                InnerLabelInfo(
                    slice = slice.segment,
                    position = Offset(
                        x = center.x + cos(radians).toFloat() * distance,
                        y = center.y + sin(radians).toFloat() * distance
                    )
                )
            }
        }

        // 绘制区域
        Box(modifier = Modifier.size(boxSize)) {
            // 绘制饼图和连接线
            Canvas(modifier = Modifier.matchParentSize()) {
                val actualDiameter = size.minDimension * chartRatio
                val topLeft = Offset(
                    (size.width - actualDiameter) / 2f,
                    (size.height - actualDiameter) / 2f
                )
                // 绘制扇区
                sliceData.forEach { slice ->
                    drawArc(
                        color = slice.segment.color,
                        startAngle = slice.startAngle,
                        sweepAngle = slice.sweepAngle,
                        useCenter = true,
                        topLeft = topLeft,
                        size = Size(actualDiameter, actualDiameter)
                    )
                }
                // 绘制固定长度的折线
                labelPlacements.forEach { placement ->
                    drawLine(
                        color = placement.slice.color,
                        start = placement.lineStart,
                        end = placement.lineEnd,
                        strokeWidth = with(density) { 2.dp.toPx() }
                    )
                }
            }

            // 绘制标签文字（支持自动换行，不截断）
            labelPlacements.forEach { placement ->
                Text(
                    text = placement.slice.label,
                    style = labelTextStyle,
                    textAlign = if (placement.isRightSide) TextAlign.Start else TextAlign.End,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .offset { placement.adjustedOffset }
                        .width(with(density) { placement.textWidth.toDp() })
                )
            }

            // 绘制内部分钟数
            innerMinutes.forEach { info ->
                Text(
                    text = "${info.slice.minutes}分钟",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (info.position.x - innerLabelHalfWidthPx).roundToInt(),
                                (info.position.y - innerLabelHalfHeightPx).roundToInt()
                            )
                        }
                        .width(innerLabelWidth)
                )
            }
        }
    }
}

// 数据类定义
private data class SliceData(
    val segment: PieSegment,
    val startAngle: Float,
    val sweepAngle: Float
)

private data class LabelInfo(
    val slice: PieSegment,
    val lineStart: Offset,
    val lineEnd: Offset,
    val dirX: Float,
    val dirY: Float,
    val angleDegrees: Float
)

private data class LabelPlacement(
    val slice: PieSegment,
    val lineStart: Offset,
    val lineEnd: Offset,
    val angleDegrees: Float,
    val textOffset: IntOffset,
    var adjustedOffset: IntOffset = textOffset,
    val textWidth: Int,
    val textHeight: Int,
    val isRightSide: Boolean
)

private fun angleDifferenceDegrees(first: Float, second: Float): Float {
    var diff = abs(first - second) % 360f
    if (diff > 180f) {
        diff = 360f - diff
    }
    return diff
}

private data class InnerLabelInfo(
    val slice: PieSegment,
    val position: Offset
)
