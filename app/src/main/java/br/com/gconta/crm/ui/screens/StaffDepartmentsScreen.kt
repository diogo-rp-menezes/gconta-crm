package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.BrazilPhoneVisualTransformation
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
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
    val filteredStaff = remember(staffList, q, activeFilter, deptFilterId) {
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

    val filteredDepts = remember(deptList, q, activeFilter) {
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
                // Header Bento Tile
                item {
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

                // KPI Bento Strip
                item {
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

                // Search & Filter Strip
                item {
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
                                        label = { Text("${dept.code} â€¢ ${dept.name}") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedSubTab == 0) {
                    if (filteredStaff.isEmpty()) {
                        item {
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
                        item {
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
            text = { Text("${strings.confirmDeleteDepartment}\n\n${target.code} â€” ${target.name}") },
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

@Composable
private fun StaffBentoCard(
    staff: StaffMember,
    strings: AppStrings,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val initials = staff.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "GC" }

    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = staff.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (staff.roleTitle.isNotBlank()) {
                    Text(
                        text = staff.roleTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Surface(
                color = if (staff.active) Emerald500.copy(alpha = 0.16f) else MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (staff.active) strings.userActiveLabel else strings.clientInactiveLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (staff.active) Emerald500 else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (staff.departmentName.isNotBlank()) {
                Surface(
                    color = Sky600.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = staff.departmentName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Sky600,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Surface(
                color = Amber500.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = staff.specialty,
                    style = MaterialTheme.typography.labelSmall,
                    color = Amber500,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (staff.crcNumber.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = staff.crcNumber,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (staff.email.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(staff.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (staff.phone.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(InputValidators.formatPhone(staff.phone), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edit_staff_${staff.id}")
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.editLabel)
            }
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_staff_${staff.id}")
            ) {
                Icon(Icons.Filled.Delete, contentDescription = strings.deleteStaff, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun DepartmentBentoCard(
    dept: DepartmentRecord,
    memberCount: Int,
    strings: AppStrings,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = dept.code.ifBlank { "DEP" },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dept.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (dept.managerName.isNotBlank()) {
                    Text(
                        text = "${strings.managerLabel}: ${dept.managerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Surface(
                color = if (dept.active) Emerald500.copy(alpha = 0.16f) else MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (dept.active) strings.userActiveLabel else strings.clientInactiveLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (dept.active) Emerald500 else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (dept.description.isNotBlank()) {
            Text(
                text = dept.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Amber500.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = Amber500)
                    Spacer(Modifier.width(4.dp))
                    Text("SLA ${dept.slaHoursDefault}h", style = MaterialTheme.typography.labelSmall, color = Amber500, fontWeight = FontWeight.SemiBold)
                }
            }
            Surface(
                color = Sky600.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(14.dp), tint = Sky600)
                    Spacer(Modifier.width(4.dp))
                    Text("$memberCount ${strings.tabStaff}", style = MaterialTheme.typography.labelSmall, color = Sky600, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edit_dept_${dept.id}")
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.editLabel)
            }
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_dept_${dept.id}")
            ) {
                Icon(Icons.Filled.Delete, contentDescription = strings.deleteDepartment, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffFormSheet(
    strings: AppStrings,
    initial: StaffMember?,
    departments: List<DepartmentRecord>,
    onDismiss: () -> Unit,
    onSave: (StaffMember) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val phoneMask = remember { BrazilPhoneVisualTransformation() }

    var fullName by remember(initial) { mutableStateOf(initial?.fullName.orEmpty()) }
    var roleTitle by remember(initial) { mutableStateOf(initial?.roleTitle.orEmpty()) }
    var crcNumber by remember(initial) { mutableStateOf(initial?.crcNumber.orEmpty()) }
    var email by remember(initial) { mutableStateOf(initial?.email.orEmpty()) }
    var phoneDigits by remember(initial) { mutableStateOf(initial?.phone?.filter { it.isDigit() }.orEmpty()) }
    var selectedDeptId by remember(initial) { mutableStateOf(initial?.departmentId.orEmpty()) }
    var selectedDeptName by remember(initial) { mutableStateOf(initial?.departmentName.orEmpty()) }
    var specialty by remember(initial) { mutableStateOf(initial?.specialty?.ifBlank { "TAX" } ?: "TAX") }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }
    var attempted by remember { mutableStateOf(false) }

    val nameValid = fullName.trim().length in 2..120
    val emailValid = InputValidators.isValidEmail(email, allowBlank = true)
    val phoneValid = InputValidators.isValidPhone(phoneDigits, allowBlank = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) strings.newStaff else strings.editStaff,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                }
            }
            HorizontalDivider()

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it.take(120) },
                    label = { Text("${strings.fullNameLabel} *") },
                    leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                    isError = attempted && !nameValid,
                    supportingText = if (attempted && !nameValid) {
                        { Text(strings.validationNameRequired) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_form_name")
                )

                OutlinedTextField(
                    value = roleTitle,
                    onValueChange = { roleTitle = it.take(80) },
                    label = { Text(strings.roleTitleLabel) },
                    placeholder = { Text("Coordenador Fiscal / Analista ContÃ¡bil") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_form_role")
                )

                OutlinedTextField(
                    value = crcNumber,
                    onValueChange = { crcNumber = it.uppercase().take(30) },
                    label = { Text("${strings.crcNumberLabel} (${strings.optionalLabel})") },
                    leadingIcon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.take(120) },
                    label = { Text(strings.emailLabel) },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = attempted && !emailValid,
                    supportingText = if (attempted && !emailValid) {
                        { Text(strings.validationEmailInvalid) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phoneDigits,
                    onValueChange = { phoneDigits = it.filter { ch -> ch.isDigit() }.take(11) },
                    label = { Text(strings.phoneLabel) },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                    visualTransformation = phoneMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = attempted && !phoneValid,
                    supportingText = if (attempted && !phoneValid) {
                        { Text(strings.validationPhoneInvalid) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.departmentLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (departments.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        departments.forEach { dept ->
                            FilterChip(
                                selected = selectedDeptId == dept.id || (selectedDeptId.isBlank() && selectedDeptName == dept.name),
                                onClick = {
                                    selectedDeptId = dept.id
                                    selectedDeptName = dept.name
                                },
                                label = { Text("${dept.code} â€¢ ${dept.name}") }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = selectedDeptName,
                    onValueChange = {
                        selectedDeptName = it.take(100)
                        selectedDeptId = departments.firstOrNull { d -> d.name.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
                    },
                    label = { Text(strings.departmentLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.specialtyLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("TAX", "PAYROLL", "ACCOUNTING", "CORPORATE", "CONSULTING").forEach { sp ->
                        FilterChip(
                            selected = specialty == sp,
                            onClick = { specialty = sp },
                            label = { Text(sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.userActiveLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.cancelLabel)
                }
                Button(
                    onClick = {
                        attempted = true
                        if (nameValid && emailValid && phoneValid) {
                            onSave(
                                (initial ?: StaffMember()).copy(
                                    fullName = fullName.trim(),
                                    roleTitle = roleTitle.trim(),
                                    crcNumber = crcNumber.trim(),
                                    email = email.trim(),
                                    phone = InputValidators.formatPhone(phoneDigits),
                                    departmentId = selectedDeptId,
                                    departmentName = selectedDeptName.trim(),
                                    specialty = specialty,
                                    active = active
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("staff_form_save")
                ) {
                    Text(strings.saveLabel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepartmentFormSheet(
    strings: AppStrings,
    initial: DepartmentRecord?,
    staffMembers: List<StaffMember>,
    onDismiss: () -> Unit,
    onSave: (DepartmentRecord) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var code by remember(initial) { mutableStateOf(initial?.code.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var managerStaffId by remember(initial) { mutableStateOf(initial?.managerStaffId.orEmpty()) }
    var managerName by remember(initial) { mutableStateOf(initial?.managerName.orEmpty()) }
    var slaText by remember(initial) { mutableStateOf((initial?.slaHoursDefault ?: 24).toString()) }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }
    var attempted by remember { mutableStateOf(false) }

    val nameValid = name.trim().length in 2..100
    val codeValid = code.trim().length in 2..12
    val slaHours = slaText.toIntOrNull()
    val slaValid = slaHours != null && slaHours in 1..720

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) strings.newDepartment else strings.editDepartment,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                }
            }
            HorizontalDivider()

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    label = { Text("${strings.departmentLabel} *") },
                    placeholder = { Text("Fiscal & TributÃ¡rio") },
                    isError = attempted && !nameValid,
                    supportingText = if (attempted && !nameValid) {
                        { Text(strings.validationNameRequired) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dept_form_name")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(12) },
                        label = { Text("${strings.departmentCodeLabel} *") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        isError = attempted && !codeValid,
                        supportingText = if (attempted && !codeValid) {
                            { Text(strings.validationDeptCodeInvalid) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dept_form_code")
                    )
                    OutlinedTextField(
                        value = slaText,
                        onValueChange = { slaText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(strings.slaHoursLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = attempted && !slaValid,
                        supportingText = if (attempted && !slaValid) {
                            { Text(strings.validationSlaInvalid) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dept_form_sla")
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text(strings.descriptionLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.managerLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (staffMembers.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        staffMembers.filter { it.active }.forEach { member ->
                            FilterChip(
                                selected = managerStaffId == member.id || managerName == member.fullName,
                                onClick = {
                                    managerStaffId = member.id
                                    managerName = member.fullName
                                },
                                label = { Text(member.fullName) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = managerName,
                    onValueChange = {
                        managerName = it.take(100)
                        managerStaffId = staffMembers.firstOrNull { s -> s.fullName.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
                    },
                    label = { Text(strings.managerLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.userActiveLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.cancelLabel)
                }
                Button(
                    onClick = {
                        attempted = true
                        if (nameValid && codeValid && slaValid) {
                            onSave(
                                (initial ?: DepartmentRecord()).copy(
                                    name = name.trim(),
                                    code = code.trim(),
                                    description = description.trim(),
                                    managerStaffId = managerStaffId,
                                    managerName = managerName.trim(),
                                    slaHoursDefault = slaHours!!,
                                    active = active
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dept_form_save")
                ) {
                    Text(strings.saveLabel)
                }
            }
        }
    }
}
