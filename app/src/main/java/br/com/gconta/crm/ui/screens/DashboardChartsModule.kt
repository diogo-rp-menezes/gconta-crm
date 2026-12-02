package br.com.gconta.crm.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoSectionHeader
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Crimson600
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import java.text.NumberFormat
import kotlin.math.atan2
import kotlin.math.hypot

data class DepartmentMetricBucket(
    val code: String,
    val name: String,
    val resolvedCount: Int,
    val openCount: Int,
    val slaHours: Int
) {
    val totalCount: Int get() = resolvedCount + openCount
    val resolutionRatePercent: Int
        get() = if (totalCount == 0) 0 else (resolvedCount * 100) / totalCount
}

private data class DeadlineStatusBucket(
    val statusCode: String,
    val label: String,
    val count: Int,
    val totalAmountBrl: Double,
    val color: Color,
    val icon: ImageVector,
    val sampleObligations: List<TaxDeadline>
)

private fun computeDepartmentBuckets(
    departments: List<DepartmentRecord>,
    requests: List<ClientRequest>,
    unassignedLabel: String
): List<DepartmentMetricBucket> {
    val buckets = mutableListOf<DepartmentMetricBucket>()
    val matchedRequestIds = mutableSetOf<String>()

    departments.forEach { dept ->
        val matched = requests.filter { req ->
            (req.departmentId.isNotBlank() && req.departmentId == dept.id) ||
                req.departmentName.equals(dept.name, ignoreCase = true)
        }
        matched.forEach { matchedRequestIds.add(it.id) }
        val resolved = matched.count { it.status == "COMPLETED" }
        val open = matched.size - resolved
        buckets.add(
            DepartmentMetricBucket(
                code = dept.code.ifBlank { dept.name.take(3).uppercase() },
                name = dept.name,
                resolvedCount = resolved,
                openCount = open,
                slaHours = dept.slaHoursDefault
            )
        )
    }

    val remaining = requests.filterNot { it.id in matchedRequestIds }
    if (remaining.isNotEmpty()) {
        val grouped = remaining.groupBy { req ->
            req.departmentName.trim().ifBlank { unassignedLabel }
        }
        grouped.forEach { (deptName, list) ->
            val resolved = list.count { it.status == "COMPLETED" }
            val open = list.size - resolved
            buckets.add(
                DepartmentMetricBucket(
                    code = if (deptName == unassignedLabel) "GER" else deptName.take(3).uppercase(),
                    name = deptName,
                    resolvedCount = resolved,
                    openCount = open,
                    slaHours = 48
                )
            )
        }
    }

    return buckets.sortedWith(
        compareByDescending<DepartmentMetricBucket> { it.resolvedCount }
            .thenByDescending { it.totalCount }
    )
}

