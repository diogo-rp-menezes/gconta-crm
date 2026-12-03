package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.ui.components.BentoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientFiscalDossierSheet(
    client: ClientRecord,
    strings: AppStrings,
    formattedFee: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.fiscalDossierTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = client.companyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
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
                // 1. Receita Federal (RFB)
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.Business, strings.clientSectionCompany)
                    DossierLine(strings.cnpjLabel, InputValidators.formatCnpj(client.cnpj).ifBlank { "-" })
                    if (client.tradeName.isNotBlank()) DossierLine(strings.tradeNameLabel, client.tradeName)
                    DossierLine(strings.naturezaJuridicaLabel, client.naturezaJuridica.ifBlank { "-" })
                    DossierLine(strings.cnaePrincipalLabel, InputValidators.formatCnae(client.cnaePrincipal).ifBlank { "-" })
                    DossierLine(strings.inscricaoEstadualLabel, client.inscricaoEstadual.ifBlank { "Isento / N/A" })
                    DossierLine(strings.inscricaoMunicipalLabel, client.inscricaoMunicipal.ifBlank { "-" })
                    if (client.suframa.isNotBlank()) DossierLine(strings.suframaLabel, client.suframa)
                    DossierLine(strings.monthlyFeeLabel, formattedFee)
                    if (client.accountantOwner.isNotBlank()) DossierLine(strings.accountantOwnerLabel, client.accountantOwner)
                }

                // 2. Endereço Fiscal (SPED Reg. 0005)
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.LocationOn, strings.clientSectionAddress)
                    val addrLine = listOf(client.logradouro, client.numero, client.complemento)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                    DossierLine(strings.logradouroLabel, addrLine.ifBlank { "-" })
                    DossierLine(strings.bairroLabel, client.bairro.ifBlank { "-" })
                    DossierLine(strings.cepLabel, InputValidators.formatCep(client.cep).ifBlank { "-" })
                    DossierLine(
                        strings.codigoMunicipioIbgeLabel,
                        "${client.codigoMunicipioIbge.ifBlank { "-" }} • UF: ${client.uf.ifBlank { "-" }}"
                    )
                }

                // 3. SPED / EFD / DCTFWeb
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.Badge, strings.clientSectionSped)
                    DossierLine(strings.regimeLabel, client.taxRegime)
                    DossierLine(strings.indAtivSpedLabel, if (client.indAtivSped == "0") "0 - Industrial / Equiparado" else "1 - Outros")
                    DossierLine(strings.codIncTribLabel, "${client.codIncTrib} • ${strings.perfilSpedLabel}: ${client.perfilSped}")
                    val obrList = buildList {
                        if (client.spedEcdObrigatorio) add("ECD")
                        if (client.spedEcfObrigatorio) add("ECF")
                        if (client.efdReinfObrigatorio) add("EFD-Reinf")
                        if (client.dctfWebAtivo) add("DCTFWeb")
                    }.joinToString(" • ").ifEmpty { "-" }
                    DossierLine(strings.spedObligationsSummary, obrList)
                }

                // 4. eSocial & Certificado Digital
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.VerifiedUser, strings.clientSectionEsocial)
                    DossierLine(strings.classTribEsocialLabel, client.classTribEsocial.ifBlank { "-" })
                    DossierLine(strings.fpasCodeLabel, "${client.fpasCode.ifBlank { "-" }} • Terc: ${client.codigoTerceiros.ifBlank { "-" }}")
                    DossierLine("RAT / FAP", "${client.ratAliquota}% • FAP ${client.fapFator}")
                    DossierLine(strings.desoneracaoFolhaLabel, if (client.indDesoneracaoFolha) "Sim (CPRB)" else "Não")
                    DossierLine(
                        strings.certificadoTipoLabel,
                        "${client.certificadoTipo} (${client.certificadoValidade.ifBlank { "-" }})"
                    )
                    if (client.notes.isNotBlank()) DossierLine(strings.notesLabel, client.notes)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dossier_edit_client_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.editLabel)
                }
            }
        }
    }
}

@Composable
private fun DossierSectionTitle(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DossierLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.46f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.54f)
        )
    }
}
