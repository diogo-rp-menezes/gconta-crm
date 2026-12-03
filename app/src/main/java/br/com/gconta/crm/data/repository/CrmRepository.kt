package br.com.gconta.crm.data.repository

import android.content.Context
import br.com.gconta.crm.R
import br.com.gconta.crm.core.PixPayloadGenerator
import br.com.gconta.crm.data.model.AuditLog
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.CommunicationLog
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.SharedDocument
import br.com.gconta.crm.data.model.StaffMember
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UserProfile
import br.com.gconta.crm.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.workDataOf
import br.com.gconta.crm.data.remote.DriveUploadQueue
import br.com.gconta.crm.data.remote.DriveUploadWorker
import br.com.gconta.crm.data.remote.PendingDriveUpload
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CrmRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val context: Context? = null
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        context = context
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentActorEmail(): String =
        auth.currentUser?.email ?: "unknown@gcontadf.com"

    // --- Real-time Streams (using ServerTimestampBehavior.ESTIMATE) ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(error, OperationType.GET, "users/$userId")
                }
                throw error
            }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                handleFirestoreError(error, OperationType.LIST, "users")
                throw error
            }

    fun observeClients(userId: String): Flow<List<ClientRecord>> =
        db.collection("users").document(userId).collection("clients")
            .snapshots()
            .map { snap ->
                snap.toObjects(ClientRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeDepartments(userId: String): Flow<List<DepartmentRecord>> =
        db.collection("users").document(userId).collection("departments")
            .snapshots()
            .map { snap ->
                snap.toObjects(DepartmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeStaffMembers(userId: String): Flow<List<StaffMember>> =
        db.collection("users").document(userId).collection("staff_members")
            .snapshots()
            .map { snap ->
                snap.toObjects(StaffMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeRequests(userId: String): Flow<List<ClientRequest>> =
        db.collection("users").document(userId).collection("client_requests")
            .snapshots()
            .map { snap ->
                snap.toObjects(ClientRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeDeadlines(userId: String): Flow<List<TaxDeadline>> =
        db.collection("users").document(userId).collection("tax_deadlines")
            .snapshots()
            .map { snap ->
                snap.toObjects(TaxDeadline::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeDocuments(userId: String): Flow<List<SharedDocument>> =
        db.collection("users").document(userId).collection("shared_documents")
            .snapshots()
            .map { snap ->
                snap.toObjects(SharedDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeCommunications(userId: String): Flow<List<CommunicationLog>> =
        db.collection("users").document(userId).collection("communications")
            .snapshots()
            .map { snap ->
                snap.toObjects(CommunicationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observePayments(userId: String): Flow<List<PaymentTransaction>> =
        db.collection("users").document(userId).collection("payments")
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeAuditLogs(userId: String): Flow<List<AuditLog>> =
        db.collection("users").document(userId).collection("audit_logs")
            .snapshots()
            .map { snap ->
                snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    // --- Profile, 2FA, LGPD & RBAC ---

    suspend fun ensureUserProfile(
        preferredLang: String,
        darkMode: String
    ): Result<UserProfile> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}"
        return try {
            val currentUid = requireUserId()
            val user = auth.currentUser!!
            val docRef = db.collection("users").document(currentUid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val firebaseTotpEnabled = user.multiFactor.enrolledFactors.any { it.factorId == "totp" }
                if (snap.contains("totpSecret") || existing?.twoFactorEnabled != firebaseTotpEnabled) {
                    docRef.update(
                        mapOf(
                            "twoFactorEnabled" to firebaseTotpEnabled,
                            "totpSecret" to FieldValue.delete(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                val isBootstrappedAdmin = user.email == "diretoria@gcontadf.com" && user.isEmailVerified
                if (isBootstrappedAdmin) {
                    ensureAdminRegistryEntry(currentUid, user.email.orEmpty(), "system_bootstrap")
                }
                Result.success(existing ?: UserProfile(userId = currentUid, email = user.email.orEmpty()))
            } else {
                val isBootstrappedAdmin = user.email == "diretoria@gcontadf.com" && user.isEmailVerified
                val initialRole = if (isBootstrappedAdmin) UserRole.ADMIN.name else UserRole.CLIENT.name
                val displayName = user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "UsuÃ¡rio"
                val payload = mapOf(
                    "userId" to currentUid,
                    "email" to (user.email ?: "$currentUid@gcontadf.com"),
                    "displayName" to displayName.take(100),
                    "role" to initialRole,
                    "active" to true,
                    "twoFactorEnabled" to false,
                    "lgpdConsentAccepted" to true,
                    "preferredLanguage" to preferredLang,
                    "darkMode" to darkMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                if (isBootstrappedAdmin) {
                    ensureAdminRegistryEntry(currentUid, user.email.orEmpty(), "system_bootstrap")
                }
                appendAuditLogInternal(
                    userId = currentUid,
                    action = "PROFILE_CREATED",
                    targetType = "USER_PROFILE",
                    details = "Account initialized with role $initialRole",
                    standard = "SECURITY"
                )
                val createdSnap = docRef.get().await()
                val created = createdSnap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                Result.success(created ?: UserProfile(userId = currentUid, role = initialRole))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTwoFactor(enabled: Boolean): Result<Unit> {
        var path = "users/unauth"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updates = mapOf(
                "twoFactorEnabled" to enabled,
                "totpSecret" to FieldValue.delete(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).update(updates).await()
            appendAuditLogInternal(
                userId = uid,
                action = if (enabled) "ENABLE_2FA_TOTP" else "DISABLE_2FA_TOTP",
                targetType = "SECURITY_2FA",
                details = if (enabled) "TOTP 2FA activated" else "TOTP 2FA deactivated",
                standard = "SECURITY"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLgpdConsent(accepted: Boolean): Result<Unit> {
        var path = "users/unauth"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.document(path).update(
                mapOf(
                    "lgpdConsentAccepted" to accepted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(
                userId = uid,
                action = if (accepted) "LGPD_CONSENT_GRANTED" else "LGPD_CONSENT_REVOKED",
                targetType = "COMPLIANCE",
                details = "User updated LGPD/GDPR data processing consent to $accepted",
                standard = "LGPD"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncPreferencesToProfile(language: String, darkMode: String): Result<Unit> {
        var path = "users/unauth"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.document(path).update(
                mapOf(
                    "preferredLanguage" to language,
                    "darkMode" to darkMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFcmToken(token: String): Result<Unit> {
        if (token.isBlank()) return Result.success(Unit)
        var path = "users/unauth"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            path = "users/$uid"
            db.document(path).update(
                mapOf(
                    "fcmToken" to token,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserRoleAsAdmin(
        targetUserId: String,
        targetEmail: String,
        newRole: String,
        active: Boolean
    ): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            val actorUid = requireUserId()
            require(targetUserId.isNotBlank())
            require(newRole in UserRole.entries.map { it.name })
            require(!(targetUserId == actorUid && (newRole != UserRole.ADMIN.name || !active))) {
                "An administrator cannot demote or suspend their own account."
            }
            db.document(path).update(
                mapOf(
                    "role" to newRole,
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val adminDocRef = db.collection("admins").document(targetUserId)
            if (newRole == UserRole.ADMIN.name && active) {
                ensureAdminRegistryEntry(targetUserId, targetEmail, currentActorEmail())
            } else if (targetUserId != actorUid) {
                val adminSnap = adminDocRef.get().await()
                if (adminSnap.exists()) {
                    adminDocRef.delete().await()
                }
            }

            appendAuditLogInternal(
                userId = actorUid,
                action = "ADMIN_RBAC_UPDATE",
                targetType = "USER_ROLE",
                details = "Updated user $targetUserId role=$newRole active=$active",
                standard = "SECURITY"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun ensureAdminRegistryEntry(uid: String, email: String, grantedBy: String) {
        val adminRef = db.collection("admins").document(uid)
        if (!adminRef.get().await().exists()) {
            adminRef.set(
                mapOf(
                    "userId" to uid,
                    "email" to email.ifBlank { "$uid@gcontadf.com" }.take(150),
                    "grantedBy" to grantedBy.ifBlank { "system_admin" }.take(150),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Clients Full CRUD (/users/{uid}/clients) ---

    suspend fun addClient(client: ClientRecord): Result<Unit> {
        var path = "users/unauth/clients"
        return try {
            val uid = requireUserId()
            val cleanCompany = client.companyName.trim()
            require(cleanCompany.length in 2..120) { "RazÃ£o Social must be 2..120 chars" }
            val docRef = db.collection("users").document(uid).collection("clients").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "companyName" to cleanCompany,
                "tradeName" to client.tradeName.trim().take(120),
                "cnpj" to client.cnpj.trim().take(20),
                "naturezaJuridica" to client.naturezaJuridica.trim().take(15),
                "cnaePrincipal" to client.cnaePrincipal.trim().take(15),
                "inscricaoEstadual" to client.inscricaoEstadual.trim().take(30),
                "inscricaoMunicipal" to client.inscricaoMunicipal.trim().take(30),
                "suframa" to client.suframa.trim().take(25),
                "cep" to client.cep.trim().take(12),
                "logradouro" to client.logradouro.trim().take(150),
                "numero" to client.numero.trim().take(20),
                "complemento" to client.complemento.trim().take(60),
                "bairro" to client.bairro.trim().take(80),
                "codigoMunicipioIbge" to client.codigoMunicipioIbge.trim().take(10),
                "uf" to client.uf.trim().uppercase().take(2),
                "email" to client.email.trim().take(150),
                "phone" to client.phone.trim().take(40),
                "taxRegime" to client.taxRegime,
                "indAtivSped" to client.indAtivSped.take(1).ifBlank { "1" },
                "codIncTrib" to client.codIncTrib.take(1).ifBlank { "2" },
                "perfilSped" to client.perfilSped.take(1).ifBlank { "A" },
                "spedEcdObrigatorio" to client.spedEcdObrigatorio,
                "spedEcfObrigatorio" to client.spedEcfObrigatorio,
                "efdReinfObrigatorio" to client.efdReinfObrigatorio,
                "dctfWebAtivo" to client.dctfWebAtivo,
                "classTribEsocial" to client.classTribEsocial.trim().take(10),
                "fpasCode" to client.fpasCode.trim().take(10),
                "codigoTerceiros" to client.codigoTerceiros.trim().take(10),
                "ratAliquota" to client.ratAliquota.coerceIn(0.0, 10.0),
                "fapFator" to client.fapFator.coerceIn(0.5, 2.0),
                "indDesoneracaoFolha" to client.indDesoneracaoFolha,
                "certificadoTipo" to client.certificadoTipo.ifBlank { "A1_PFX" },
                "certificadoValidade" to client.certificadoValidade.trim().take(20),
                "accountantOwner" to client.accountantOwner.trim().take(100),
                "monthlyFeeBrl" to client.monthlyFeeBrl.coerceAtLeast(0.0),
                "active" to client.active,
                "notes" to client.notes.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_CLIENT", "CLIENT_RECORD", "$cleanCompany (${client.cnpj})", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateClient(client: ClientRecord): Result<Unit> {
        var path = "users/unauth/clients/${client.id}"
        return try {
            val uid = requireUserId()
            require(client.id.isNotBlank()) { "Client ID required for update" }
            val cleanCompany = client.companyName.trim()
            require(cleanCompany.length in 2..120) { "RazÃ£o Social must be 2..120 chars" }
            path = "users/$uid/clients/${client.id}"
            db.document(path).update(
                mapOf(
                    "companyName" to cleanCompany,
                    "tradeName" to client.tradeName.trim().take(120),
                    "cnpj" to client.cnpj.trim().take(20),
                    "naturezaJuridica" to client.naturezaJuridica.trim().take(15),
                    "cnaePrincipal" to client.cnaePrincipal.trim().take(15),
                    "inscricaoEstadual" to client.inscricaoEstadual.trim().take(30),
                    "inscricaoMunicipal" to client.inscricaoMunicipal.trim().take(30),
                    "suframa" to client.suframa.trim().take(25),
                    "cep" to client.cep.trim().take(12),
                    "logradouro" to client.logradouro.trim().take(150),
                    "numero" to client.numero.trim().take(20),
                    "complemento" to client.complemento.trim().take(60),
                    "bairro" to client.bairro.trim().take(80),
                    "codigoMunicipioIbge" to client.codigoMunicipioIbge.trim().take(10),
                    "uf" to client.uf.trim().uppercase().take(2),
                    "email" to client.email.trim().take(150),
                    "phone" to client.phone.trim().take(40),
                    "taxRegime" to client.taxRegime,
                    "indAtivSped" to client.indAtivSped.take(1).ifBlank { "1" },
                    "codIncTrib" to client.codIncTrib.take(1).ifBlank { "2" },
                    "perfilSped" to client.perfilSped.take(1).ifBlank { "A" },
                    "spedEcdObrigatorio" to client.spedEcdObrigatorio,
                    "spedEcfObrigatorio" to client.spedEcfObrigatorio,
                    "efdReinfObrigatorio" to client.efdReinfObrigatorio,
                    "dctfWebAtivo" to client.dctfWebAtivo,
                    "classTribEsocial" to client.classTribEsocial.trim().take(10),
                    "fpasCode" to client.fpasCode.trim().take(10),
                    "codigoTerceiros" to client.codigoTerceiros.trim().take(10),
                    "ratAliquota" to client.ratAliquota.coerceIn(0.0, 10.0),
                    "fapFator" to client.fapFator.coerceIn(0.5, 2.0),
                    "indDesoneracaoFolha" to client.indDesoneracaoFolha,
                    "certificadoTipo" to client.certificadoTipo.ifBlank { "A1_PFX" },
                    "certificadoValidade" to client.certificadoValidade.trim().take(20),
                    "accountantOwner" to client.accountantOwner.trim().take(100),
                    "monthlyFeeBrl" to client.monthlyFeeBrl.coerceAtLeast(0.0),
                    "active" to client.active,
                    "notes" to client.notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "UPDATE_CLIENT", "CLIENT_RECORD", "$cleanCompany (${client.id})", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteClient(clientId: String): Result<Unit> {
        var path = "users/unauth/clients/$clientId"
        return try {
            val uid = requireUserId()
            require(clientId.isNotBlank())
            path = "users/$uid/clients/$clientId"
            db.document(path).delete().await()
            appendAuditLogInternal(uid, "DELETE_CLIENT", "CLIENT_RECORD", "Deleted client $clientId", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Departments Full CRUD (/users/{uid}/departments) ---

    suspend fun addDepartment(dept: DepartmentRecord): Result<String> {
        var path = "users/unauth/departments"
        return try {
            val uid = requireUserId()
            val cleanName = dept.name.trim()
            val cleanCode = dept.code.trim().uppercase()
            require(cleanName.length in 2..80) { "Department name must be 2..80 chars" }
            require(cleanCode.length in 1..16) { "Department code must be 1..16 chars" }
            val docRef = db.collection("users").document(uid).collection("departments").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "code" to cleanCode,
                "description" to dept.description.trim().take(300),
                "managerStaffId" to dept.managerStaffId.trim().take(128),
                "managerName" to dept.managerName.trim().take(100),
                "slaHoursDefault" to dept.slaHoursDefault.coerceIn(1, 720),
                "active" to dept.active,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_DEPARTMENT", "DEPARTMENT", "$cleanCode - $cleanName", "LGPD")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDepartment(dept: DepartmentRecord): Result<Unit> {
        var path = "users/unauth/departments/${dept.id}"
        return try {
            val uid = requireUserId()
            require(dept.id.isNotBlank())
            val cleanName = dept.name.trim()
            val cleanCode = dept.code.trim().uppercase()
            require(cleanName.length in 2..80)
            require(cleanCode.length in 1..16)
            path = "users/$uid/departments/${dept.id}"
            db.document(path).update(
                mapOf(
                    "name" to cleanName,
                    "code" to cleanCode,
                    "description" to dept.description.trim().take(300),
                    "managerStaffId" to dept.managerStaffId.trim().take(128),
                    "managerName" to dept.managerName.trim().take(100),
                    "slaHoursDefault" to dept.slaHoursDefault.coerceIn(1, 720),
                    "active" to dept.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "UPDATE_DEPARTMENT", "DEPARTMENT", "$cleanCode - $cleanName (${dept.id})", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDepartment(deptId: String): Result<Unit> =
        deleteScopedDoc("departments", deptId, "DELETE_DEPARTMENT", "DEPARTMENT")

    // --- Office Staff Full CRUD (/users/{uid}/staff_members) ---

    suspend fun addStaffMember(staff: StaffMember): Result<String> {
        var path = "users/unauth/staff_members"
        return try {
            val uid = requireUserId()
            val cleanName = staff.fullName.trim()
            val cleanRole = staff.roleTitle.trim()
            require(cleanName.length in 2..100) { "Staff full name must be 2..100 chars" }
            require(cleanRole.length in 2..80) { "Role title must be 2..80 chars" }
            val docRef = db.collection("users").document(uid).collection("staff_members").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "fullName" to cleanName,
                "email" to staff.email.trim().take(150),
                "phone" to staff.phone.trim().take(40),
                "roleTitle" to cleanRole,
                "crcNumber" to staff.crcNumber.trim().take(30),
                "departmentId" to staff.departmentId.trim().take(128),
                "departmentName" to staff.departmentName.trim().take(80),
                "specialty" to staff.specialty,
                "active" to staff.active,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_STAFF", "STAFF_MEMBER", "$cleanName ($cleanRole)", "LGPD")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStaffMember(staff: StaffMember): Result<Unit> {
        var path = "users/unauth/staff_members/${staff.id}"
        return try {
            val uid = requireUserId()
            require(staff.id.isNotBlank())
            val cleanName = staff.fullName.trim()
            val cleanRole = staff.roleTitle.trim()
            require(cleanName.length in 2..100)
            require(cleanRole.length in 2..80)
            path = "users/$uid/staff_members/${staff.id}"
            db.document(path).update(
                mapOf(
                    "fullName" to cleanName,
                    "email" to staff.email.trim().take(150),
                    "phone" to staff.phone.trim().take(40),
                    "roleTitle" to cleanRole,
                    "crcNumber" to staff.crcNumber.trim().take(30),
                    "departmentId" to staff.departmentId.trim().take(128),
                    "departmentName" to staff.departmentName.trim().take(80),
                    "specialty" to staff.specialty,
                    "active" to staff.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "UPDATE_STAFF", "STAFF_MEMBER", "$cleanName (${staff.id})", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStaffMember(staffId: String): Result<Unit> =
        deleteScopedDoc("staff_members", staffId, "DELETE_STAFF", "STAFF_MEMBER")

    // --- Client Requests Full CRUD (/users/{uid}/client_requests) ---

    suspend fun addClientRequest(request: ClientRequest): Result<String> {
        var path = "users/unauth/client_requests"
        return try {
            val uid = requireUserId()
            val cleanClient = request.clientName.trim()
            val cleanTitle = request.title.trim()
            require(cleanClient.length in 2..100) { "Client name must be 2..100 chars" }
            require(cleanTitle.length in 2..120) { "Title must be 2..120 chars" }
            val resolvedStaffName = request.staffName.trim().ifBlank { request.assignedTo.trim() }.take(100)

            val docRef = db.collection("users").document(uid).collection("client_requests").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "clientId" to request.clientId.trim().take(128),
                "clientName" to cleanClient,
                "clientCnpj" to request.clientCnpj.trim().take(20),
                "title" to cleanTitle,
                "description" to request.description.trim().take(1000),
                "category" to request.category,
                "taxRegime" to request.taxRegime,
                "priority" to request.priority,
                "status" to request.status,
                "assignedTo" to resolvedStaffName,
                "staffId" to request.staffId.trim().take(128),
                "staffName" to resolvedStaffName,
                "departmentId" to request.departmentId.trim().take(128),
                "departmentName" to request.departmentName.trim().take(80),
                "resolutionNotes" to request.resolutionNotes.trim().take(1000),
                "dueDateEpochMs" to request.dueDateEpochMs.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_REQUEST", "CLIENT_REQUEST", "$cleanClient: $cleanTitle ($resolvedStaffName)", "LGPD")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateClientRequest(request: ClientRequest): Result<Unit> {
        var path = "users/unauth/client_requests/${request.id}"
        return try {
            val uid = requireUserId()
            require(request.id.isNotBlank())
            val cleanClient = request.clientName.trim()
            val cleanTitle = request.title.trim()
            require(cleanClient.length in 2..100)
            require(cleanTitle.length in 2..120)
            val resolvedStaffName = request.staffName.trim().ifBlank { request.assignedTo.trim() }.take(100)
            path = "users/$uid/client_requests/${request.id}"
            db.document(path).update(
                mapOf(
                    "clientId" to request.clientId.trim().take(128),
                    "clientName" to cleanClient,
                    "clientCnpj" to request.clientCnpj.trim().take(20),
                    "title" to cleanTitle,
                    "description" to request.description.trim().take(1000),
                    "category" to request.category,
                    "taxRegime" to request.taxRegime,
                    "priority" to request.priority,
                    "status" to request.status,
                    "assignedTo" to resolvedStaffName,
                    "staffId" to request.staffId.trim().take(128),
                    "staffName" to resolvedStaffName,
                    "departmentId" to request.departmentId.trim().take(128),
                    "departmentName" to request.departmentName.trim().take(80),
                    "resolutionNotes" to request.resolutionNotes.trim().take(1000),
                    "dueDateEpochMs" to request.dueDateEpochMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "UPDATE_REQUEST", "CLIENT_REQUEST", "$cleanTitle (${request.status})", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRequestStatus(requestId: String, newStatus: String): Result<Unit> {
        var path = "users/unauth/client_requests/$requestId"
        return try {
            val uid = requireUserId()
            require(requestId.isNotBlank())
            path = "users/$uid/client_requests/$requestId"
            db.document(path).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "UPDATE_REQUEST_STATUS", "CLIENT_REQUEST", "$requestId -> $newStatus", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Tax Deadlines ---

    suspend fun addTaxDeadline(deadline: TaxDeadline): Result<Unit> {
        var path = "users/unauth/tax_deadlines"
        return try {
            val uid = requireUserId()
            val cleanClient = deadline.clientName.trim()
            val cleanCode = deadline.obligationCode.trim()
            require(cleanClient.length in 2..100) { "Client name must be 2..100 chars" }
            require(cleanCode.length in 2..30) { "Obligation code must be 2..30 chars" }

            val docRef = db.collection("users").document(uid).collection("tax_deadlines").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "clientName" to cleanClient,
                "obligationCode" to cleanCode,
                "description" to deadline.description.trim().take(500),
                "dueDateEpochMs" to deadline.dueDateEpochMs.coerceAtLeast(1L),
                "amountBrl" to deadline.amountBrl.coerceAtLeast(0.0),
                "status" to deadline.status,
                "alertSent" to deadline.alertSent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_DEADLINE", "TAX_DEADLINE", "$cleanCode for $cleanClient", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeadlineStatus(deadlineId: String, status: String, alertSent: Boolean): Result<Unit> {
        var path = "users/unauth/tax_deadlines/$deadlineId"
        return try {
            val uid = requireUserId()
            require(deadlineId.isNotBlank())
            path = "users/$uid/tax_deadlines/$deadlineId"
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "alertSent" to alertSent,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Shared Documents & Google Drive ---

    suspend fun addSharedDocument(doc: SharedDocument): Result<Unit> {
        var path = "users/unauth/shared_documents"
        return try {
            val uid = requireUserId()
            val cleanClient = doc.clientName.trim()
            val cleanTitle = doc.title.trim()
            require(cleanClient.length in 2..100) { "Client name must be 2..100 chars" }
            require(cleanTitle.length in 2..120) { "Title must be 2..120 chars" }

            val docRef = db.collection("users").document(uid).collection("shared_documents").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "clientName" to cleanClient,
                "title" to cleanTitle,
                "category" to doc.category,
                "sourceType" to doc.sourceType,
                "driveFileId" to doc.driveFileId.trim().take(200),
                "driveUrl" to doc.driveUrl.trim().take(500),
                "mimeType" to doc.mimeType.trim().take(100),
                "fileSizeBytes" to doc.fileSizeBytes.coerceAtLeast(0L),
                "sharedWithClient" to doc.sharedWithClient,
                "driveSyncStatus" to doc.driveSyncStatus.trim().uppercase().ifBlank { "PENDING" },
                "driveSyncError" to doc.driveSyncError.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "SHARE_DOCUMENT", "SHARED_DOCUMENT", "$cleanTitle (${doc.sourceType})", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleDocumentSharing(docId: String, sharedWithClient: Boolean): Result<Unit> {
        var path = "users/unauth/shared_documents/$docId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/shared_documents/$docId"
            db.document(path).update(
                mapOf(
                    "sharedWithClient" to sharedWithClient,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "TOGGLE_DOC_SHARE", "SHARED_DOCUMENT", "$docId shared=$sharedWithClient", "GDPR")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteClientRequest(requestId: String): Result<Unit> =
        deleteScopedDoc("client_requests", requestId, "DELETE_REQUEST", "CLIENT_REQUEST")

    suspend fun deleteTaxDeadline(deadlineId: String): Result<Unit> =
        deleteScopedDoc("tax_deadlines", deadlineId, "DELETE_DEADLINE", "TAX_DEADLINE")

    suspend fun deleteSharedDocument(docId: String): Result<Unit> =
        deleteScopedDoc("shared_documents", docId, "DELETE_DOCUMENT", "SHARED_DOCUMENT")

    private suspend fun deleteScopedDoc(
        collection: String,
        docId: String,
        action: String,
        targetType: String
    ): Result<Unit> {
        var path = "users/unauth/$collection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            path = "users/$uid/$collection/$docId"
            db.document(path).delete().await()
            appendAuditLogInternal(uid, action, targetType, "Deleted $docId", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Communication Logs Full CRUD (/users/{uid}/communications) ---

    suspend fun addCommunicationLog(log: CommunicationLog): Result<Unit> {
        var path = "users/unauth/communications"
        return try {
            val uid = requireUserId()
            val cleanClient = log.clientName.trim()
            val cleanSubject = log.subject.trim()
            val cleanSummary = log.summary.trim()
            require(cleanClient.length in 2..100)
            require(cleanSubject.length in 2..150)
            require(cleanSummary.length in 2..1500)

            val docRef = db.collection("users").document(uid).collection("communications").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "clientId" to log.clientId.trim().take(128),
                "clientName" to cleanClient,
                "staffId" to log.staffId.trim().take(128),
                "staffName" to log.staffName.trim().take(100),
                "departmentId" to log.departmentId.trim().take(128),
                "departmentName" to log.departmentName.trim().take(80),
                "channel" to log.channel,
                "direction" to log.direction,
                "subject" to cleanSubject,
                "summary" to cleanSummary,
                "requestId" to log.requestId.trim().take(128),
                "requestTitle" to log.requestTitle.trim().take(150),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_COMMUNICATION", "COMMUNICATION", "${log.staffName} <-> $cleanClient: $cleanSubject", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCommunicationLog(log: CommunicationLog): Result<Unit> {
        var path = "users/unauth/communications/${log.id}"
        return try {
            val uid = requireUserId()
            require(log.id.isNotBlank())
            val cleanClient = log.clientName.trim()
            val cleanSubject = log.subject.trim()
            val cleanSummary = log.summary.trim()
            require(cleanClient.length in 2..100)
            require(cleanSubject.length in 2..150)
            require(cleanSummary.length in 2..1500)
            path = "users/$uid/communications/${log.id}"
            db.document(path).update(
                mapOf(
                    "clientId" to log.clientId.trim().take(128),
                    "clientName" to cleanClient,
                    "staffId" to log.staffId.trim().take(128),
                    "staffName" to log.staffName.trim().take(100),
                    "departmentId" to log.departmentId.trim().take(128),
                    "departmentName" to log.departmentName.trim().take(80),
                    "channel" to log.channel,
                    "direction" to log.direction,
                    "subject" to cleanSubject,
                    "summary" to cleanSummary,
                    "requestId" to log.requestId.trim().take(128),
                    "requestTitle" to log.requestTitle.trim().take(150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "UPDATE_COMMUNICATION", "COMMUNICATION", "$cleanClient: $cleanSubject", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunicationLog(commId: String): Result<Unit> =
        deleteScopedDoc("communications", commId, "DELETE_COMMUNICATION", "COMMUNICATION")

    // --- Payments ---

    suspend fun addPaymentTransaction(payment: PaymentTransaction): Result<Unit> {
        var path = "users/unauth/payments"
        return try {
            val uid = requireUserId()
            val cleanClient = payment.clientName.trim()
            val cleanDesc = payment.description.trim()
            require(cleanClient.length in 2..100)
            require(cleanDesc.length in 2..200)
            require(payment.amountBrl > 0.0)

            val docRef = db.collection("users").document(uid).collection("payments").document()
            path = docRef.path
            val pixPayload = if (payment.pixPayload.isBlank()) {
                PixPayloadGenerator.generatePixBrCode(
                    amountBrl = payment.amountBrl,
                    txId = docRef.id.take(12)
                )
            } else {
                payment.pixPayload.take(500)
            }

            val payload = mapOf(
                "userId" to uid,
                "clientId" to payment.clientId.take(128),
                "clientName" to cleanClient,
                "description" to cleanDesc,
                "amountBrl" to payment.amountBrl,
                "method" to payment.method,
                "gatewayProvider" to payment.gatewayProvider,
                "status" to payment.status,
                "externalRef" to payment.externalRef.ifBlank { "GCONTA-${docRef.id.take(8)}" }.take(150),
                "invoiceUrl" to payment.invoiceUrl.take(500),
                "pixPayload" to pixPayload,
                "dueDateEpochMs" to payment.dueDateEpochMs.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            appendAuditLogInternal(uid, "CREATE_PAYMENT", "PAYMENT", "$cleanClient R$${payment.amountBrl}", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markPaymentPaid(paymentId: String): Result<Unit> {
        var path = "users/unauth/payments/$paymentId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/payments/$paymentId"
            db.document(path).update(
                mapOf(
                    "status" to "PAID",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLogInternal(uid, "PAYMENT_CONFIRMED", "PAYMENT", "Marked $paymentId PAID", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logAuditEvent(
        action: String,
        targetType: String,
        details: String,
        standard: String = "LGPD"
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            appendAuditLogInternal(uid, action, targetType, details, standard)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/audit_logs")
            Result.failure(e)
        }
    }

    private suspend fun appendAuditLogInternal(
        userId: String,
        action: String,
        targetType: String,
        details: String,
        standard: String
    ) {
        val docRef = db.collection("users").document(userId).collection("audit_logs").document()
        docRef.set(
            mapOf(
                "userId" to userId,
                "actorEmail" to currentActorEmail().take(150),
                "action" to action.take(80),
                "targetType" to targetType.take(60),
                "details" to details.take(500),
                "complianceStandard" to standard,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    /**
     * Explicit user-triggered action to populate starter accounting templates for immediate testing.
     */
    suspend fun loadStarterAccountingTemplates(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L

            addClient(
                ClientRecord(
                    companyName = "Tech Brasil SoluÃ§Ãµes Ltda",
                    tradeName = "Tech Brasil",
                    cnpj = "12.345.678/0001-90",
                    naturezaJuridica = "206-2",
                    cnaePrincipal = "6201-5/01",
                    inscricaoEstadual = "0745512300199",
                    inscricaoMunicipal = "11223344",
                    cep = "70070-120",
                    logradouro = "SBS Quadra 2 Bloco E",
                    numero = "120",
                    bairro = "Asa Sul",
                    codigoMunicipioIbge = "5300108",
                    uf = "DF",
                    email = "financeiro@techbrasil.com.br",
                    phone = "(61) 99811-2020",
                    taxRegime = "SIMPLES",
                    indAtivSped = "1",
                    codIncTrib = "2",
                    perfilSped = "A",
                    spedEcdObrigatorio = false,
                    spedEcfObrigatorio = true,
                    efdReinfObrigatorio = true,
                    dctfWebAtivo = true,
                    classTribEsocial = "01",
                    fpasCode = "515",
                    codigoTerceiros = "0115",
                    ratAliquota = 1.0,
                    fapFator = 1.0,
                    certificadoTipo = "A1_PFX",
                    certificadoValidade = "15/11/2027",
                    accountantOwner = "Ana Carolina (CRC-DF)",
                    monthlyFeeBrl = 2950.0,
                    active = true,
                    notes = "Faturamento mensal de serviÃ§os TI no DF. EFD-Reinf e DCTFWeb ativos."
                )
            )
            addClient(
                ClientRecord(
                    companyName = "Grupo Horizonte Engenharia Ltda",
                    tradeName = "Horizonte Engenharia",
                    cnpj = "44.987.321/0001-12",
                    naturezaJuridica = "206-2",
                    cnaePrincipal = "4120-4/00",
                    inscricaoEstadual = "0788822100110",
                    inscricaoMunicipal = "55443322",
                    cep = "70390-025",
                    logradouro = "SHCS Quadra 703",
                    numero = "45",
                    bairro = "Asa Sul",
                    codigoMunicipioIbge = "5300108",
                    uf = "DF",
                    email = "fiscal@grupohorizonte.com.br",
                    phone = "(61) 99240-4410",
                    taxRegime = "PRESUMIDO",
                    indAtivSped = "1",
                    codIncTrib = "2",
                    perfilSped = "B",
                    spedEcdObrigatorio = true,
                    spedEcfObrigatorio = true,
                    efdReinfObrigatorio = true,
                    dctfWebAtivo = true,
                    classTribEsocial = "99",
                    fpasCode = "507",
                    codigoTerceiros = "0115",
                    ratAliquota = 3.0,
                    fapFator = 1.15,
                    indDesoneracaoFolha = true,
                    certificadoTipo = "A3_TOKEN",
                    certificadoValidade = "20/08/2027",
                    accountantOwner = "Marcos VinÃ­cius",
                    monthlyFeeBrl = 4800.0,
                    active = true,
                    notes = "Obras pÃºblicas, CPRB desoneraÃ§Ã£o folha, retenÃ§Ãµes INSS e EFD-Reinf."
                )
            )
            addClient(
                ClientRecord(
                    companyName = "VÃ©rtice LogÃ­stica S.A.",
                    tradeName = "VÃ©rtice LogÃ­stica",
                    cnpj = "33.112.445/0001-05",
                    naturezaJuridica = "205-4",
                    cnaePrincipal = "4930-2/02",
                    inscricaoEstadual = "110022334455",
                    inscricaoMunicipal = "99887766",
                    cep = "01310-100",
                    logradouro = "Av. Paulista",
                    numero = "1578",
                    bairro = "Bela Vista",
                    codigoMunicipioIbge = "3550308",
                    uf = "SP",
                    email = "controladoria@verticelog.com.br",
                    phone = "(11) 98400-7788",
                    taxRegime = "REAL",
                    indAtivSped = "1",
                    codIncTrib = "1",
                    perfilSped = "A",
                    spedEcdObrigatorio = true,
                    spedEcfObrigatorio = true,
                    efdReinfObrigatorio = true,
                    dctfWebAtivo = true,
                    classTribEsocial = "99",
                    fpasCode = "736",
                    codigoTerceiros = "0115",
                    ratAliquota = 3.0,
                    fapFator = 1.25,
                    certificadoTipo = "PROCURACAO_ECAC",
                    certificadoValidade = "10/05/2028",
                    accountantOwner = "Diretoria ContÃ¡bil",
                    monthlyFeeBrl = 6400.0,
                    active = true,
                    notes = "Lucro Real trimestral com SPED ECD/ECF, EFD-ContribuiÃ§Ãµes NÃ£o-Cumulativo."
                )
            )

            val fiscalDeptId = addDepartment(
                DepartmentRecord(
                    name = "Fiscal & TributÃ¡rio",
                    code = "FIS",
                    description = "ApuraÃ§Ã£o DAS, DCTFWeb, EFD-Reinf, SPED Fiscal e obrigaÃ§Ãµes acessÃ³rias.",
                    managerName = "Ana Carolina (CRC-DF)",
                    slaHoursDefault = 24,
                    active = true
                )
            ).getOrDefault("")
            val dpDeptId = addDepartment(
                DepartmentRecord(
                    name = "Departamento Pessoal & eSocial",
                    code = "DP",
                    description = "Folha de pagamento, eventos periÃ³dicos eSocial, FGTS Digital e SST.",
                    managerName = "Marcos VinÃ­cius Rocha",
                    slaHoursDefault = 48,
                    active = true
                )
            ).getOrDefault("")
            val contabDeptId = addDepartment(
                DepartmentRecord(
                    name = "Contabilidade & SPED ECD",
                    code = "CTB",
                    description = "Balancetes, DRE, conciliaÃ§Ã£o bancÃ¡ria, SPED ECD e ECF.",
                    managerName = "Camila Teixeira Lima",
                    slaHoursDefault = 72,
                    active = true
                )
            ).getOrDefault("")

            val anaStaffId = addStaffMember(
                StaffMember(
                    fullName = "Ana Carolina Mendes",
                    email = "ana.fiscal@gcontadf.com",
                    phone = "(61) 99912-3401",
                    roleTitle = "Coordenadora Fiscal",
                    crcNumber = "CRC-DF 018492/O",
                    departmentId = fiscalDeptId,
                    departmentName = "Fiscal & TributÃ¡rio",
                    specialty = "TAX",
                    active = true
                )
            ).getOrDefault("")
            val marcosStaffId = addStaffMember(
                StaffMember(
                    fullName = "Marcos VinÃ­cius Rocha",
                    email = "marcos.dp@gcontadf.com",
                    phone = "(61) 99923-8810",
                    roleTitle = "Especialista eSocial & DP",
                    crcNumber = "CRC-DF 021905/O",
                    departmentId = dpDeptId,
                    departmentName = "Departamento Pessoal & eSocial",
                    specialty = "PAYROLL",
                    active = true
                )
            ).getOrDefault("")
            val camilaStaffId = addStaffMember(
                StaffMember(
                    fullName = "Camila Teixeira Lima",
                    email = "camila.contabil@gcontadf.com",
                    phone = "(61) 99855-7120",
                    roleTitle = "Contadora SÃªnior",
                    crcNumber = "CRC-DF 019733/O",
                    departmentId = contabDeptId,
                    departmentName = "Contabilidade & SPED ECD",
                    specialty = "ACCOUNTING",
                    active = true
                )
            ).getOrDefault("")

            val req1Id = addClientRequest(
                ClientRequest(
                    clientName = "Tech Brasil SoluÃ§Ãµes Ltda",
                    clientCnpj = "12.345.678/0001-90",
                    title = "ApuraÃ§Ã£o DAS & RetenÃ§Ãµes ISS",
                    description = "ConferÃªncia de notas fiscais de serviÃ§o emitidas no DF e apuraÃ§Ã£o Simples Nacional.",
                    category = "TAX",
                    taxRegime = "SIMPLES",
                    priority = "URGENT",
                    status = "IN_PROGRESS",
                    assignedTo = "Ana Carolina Mendes",
                    staffId = anaStaffId,
                    staffName = "Ana Carolina Mendes",
                    departmentId = fiscalDeptId,
                    departmentName = "Fiscal & TributÃ¡rio",
                    resolutionNotes = "XMLs importados; aguardando validaÃ§Ã£o final de alÃ­quota ISS.",
                    dueDateEpochMs = now + 2 * dayMs
                )
            ).getOrDefault("")
            addClientRequest(
                ClientRequest(
                    clientName = "Grupo Horizonte Engenharia Ltda",
                    clientCnpj = "44.987.321/0001-12",
                    title = "Fechamento Folha & eSocial",
                    description = "Processamento de admissÃµes, fÃ©rias e envio de eventos periÃ³dicos ao eSocial.",
                    category = "PAYROLL",
                    taxRegime = "PRESUMIDO",
                    priority = "HIGH",
                    status = "AWAITING_DOCS",
                    assignedTo = "Marcos VinÃ­cius Rocha",
                    staffId = marcosStaffId,
                    staffName = "Marcos VinÃ­cius Rocha",
                    departmentId = dpDeptId,
                    departmentName = "Departamento Pessoal & eSocial",
                    resolutionNotes = "Solicitado atestado admissional e folha de ponto ao cliente.",
                    dueDateEpochMs = now + 5 * dayMs
                )
            )
            addClientRequest(
                ClientRequest(
                    clientName = "VÃ©rtice LogÃ­stica S.A.",
                    clientCnpj = "33.112.445/0001-05",
                    title = "DRE & Balancete Trimestral",
                    description = "ConciliaÃ§Ã£o bancÃ¡ria e entrega de demonstraÃ§Ãµes contÃ¡beis para auditoria.",
                    category = "ACCOUNTING",
                    taxRegime = "REAL",
                    priority = "MEDIUM",
                    status = "COMPLETED",
                    assignedTo = "Camila Teixeira Lima",
                    staffId = camilaStaffId,
                    staffName = "Camila Teixeira Lima",
                    departmentId = contabDeptId,
                    departmentName = "Contabilidade & SPED ECD",
                    resolutionNotes = "Balancete encerrado e protocolado na pasta fiscal do cliente.",
                    dueDateEpochMs = now - dayMs
                )
            )

            addTaxDeadline(
                TaxDeadline(
                    clientName = "Tech Brasil SoluÃ§Ãµes Ltda",
                    obligationCode = "DAS",
                    description = "Simples Nacional - CompetÃªncia Atual",
                    dueDateEpochMs = now + dayMs,
                    amountBrl = 4850.90,
                    status = "URGENT",
                    alertSent = false
                )
            )
            addTaxDeadline(
                TaxDeadline(
                    clientName = "Grupo Horizonte Engenharia",
                    obligationCode = "DCTF",
                    description = "DeclaraÃ§Ã£o de DÃ©bitos e CrÃ©ditos TributÃ¡rios Federais",
                    dueDateEpochMs = now - dayMs,
                    amountBrl = 12340.00,
                    status = "OVERDUE",
                    alertSent = true
                )
            )
            addTaxDeadline(
                TaxDeadline(
                    clientName = "VÃ©rtice LogÃ­stica S.A.",
                    obligationCode = "SPED-ECD",
                    description = "EscrituraÃ§Ã£o ContÃ¡bil Digital",
                    dueDateEpochMs = now + 10 * dayMs,
                    amountBrl = 0.0,
                    status = "UPCOMING",
                    alertSent = false
                )
            )

            addSharedDocument(
                SharedDocument(
                    clientName = "Tech Brasil SoluÃ§Ãµes Ltda",
                    title = "Guia DAS Novembro 2026.pdf",
                    category = "FISCAL",
                    sourceType = "GOOGLE_DRIVE",
                    driveFileId = "1gcontaDas2026Pdf",
                    driveUrl = "https://drive.google.com/drive/my-drive",
                    mimeType = "application/pdf",
                    fileSizeBytes = 342_120L,
                    sharedWithClient = true
                )
            )
            addCommunicationLog(
                CommunicationLog(
                    clientName = "Tech Brasil SoluÃ§Ãµes Ltda",
                    staffId = anaStaffId,
                    staffName = "Ana Carolina Mendes",
                    departmentId = fiscalDeptId,
                    departmentName = "Fiscal & TributÃ¡rio",
                    channel = "WHATSAPP",
                    direction = "OUTBOUND",
                    subject = "Alerta de Prazo DAS - 24h",
                    summary = "Ana Carolina enviou guia DAS com cÃ³digo de barras e link do Google Drive para o sÃ³cio.",
                    requestId = req1Id,
                    requestTitle = "ApuraÃ§Ã£o DAS & RetenÃ§Ãµes ISS"
                )
            )
            addCommunicationLog(
                CommunicationLog(
                    clientName = "Grupo Horizonte Engenharia Ltda",
                    staffId = marcosStaffId,
                    staffName = "Marcos VinÃ­cius Rocha",
                    departmentId = dpDeptId,
                    departmentName = "Departamento Pessoal & eSocial",
                    channel = "EMAIL",
                    direction = "INBOUND",
                    subject = "Envio parcial de folha de ponto",
                    summary = "RH da Horizonte encaminhou cartÃµes de ponto para conferÃªncia do fechamento eSocial.",
                    requestId = "",
                    requestTitle = "Fechamento Folha & eSocial"
                )
            )
            addPaymentTransaction(
                PaymentTransaction(
                    clientName = "Tech Brasil SoluÃ§Ãµes Ltda",
                    description = "HonorÃ¡rios ContÃ¡beis Mensais",
                    amountBrl = 2950.00,
                    method = "PIX",
                    gatewayProvider = "ASAAS",
                    status = "PENDING",
                    dueDateEpochMs = now + 3 * dayMs
                )
            )
            addPaymentTransaction(
                PaymentTransaction(
                    clientName = "VÃ©rtice LogÃ­stica S.A.",
                    description = "Consultoria TributÃ¡ria Lucro Real",
                    amountBrl = 6400.00,
                    method = "BOLETO",
                    gatewayProvider = "STRIPE",
                    status = "PAID",
                    dueDateEpochMs = now - 2 * dayMs
                )
            )
            appendAuditLogInternal(uid, "LOAD_STARTER_TEMPLATES", "WORKSPACE", "Starter accounting CRM templates loaded", "LGPD")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun enqueueUpload(upload: PendingDriveUpload): Result<Unit> {
        return try {
            val workRequest = OneTimeWorkRequest.Builder(DriveUploadWorker::class.java)
                .setInputData(
                    workDataOf(
                        "uploadId" to upload.id,
                        "filePath" to upload.filePath,
                        "fileName" to upload.fileName,
                        "mimeType" to upload.mimeType,
                        "clientName" to upload.clientName,
                        "documentTitle" to upload.documentTitle,
                        "category" to upload.category
                    )
                )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context!!)
                .enqueueUniqueWork("drive_upload_${upload.id}", ExistingWorkPolicy.KEEP, workRequest)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
