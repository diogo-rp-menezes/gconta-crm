package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.BrazilPhoneVisualTransformation
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StaffFormSheet(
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
                    placeholder = { Text("Coordenador Fiscal / Analista Contábil") },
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
                                label = { Text("${dept.code} • ${dept.name}") }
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
internal fun DepartmentFormSheet(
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
                    placeholder = { Text("Fiscal & Tributário") },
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
