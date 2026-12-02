package br.com.gconta.crm.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.R
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.ExportFormat
import br.com.gconta.crm.core.LocalNotificationHelper
import br.com.gconta.crm.core.ReportExporter
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.ui.components.BentoActionTile
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoSectionHeader
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Crimson600
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    strings: AppStrings,
    userEmail: String,
    clientsState: UiState<List<ClientRecord>>,
    staffState: UiState<List<StaffMember>>,
    departmentsState: UiState<List<DepartmentRecord>>,
    requestsState: UiState<List<ClientRequest>>,
    deadlinesState: UiState<List<TaxDeadline>>,
    paymentsState: UiState<List<PaymentTransaction>>,
    onLoadStarterTemplates: () -> Unit,
    onMarkDeadlineAlertSent: (TaxDeadline) -> Unit,
    onRecordExportAudit: (String) -> Unit,
    onPostMessage: (String) -> Unit,
    onNavigateToClients: () -> Unit,
    onNavigateToStaffDepartments: () -> Unit,
    onNavigateToWorkspace: (Int) -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    val brlFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val allClients = (clientsState as? UiState.Success)?.data.orEmpty()
    val allStaff = (staffState as? UiState.Success)?.data.orEmpty()
    val allDepartments = (departmentsState as? UiState.Success)?.data.orEmpty()
    val allRequests = (requestsState as? UiState.Success)?.data.orEmpty()
    val allDeadlines = (deadlinesState as? UiState.Success)?.data.orEmpty()
    val allPayments = (paymentsState as? UiState.Success)?.data.orEmpty()

    var dashboardViewMode by remember { mutableIntStateOf(0) } // 0=Overview, 1=Visual Metrics
    var periodDaysFilter by remember { mutableIntStateOf(0) }
    var regimeFilter by remember { mutableStateOf("ALL") }
    var selectedSliceIdx by remember { mutableStateOf<Int?>(null) }
    var selectedBarIdx by remember { mutableStateOf<Int?>(null) }

    val now = System.currentTimeMillis()
    val requests = remember(allRequests, periodDaysFilter, regimeFilter) {
        allRequests.filter { req ->
            val matchesRegime = regimeFilter == "ALL" || req.taxRegime == regimeFilter
            val matchesPeriod = if (periodDaysFilter == 0) true else {
                val createdMs = req.createdAt?.toDate()?.time ?: req.dueDateEpochMs
                kotlin.math.abs(now - createdMs) <= periodDaysFilter * 86_400_000L
            }
            matchesRegime && matchesPeriod
        }
    }
    val deadlines = remember(allDeadlines, periodDaysFilter) {
        if (periodDaysFilter == 0) allDeadlines else allDeadlines.filter {
            kotlin.math.abs(it.dueDateEpochMs - now) <= periodDaysFilter * 86_400_000L
        }
    }
    val payments = remember(allPayments, periodDaysFilter) {
        if (periodDaysFilter == 0) allPayments else allPayments.filter {
            val refMs = it.createdAt?.toDate()?.time ?: it.dueDateEpochMs
            kotlin.math.abs(now - refMs) <= periodDaysFilter * 86_400_000L
        }
    }

    val urgentDeadlines = remember(allDeadlines) {
        val fortyEightHours = 48 * 3600_000L
        allDeadlines.filter {
            it.status != "FILED" && (it.status == "URGENT" || it.status == "OVERDUE" || (it.dueDateEpochMs - now) <= fortyEightHours)
        }
    }

    var pendingExportFile by remember { mutableStateOf<File?>(null) }
    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val file = pendingExportFile
        if (uri != null && file != null) {
            ReportExporter.writeToUri(context, file, uri)
            onPostMessage("${file.name} salvo!")
        }
        pendingExportFile = null
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val first = urgentDeadlines.firstOrNull()
            val title = if (first != null) "${first.obligationCode} â€¢ ${first.clientName}" else strings.urgentAlerts
            val body = first?.description ?: strings.notifChannelDesc
            LocalNotificationHelper.sendUrgentTaxAlert(context, strings, 1001, title, body)
            if (first != null) onMarkDeadlineAlertSent(first)
            onPostMessage(strings.pushSentToast)
        }
    }

    fun sendUrgentPush() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !LocalNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val first = urgentDeadlines.firstOrNull()
            val title = if (first != null) "${first.obligationCode} â€¢ ${first.clientName}" else strings.urgentAlerts
            val body = first?.description ?: strings.notifChannelDesc
            LocalNotificationHelper.sendUrgentTaxAlert(context, strings, 1001, title, body)
            if (first != null) onMarkDeadlineAlertSent(first)
            onPostMessage(strings.pushSentToast)
        }
    }

    fun triggerExport(format: ExportFormat, shareImmediately: Boolean) {
        val file = ReportExporter.generateMonthlyReportFile(
            context = context,
            format = format,
            strings = strings,
            operatorEmail = userEmail,
            requests = requests,
            deadlines = deadlines,
            payments = payments
        )
        onRecordExportAudit(format.name)
        if (shareImmediately) {
            val mime = when (format) {
                ExportFormat.PDF -> "application/pdf"
                ExportFormat.CSV -> "text/csv"
                ExportFormat.EXCEL -> "application/vnd.ms-excel"
            }
            ReportExporter.shareFile(context, file, mime, strings.exportMonthlyReport)
        } else {
            pendingExportFile = file
            saveDocumentLauncher.launch(file.name)
        }
    }

    val activeCount = requests.count { it.status != "COMPLETED" }
    val pendingCount = requests.count { it.status == "PENDING" || it.status == "AWAITING_DOCS" }
    val upcomingDeadlines = remember(allDeadlines) {
        allDeadlines.filter { it.status != "FILED" }.sortedBy { it.dueDateEpochMs }
    }
    val activeClientsCount = allClients.count { it.active }
    val completedCount = requests.count { it.status == "COMPLETED" }
    val slaRate = if (requests.isEmpty()) 100 else ((completedCount * 100) / requests.size)
    val totalBilling = payments.filter { it.status != "CANCELLED" }.sumOf { it.amountBrl }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Material 3 Segmented Mode Switcher (VisÃ£o Geral vs. MÃ©tricas Visuais)
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_view_mode_switcher")
            ) {
                SegmentedButton(
                    selected = dashboardViewMode == 0,
                    onClick = { dashboardViewMode = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Filled.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("dashboard_view_overview")
                ) {
                    Text(strings.dashboardViewOverview, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = dashboardViewMode == 1,
                    onClick = { dashboardViewMode = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("dashboard_view_metrics")
                ) {
                    Text(strings.dashboardViewMetrics, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // 1. Asymmetric Bento Hero + Urgent Tax Alert Row (shown in Overview mode)
        if (dashboardViewMode == 0) {
            item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    BentoPairRow(leftWeight = 1.45f, rightWeight = 1f) { leftMod, rightMod ->
                        HeroBentoTile(
                            strings = strings,
                            userEmail = userEmail,
                            onOpenWorkspace = { onNavigateToWorkspace(0) },
                            modifier = leftMod
                        )
                        UrgentAlertBentoTile(
                            strings = strings,
                            urgentDeadlines = urgentDeadlines,
                            onSendPush = ::sendUrgentPush,
                            modifier = rightMod
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeroBentoTile(
                            strings = strings,
                            userEmail = userEmail,
                            onOpenWorkspace = { onNavigateToWorkspace(0) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        UrgentAlertBentoTile(
                            strings = strings,
                            urgentDeadlines = urgentDeadlines,
                            onSendPush = ::sendUrgentPush,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        }

        // Empty Workspace Starter Templates Helper
        if (allClients.isEmpty() && allStaff.isEmpty() && allDepartments.isEmpty() && allRequests.isEmpty() && allDeadlines.isEmpty() && allPayments.isEmpty()) {
            item {
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.emptyWorkspaceHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Button(
                        onClick = onLoadStarterTemplates,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("load_starter_templates_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.loadStarterTemplates)
                    }
                }
            }
        }

        // 2. Interactive Bento Filter Pill Strip
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to strings.periodAll, 30 to strings.period30Days, 7 to strings.period7Days).forEach { (days, label) ->
                    FilterChip(
                        selected = periodDaysFilter == days,
                        onClick = { periodDaysFilter = days },
                        label = { Text(label) },
                        modifier = Modifier.testTag("dashboard_period_$days")
                    )
                }
                listOf("ALL" to strings.filterAll, "SIMPLES" to "SIMPLES", "PRESUMIDO" to "PRESUMIDO", "REAL" to "REAL", "MEI" to "MEI").forEach { (reg, label) ->
                    FilterChip(
                        selected = regimeFilter == reg,
                        onClick = { regimeFilter = reg },
                        label = { Text(label) },
                        modifier = Modifier.testTag("dashboard_regime_$reg")
                    )
                }
            }
        }

        if (dashboardViewMode == 1) {
            // Dedicated Visual Metrics KPI Strip
            item {
                val filedDeadlinesCount = deadlines.count { it.status == "FILED" }
                val complianceRate = if (deadlines.isEmpty()) 100 else (filedDeadlinesCount * 100) / deadlines.size
                BentoPairRow(leftWeight = 1f, rightWeight = 1f) { leftMod, rightMod ->
                    BentoStatTile(
                        title = strings.resolvedLabel,
                        value = "$completedCount / ${requests.size}",
                        icon = Icons.Filled.TaskAlt,
                        accent = Emerald500,
                        subtitle = "$slaRate% SLA",
                        onClick = { onNavigateToWorkspace(0) },
                        modifier = leftMod
                    )
                    BentoStatTile(
                        title = strings.complianceIndexLabel,
                        value = "$complianceRate%",
                        icon = Icons.Filled.CalendarMonth,
                        accent = if (urgentDeadlines.isNotEmpty()) Amber500 else Sky600,
                        subtitle = "$filedDeadlinesCount/${deadlines.size}",
                        onClick = { onNavigateToWorkspace(1) },
                        modifier = rightMod
                    )
                }
            }
        } else {
            // 3. Asymmetric Administrative Bento Grid: KPI Summary + Featured Client Management Shortcut
            val pendingRequests = requests.filter { it.status != "COMPLETED" }
            val clientsMrr = allClients.filter { it.active }.sumOf { it.monthlyFeeBrl }
            val spedReadyCount = allClients.count { it.active && (it.spedEcdObrigatorio || it.efdReinfObrigatorio || it.dctfWebAtivo) }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoPairRow(leftWeight = 1.05f, rightWeight = 0.95f) { leftMod, rightMod ->
                        BentoStatTile(
                            title = strings.pendingRequestsSummary,
                            value = "$pendingCount / $activeCount",
                            icon = Icons.Filled.AssignmentTurnedIn,
                            accent = MaterialTheme.colorScheme.primary,
                            subtitle = "$slaRate% SLA",
                            onClick = { onNavigateToWorkspace(0) },
                            modifier = leftMod.testTag("bento_stat_pending_requests")
                        )
                        BentoStatTile(
                            title = strings.upcomingDeadlinesSummary,
                            value = upcomingDeadlines.size.toString(),
                            icon = Icons.Filled.CalendarMonth,
                            accent = if (urgentDeadlines.isNotEmpty()) Crimson600 else Amber500,
                            subtitle = if (urgentDeadlines.isNotEmpty()) "${urgentDeadlines.size} ${strings.deadlineUrgent}" else null,
                            onClick = { onNavigateToWorkspace(1) },
                            modifier = rightMod.testTag("bento_stat_upcoming_deadlines")
                        )
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 600.dp
                        if (isWide) {
                            BentoPairRow(leftWeight = 1.25f, rightWeight = 0.85f) { leftMod, rightMod ->
                                ClientManagementBentoShortcutCard(
                                    strings = strings,
                                    activeClientsCount = activeClientsCount,
                                    totalClientsCount = allClients.size,
                                    spedReadyCount = spedReadyCount,
                                    clientsMrrFormatted = brlFormat.format(clientsMrr),
                                    onNavigateToClients = onNavigateToClients,
                                    modifier = leftMod
                                )
                                BentoStatTile(
                                    title = strings.monthlyRevenue,
                                    value = brlFormat.format(totalBilling),
                                    icon = Icons.Filled.Payments,
                                    accent = Emerald500,
                                    onClick = onNavigateToPayments,
                                    modifier = rightMod
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                ClientManagementBentoShortcutCard(
                                    strings = strings,
                                    activeClientsCount = activeClientsCount,
                                    totalClientsCount = allClients.size,
                                    spedReadyCount = spedReadyCount,
                                    clientsMrrFormatted = brlFormat.format(clientsMrr),
                                    onNavigateToClients = onNavigateToClients,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                BentoPairRow(leftWeight = 0.9f, rightWeight = 1.1f) { leftMod, rightMod ->
                                    BentoStatTile(
                                        title = strings.activeClientsSummary,
                                        value = activeClientsCount.toString(),
                                        icon = Icons.Filled.Business,
                                        accent = Sky600,
                                        subtitle = "${allClients.size} total",
                                        onClick = onNavigateToClients,
                                        modifier = leftMod
                                    )
                                    BentoStatTile(
                                        title = strings.monthlyRevenue,
                                        value = brlFormat.format(totalBilling),
                                        icon = Icons.Filled.Payments,
                                        accent = Emerald500,
                                        onClick = onNavigateToPayments,
                                        modifier = rightMod
                                    )
                                }
                            }
                        }
                    }

                    // Detailed Bento Summary Cards: Pending Requests + Upcoming Tax Deadlines side-by-side on wide screens
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isWide = maxWidth >= 680.dp
                        if (isWide) {
                            BentoPairRow(leftWeight = 1f, rightWeight = 1f) { leftMod, rightMod ->
                                PendingRequestsSummaryBentoCard(
                                    strings = strings,
                                    pendingRequests = pendingRequests,
                                    dateFormat = dateFormat,
                                    onNavigateRequests = { onNavigateToWorkspace(0) },
                                    modifier = leftMod
                                )
                                UpcomingDeadlinesBentoCard(
                                    strings = strings,
                                    upcomingDeadlines = upcomingDeadlines,
                                    dateFormat = dateFormat,
                                    brlFormat = brlFormat,
                                    onNavigateDeadlines = { onNavigateToWorkspace(1) },
                                    modifier = rightMod
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                PendingRequestsSummaryBentoCard(
                                    strings = strings,
                                    pendingRequests = pendingRequests,
                                    dateFormat = dateFormat,
                                    onNavigateRequests = { onNavigateToWorkspace(0) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                UpcomingDeadlinesBentoCard(
                                    strings = strings,
                                    upcomingDeadlines = upcomingDeadlines,
                                    dateFormat = dateFormat,
                                    brlFormat = brlFormat,
                                    onNavigateDeadlines = { onNavigateToWorkspace(1) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 4. Quick Management Shortcuts Bento Grid
            item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                BentoSectionHeader(
                    title = strings.quickShortcutsTitle,
                    badge = "8"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoActionTile(
                        label = strings.navClients,
                        icon = Icons.Filled.Business,
                        badgeCount = allClients.size.toString(),
                        accent = Sky600,
                        onClick = onNavigateToClients,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_clients")
                    )
                    BentoActionTile(
                        label = strings.tabRequests,
                        icon = Icons.Filled.AssignmentTurnedIn,
                        badgeCount = activeCount.toString(),
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateToWorkspace(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_requests")
                    )
                    BentoActionTile(
                        label = strings.tabDeadlines,
                        icon = Icons.Filled.CalendarMonth,
                        badgeCount = upcomingDeadlines.size.toString(),
                        accent = Amber500,
                        onClick = { onNavigateToWorkspace(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_deadlines")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoActionTile(
                        label = strings.tabDocuments,
                        icon = Icons.Filled.FolderShared,
                        accent = Emerald500,
                        onClick = { onNavigateToWorkspace(2) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_documents")
                    )
                    BentoActionTile(
                        label = strings.navPayments,
                        icon = Icons.Filled.Payments,
                        badgeCount = payments.size.toString(),
                        accent = Emerald500,
                        onClick = onNavigateToPayments,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_payments")
                    )
                    BentoActionTile(
                        label = strings.navAdmin,
                        icon = Icons.Filled.AdminPanelSettings,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = onNavigateToAdmin,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_admin")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoActionTile(
                        label = strings.navStaffDepartments,
                        icon = Icons.Filled.Groups,
                        badgeCount = "${allStaff.count { it.active }}/${allDepartments.count { it.active }}",
                        accent = Sky600,
                        onClick = onNavigateToStaffDepartments,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_staff_departments")
                    )
                    BentoActionTile(
                        label = strings.tabComms,
                        icon = Icons.Filled.Forum,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateToWorkspace(3) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_comms")
                    )
                }
            }
        }
        }

        // Visual Metrics Hub: Resolved Requests by Department + Current Tax Deadlines Status
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 700.dp
                if (isWide) {
                    BentoPairRow(leftWeight = 1f, rightWeight = 1f) { leftMod, rightMod ->
                        ResolvedByDepartmentChartCard(
                            strings = strings,
                            departments = allDepartments,
                            requests = requests,
                            onNavigateToStaffDepartments = onNavigateToStaffDepartments,
                            modifier = leftMod
                        )
                        TaxDeadlinesStatusChartCard(
                            strings = strings,
                            deadlines = deadlines,
                            brlFormat = brlFormat,
                            onNavigateToDeadlines = { onNavigateToWorkspace(1) },
                            modifier = rightMod
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResolvedByDepartmentChartCard(
                            strings = strings,
                            departments = allDepartments,
                            requests = requests,
                            onNavigateToStaffDepartments = onNavigateToStaffDepartments,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TaxDeadlinesStatusChartCard(
                            strings = strings,
                            deadlines = deadlines,
                            brlFormat = brlFormat,
                            onNavigateToDeadlines = { onNavigateToWorkspace(1) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 5. Process Distribution Donut Chart (with Upcoming Deadlines also shown when in Visual Metrics mode)
        item {
            if (dashboardViewMode == 1) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 680.dp
                    if (isWide) {
                        BentoPairRow(leftWeight = 1f, rightWeight = 1f) { leftMod, rightMod ->
                            UpcomingDeadlinesBentoCard(
                                strings = strings,
                                upcomingDeadlines = upcomingDeadlines,
                                dateFormat = dateFormat,
                                brlFormat = brlFormat,
                                onNavigateDeadlines = { onNavigateToWorkspace(1) },
                                modifier = leftMod
                            )
                            ProcessDonutBentoCard(
                                strings = strings,
                                requests = requests,
                                selectedSliceIdx = selectedSliceIdx,
                                onSelectSlice = { selectedSliceIdx = it },
                                modifier = rightMod
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            UpcomingDeadlinesBentoCard(
                                strings = strings,
                                upcomingDeadlines = upcomingDeadlines,
                                dateFormat = dateFormat,
                                brlFormat = brlFormat,
                                onNavigateDeadlines = { onNavigateToWorkspace(1) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            ProcessDonutBentoCard(
                                strings = strings,
                                requests = requests,
                                selectedSliceIdx = selectedSliceIdx,
                                onSelectSlice = { selectedSliceIdx = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                ProcessDonutBentoCard(
                    strings = strings,
                    requests = requests,
                    selectedSliceIdx = selectedSliceIdx,
                    onSelectSlice = { selectedSliceIdx = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 6. Bar Chart + Monthly Exports Module (Adaptive side-by-side Bento Pair on wide screens)
        item {
            val paidSum = payments.filter { it.status == "PAID" }.sumOf { it.amountBrl }
            val pendingSum = payments.filter { it.status != "PAID" && it.status != "CANCELLED" }.sumOf { it.amountBrl }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 680.dp
                if (isWide) {
                    BentoPairRow(leftWeight = 1f, rightWeight = 1f) { leftMod, rightMod ->
                        ObligationsBarBentoCard(
                            strings = strings,
                            requests = requests,
                            deadlines = deadlines,
                            payments = payments,
                            totalBilling = totalBilling,
                            brlFormat = brlFormat,
                            selectedBarIdx = selectedBarIdx,
                            onSelectBar = { selectedBarIdx = it },
                            modifier = leftMod
                        )
                        ReportsExportBentoCard(
                            strings = strings,
                            requests = requests,
                            deadlines = deadlines,
                            completedCount = completedCount,
                            slaRate = slaRate,
                            paidSum = paidSum,
                            pendingSum = pendingSum,
                            brlFormat = brlFormat,
                            onTriggerExport = ::triggerExport,
                            modifier = rightMod
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ObligationsBarBentoCard(
                            strings = strings,
                            requests = requests,
                            deadlines = deadlines,
                            payments = payments,
                            totalBilling = totalBilling,
                            brlFormat = brlFormat,
                            selectedBarIdx = selectedBarIdx,
                            onSelectBar = { selectedBarIdx = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ReportsExportBentoCard(
                            strings = strings,
                            requests = requests,
                            deadlines = deadlines,
                            completedCount = completedCount,
                            slaRate = slaRate,
                            paidSum = paidSum,
                            pendingSum = pendingSum,
                            brlFormat = brlFormat,
                            onTriggerExport = ::triggerExport,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBentoTile(
    strings: AppStrings,
    userEmail: String,
    onOpenWorkspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 154.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_crm_hero_banner),
            contentDescription = strings.kpiSummary,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(154.dp)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.80f),
                            Color.Black.copy(alpha = 0.34f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${strings.kpiSummary} â€” EscritÃ³rio",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.labelMedium,
                    color = Emerald500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FilledTonalButton(
                    onClick = onOpenWorkspace,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dashboard_open_workspace_btn")
                ) {
                    Text(strings.navWorkspace)
                }
            }
        }
    }
}

@Composable
private fun UrgentAlertBentoTile(
    strings: AppStrings,
    urgentDeadlines: List<TaxDeadline>,
    onSendPush: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasUrgent = urgentDeadlines.isNotEmpty()
    BentoCard(
        containerColor = if (hasUrgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = strings.urgentAlerts,
                    tint = if (hasUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${strings.urgentAlerts}: ${urgentDeadlines.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = urgentDeadlines.firstOrNull()?.let {
                            "${it.obligationCode} â€” ${it.clientName}"
                        } ?: strings.notifChannelDesc,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSendPush,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("send_push_alert_button")
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.sendPushAlert)
            }
        }
    }
}

@Composable
private fun ClientManagementBentoShortcutCard(
    strings: AppStrings,
    activeClientsCount: Int,
    totalClientsCount: Int,
    spedReadyCount: Int,
    clientsMrrFormatted: String,
    onNavigateToClients: () -> Unit,
    modifier: Modifier = Modifier
) {
    BentoCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        accentBorderColor = Sky600.copy(alpha = 0.45f),
        onClick = onNavigateToClients,
        modifier = modifier.testTag("bento_clients_shortcut_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = Sky600.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Business,
                            contentDescription = strings.navClients,
                            tint = Sky600,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.navClients,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.clientsExclusiveSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Sky600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            FilledTonalButton(
                onClick = onNavigateToClients,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("bento_clients_shortcut_button")
            ) {
                Text(strings.viewAllLabel)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = strings.navClients,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = strings.activeClientsSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$activeClientsCount / $totalClientsCount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = strings.mrrLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = clientsMrrFormatted,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                color = Sky600.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = "SPED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Sky600,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = spedReadyCount.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Sky600
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingRequestsSummaryBentoCard(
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
                            ).joinToString(" â€¢ ")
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
private fun UpcomingDeadlinesBentoCard(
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
                            Text("${td.obligationCode} â€¢ ${td.clientName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${dateFormat.format(Date(td.dueDateEpochMs))} â€¢ ${brlFormat.format(td.amountBrl)}",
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
private fun ReportsExportBentoCard(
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
                Text("â€¢ ${strings.tabRequests}: ${requests.size} (${strings.statusCompleted}: $completedCount | SLA: $slaRate%)", style = MaterialTheme.typography.bodySmall)
                Text("â€¢ ${strings.tabDeadlines}: ${deadlines.size} (${strings.urgentAlerts}: ${urgentDeadlinesCount(deadlines)})", style = MaterialTheme.typography.bodySmall)
                Text("â€¢ ${strings.navPayments}: ${brlFormat.format(paidSum)} (${strings.paid}) / ${brlFormat.format(pendingSum)} (${strings.pending})", style = MaterialTheme.typography.bodySmall)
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

private fun urgentDeadlinesCount(deadlines: List<TaxDeadline>): Int =
    deadlines.count { it.status == "URGENT" || it.status == "OVERDUE" }