@Composable
fun ResolvedByDepartmentChartCard(
    strings: AppStrings,
    departments: List<DepartmentRecord>,
    requests: List<ClientRequest>,
    onNavigateToStaffDepartments: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buckets = remember(departments, requests, strings.unassignedDeptLabel) {
        computeDepartmentBuckets(departments, requests, strings.unassignedDeptLabel)
    }
    var selectedIdx by remember { mutableStateOf<Int?>(null) }

    val totalResolved = buckets.sumOf { it.resolvedCount }
    val totalAll = buckets.sumOf { it.totalCount }
    val overallRate = if (totalAll == 0) 0 else (totalResolved * 100) / totalAll

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "deptBarAnim"
    )

    BentoCard(
        modifier = modifier.testTag("chart_resolved_by_department")
    ) {
        BentoSectionHeader(
            title = strings.resolvedByDeptTitle,
            badge = "$totalResolved/$totalAll",
            actionLabel = strings.manageTeamShortcut,
            onActionClick = onNavigateToStaffDepartments
        )
        Text(
            text = strings.resolvedByDeptSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Legend & Overall Rate Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendDot(color = Emerald500, label = strings.resolvedLabel)
                LegendDot(color = Amber500, label = strings.openLabel)
            }
            Surface(
                color = Emerald500.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "$overallRate% ${strings.resolutionRateLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Emerald500,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (buckets.isEmpty()) {
            EmptyChartPlaceholder(
                icon = Icons.Filled.BarChart,
                message = strings.noMetricsDataHint
            )
        } else {
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            val maxTotal = (buckets.maxOfOrNull { it.totalCount } ?: 1).coerceAtLeast(1).toFloat()

            // Material 3 / Canvas Vertical Stacked Bar Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .padding(top = 6.dp)
                    .pointerInput(buckets, selectedIdx) {
                        detectTapGestures { offset ->
                            if (buckets.isNotEmpty()) {
                                val slotW = size.width / buckets.size.toFloat()
                                val tapped = (offset.x / slotW).toInt().coerceIn(0, buckets.lastIndex)
                                selectedIdx = if (selectedIdx == tapped) null else tapped
                            }
                        }
                    }
            ) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ratio ->
                    val y = size.height * (1f - ratio)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                val slotWidth = size.width / buckets.size.toFloat()
                val barWidth = (slotWidth * 0.46f).coerceIn(18.dp.toPx(), 48.dp.toPx())

                buckets.forEachIndexed { idx, b ->
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val isDimmed = selectedIdx != null && selectedIdx != idx
                    val alpha = if (isDimmed) 0.38f else 1f

                    // Track column
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(14f, 14f)
                    )

                    val resolvedHeight = ((b.resolvedCount / maxTotal) * size.height) * animProgress
                    val openHeight = ((b.openCount / maxTotal) * size.height) * animProgress
                    val totalBarHeight = (resolvedHeight + openHeight).coerceAtMost(size.height)

                    // Open portion stacked above resolved portion
                    if (openHeight > 0f) {
                        drawRoundRect(
                            color = Amber500.copy(alpha = alpha * 0.85f),
                            topLeft = Offset(x, size.height - totalBarHeight),
                            size = Size(barWidth, totalBarHeight),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }

                    // Resolved portion anchored at baseline
                    if (resolvedHeight > 0f) {
                        drawRoundRect(
                            color = Emerald500.copy(alpha = alpha),
                            topLeft = Offset(x, size.height - resolvedHeight),
                            size = Size(barWidth, resolvedHeight),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }
                }
            }

            // Department column labels right under bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                buckets.forEachIndexed { idx, bucket ->
                    val isSelected = selectedIdx == idx
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedIdx = if (isSelected) null else idx }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${bucket.resolvedCount}/${bucket.totalCount}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = bucket.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Detailed Material 3 LinearProgressIndicator breakdown per department
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                buckets.forEachIndexed { idx, bucket ->
                    val isSelected = selectedIdx == idx
                    val fraction = if (bucket.totalCount == 0) 0f else bucket.resolvedCount / bucket.totalCount.toFloat()
                    Surface(
                        color = if (isSelected) {
                            Emerald500.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { selectedIdx = if (isSelected) null else idx }
                            .testTag("dept_metric_row_${bucket.code}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Apartment,
                                        contentDescription = null,
                                        tint = Emerald500,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${bucket.code} â€¢ ${bucket.name}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${bucket.resolvedCount} ${strings.resolvedLabel} (${bucket.resolutionRatePercent}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald500
                                )
                            }
                            LinearProgressIndicator(
                                progress = { fraction * animProgress },
                                color = Emerald500,
                                trackColor = Amber500.copy(alpha = 0.28f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedIdx != null) {
                selectedIdx?.let { idx ->
                    buckets.getOrNull(idx)?.let { b ->
                        Surface(
                            color = Emerald500.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${b.name} (${b.code}): ${b.resolvedCount} ${strings.resolvedLabel} â€¢ ${b.openCount} ${strings.openLabel} â€¢ SLA ${b.slaHours}h â€¢ ${b.resolutionRatePercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaxDeadlinesStatusChartCard(
    strings: AppStrings,
    deadlines: List<TaxDeadline>,
    brlFormat: NumberFormat,
    onNavigateToDeadlines: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buckets = remember(deadlines, strings) {
        val filed = deadlines.filter { it.status == "FILED" }
        val upcoming = deadlines.filter { it.status == "UPCOMING" }
        val urgent = deadlines.filter { it.status == "URGENT" }
        val overdue = deadlines.filter { it.status == "OVERDUE" }
        listOf(
            DeadlineStatusBucket(
                statusCode = "FILED",
                label = strings.deadlineFiled,
                count = filed.size,
                totalAmountBrl = filed.sumOf { it.amountBrl },
                color = Emerald500,
                icon = Icons.Filled.TaskAlt,
                sampleObligations = filed
            ),
            DeadlineStatusBucket(
                statusCode = "UPCOMING",
                label = strings.deadlineUpcoming,
                count = upcoming.size,
                totalAmountBrl = upcoming.sumOf { it.amountBrl },
                color = Sky600,
                icon = Icons.Filled.EventAvailable,
                sampleObligations = upcoming
            ),
            DeadlineStatusBucket(
                statusCode = "URGENT",
                label = strings.deadlineUrgent,
                count = urgent.size,
                totalAmountBrl = urgent.sumOf { it.amountBrl },
                color = Amber500,
                icon = Icons.Filled.WarningAmber,
                sampleObligations = urgent
            ),
            DeadlineStatusBucket(
                statusCode = "OVERDUE",
                label = strings.deadlineOverdue,
                count = overdue.size,
                totalAmountBrl = overdue.sumOf { it.amountBrl },
                color = Crimson600,
                icon = Icons.Filled.ErrorOutline,
                sampleObligations = overdue
            )
        )
    }

    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    val totalCount = deadlines.size
    val filedCount = buckets.firstOrNull()?.count ?: 0
    val complianceRate = if (totalCount == 0) 100 else (filedCount * 100) / totalCount
    val animSweep by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "deadlineDonutAnim"
    )

    BentoCard(
        modifier = modifier.testTag("chart_tax_deadlines_status")
    ) {
        BentoSectionHeader(
            title = strings.taxDeadlinesStatusTitle,
            badge = totalCount.toString(),
            actionLabel = strings.viewAllLabel,
            onActionClick = onNavigateToDeadlines
        )
        Text(
            text = strings.taxDeadlinesStatusSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (deadlines.isEmpty()) {
            EmptyChartPlaceholder(
                icon = Icons.Filled.CalendarMonth,
                message = strings.noMetricsDataHint
            )
        } else {
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interactive Material 3 Donut Ring Chart
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .pointerInput(buckets, selectedIdx) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dist = hypot(offset.x - cx, offset.y - cy)
                                if (dist > 18f) {
                                    var deg = Math.toDegrees(atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble())).toFloat()
                                    deg = (deg + 90f + 360f) % 360f
                                    val sum = buckets.sumOf { it.count }.toFloat()
                                    if (sum > 0f) {
                                        var acc = 0f
                                        buckets.forEachIndexed { idx, bucket ->
                                            val sweep = (bucket.count / sum) * 360f
                                            if (deg >= acc && deg <= acc + sweep && bucket.count > 0) {
                                                selectedIdx = if (selectedIdx == idx) null else idx
                                            }
                                            acc += sweep
                                        }
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        val total = buckets.sumOf { it.count }.toFloat()
                        val arcSize = Size(size.width, size.height)
                        if (total <= 0f) {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                size = arcSize,
                                style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round)
                            )
                        } else {
                            var startAngle = -90f
                            buckets.forEachIndexed { idx, bucket ->
                                if (bucket.count > 0) {
                                    val sweep = ((bucket.count / total) * 360f) * animSweep
                                    val isSelected = selectedIdx == idx
                                    val alpha = if (selectedIdx == null || isSelected) 1f else 0.42f
                                    drawArc(
                                        color = bucket.color.copy(alpha = alpha),
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        size = arcSize,
                                        style = Stroke(
                                            width = if (isSelected) 28.dp.toPx() else 21.dp.toPx(),
                                            cap = StrokeCap.Butt
                                        )
                                    )
                                    startAngle += sweep
                                }
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$complianceRate%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500
                        )
                        Text(
                            text = strings.complianceIndexLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Tappable Status Rows with Material 3 LinearProgressIndicator
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    buckets.forEachIndexed { idx, bucket ->
                        val isSelected = selectedIdx == idx
                        val pct = if (totalCount == 0) 0 else (bucket.count * 100) / totalCount
                        val fraction = if (totalCount == 0) 0f else bucket.count / totalCount.toFloat()

                        Surface(
                            color = if (isSelected) bucket.color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedIdx = if (isSelected) null else idx }
                                .testTag("deadline_status_slice_${bucket.statusCode}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = bucket.icon,
                                            contentDescription = bucket.label,
                                            tint = bucket.color,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = bucket.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${bucket.count} ($pct%)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = bucket.color
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { fraction * animSweep },
                                    color = bucket.color,
                                    trackColor = bucket.color.copy(alpha = 0.15f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedIdx != null) {
                selectedIdx?.let { idx ->
                    buckets.getOrNull(idx)?.let { bucket ->
                        Surface(
                            color = bucket.color.copy(alpha = 0.13f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${bucket.label}: ${bucket.count} ${strings.totalObligationsLabel} â€¢ ${brlFormat.format(bucket.totalAmountBrl)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = bucket.color
                                )
                                bucket.sampleObligations.take(2).forEach { td ->
                                    Text(
                                        text = "â€¢ ${td.obligationCode} â€” ${td.clientName} (${brlFormat.format(td.amountBrl)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProcessDonutBentoCard(
    strings: AppStrings,
    requests: List<ClientRequest>,
    selectedSliceIdx: Int?,
    onSelectSlice: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val pending = requests.count { it.status == "PENDING" }
    val inProgress = requests.count { it.status == "IN_PROGRESS" }
    val awaiting = requests.count { it.status == "AWAITING_DOCS" }
    val done = requests.count { it.status == "COMPLETED" }
    val slices = listOf(
        Triple(strings.statusPending, pending, Amber500),
        Triple(strings.statusInProgress, inProgress, Sky600),
        Triple(strings.statusAwaitingDocs, awaiting, Crimson600),
        Triple(strings.statusCompleted, done, Emerald500)
    )
    val totalSlices = slices.sumOf { it.second }.coerceAtLeast(1)

    BentoCard(modifier = modifier) {
        Text(
            text = strings.processDistribution,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = strings.tapChartHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .pointerInput(slices, selectedSliceIdx) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dist = hypot(offset.x - cx, offset.y - cy)
                            if (dist > 15f) {
                                var deg = Math.toDegrees(atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble())).toFloat()
                                deg = (deg + 90f + 360f) % 360f
                                val sum = slices.sumOf { it.second }.toFloat()
                                if (sum > 0f) {
                                    var acc = 0f
                                    slices.forEachIndexed { idx, (_, count, _) ->
                                        val sweep = (count / sum) * 360f
                                        if (deg >= acc && deg <= acc + sweep && count > 0) {
                                            onSelectSlice(if (selectedSliceIdx == idx) null else idx)
                                        }
                                        acc += sweep
                                    }
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val total = slices.sumOf { it.second }.toFloat()
                    val arcSize = Size(size.width, size.height)
                    if (total <= 0f) {
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            size = arcSize,
                            style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round)
                        )
                    } else {
                        var startAngle = -90f
                        slices.forEachIndexed { idx, (_, count, color) ->
                            if (count > 0) {
                                val sweep = (count / total) * 360f
                                val isSelected = selectedSliceIdx == idx
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    size = arcSize,
                                    style = Stroke(
                                        width = if (isSelected) 28.dp.toPx() else 21.dp.toPx(),
                                        cap = StrokeCap.Butt
                                    )
                                )
                                startAngle += sweep
                            }
                        }
                    }
                }
                Text(
                    text = "${requests.size}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slices.forEachIndexed { idx, (label, count, color) ->
                    val isSelected = selectedSliceIdx == idx
                    Surface(
                        color = if (isSelected) color.copy(alpha = 0.16f) else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSlice(if (isSelected) null else idx) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(label, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = "$count (${(count * 100) / totalSlices}%)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        selectedSliceIdx?.let { idx ->
            val slice = slices.getOrNull(idx)
            if (slice != null) {
                Surface(
                    color = slice.third.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${slice.first}: ${slice.second} (${(slice.second * 100) / totalSlices}%)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ObligationsBarBentoCard(
    strings: AppStrings,
    requests: List<ClientRequest>,
    deadlines: List<TaxDeadline>,
    payments: List<PaymentTransaction>,
    totalBilling: Double,
    brlFormat: NumberFormat,
    selectedBarIdx: Int?,
    onSelectBar: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val taxCount = requests.count { it.category == "TAX" } + deadlines.size
    val payrollCount = requests.count { it.category == "PAYROLL" }
    val accountingCount = requests.count { it.category == "ACCOUNTING" }
    val payCount = payments.size
    val bars = listOf(
        Triple("Fiscal", taxCount, Emerald500),
        Triple("Folha", payrollCount, Sky600),
        Triple("ContÃ¡bil", accountingCount, Amber500),
        Triple("Financeiro", payCount, MaterialTheme.colorScheme.primary)
    )
    BentoCard(modifier = modifier) {
        Text(
            text = strings.monthlyObligationsChart,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        val trackColor = MaterialTheme.colorScheme.surfaceVariant
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .pointerInput(bars, selectedBarIdx) {
                    detectTapGestures { offset ->
                        val slot = size.width / bars.size.toFloat()
                        val tappedIdx = (offset.x / slot).toInt().coerceIn(0, bars.lastIndex)
                        onSelectBar(if (selectedBarIdx == tappedIdx) null else tappedIdx)
                    }
                }
        ) {
            val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1).toFloat()
            val slotWidth = size.width / bars.size
            val barWidth = (slotWidth * 0.48f).coerceAtMost(44.dp.toPx())
            bars.forEachIndexed { idx, (_, value, color) ->
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val h = (value / maxVal) * size.height
                if (h > 0f) {
                    val alpha = if (selectedBarIdx == null || selectedBarIdx == idx) 1f else 0.45f
                    drawRoundRect(
                        color = color.copy(alpha = alpha),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEachIndexed { idx, (label, value, _) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        onSelectBar(if (selectedBarIdx == idx) null else idx)
                    }
                ) {
                    Text(value.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        selectedBarIdx?.let { idx ->
            val bar = bars.getOrNull(idx)
            if (bar != null) {
                Surface(
                    color = bar.third.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${bar.first}: ${bar.second} | ${brlFormat.format(totalBilling)}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyChartPlaceholder(icon: ImageVector, message: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = message,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
