package br.com.gconta.crm.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffDepartmentsScreen(
    strings: AppStrings,
    staffState: UiState<List<StaffMember>>,
    departmentsState: UiState<List<DepartmentRecord>>,
    onCreateStaff: (StaffMember) -> Unit,
    onUpdateStaff: (StaffMember) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onCreateDepartment: (DepartmentRecord) -> Unit,
    onUpdateDepartment: (DepartmentRecord) -> Unit,
    onDeleteDepartment: (String) -> Unit
) {
    val staffList = (staffState as? UiState.Success)?.data.orEmpty()
    val deptList = (departmentsState as? UiState.Success)?.data.orEmpty()

    var selectedSubTab by remember { mutableIntStateOf(0) } // 0=Staff, 1=Departments
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") } // ALL, ACTIVE, INACTIVE
    var deptFilterId by remember { mutableStateOf("ALL") }

    var showStaffSheet by remember { mutableStateOf(false) }
    var editingStaff by remember { mutableStateOf<StaffMember?>(null) }
    var deletingStaff by remember { mutableStateOf<StaffMember?>(null) }

    var showDeptSheet by remember { mutableStateOf(false) }
    var editingDept by remember { mutableStateOf<DepartmentRecord?>(null) }
    var deletingDept by remember { mutableStateOf<DepartmentRecord?>(null) }

    val q = searchQuery.trim().lowercase()
    val filteredStaff by remember(staffList, q, activeFilter, deptFilterId) {
        derivedStateOf {
            staffList.filter { s ->
                val matchQuery = q.isEmpty() ||
                    s.fullName.lowercase().contains(q) ||
                    s.email.lowercase().contains(q) ||
                    s.roleTitle.lowercase().contains(q) ||
                    s.crcNumber.lowercase().contains(q) ||
                    s.departmentName.lowercase().contains(q) ||
                    s.specialty.lowercase().contains(q)
                val matchActive = when (activeFilter) {
                    "ACTIVE" -> s.active
                    "INACTIVE" -> !s.active
                    else -> true
                }
                val matchDept = deptFilterId == "ALL" || s.departmentId == deptFilterId || s.departmentName == deptFilterId
                matchQuery && matchActive && matchDept
            }
        }
    }

    val filteredDepts by remember(deptList, q, activeFilter) {
        derivedStateOf {
            deptList.filter { d ->
                val matchQuery = q.isEmpty() ||
                    d.name.lowercase().contains(q) ||
                    d.code.lowercase().contains(q) ||
                    d.description.lowercase().contains(q) ||
                    d.managerName.lowercase().contains(q)
                val matchActive = when (activeFilter) {
                    "ACTIVE" -> d.active
                    "INACTIVE" -> !d.active
                    else -> true
                }
                matchQuery && matchActive
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedSubTab == 0) {
                        editingStaff = null
                        showStaffSheet = true
                    } else {
                        editingDept = null
                        showDeptSheet = true
                    }
                },
                modifier = Modifier.testTag("staff_dept_fab_add")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = if (selectedSubTab == 0) strings.newStaff else strings.newDepartment
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedSubTab) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("${strings.tabStaff} (${staffList.size})") },
                    modifier = Modifier.testTag("tab_office_staff")
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("${strings.tabDepartments} (${deptList.size})") },
                    modifier = Modifier.testTag("tab_office_departments")
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header_tile") {
                    BentoCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.navStaffDepartments,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.staffDepartmentsSubtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Button(
                                onClick = {
                                    if (selectedSubTab == 0) {
                                        editingStaff = null
                                        showStaffSheet = true
                                    } else {
                                        editingDept = null
                                        showDeptSheet = true
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("staff_dept_add_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (selectedSubTab == 0) strings.newStaff else strings.newDepartment)
                            }
                        }
                    }
                }

                item(key = "kpi_strip") {
                    val activeStaffCount = staffList.count { it.active }
                    val activeDeptCount = deptList.count { it.active }
                    val avgSla = if (deptList.isEmpty()) 48 else (deptList.sumOf { it.slaHoursDefault } / deptList.size)
                    BentoPairRow { leftMod, rightMod ->
                        BentoStatTile(
                            title = strings.tabStaff,
                            value = "$activeStaffCount / ${staffList.size}",
                            icon = Icons.Filled.Groups,
                            accent = Sky600,
                            modifier = leftMod
                        )
                        BentoStatTile(
                            title = strings.tabDepartments,
                            value = "$activeDeptCount / ${deptList.size}",
                            icon = Icons.Filled.Apartment,
                            accent = Emerald500,
                            subtitle = "${avgSla}h ${strings.avgSlaHoursLabel}",
                            modifier = rightMod
                        )
                    }
                }

                item(key = "search_filter_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(strings.searchPlaceholder) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("staff_dept_search_input")
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "ALL" to strings.filterAll,
                                "ACTIVE" to strings.statusActiveOnly,
                                "INACTIVE" to strings.statusInactiveOnly
                            ).forEach { (code, label) ->
                                FilterChip(
                                    selected = activeFilter == code,
                                    onClick = { activeFilter = code },
                                    label = { Text(label) }
                                )
                            }
                            if (selectedSubTab == 0 && deptList.isNotEmpty()) {
                                deptList.forEach { dept ->
                                    FilterChip(
                                        selected = deptFilterId == dept.id || deptFilterId == dept.name,
                                        onClick = {
                                            deptFilterId = if (deptFilterId == dept.id) "ALL" else dept.id
                                        },
                                        label = { Text("${dept.code} • ${dept.name}") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedSubTab == 0) {
                    if (filteredStaff.isEmpty()) {
                        item(key = "empty_staff") {
                            BentoCard(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.emptyWorkspaceHint, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(filteredStaff, key = { it.id }) { staff ->
                            StaffBentoCard(
                                staff = staff,
                                strings = strings,
                                onEdit = {
                                    editingStaff = staff
                                    showStaffSheet = true
                                },
                                onDelete = { deletingStaff = staff }
                            )
                        }
                    }
                } else {
                    if (filteredDepts.isEmpty()) {
                        item(key = "empty_depts") {
                            BentoCard(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.emptyWorkspaceHint, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(filteredDepts, key = { it.id }) { dept ->
                            val memberCount = staffList.count {
                                it.departmentId == dept.id || it.departmentName.equals(dept.name, ignoreCase = true)
                            }
                            DepartmentBentoCard(
                                dept = dept,
                                memberCount = memberCount,
                                strings = strings,
                                onEdit = {
                                    editingDept = dept
                                    showDeptSheet = true
                                },
                                onDelete = { deletingDept = dept }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStaffSheet) {
        StaffFormSheet(
            strings = strings,
            initial = editingStaff,
            departments = deptList,
            onDismiss = {
                showStaffSheet = false
                editingStaff = null
            },
            onSave = { saved ->
                if (editingStaff == null) onCreateStaff(saved) else onUpdateStaff(saved)
                showStaffSheet = false
                editingStaff = null
            }
        )
    }

    if (showDeptSheet) {
        DepartmentFormSheet(
            strings = strings,
            initial = editingDept,
            staffMembers = staffList,
            onDismiss = {
                showDeptSheet = false
                editingDept = null
            },
            onSave = { saved ->
                if (editingDept == null) onCreateDepartment(saved) else onUpdateDepartment(saved)
                showDeptSheet = false
                editingDept = null
            }
        )
    }

    deletingStaff?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingStaff = null },
            title = { Text(strings.deleteStaff) },
            text = { Text("${strings.confirmDeleteStaff}\n\n${target.fullName}") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStaff(target.id)
                        deletingStaff = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStaff = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }

    deletingDept?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingDept = null },
            title = { Text(strings.deleteDepartment) },
            text = { Text("${strings.confirmDeleteDepartment}\n\n${target.code} — ${target.name}") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDepartment(target.id)
                        deletingDept = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDept = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}
