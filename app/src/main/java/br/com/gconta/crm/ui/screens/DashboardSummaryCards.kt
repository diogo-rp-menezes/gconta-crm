package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.ExportFormat
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoSectionHeader
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Sky600
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date

@Composable
internal fun PendingRequestsSummaryBentoCard(
    strings: AppStrings,
    pendingRequests: List<ClientRequest>,
    dateFormat: SimpleDateFormat,
    onNavigateRequests: () -> Unit,
    modifier: Modifier = Modifier
) {
    val waitingCount = pendingRequests.count { it.status == "PENDING" }
    val inProgressCount = pendingRequests.count { it.status == "IN_PROGRESS" }
    val awaitingDocsCount = pendingRequests.count { it.status == "AWAITING_DOCS" }

    BentoCard(
        modifier = modifier.testTag("bento_pending_requests_card")
    ) {
        BentoSectionHeader(
            title = strings.pendingRequestsSummary,
            badge = pendingRequests.size.toString(),
            actionLabel = strings.viewAllLabel,
            onActionClick = onNavigateRequests
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${strings.statusPending}: $waitingCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Surface(
                color = Sky600.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${strings.statusInProgress}: $inProgressCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Sky600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Surface(
                color = Amber500.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${strings.statusAwaitingDocs}: $awaitingDocsCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Amber500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
        if (pendingRequests.isEmpty()) {
            Text(
                text = strings.emptyWorkspaceHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            pendingRequests.sortedBy { it.dueDateEpochMs }.take(3).forEach { req ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateRequests() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = req.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val metaParts = listOfNotNull(
                                req.clientName.takeIf { it.isNotBlank() },
                                req.departmentName.takeIf { it.isNotBlank() },
                                dateFormat.format(Date(req.dueDateEpochMs))
                            ).joinToString(" • ")
                            Text(
                                text = metaParts,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(req.status)
                    }
                }
            }
        }
    }
}

@Composable
internal fun UpcomingDeadlinesBentoCard(
    strings: AppStrings,
    upcomingDeadlines: List<TaxDeadline>,
    dateFormat: SimpleDateFormat,
    brlFormat: NumberFormat,
    onNavigateDeadlines: () -> Unit,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier.testTag("bento_upcoming_deadlines_card")) {
        BentoSectionHeader(
            title = strings.upcomingDeadlinesSummary,
            badge = upcomingDeadlines.size.toString(),
            actionLabel = strings.viewAllLabel,
            onActionClick = onNavigateDeadlines
        )
        if (upcomingDeadlines.isEmpty()) {
            Text(
                text = strings.emptyWorkspaceHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            upcomingDeadlines.take(3).forEach { td ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateDeadlines() }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${td.obligationCode} • ${td.clientName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${dateFormat.format(Date(td.dueDateEpochMs))} • ${brlFormat.format(td.amountBrl)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(td.status)
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReportsExportBentoCard(
    strings: AppStrings,
    requests: List<ClientRequest>,
    deadlines: List<TaxDeadline>,
    completedCount: Int,
    slaRate: Int,
    paidSum: Double,
    pendingSum: Double,
    brlFormat: NumberFormat,
    onTriggerExport: (ExportFormat, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.reportsModuleTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(strings.reportPreviewTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                HorizontalDivider()
                Text("• ${strings.tabRequests}: ${requests.size} (${strings.statusCompleted}: $completedCount | SLA: $slaRate%)", style = MaterialTheme.typography.bodySmall)
                Text("• ${strings.tabDeadlines}: ${deadlines.size} (${strings.urgentAlerts}: ${urgentDeadlinesCount(deadlines)})", style = MaterialTheme.typography.bodySmall)
                Text("• ${strings.navPayments}: ${brlFormat.format(paidSum)} (${strings.paid}) / ${brlFormat.format(pendingSum)} (${strings.pending})", style = MaterialTheme.typography.bodySmall)
            }
        }

        Text(
            text = strings.exportMonthlyReport,
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onTriggerExport(ExportFormat.PDF, true) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("export_pdf_button")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.exportPdf)
            }
            FilledTonalButton(
                onClick = { onTriggerExport(ExportFormat.CSV, true) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("export_csv_button")
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.exportCsv)
            }
            OutlinedButton(
                onClick = { onTriggerExport(ExportFormat.EXCEL, false) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("export_excel_button")
            ) {
                Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.exportExcel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

internal fun urgentDeadlinesCount(deadlines: List<TaxDeadline>): Int =
    deadlines.count { it.status == "URGENT" || it.status == "OVERDUE" }
