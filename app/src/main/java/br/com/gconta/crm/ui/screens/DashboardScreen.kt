package br.com.gconta.crm.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Crimson600
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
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
    val requests by remember(allRequests, periodDaysFilter, regimeFilter) {
        derivedStateOf {
            allRequests.filter { req ->
                val matchesRegime = regimeFilter == "ALL" || req.taxRegime == regimeFilter
                val matchesPeriod = if (periodDaysFilter == 0) true else {
                    val createdMs = req.createdAt?.toDate()?.time ?: req.dueDateEpochMs
                    kotlin.math.abs(now - createdMs) <= periodDaysFilter * 86_400_000L
                }
                matchesRegime && matchesPeriod
            }
        }
    }
    val deadlines by remember(allDeadlines, periodDaysFilter) {
        derivedStateOf {
            if (periodDaysFilter == 0) allDeadlines else allDeadlines.filter {
                kotlin.math.abs(it.dueDateEpochMs - now) <= periodDaysFilter * 86_400_000L
            }
        }
    }
    val payments by remember(allPayments, periodDaysFilter) {
        derivedStateOf {
            if (periodDaysFilter == 0) allPayments else allPayments.filter {
                val refMs = it.createdAt?.toDate()?.time ?: it.dueDateEpochMs
                kotlin.math.abs(now - refMs) <= periodDaysFilter * 86_400_000L
            }
        }
    }

    val urgentDeadlines by remember(allDeadlines) {
        derivedStateOf {
            val fortyEightHours = 48 * 3600_000L
            allDeadlines.filter {
                it.status != "FILED" && (it.status == "URGENT" || it.status == "OVERDUE" || (it.dueDateEpochMs - now) <= fortyEightHours)
            }
        }
    }

    val upcomingDeadlines by remember(allDeadlines) {
        derivedStateOf {
            allDeadlines.filter { it.status != "FILED" }.sortedBy { it.dueDateEpochMs }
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
            val title = if (first != null) "${first.obligationCode} • ${first.clientName}" else strings.urgentAlerts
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
            val title = if (first != null) "${first.obligationCode} • ${first.clientName}" else strings.urgentAlerts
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
    val activeClientsCount = allClients.count { it.active }
    val completedCount = requests.count { it.status == "COMPLETED" }
    val slaRate = if (requests.isEmpty()) 100 else ((completedCount * 100) / requests.size)
    val totalBilling = payments.filter { it.status != "CANCELLED" }.sumOf { it.amountBrl }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "mode_switcher") {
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

        if (dashboardViewMode == 0) {
            item(key = "hero_and_urgent") {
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

        if (allClients.isEmpty() && allStaff.isEmpty() && allDepartments.isEmpty() && allRequests.isEmpty() && allDeadlines.isEmpty() && allPayments.isEmpty()) {
            item(key = "starter_templates") {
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

        item(key = "filters_strip") {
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
            item(key = "metrics_kpi_strip") {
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
            val pendingRequests = requests.filter { it.status != "COMPLETED" }
            val clientsMrr = allClients.filter { it.active }.sumOf { it.monthlyFeeBrl }
            val spedReadyCount = allClients.count { it.active && (it.spedEcdObrigatorio || it.efdReinfObrigatorio || it.dctfWebAtivo) }

            item(key = "overview_bento_grid") {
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

            item(key = "quick_shortcuts") {
                DashboardQuickShortcutsCard(
                    strings = strings,
                    totalClientsCount = allClients.size,
                    activeRequestsCount = activeCount,
                    upcomingDeadlinesCount = upcomingDeadlines.size,
                    paymentsCount = payments.size,
                    activeStaffCount = allStaff.count { it.active },
                    activeDepartmentsCount = allDepartments.count { it.active },
                    onNavigateToClients = onNavigateToClients,
                    onNavigateToWorkspace = onNavigateToWorkspace,
                    onNavigateToPayments = onNavigateToPayments,
                    onNavigateToAdmin = onNavigateToAdmin,
                    onNavigateToStaffDepartments = onNavigateToStaffDepartments,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item(key = "dept_and_tax_charts") {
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

        item(key = "donut_chart_row") {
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

        item(key = "bar_and_exports_row") {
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
