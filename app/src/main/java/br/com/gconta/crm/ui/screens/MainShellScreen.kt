package br.com.gconta.crm.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.gconta.crm.R
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.signOut
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.repository.AiSupportRepository
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.navigation.AppRoutes
import br.com.gconta.crm.ui.navigation.DeepLinkTarget
import br.com.gconta.crm.ui.viewmodel.AiSupportViewModel
import br.com.gconta.crm.ui.viewmodel.ClientsViewModel
import br.com.gconta.crm.ui.viewmodel.CrmViewModel
import br.com.gconta.crm.ui.viewmodel.PaymentsViewModel
import br.com.gconta.crm.ui.viewmodel.StaffDepartmentsViewModel
import br.com.gconta.crm.ui.viewmodel.WorkspaceViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class NavDestination(
    val route: String,
    val label: String,
    val drawerSubtitle: String,
    val icon: ImageVector,
    val tag: String,
    val badgeText: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(
    strings: AppStrings,
    crmViewModel: CrmViewModel,
    deepLinkTarget: DeepLinkTarget? = null,
    onDeepLinkConsumed: () -> Unit = {},
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by crmViewModel.userProfile.collectAsStateWithLifecycle()
    val currentOfficeState by crmViewModel.currentOffice.collectAsStateWithLifecycle()
    val activeOfficeId = (profileState as? UiState.Success)?.data?.officeId?.trim().orEmpty()

    val aiViewModel: AiSupportViewModel = viewModel(
        key = "ai_${crmViewModel.currentUserId}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AiSupportViewModel(
                    aiRepository = AiSupportRepository(db = db, auth = Firebase.auth),
                    currentUserId = crmViewModel.currentUserId
                )
            }
        }
    )

    val clientsViewModel: ClientsViewModel = viewModel(
        key = "clients_${crmViewModel.currentUserId}_$activeOfficeId",
        factory = viewModelFactory {
            initializer {
                ClientsViewModel(
                    repository = crmViewModel.repository,
                    currentUserId = crmViewModel.currentUserId,
                    officeId = activeOfficeId,
                    onMessage = crmViewModel::postMessage
                )
            }
        }
    )

    val staffViewModel: StaffDepartmentsViewModel = viewModel(
        key = "staff_${crmViewModel.currentUserId}_$activeOfficeId",
        factory = viewModelFactory {
            initializer {
                StaffDepartmentsViewModel(
                    repository = crmViewModel.repository,
                    currentUserId = crmViewModel.currentUserId,
                    officeId = activeOfficeId,
                    onMessage = crmViewModel::postMessage
                )
            }
        }
    )

    val workspaceViewModel: WorkspaceViewModel = viewModel(
        key = "workspace_${crmViewModel.currentUserId}_$activeOfficeId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                WorkspaceViewModel(
                    context = app.applicationContext,
                    repository = crmViewModel.repository,
                    currentUserId = crmViewModel.currentUserId,
                    officeId = activeOfficeId,
                    onMessage = crmViewModel::postMessage
                )
            }
        }
    )

    val paymentsViewModel: PaymentsViewModel = viewModel(
        key = "payments_${crmViewModel.currentUserId}_$activeOfficeId",
        factory = viewModelFactory {
            initializer {
                PaymentsViewModel(
                    repository = crmViewModel.repository,
                    asaasFunctions = crmViewModel.asaasFunctions,
                    currentUserId = crmViewModel.currentUserId,
                    officeId = activeOfficeId,
                    preferredLanguageProvider = { crmViewModel.preferredLanguage.value },
                    onMessage = crmViewModel::postMessage
                )
            }
        }
    )

    val firebaseMfaEnabled by crmViewModel.twoFactorEnabled.collectAsStateWithLifecycle()
    val totpEnrollment by crmViewModel.totpEnrollment.collectAsStateWithLifecycle()
    val paymentGatewayConfigured by paymentsViewModel.paymentGatewayConfigured.collectAsStateWithLifecycle()
    val clientsState by clientsViewModel.clients.collectAsStateWithLifecycle()
    val departmentsState by staffViewModel.departments.collectAsStateWithLifecycle()
    val staffState by staffViewModel.staffMembers.collectAsStateWithLifecycle()
    val requestsState by workspaceViewModel.requests.collectAsStateWithLifecycle()
    val deadlinesState by workspaceViewModel.deadlines.collectAsStateWithLifecycle()
    val documentsState by workspaceViewModel.documents.collectAsStateWithLifecycle()
    val commsState by workspaceViewModel.communications.collectAsStateWithLifecycle()
    val paymentsState by paymentsViewModel.payments.collectAsStateWithLifecycle()
    val auditLogsState by crmViewModel.auditLogs.collectAsStateWithLifecycle()
    val adminUsersState by crmViewModel.adminUsers.collectAsStateWithLifecycle()
    val currentLang by crmViewModel.preferredLanguage.collectAsStateWithLifecycle()
    val currentDarkMode by crmViewModel.darkMode.collectAsStateWithLifecycle()
    val snackbarMessage by crmViewModel.snackbarMessage.collectAsStateWithLifecycle()

    LaunchedEffect(profileState) {
        if ((profileState as? UiState.Success)?.data != null) {
            paymentsViewModel.refreshGatewayStatus()
        }
    }

    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val aiBotState by aiViewModel.botState.collectAsStateWithLifecycle()
    val aiSessions by aiViewModel.sessions.collectAsStateWithLifecycle()
    val aiCurrentSessionId by aiViewModel.currentSessionId.collectAsStateWithLifecycle()
    val aiAlertBasedPrompts by aiViewModel.alertBasedPrompts.collectAsStateWithLifecycle()

    LaunchedEffect(crmViewModel.currentUserId) {
        aiViewModel.loadSessions()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            crmViewModel.clearSnackbar()
        }
    }

    val loadedProfile = (profileState as? UiState.Success)?.data
    if (loadedProfile != null && !loadedProfile.active) {
        AccountSuspendedScreen(
            strings = strings,
            userEmail = loadedProfile.email,
            onSignOut = {
                signOut(credentialManager, scope, onSignOutComplete = onSignedOut)
            }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.DASHBOARD
    var workspaceSubTab by rememberSaveable { mutableIntStateOf(0) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(deepLinkTarget) {
        val target = deepLinkTarget ?: return@LaunchedEffect
        if (target.route == AppRoutes.WORKSPACE) {
            workspaceSubTab = target.workspaceSubTab
        }
        navigateToRoute(target.route)
        onDeepLinkConsumed()
    }

    BackHandler(enabled = drawerState.isOpen || currentRoute != AppRoutes.DASHBOARD) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            navigateToRoute(AppRoutes.DASHBOARD)
        }
    }

    val liveWorkspaceContext = remember(clientsState, requestsState, deadlinesState, documentsState, paymentsState) {
        val clis = (clientsState as? UiState.Success)?.data.orEmpty()
        val reqs = (requestsState as? UiState.Success)?.data.orEmpty()
        val dls = (deadlinesState as? UiState.Success)?.data.orEmpty()
        val docs = (documentsState as? UiState.Success)?.data.orEmpty()
        val pays = (paymentsState as? UiState.Success)?.data.orEmpty()
        val urgent = dls.filter { it.status == "URGENT" || it.status == "OVERDUE" }
            .joinToString("; ") { "${it.obligationCode} (${it.clientName}: ${it.status})" }
        val openReqs = reqs.count { it.status != "COMPLETED" }
        val pendingPays = pays.count { it.status == "PENDING" || it.status == "OVERDUE" }
        "ActiveClients=${clis.count { it.active }}/${clis.size}, OpenRequests=$openReqs/${reqs.size}, UrgentOrOverdueDeadlines=[$urgent], SharedDocs=${docs.size}, PendingInvoices=$pendingPays"
    }

    val clientsList = (clientsState as? UiState.Success)?.data.orEmpty()
    val clientCountBadge = clientsList.count { it.active }.takeIf { it > 0 }?.toString()
    val staffList = (staffState as? UiState.Success)?.data.orEmpty()
    val deptList = (departmentsState as? UiState.Success)?.data.orEmpty()
    val staffDeptBadge = if (staffList.isNotEmpty() || deptList.isNotEmpty()) "${staffList.count { it.active }}/${deptList.count { it.active }}" else null
    val hasAdminTabAccess = loadedProfile?.role == "ADMIN" || loadedProfile?.role == "AUDITOR"

    val allDestinations = listOf(
        NavDestination(AppRoutes.DASHBOARD, strings.navDashboard, strings.kpiSummary, Icons.Filled.Dashboard, "nav_dashboard"),
        NavDestination(AppRoutes.CLIENTS, strings.navClients, strings.clientsExclusiveSubtitle, Icons.Filled.Business, "nav_clients", clientCountBadge),
        NavDestination(AppRoutes.WORKSPACE, strings.navWorkspace, "${strings.tabRequests} • ${strings.tabComms}", Icons.Filled.FolderShared, "nav_workspace"),
        NavDestination(AppRoutes.STAFF_DEPARTMENTS, strings.navStaffDepartments, strings.staffDepartmentsSubtitle, Icons.Filled.Groups, "nav_staff_departments", staffDeptBadge),
        NavDestination(AppRoutes.PAYMENTS, strings.navPayments, strings.gatewayStatusTitle, Icons.Filled.Payments, "nav_payments"),
        NavDestination(AppRoutes.SUPPORT, strings.navSupport, strings.aiBotSubtitle, Icons.Filled.SmartToy, "nav_support"),
        NavDestination(AppRoutes.ADMIN, if (hasAdminTabAccess) strings.navAdmin else strings.navSecurity, "RBAC • 2FA • LGPD", Icons.Filled.AdminPanelSettings, "nav_admin")
    )

    // Compact bottom bar uses 5 focused destinations (Painel, Clientes, Operações, Pagamentos, Admin);
    // Equipe & Deptos and Suporte 24h are 1-tap away in the Menu Drawer, Rail, Dashboard Bento Shortcuts, and Workspace chip.
    val compactBarDestinations = allDestinations.filter {
        it.route in setOf(AppRoutes.DASHBOARD, AppRoutes.CLIENTS, AppRoutes.WORKSPACE, AppRoutes.PAYMENTS, AppRoutes.ADMIN)
    }
    val currentDest = allDestinations.firstOrNull { it.route == currentRoute } ?: allDestinations.first()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(310.dp)) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.appTitle} • Escritório",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = crmViewModel.currentUserEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        loadedProfile?.role?.let { role ->
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    allDestinations.forEach { dest ->
                        val isClientsExclusive = dest.route == AppRoutes.CLIENTS || dest.route == AppRoutes.STAFF_DEPARTMENTS
                        NavigationDrawerItem(
                            selected = currentRoute == dest.route,
                            onClick = {
                                navigateToRoute(dest.route)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = {
                                Column {
                                    Text(
                                        text = dest.label,
                                        fontWeight = if (isClientsExclusive) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = dest.drawerSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isClientsExclusive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            badge = dest.badgeText?.let { b ->
                                {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = b,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            },
                            colors = if (isClientsExclusive) {
                                NavigationDrawerItemDefaults.colors(
                                    unselectedContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                                )
                            } else {
                                NavigationDrawerItemDefaults.colors()
                            },
                            modifier = Modifier.testTag("drawer_${dest.tag}")
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("open_menu_drawer")
                            ) {
                                Icon(Icons.Filled.Menu, contentDescription = strings.navClients)
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = "${strings.appTitle} • Escritório",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (currentRoute == AppRoutes.CLIENTS) "${currentDest.label} • ${strings.clientsExclusiveSubtitle}" else currentDest.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            if (!useRail) {
                                IconButton(
                                    onClick = { navigateToRoute(AppRoutes.SUPPORT) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("nav_support")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SmartToy,
                                        contentDescription = strings.navSupport,
                                        tint = if (currentRoute == AppRoutes.SUPPORT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    val nextTheme = if (currentDarkMode == "dark") "light" else "dark"
                                    crmViewModel.setDarkMode(nextTheme)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (currentDarkMode == "dark") Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = strings.themeLabel
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            compactBarDestinations.forEach { dest ->
                                NavigationBarItem(
                                    selected = currentRoute == dest.route,
                                    onClick = { navigateToRoute(dest.route) },
                                    icon = {
                                        if (dest.badgeText != null) {
                                            BadgedBox(badge = { Badge { Text(dest.badgeText) } }) {
                                                Icon(dest.icon, contentDescription = dest.label)
                                            }
                                        } else {
                                            Icon(dest.icon, contentDescription = dest.label)
                                        }
                                    },
                                    label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail {
                            allDestinations.forEach { dest ->
                                NavigationRailItem(
                                    selected = currentRoute == dest.route,
                                    onClick = { navigateToRoute(dest.route) },
                                    icon = {
                                        if (dest.badgeText != null) {
                                            BadgedBox(badge = { Badge { Text(dest.badgeText) } }) {
                                                Icon(dest.icon, contentDescription = dest.label)
                                            }
                                        } else {
                                            Icon(dest.icon, contentDescription = dest.label)
                                        }
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.DASHBOARD,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    ) {
                        composable(AppRoutes.DASHBOARD) {
                            DashboardScreen(
                                strings = strings,
                                userEmail = crmViewModel.currentUserEmail,
                                clientsState = clientsState,
                                staffState = staffState,
                                departmentsState = departmentsState,
                                requestsState = requestsState,
                                deadlinesState = deadlinesState,
                                paymentsState = paymentsState,
                                onLoadStarterTemplates = crmViewModel::loadStarterTemplates,
                                onMarkDeadlineAlertSent = workspaceViewModel::markDeadlineAlertSent,
                                onRecordExportAudit = crmViewModel::recordExportAudit,
                                onPostMessage = crmViewModel::postMessage,
                                onNavigateToClients = { navigateToRoute(AppRoutes.CLIENTS) },
                                onNavigateToStaffDepartments = { navigateToRoute(AppRoutes.STAFF_DEPARTMENTS) },
                                onNavigateToWorkspace = { subTab ->
                                    workspaceSubTab = subTab
                                    navigateToRoute(AppRoutes.WORKSPACE)
                                },
                                onNavigateToPayments = { navigateToRoute(AppRoutes.PAYMENTS) },
                                onNavigateToAdmin = { navigateToRoute(AppRoutes.ADMIN) }
                            )
                        }
                        composable(AppRoutes.CLIENTS) {
                            ClientsScreen(
                                strings = strings,
                                clientsState = clientsState,
                                onCreateClient = clientsViewModel::createClient,
                                onUpdateClient = clientsViewModel::updateClient,
                                onDeleteClient = clientsViewModel::deleteClient
                            )
                        }
                        composable(AppRoutes.WORKSPACE) {
                            WorkspaceScreen(
                                strings = strings,
                                initialTab = workspaceSubTab,
                                clientsState = clientsState,
                                staffState = staffState,
                                departmentsState = departmentsState,
                                requestsState = requestsState,
                                deadlinesState = deadlinesState,
                                documentsState = documentsState,
                                commsState = commsState,
                                onCreateRequest = workspaceViewModel::createRequest,
                                onUpdateRequest = workspaceViewModel::updateRequest,
                                onAdvanceRequestStatus = workspaceViewModel::advanceRequestStatus,
                                onDeleteRequest = workspaceViewModel::deleteRequest,
                                onCreateDeadline = workspaceViewModel::createDeadline,
                                onGenerateMonthlyDeadlines = workspaceViewModel::generateMonthlyRecurringDeadlines,
                                onMarkDeadlineFiled = workspaceViewModel::markDeadlineFiled,
                                onDeleteDeadline = workspaceViewModel::deleteDeadline,
                                onCreateDocument = workspaceViewModel::createDocument,
                                onUploadLocalDocument = { uri, fileName, mime, size, oauthToken ->
                                    workspaceViewModel.createLocalDocumentAndEnqueueUpload(
                                        uri = uri,
                                        fileName = fileName,
                                        mimeType = mime,
                                        fileSizeBytes = size,
                                        oauthAccessToken = oauthToken
                                    )
                                },
                                onToggleDocumentShare = workspaceViewModel::toggleDocumentShare,
                                onDeleteDocument = workspaceViewModel::deleteDocument,
                                onCreateCommunication = workspaceViewModel::createCommunication,
                                onUpdateCommunication = workspaceViewModel::updateCommunication,
                                onDeleteCommunication = workspaceViewModel::deleteCommunication,
                                onNavigateToStaffDepartments = { navigateToRoute(AppRoutes.STAFF_DEPARTMENTS) },
                                onPostMessage = crmViewModel::postMessage
                            )
                        }
                        composable(AppRoutes.STAFF_DEPARTMENTS) {
                            StaffDepartmentsScreen(
                                strings = strings,
                                staffState = staffState,
                                departmentsState = departmentsState,
                                onCreateStaff = staffViewModel::createStaffMember,
                                onUpdateStaff = staffViewModel::updateStaffMember,
                                onDeleteStaff = staffViewModel::deleteStaffMember,
                                onCreateDepartment = staffViewModel::createDepartment,
                                onUpdateDepartment = staffViewModel::updateDepartment,
                                onDeleteDepartment = staffViewModel::deleteDepartment
                            )
                        }
                        composable(AppRoutes.PAYMENTS) {
                            PaymentsScreen(
                                strings = strings,
                                paymentsState = paymentsState,
                                clients = clientsList,
                                isGatewayConfigured = paymentGatewayConfigured,
                                onCreatePayment = paymentsViewModel::createPayment,
                                onConfirmPaid = paymentsViewModel::confirmPaymentPaid,
                                onPostMessage = crmViewModel::postMessage
                            )
                        }
                        composable(AppRoutes.SUPPORT) {
                            SupportScreen(
                                strings = strings,
                                messages = aiMessages,
                                botState = aiBotState,
                                sessions = aiSessions,
                                currentSessionId = aiCurrentSessionId,
                                alertBasedPrompts = aiAlertBasedPrompts,
                                onSendPrompt = { prompt ->
                                    aiViewModel.sendUserMessage(
                                        prompt = prompt,
                                        languageCode = currentLang,
                                        workspaceContextSummary = liveWorkspaceContext,
                                        userId = crmViewModel.currentUserId,
                                        officeId = activeOfficeId
                                    )
                                },
                                onClearChat = aiViewModel::clearConversation,
                                onPostMessage = crmViewModel::postMessage,
                                onSelectSession = aiViewModel::selectSession,
                                onCreateNewSession = aiViewModel::createNewSession
                            )
                        }
                        composable(AppRoutes.ADMIN) {
                            AdminComplianceScreen(
                                strings = strings,
                                currentProfileState = profileState,
                                currentOfficeState = currentOfficeState,
                                adminUsersState = adminUsersState,
                                auditLogsState = auditLogsState,
                                requestsState = requestsState,
                                deadlinesState = deadlinesState,
                                paymentsState = paymentsState,
                                currentLanguage = currentLang,
                                currentDarkMode = currentDarkMode,
                                onLanguageChange = crmViewModel::setLanguage,
                                onDarkModeChange = crmViewModel::setDarkMode,
                                twoFactorEnabled = firebaseMfaEnabled,
                                totpEnrollment = totpEnrollment,
                                onBegin2FA = { crmViewModel.beginTwoFactorEnrollment(context, credentialManager) },
                                onEnable2FA = crmViewModel::completeTwoFactorEnrollment,
                                onDisable2FA = { crmViewModel.disableTwoFactor(context, credentialManager) },
                                onUpdateLgpdConsent = crmViewModel::updateLgpdConsent,
                                onCreateOffice = crmViewModel::createOffice,
                                onUpdateUserRole = crmViewModel::updateUserRole,
                                onRecordExportAudit = crmViewModel::recordExportAudit,
                                onPostMessage = crmViewModel::postMessage,
                                onSignOut = {
                                    signOut(credentialManager, scope, onSignOutComplete = onSignedOut)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
