package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Apartment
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
import androidx.compose.ui.text.TextStyle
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
import androidx.compose.ui.unit.sp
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
fun WorkspaceSearchBar(
    strings: AppStrings,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text(strings.searchPlaceholder) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchChange("") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("advanced_search_input")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceFilterStrip(
    strings: AppStrings,
    selectedTab: Int,
    selectedStatusFilter: String,
    onStatusFilterChange: (String) -> Unit,
    selectedRegimeFilter: String,
    onRegimeFilterChange: (String) -> Unit,
    selectedDeptFilter: String,
    onDeptFilterChange: (String) -> Unit,
    selectedStaffFilter: String,
    onStaffFilterChange: (String) -> Unit,
    selectedCommDirFilter: String,
    onCommDirFilterChange: (String) -> Unit,
    selectedCommChannelFilter: String,
    onCommChannelFilterChange: (String) -> Unit,
    deptList: List<DepartmentRecord>,
    staffList: List<StaffMember>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectedTab == 0) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "ALL" to strings.filterAll,
                    "PENDING" to strings.statusPending,
                    "IN_PROGRESS" to strings.statusInProgress,
                    "AWAITING_DOCS" to strings.statusAwaitingDocs,
                    "COMPLETED" to strings.statusCompleted
                ).forEach { (code, label) ->
                    FilterChip(
                        selected = selectedStatusFilter == code,
                        onClick = { onStatusFilterChange(code) },
                        label = { Text(label) }
                    )
                }
                listOf("SIMPLES", "PRESUMIDO", "REAL", "MEI").forEach { regime ->
                    FilterChip(
                        selected = selectedRegimeFilter == regime,
                        onClick = {
                            onRegimeFilterChange(
                                if (selectedRegimeFilter == regime) "ALL" else regime
                            )
                        },
                        label = { Text(regime) },
                        modifier = Modifier.testTag("regime_filter_$regime")
                    )
                }
                deptList.filter { it.active }.forEach { dept ->
                    FilterChip(
                        selected = selectedDeptFilter == dept.id || selectedDeptFilter == dept.name,
                        onClick = {
                            onDeptFilterChange(
                                if (selectedDeptFilter == dept.id) "ALL" else dept.id
                            )
                        },
                        label = { Text(dept.code.ifBlank { dept.name }) }
                    )
                }
                staffList.filter { it.active }.forEach { member ->
                    FilterChip(
                        selected = selectedStaffFilter == member.id || selectedStaffFilter == member.fullName,
                        onClick = {
                            onStaffFilterChange(
                                if (selectedStaffFilter == member.id) "ALL" else member.id
                            )
                        },
                        label = { Text(member.fullName.substringBefore(" ")) }
                    )
                }
            }
        } else if (selectedTab == 3) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "ALL" to strings.filterAll,
                    "OUTBOUND" to strings.dirOutbound,
                    "INBOUND" to strings.dirInbound,
                    "INTERNAL" to strings.dirInternal
                ).forEach { (dir, lbl) ->
                    FilterChip(
                        selected = selectedCommDirFilter == dir,
                        onClick = { onCommDirFilterChange(dir) },
                        label = { Text(lbl) }
                    )
                }
                listOf("WHATSAPP", "EMAIL", "PHONE", "PORTAL").forEach { ch ->
                    FilterChip(
                        selected = selectedCommChannelFilter == ch,
                        onClick = {
                            onCommChannelFilterChange(
                                if (selectedCommChannelFilter == ch) "ALL" else ch
                            )
                        },
                        label = { Text(ch) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceRequestsListContent(
    strings: AppStrings,
    filteredRequests: List<ClientRequest>,
    onRequestClick: (ClientRequest) -> Unit,
    onRequestDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (filteredRequests.isEmpty()) {
            EmptyListCard(strings.emptyWorkspaceHint)
        } else {
            filteredRequests.forEach { req ->
                val assignedStaffLabel = req.staffName.ifBlank { req.assignedTo }
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = req.clientName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusBadge(req.status)
                    }
                    Text(req.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (req.description.isNotBlank()) {
                        Text(req.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (req.departmentName.isNotBlank()) {
                            Surface(color = Sky600.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Apartment, contentDescription = null, modifier = Modifier.size(13.dp), tint = Sky600)
                                    Spacer(Modifier.width(4.dp))
                                    Text(req.departmentName, style = MaterialTheme.typography.labelSmall, color = Sky600, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        if (assignedStaffLabel.isNotBlank()) {
                            Surface(color = Emerald500.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = Emerald500)
                                    Spacer(Modifier.width(4.dp))
                                    Text(assignedStaffLabel, style = MaterialTheme.typography.labelSmall, color = Emerald500, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        val cnpjPretty = InputValidators.formatCnpj(req.clientCnpj).ifBlank { "S/ CNPJ" }
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "${req.taxRegime} \u2022 ${req.priority} \u2022 $cnpjPretty",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (req.resolutionNotes.isNotBlank()) {
                        Surface(
                            color = Emerald500.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${strings.resolutionNotesLabel}: ${req.resolutionNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (req.status != "COMPLETED") {
                            FilledTonalButton(
                                onClick = { onRequestClick(req) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(strings.advanceStatus)
                            }
                        }
                        OutlinedButton(
                            onClick = { onRequestClick(req) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("contact_request_${req.id}")
                        ) {
                            Icon(Icons.Filled.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.newCommunication)
                        }
                        OutlinedButton(
                            onClick = { onRequestClick(req) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("edit_request_${req.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.editLabel)
                        }
                        IconButton(
                            onClick = { onRequestDelete(req.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("delete_request_${req.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.deleteLabel, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceDeadlinesListContent(
    strings: AppStrings,
    filteredDeadlines: List<TaxDeadline>,
    dateFormat: SimpleDateFormat,
    brlFormat: NumberFormat,
    onMarkFiled: (String) -> Unit = {},
    onDeleteDeadline: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (filteredDeadlines.isEmpty()) {
            EmptyListCard(strings.emptyWorkspaceHint)
        } else {
            filteredDeadlines.forEach { td ->
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${td.obligationCode} \u2022 ${td.clientName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusBadge(td.status)
                    }
                    if (td.description.isNotBlank()) {
                        Text(td.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${dateFormat.format(Date(td.dueDateEpochMs))}  \u2022  ${brlFormat.format(td.amountBrl)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (td.status != "FILED") {
                                FilledTonalButton(
                                    onClick = { onMarkFiled(td.id) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.TaskAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.markFiled)
                                }
                            }
                            IconButton(
                                onClick = { onDeleteDeadline(td.id) },
                                modifier = Modifier.size(48.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceDocumentsListContent(
    strings: AppStrings,
    filteredDocs: List<SharedDocument>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (filteredDocs.isEmpty()) {
            EmptyListCard(strings.emptyWorkspaceHint)
        } else {
            filteredDocs.forEach { doc ->
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Text(doc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(doc.clientName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(doc.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        DriveSyncStatusBadge(doc.driveSyncStatus)
                    }
                    if (doc.driveSyncStatus == "FAILED" && doc.driveSyncError.isNotBlank()) {
                        Text(
                            text = doc.driveSyncError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceCommsListContent(
    strings: AppStrings,
    filteredComms: List<CommunicationLog>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (filteredComms.isEmpty()) {
            EmptyListCard(strings.emptyWorkspaceHint)
        } else {
            filteredComms.forEach { comm ->
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Text(comm.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(comm.clientName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("${comm.channel} - ${comm.direction}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(comm.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceKpiStrip(
    strings: AppStrings,
    openCount: Int,
    doneCount: Int,
    modifier: Modifier = Modifier
) {
    BentoPairRow(modifier = modifier) { leftMod, rightMod ->
        BentoStatTile(
            title = strings.activeRequests,
            value = openCount.toString(),
            icon = Icons.Filled.AssignmentTurnedIn,
            accent = Amber500,
            modifier = leftMod
        )
        BentoStatTile(
            title = strings.statusCompleted,
            value = doneCount.toString(),
            icon = Icons.Filled.TaskAlt,
            accent = Emerald500,
            modifier = rightMod
        )
    }
}

@Composable
fun EmptyListCard(hint: String) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.FolderShared, contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.heightIn(min = 8.dp))
            Text(text = hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (color, label) = when (status) {
        "PENDING" -> Amber500 to "Pendente"
        "IN_PROGRESS" -> Sky600 to "Em Andamento"
        "AWAITING_DOCS" -> Crimson600 to "Aguardando Docs"
        "COMPLETED" -> Emerald500 to "Concluído"
        "FILED" -> Emerald500 to "Protocolado"
        "URGENT" -> Crimson600 to "Urgente"
        "OVERDUE" -> Crimson600 to "Vencido"
        "UPCOMING" -> Sky600 to "Próximo"
        else -> MaterialTheme.colorScheme.primary to status
    }
    FilterChip(
        selected = true,
        onClick = {},
        label = { Text(label, style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color)) }
    )
}

/**
 * Badge de status de sincronização do upload para o Google Drive.
 */
@Composable
fun DriveSyncStatusBadge(status: String) {
    val (color, label) = when (status.trim().uppercase()) {
        "PENDING" -> Amber500 to "Pendente"
        "UPLOADING" -> Sky600 to "Enviando"
        "SYNCED" -> Emerald500 to "Sincronizado"
        "ERROR" -> Crimson600 to "Erro"
        else -> MaterialTheme.colorScheme.primary to status
    }
    FilterChip(
        selected = true,
        onClick = {},
        label = { Text(label, style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color)) }
    )
}
