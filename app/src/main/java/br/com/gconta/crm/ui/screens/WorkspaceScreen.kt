package br.com.gconta.crm.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.CommunicationLog
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.SharedDocument
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.remote.GoogleDriveService
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Crimson600
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(
    strings: AppStrings,
    initialTab: Int = 0,
    clientsState: UiState<List<ClientRecord>>,
    staffState: UiState<List<StaffMember>>,
    departmentsState: UiState<List<DepartmentRecord>>,
    requestsState: UiState<List<ClientRequest>>,
    deadlinesState: UiState<List<TaxDeadline>>,
    documentsState: UiState<List<SharedDocument>>,
    commsState: UiState<List<CommunicationLog>>,
    onCreateRequest: (ClientRequest) -> Unit,
    onUpdateRequest: (ClientRequest) -> Unit,
    onAdvanceRequestStatus: (ClientRequest) -> Unit,
    onDeleteRequest: (String) -> Unit,
    onCreateDeadline: (TaxDeadline) -> Unit,
    onMarkDeadlineFiled: (String) -> Unit,
    onDeleteDeadline: (String) -> Unit,
    onCreateDocument: (SharedDocument) -> Unit,
    onToggleDocumentShare: (SharedDocument) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onCreateCommunication: (CommunicationLog) -> Unit,
    onUpdateCommunication: (CommunicationLog) -> Unit,
    onDeleteCommunication: (String) -> Unit,
    onNavigateToStaffDepartments: () -> Unit,
    onPostMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val brlFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab.coerceIn(0, 3)
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var selectedRegimeFilter by remember { mutableStateOf("ALL") }
    var selectedDeptFilter by remember { mutableStateOf("ALL") }
    var selectedStaffFilter by remember { mutableStateOf("ALL") }
    var selectedCommDirFilter by remember { mutableStateOf("ALL") }
    var selectedCommChannelFilter by remember { mutableStateOf("ALL") }

    var showRequestSheet by remember { mutableStateOf(false) }
    var editingRequest by remember { mutableStateOf<ClientRequest?>(null) }
    var deletingRequest by remember { mutableStateOf<ClientRequest?>(null) }

    var showCreateDeadlineDialog by remember { mutableStateOf(false) }
    var showCreateDocumentDialog by remember { mutableStateOf(false) }

    var showCommSheet by remember { mutableStateOf(false) }
    var editingComm by remember { mutableStateOf<CommunicationLog?>(null) }
    var prefillCommRequest by remember { mutableStateOf<ClientRequest?>(null) }
    var deletingComm by remember { mutableStateOf<CommunicationLog?>(null) }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var fileName = "Documento_Contabil.pdf"
            var fileSize = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                    if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                }
            }
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            onCreateDocument(
                SharedDocument(
                    clientName = "Cliente Drive/Arquivo",
                    title = fileName.take(120),
                    category = "FISCAL",
                    sourceType = if (uri.toString().contains("drive", ignoreCase = true)) "GOOGLE_DRIVE" else "LOCAL_ATTACHMENT",
                    driveFileId = uri.lastPathSegment.orEmpty().take(120),
                    driveUrl = uri.toString().take(500),
                    mimeType = mime.take(100),
                    fileSizeBytes = fileSize,
                    sharedWithClient = true
                )
            )
        }
    }

    val clients = (clientsState as? UiState.Success)?.data.orEmpty()
    val staffList = (staffState as? UiState.Success)?.data.orEmpty()
    val deptList = (departmentsState as? UiState.Success)?.data.orEmpty()
    val requests = (requestsState as? UiState.Success)?.data.orEmpty()
    val deadlines = (deadlinesState as? UiState.Success)?.data.orEmpty()
    val documents = (documentsState as? UiState.Success)?.data.orEmpty()
    val comms = (commsState as? UiState.Success)?.data.orEmpty()

    val q = searchQuery.trim().lowercase()
    val filteredRequests = remember(requests, q, selectedStatusFilter, selectedRegimeFilter, selectedDeptFilter, selectedStaffFilter) {
        requests.filter { req ->
            val staffLabel = req.staffName.ifBlank { req.assignedTo }.lowercase()
            val matchesQuery = q.isEmpty() ||
                req.clientName.lowercase().contains(q) ||
                req.clientCnpj.lowercase().contains(q) ||
                req.title.lowercase().contains(q) ||
                req.description.lowercase().contains(q) ||
                staffLabel.contains(q) ||
                req.departmentName.lowercase().contains(q) ||
                req.resolutionNotes.lowercase().contains(q)
            val matchesStatus = selectedStatusFilter == "ALL" || req.status == selectedStatusFilter
            val matchesRegime = selectedRegimeFilter == "ALL" || req.taxRegime == selectedRegimeFilter
            val matchesDept = selectedDeptFilter == "ALL" ||
                req.departmentId == selectedDeptFilter ||
                req.departmentName.equals(selectedDeptFilter, ignoreCase = true)
            val matchesStaff = selectedStaffFilter == "ALL" ||
                req.staffId == selectedStaffFilter ||
                req.staffName.equals(selectedStaffFilter, ignoreCase = true) ||
                req.assignedTo.equals(selectedStaffFilter, ignoreCase = true)
            matchesQuery && matchesStatus && matchesRegime && matchesDept && matchesStaff
        }
    }
    val filteredDeadlines = remember(deadlines, q) {
        deadlines.filter {
            q.isEmpty() || it.clientName.lowercase().contains(q) || it.obligationCode.lowercase().contains(q) || it.description.lowercase().contains(q)
        }
    }
    val filteredDocs = remember(documents, q) {
        documents.filter {
            q.isEmpty() || it.clientName.lowercase().contains(q) || it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
    val filteredComms = remember(comms, q, selectedCommDirFilter, selectedCommChannelFilter, selectedStaffFilter) {
        comms.filter { c ->
            val matchesQuery = q.isEmpty() ||
                c.clientName.lowercase().contains(q) ||
                c.staffName.lowercase().contains(q) ||
                c.departmentName.lowercase().contains(q) ||
                c.requestTitle.lowercase().contains(q) ||
                c.subject.lowercase().contains(q) ||
                c.summary.lowercase().contains(q)
            val matchesDir = selectedCommDirFilter == "ALL" || c.direction == selectedCommDirFilter
            val matchesCh = selectedCommChannelFilter == "ALL" || c.channel == selectedCommChannelFilter
            val matchesStaff = selectedStaffFilter == "ALL" ||
                c.staffId == selectedStaffFilter ||
                c.staffName.equals(selectedStaffFilter, ignoreCase = true)
            matchesQuery && matchesDir && matchesCh && matchesStaff
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> {
                            editingRequest = null
                            showRequestSheet = true
                        }
                        1 -> showCreateDeadlineDialog = true
                        2 -> showCreateDocumentDialog = true
                        else -> {
                            editingComm = null
                            prefillCommRequest = null
                            showCommSheet = true
                        }
                    }
                },
                modifier = Modifier.testTag("workspace_fab_add")
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.newRequest)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    listOf(
                        strings.tabRequests,
                        strings.tabDeadlines,
                        strings.tabDocuments,
                        strings.tabComms
                    ).forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, maxLines = 1) },
                            modifier = Modifier.testTag("workspace_tab_$index")
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                AssistChip(
                    onClick = onNavigateToStaffDepartments,
                    label = { Text(strings.manageTeamShortcut, maxLines = 1) },
                    leadingIcon = {
                        Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("workspace_manage_team_chip")
                )
            }

            WorkspaceSearchBar(
                strings = strings,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it }
            )

            WorkspaceFilterStrip(
                strings = strings,
                selectedTab = selectedTab,
                selectedStatusFilter = selectedStatusFilter,
                onStatusFilterChange = { selectedStatusFilter = it },
                selectedRegimeFilter = selectedRegimeFilter,
                onRegimeFilterChange = { selectedRegimeFilter = it },
                selectedDeptFilter = selectedDeptFilter,
                onDeptFilterChange = { selectedDeptFilter = it },
                selectedStaffFilter = selectedStaffFilter,
                onStaffFilterChange = { selectedStaffFilter = it },
                selectedCommDirFilter = selectedCommDirFilter,
                onCommDirFilterChange = { selectedCommDirFilter = it },
                selectedCommChannelFilter = selectedCommChannelFilter,
                onCommChannelFilterChange = { selectedCommChannelFilter = it },
                deptList = deptList,
                staffList = staffList
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        WorkspaceKpiStrip(
                            strings = strings,
                            openCount = requests.count { it.status != "COMPLETED" },
                            doneCount = requests.count { it.status == "COMPLETED" }
                        )

                        WorkspaceRequestsList(
                            strings = strings,
                            filteredRequests = filteredRequests,
                            onRequestClick = {},
                            onRequestDelete = { onDeleteRequest(it) }
                        )
                    }

                    1 -> {
                        WorkspaceKpiStrip(
                            strings = strings,
                            openCount = deadlines.count { it.status == "URGENT" || it.status == "OVERDUE" },
                            doneCount = deadlines.count { it.status == "FILED" }
                        )

                        WorkspaceDeadlinesList(
                            strings = strings,
                            filteredDeadlines = filteredDeadlines
                        )
                    }

                    2 -> {
                        WorkspaceKpiStrip(
                            strings = strings,
                            openCount = documents.size,
                            doneCount = documents.count { it.sharedWithClient }
                        )

                        WorkspaceDocumentsList(
                            strings = strings,
                            filteredDocs = filteredDocs
                        )
                    }

                    3 -> {
                        WorkspaceKpiStrip(
                            strings = strings,
                            openCount = comms.size,
                            doneCount = comms.count { it.direction == "OUTBOUND" }
                        )

                        WorkspaceCommsList(
                            strings = strings,
                            filteredComms = filteredComms
                        )
                    }
                }
            }
        }
    }
}
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { openDocumentLauncher.launch(arrayOf("*/*")) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("pick_drive_document_button")
                                    ) {
                                        Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.attachFromDrive, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = { showCreateDocumentDialog = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("link_drive_url_button")
                                    ) {
                                        Icon(Icons.Filled.CloudQueue, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.linkGoogleDrive, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        if (filteredDocs.isEmpty()) {
                            item { EmptyListCard(strings.emptyWorkspaceHint) }
                        } else {
                            items(filteredDocs, key = { it.id }) { doc ->
                                BentoCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "${doc.clientName} â€¢ ${doc.category} â€¢ ${doc.sourceType}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = doc.sharedWithClient,
                                            onCheckedChange = { onToggleDocumentShare(doc) }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (doc.driveUrl.isNotBlank()) {
                                            AssistChip(
                                                onClick = {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(doc.driveUrl)).apply {
                                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                        }
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {
                                                        onPostMessage(doc.driveUrl)
                                                    }
                                                },
                                                label = { Text(strings.openDriveFile) },
                                                leadingIcon = {
                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        } else {
                                            Spacer(Modifier.width(1.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeleteDocument(doc.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = strings.deleteLabel, tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Communications Bento KPI Strip
                        item {
                            BentoPairRow { leftMod, rightMod ->
                                BentoStatTile(
                                    title = strings.tabComms,
                                    value = comms.size.toString(),
                                    icon = Icons.Filled.Forum,
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = leftMod
                                )
                                BentoStatTile(
                                    title = strings.channelLabel,
                                    value = comms.map { it.channel }.distinct().size.toString(),
                                    icon = Icons.Filled.Phone,
                                    accent = Emerald500,
                                    modifier = rightMod
                                )
                            }
                        }

                        if (filteredComms.isEmpty()) {
                            item { EmptyListCard(strings.emptyWorkspaceHint) }
                        } else {
                            items(filteredComms, key = { it.id }) { comm ->
                                BentoCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Filled.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (comm.staffName.isNotBlank()) "${comm.staffName} <-> ${comm.clientName}" else comm.clientName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        StatusBadge("${comm.channel}/${comm.direction}")
                                    }

                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (comm.departmentName.isNotBlank()) {
                                            Surface(color = Sky600.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                                Text(
                                                    text = comm.departmentName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Sky600,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        if (comm.requestTitle.isNotBlank()) {
                                            Surface(color = Amber500.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                                Text(
                                                    text = "${strings.linkedRequestLabel}: ${comm.requestTitle}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Amber500,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(comm.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(comm.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                prefillCommRequest = null
                                                editingComm = comm
                                                showCommSheet = true
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("edit_comm_${comm.id}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(strings.editLabel)
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        IconButton(
                                            onClick = { deletingComm = comm },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("delete_comm_${comm.id}")
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = strings.deleteLabel, tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRequestSheet) {
        RequestFormSheet(
            strings = strings,
            initial = editingRequest,
            clients = clients,
            staffMembers = staffList,
            departments = deptList,
            onDismiss = {
                showRequestSheet = false
                editingRequest = null
            },
            onSave = { saved ->
                if (editingRequest == null) onCreateRequest(saved) else onUpdateRequest(saved)
                showRequestSheet = false
                editingRequest = null
            }
        )
    }

    deletingRequest?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingRequest = null },
            title = { Text(strings.deleteLabel) },
            text = { Text("${strings.confirmDeleteRequest}\n\n${target.title} (${target.clientName})") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRequest(target.id)
                        deletingRequest = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingRequest = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }

    if (showCreateDeadlineDialog) {
        CreateDeadlineDialog(
            strings = strings,
            clients = clients,
            onDismiss = { showCreateDeadlineDialog = false },
            onSave = {
                onCreateDeadline(it)
                showCreateDeadlineDialog = false
            }
        )
    }

    if (showCreateDocumentDialog) {
        CreateDriveDocDialog(
            strings = strings,
            clients = clients,
            onDismiss = { showCreateDocumentDialog = false },
            onSave = {
                onCreateDocument(it)
                showCreateDocumentDialog = false
            }
        )
    }

    if (showCommSheet) {
        CommunicationFormSheet(
            strings = strings,
            initial = editingComm,
            prefillRequest = prefillCommRequest,
            clients = clients,
            staffMembers = staffList,
            departments = deptList,
            requests = requests,
            onDismiss = {
                showCommSheet = false
                editingComm = null
                prefillCommRequest = null
            },
            onSave = { saved ->
                if (editingComm == null) onCreateCommunication(saved) else onUpdateCommunication(saved)
                showCommSheet = false
                editingComm = null
                prefillCommRequest = null
            }
        )
    }

    deletingComm?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingComm = null },
            title = { Text(strings.deleteLabel) },
            text = { Text("${strings.confirmDeleteCommunication}\n\n${target.subject}") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCommunication(target.id)
                        deletingComm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingComm = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}

// EmptyListCard and StatusBadge are defined in WorkspaceComponents.kt


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegisteredClientDropdownSelector(
    strings: AppStrings,
    clients: List<ClientRecord>,
    selectedClient: ClientRecord?,
    onSelectClient: (ClientRecord) -> Unit,
    testTag: String
) {
    val sortedClients = remember(clients) {
        clients.sortedWith(
            compareByDescending<ClientRecord> { it.active }
                .thenBy { it.companyName.lowercase(Locale.getDefault()) }
        )
    }
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (sortedClients.isNotEmpty()) expanded = !expanded
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        val displayValue = selectedClient?.let { cli ->
            cli.tradeName.ifBlank { cli.companyName }
        }.orEmpty()

        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            enabled = sortedClients.isNotEmpty(),
            label = { Text(strings.selectClientLabel) },
            placeholder = {
                Text(
                    text = if (sortedClients.isEmpty()) strings.emptyWorkspaceHint else strings.clientNameLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Apartment, contentDescription = strings.selectClientLabel)
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            supportingText = when {
                sortedClients.isEmpty() -> {
                    { Text(strings.emptyWorkspaceHint) }
                }
                selectedClient != null -> {
                    {
                        val cnpjFormatted = InputValidators.formatCnpj(selectedClient.cnpj)
                        val info = listOfNotNull(
                            selectedClient.companyName.takeIf { it.isNotBlank() },
                            cnpjFormatted.takeIf { it.isNotBlank() }
                        ).joinToString(" â€¢ ")
                        Text(info, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                else -> null
            },
            singleLine = true,
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = sortedClients.isNotEmpty())
                .testTag(testTag)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            sortedClients.forEach { cli ->
                val primaryLabel = cli.tradeName.ifBlank { cli.companyName }
                val cnpjFormatted = InputValidators.formatCnpj(cli.cnpj)
                val secondaryParts = buildList {
                    if (cli.companyName.isNotBlank() && cli.companyName != primaryLabel) add(cli.companyName)
                    if (cnpjFormatted.isNotBlank()) add(cnpjFormatted)
                    if (!cli.active) add(strings.clientInactiveLabel)
                }.joinToString(" â€¢ ")

                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = primaryLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (secondaryParts.isNotBlank()) {
                                Text(
                                    text = secondaryParts,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelectClient(cli)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CreateDeadlineDialog(
    strings: AppStrings,
    clients: List<ClientRecord>,
    onDismiss: () -> Unit,
    onSave: (TaxDeadline) -> Unit
) {
    var selectedClient by remember { mutableStateOf<ClientRecord?>(null) }
    var code by remember { mutableStateOf("DAS") }
    var desc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("1500.00") }
    var daysUntil by remember { mutableStateOf("2") }

    val parsedAmount = InputValidators.parseCurrencyAmount(amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.newDeadline) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RegisteredClientDropdownSelector(
                    strings = strings,
                    clients = clients,
                    selectedClient = selectedClient,
                    onSelectClient = { selectedClient = it },
                    testTag = "deadline_client_selector"
                )
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text(strings.obligationCodeLabel) }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(strings.descriptionLabel) })
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = parsedAmount == null,
                    singleLine = true
                )
                OutlinedTextField(
                    value = daysUntil,
                    onValueChange = { daysUntil = it.filter { c -> c.isDigit() || c == '-' } },
                    label = { Text("Dias atÃ© vencimento") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val client = selectedClient ?: return@Button
                    val days = daysUntil.toLongOrNull() ?: 2L
                    val due = System.currentTimeMillis() + days * 86_400_000L
                    val status = when {
                        days < 0 -> "OVERDUE"
                        days <= 2 -> "URGENT"
                        else -> "UPCOMING"
                    }
                    onSave(
                        TaxDeadline(
                            clientName = client.companyName,
                            obligationCode = code.trim(),
                            description = desc.trim(),
                            dueDateEpochMs = due,
                            amountBrl = parsedAmount ?: 0.0,
                            status = status
                        )
                    )
                },
                enabled = selectedClient != null && code.trim().length >= 2 && parsedAmount != null,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(strings.cancelLabel)
            }
        }
    )
}

@Composable
private fun CreateDriveDocDialog(
    strings: AppStrings,
    clients: List<ClientRecord>,
    onDismiss: () -> Unit,
    onSave: (SharedDocument) -> Unit
) {
    var selectedClient by remember { mutableStateOf<ClientRecord?>(null) }
    var title by remember { mutableStateOf("") }
    var driveInput by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("FISCAL") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.newDocument) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RegisteredClientDropdownSelector(
                    strings = strings,
                    clients = clients,
                    selectedClient = selectedClient,
                    onSelectClient = { selectedClient = it },
                    testTag = "doc_client_selector"
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.titleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = driveInput,
                    onValueChange = { driveInput = it },
                    label = { Text(strings.driveUrlLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("FISCAL", "BALANCETE", "CONTRATO", "FOLHA", "COMPROVANTE").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val client = selectedClient ?: return@Button
                    val fileId = GoogleDriveService.extractDriveFileId(driveInput)
                    val url = GoogleDriveService.normalizeDriveUrl(driveInput)
                    onSave(
                        SharedDocument(
                            clientName = client.companyName,
                            title = title.trim(),
                            category = category,
                            sourceType = "GOOGLE_DRIVE",
                            driveFileId = fileId,
                            driveUrl = url,
                            sharedWithClient = true
                        )
                    )
                },
                enabled = selectedClient != null && title.trim().length >= 2,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("doc_save_button")
            ) {
                Text(strings.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(strings.cancelLabel)
            }
        }
    )
}


