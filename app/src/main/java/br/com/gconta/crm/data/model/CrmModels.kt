package br.com.gconta.crm.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole { ADMIN, ACCOUNTANT, AUDITOR, CLIENT }
enum class RequestStatus { PENDING, IN_PROGRESS, AWAITING_DOCS, COMPLETED }
enum class RequestPriority { LOW, MEDIUM, HIGH, URGENT }
enum class RequestCategory { TAX, PAYROLL, ACCOUNTING, CORPORATE, CONSULTING }
enum class TaxRegime { SIMPLES, PRESUMIDO, REAL, MEI }
enum class DeadlineStatus { UPCOMING, URGENT, OVERDUE, FILED }
enum class DocumentCategory { FISCAL, BALANCETE, CONTRATO, FOLHA, COMPROVANTE }
enum class DocumentSource { GOOGLE_DRIVE, LOCAL_ATTACHMENT, SYSTEM_EXPORT }
enum class CommChannel { EMAIL, WHATSAPP, PHONE, PORTAL, SYSTEM_ALERT }
enum class CommDirection { INBOUND, OUTBOUND, INTERNAL }
enum class PaymentMethod { PIX, BOLETO, CREDIT_CARD, TRANSFER }
enum class PaymentGateway { ASAAS, STRIPE, MERCADO_PAGO, PIX_DIRECT, CRM_ONLY }
enum class PaymentStatus { PENDING, PAID, OVERDUE, CANCELLED }
enum class ComplianceStandard { LGPD, GDPR, SECURITY }

inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = UserRole.CLIENT.name,
    val officeId: String = "",
    val active: Boolean = true,
    val fcmToken: String = "",
    val twoFactorEnabled: Boolean = false,
    val totpSecret: String = "",
    val lgpdConsentAccepted: Boolean = true,
    val preferredLanguage: String = "pt",
    val darkMode: String = "system",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OfficeRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val cnpj: String = "",
    val ownerUid: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClientRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyName: String = "",
    val tradeName: String = "",
    val cnpj: String = "",
    val naturezaJuridica: String = "206-2",
    val cnaePrincipal: String = "",
    val inscricaoEstadual: String = "",
    val inscricaoMunicipal: String = "",
    val suframa: String = "",
    val cep: String = "",
    val logradouro: String = "",
    val numero: String = "",
    val complemento: String = "",
    val bairro: String = "",
    val codigoMunicipioIbge: String = "",
    val uf: String = "DF",
    val email: String = "",
    val phone: String = "",
    val taxRegime: String = TaxRegime.SIMPLES.name,
    val indAtivSped: String = "1",
    val codIncTrib: String = "2",
    val perfilSped: String = "A",
    val spedEcdObrigatorio: Boolean = false,
    val spedEcfObrigatorio: Boolean = true,
    val efdReinfObrigatorio: Boolean = true,
    val dctfWebAtivo: Boolean = true,
    val classTribEsocial: String = "01",
    val fpasCode: String = "515",
    val codigoTerceiros: String = "0115",
    val ratAliquota: Double = 1.0,
    val fapFator: Double = 1.0,
    val indDesoneracaoFolha: Boolean = false,
    val certificadoTipo: String = "A1_PFX",
    val certificadoValidade: String = "",
    val accountantOwner: String = "",
    val monthlyFeeBrl: Double = 0.0,
    val active: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepartmentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val code: String = "",
    val description: String = "",
    val managerStaffId: String = "",
    val managerName: String = "",
    val slaHoursDefault: Int = 48,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val roleTitle: String = "",
    val crcNumber: String = "",
    val departmentId: String = "",
    val departmentName: String = "",
    val specialty: String = RequestCategory.TAX.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClientRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val clientCnpj: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = RequestCategory.TAX.name,
    val taxRegime: String = TaxRegime.SIMPLES.name,
    val priority: String = RequestPriority.MEDIUM.name,
    val status: String = RequestStatus.PENDING.name,
    val assignedTo: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val departmentId: String = "",
    val departmentName: String = "",
    val resolutionNotes: String = "",
    val dueDateEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaxDeadline(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val obligationCode: String = "",
    val description: String = "",
    val dueDateEpochMs: Long = 0L,
    val amountBrl: Double = 0.0,
    val status: String = DeadlineStatus.UPCOMING.name,
    val alertSent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SharedDocument(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val title: String = "",
    val category: String = DocumentCategory.FISCAL.name,
    val sourceType: String = DocumentSource.GOOGLE_DRIVE.name,
    val driveFileId: String = "",
    val driveUrl: String = "",
    val mimeType: String = "application/pdf",
    val fileSizeBytes: Long = 0L,
    val sharedWithClient: Boolean = true,
    val driveSyncStatus: String = "PENDING",
    val driveSyncError: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunicationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val departmentId: String = "",
    val departmentName: String = "",
    val channel: String = CommChannel.EMAIL.name,
    val direction: String = CommDirection.OUTBOUND.name,
    val subject: String = "",
    val summary: String = "",
    val requestId: String = "",
    val requestTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val description: String = "",
    val amountBrl: Double = 0.0,
    val method: String = PaymentMethod.PIX.name,
    val gatewayProvider: String = PaymentGateway.ASAAS.name,
    val status: String = PaymentStatus.PENDING.name,
    val externalRef: String = "",
    val invoiceUrl: String = "",
    val pixPayload: String = "",
    val dueDateEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val details: String = "",
    val complianceStandard: String = ComplianceStandard.LGPD.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)
