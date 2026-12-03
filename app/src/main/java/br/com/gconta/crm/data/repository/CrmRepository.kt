package br.com.gconta.crm.data.repository

import android.content.Context
import br.com.gconta.crm.R
import br.com.gconta.crm.data.model.AuditLog
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.CommunicationLog
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.OfficeRecord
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
    @Volatile
    var activeOfficeId: String = ""

    private val clientRepo = ClientRepository(db, auth) { activeOfficeId }
    private val staffDeptRepo = StaffDepartmentRepository(db, auth) { activeOfficeId }
    private val fiscalRepo = FiscalObligationRepository(db, auth) { activeOfficeId }
    private val billingRepo = FinancialBillingRepository(db, auth) { activeOfficeId }
    private val documentRepo = DocumentRepository(db, auth, context?.applicationContext) { activeOfficeId }

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        context = context.applicationContext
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

    fun observeOffice(officeId: String): Flow<OfficeRecord?> =
        db.collection("offices").document(officeId)
            .snapshots()
            .map { it.toObject(OfficeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                handleFirestoreError(error, OperationType.GET, "offices/$officeId")
                throw error
            }

    fun observeClients(userId: String, officeId: String = activeOfficeId): Flow<List<ClientRecord>> =
        clientRepo.observeClients(userId, officeId)

    fun observeDepartments(userId: String, officeId: String = activeOfficeId): Flow<List<DepartmentRecord>> =
        staffDeptRepo.observeDepartments(userId, officeId)

    fun observeStaffMembers(userId: String, officeId: String = activeOfficeId): Flow<List<StaffMember>> =
        staffDeptRepo.observeStaffMembers(userId, officeId)

    fun observeRequests(userId: String, officeId: String = activeOfficeId): Flow<List<ClientRequest>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("client_requests")
            .snapshots()
            .map { snap ->
                snap.toObjects(ClientRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeDeadlines(userId: String, officeId: String = activeOfficeId): Flow<List<TaxDeadline>> =
        fiscalRepo.observeDeadlines(userId, officeId)

    fun observeDocuments(userId: String, officeId: String = activeOfficeId): Flow<List<SharedDocument>> =
        documentRepo.observeDocuments(userId, officeId)

    fun observeCommunications(userId: String, officeId: String = activeOfficeId): Flow<List<CommunicationLog>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("communications")
            .snapshots()
            .map { snap ->
                snap.toObjects(CommunicationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observePayments(userId: String, officeId: String = activeOfficeId): Flow<List<PaymentTransaction>> =
        billingRepo.observePayments(userId, officeId)

    fun observeAuditLogs(userId: String, officeId: String = activeOfficeId): Flow<List<AuditLog>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("audit_logs")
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
                    ?: "Usuário"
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

    suspend fun addClient(client: ClientRecord): Result<Unit> =
        clientRepo.addClient(client)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "CREATE_CLIENT", "CLIENT_RECORD", "${client.companyName.trim()} (${client.cnpj})", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.CREATE, "users/clients") }

    suspend fun updateClient(client: ClientRecord): Result<Unit> =
        clientRepo.updateClient(client)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "UPDATE_CLIENT", "CLIENT_RECORD", "${client.companyName.trim()} (${client.id})", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/clients/${client.id}") }

    suspend fun deleteClient(clientId: String): Result<Unit> =
        clientRepo.deleteClient(clientId)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "DELETE_CLIENT", "CLIENT_RECORD", "Deleted client $clientId", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.DELETE, "users/clients/$clientId") }

    // --- Departments Full CRUD (/users/{uid}/departments) ---

    suspend fun addDepartment(dept: DepartmentRecord): Result<String> =
        staffDeptRepo.addDepartment(dept)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "CREATE_DEPARTMENT", "DEPARTMENT", "${dept.code.trim().uppercase()} - ${dept.name.trim()}", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.CREATE, "users/departments") }

    suspend fun updateDepartment(dept: DepartmentRecord): Result<Unit> =
        staffDeptRepo.updateDepartment(dept)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "UPDATE_DEPARTMENT", "DEPARTMENT", "${dept.code.trim().uppercase()} - ${dept.name.trim()} (${dept.id})", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/departments/${dept.id}") }

    suspend fun deleteDepartment(deptId: String): Result<Unit> =
        staffDeptRepo.deleteDepartment(deptId)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "DELETE_DEPARTMENT", "DEPARTMENT", "Deleted $deptId", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.DELETE, "users/departments/$deptId") }

    // --- Office Staff Full CRUD (/users/{uid}/staff_members) ---

    suspend fun addStaffMember(staff: StaffMember): Result<String> =
        staffDeptRepo.addStaffMember(staff)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "CREATE_STAFF", "STAFF_MEMBER", "${staff.fullName.trim()} (${staff.roleTitle.trim()})", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.CREATE, "users/staff_members") }

    suspend fun updateStaffMember(staff: StaffMember): Result<Unit> =
        staffDeptRepo.updateStaffMember(staff)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "UPDATE_STAFF", "STAFF_MEMBER", "${staff.fullName.trim()} (${staff.id})", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/staff_members/${staff.id}") }

    suspend fun deleteStaffMember(staffId: String): Result<Unit> =
        staffDeptRepo.deleteStaffMember(staffId)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "DELETE_STAFF", "STAFF_MEMBER", "Deleted $staffId", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.DELETE, "users/staff_members/$staffId") }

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

            val docRef = TenantPathResolver.rootDoc(db, uid, activeOfficeId).collection("client_requests").document()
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
            path = TenantPathResolver.documentPath(uid, "client_requests", request.id, activeOfficeId)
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
            path = TenantPathResolver.documentPath(uid, "client_requests", requestId, activeOfficeId)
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

    suspend fun addTaxDeadline(deadline: TaxDeadline): Result<Unit> =
        fiscalRepo.addTaxDeadline(deadline)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "CREATE_DEADLINE", "TAX_DEADLINE", "${deadline.obligationCode.trim()} for ${deadline.clientName.trim()}", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.CREATE, "users/tax_deadlines") }

    suspend fun updateDeadlineStatus(deadlineId: String, status: String, alertSent: Boolean): Result<Unit> =
        fiscalRepo.updateDeadlineStatus(deadlineId, status, alertSent)
            .onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/tax_deadlines/$deadlineId") }

    // --- Shared Documents & Google Drive ---

    suspend fun addSharedDocument(doc: SharedDocument): Result<String> =
        documentRepo.addSharedDocument(doc)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "SHARE_DOCUMENT", "SHARED_DOCUMENT", "${doc.title.trim()} (${doc.sourceType})", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.CREATE, "users/shared_documents") }

    suspend fun toggleDocumentSharing(docId: String, sharedWithClient: Boolean): Result<Unit> =
        documentRepo.toggleDocumentSharing(docId, sharedWithClient)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "TOGGLE_DOC_SHARE", "SHARED_DOCUMENT", "$docId shared=$sharedWithClient", "GDPR")
            }
            .onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/shared_documents/$docId") }

    suspend fun deleteClientRequest(requestId: String): Result<Unit> =
        deleteScopedDoc("client_requests", requestId, "DELETE_REQUEST", "CLIENT_REQUEST")

    suspend fun deleteTaxDeadline(deadlineId: String): Result<Unit> =
        fiscalRepo.deleteTaxDeadline(deadlineId)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "DELETE_DEADLINE", "TAX_DEADLINE", "Deleted $deadlineId", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.DELETE, "users/tax_deadlines/$deadlineId") }

    suspend fun deleteSharedDocument(docId: String): Result<Unit> =
        documentRepo.deleteSharedDocument(docId)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "DELETE_DOCUMENT", "SHARED_DOCUMENT", "Deleted $docId", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.DELETE, "users/shared_documents/$docId") }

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
            path = TenantPathResolver.documentPath(uid, collection, docId, activeOfficeId)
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

            val docRef = TenantPathResolver.rootDoc(db, uid, activeOfficeId).collection("communications").document()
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
            path = TenantPathResolver.documentPath(uid, "communications", log.id, activeOfficeId)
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

    suspend fun addPaymentTransaction(payment: PaymentTransaction): Result<Unit> =
        billingRepo.addPaymentTransaction(payment)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "CREATE_PAYMENT", "PAYMENT", "${payment.clientName.trim()} R$${payment.amountBrl}", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.CREATE, "users/payments") }

    suspend fun markPaymentPaid(paymentId: String): Result<Unit> =
        billingRepo.markPaymentPaid(paymentId)
            .onSuccess {
                val uid = auth.currentUser?.uid ?: return@onSuccess
                appendAuditLogInternal(uid, "PAYMENT_CONFIRMED", "PAYMENT", "Marked $paymentId PAID", "LGPD")
            }
            .onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/payments/$paymentId") }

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
        val docRef = TenantPathResolver.rootDoc(db, userId, activeOfficeId).collection("audit_logs").document()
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
                    companyName = "Tech Brasil Soluções Ltda",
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
                    notes = "Faturamento mensal de serviços TI no DF. EFD-Reinf e DCTFWeb ativos."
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
                    accountantOwner = "Marcos Vinícius",
                    monthlyFeeBrl = 4800.0,
                    active = true,
                    notes = "Obras públicas, CPRB desoneração folha, retenções INSS e EFD-Reinf."
                )
            )
            addClient(
                ClientRecord(
                    companyName = "Vértice Logística S.A.",
                    tradeName = "Vértice Logística",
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
                    accountantOwner = "Diretoria Contábil",
                    monthlyFeeBrl = 6400.0,
                    active = true,
                    notes = "Lucro Real trimestral com SPED ECD/ECF, EFD-Contribuições Não-Cumulativo."
                )
            )

            val fiscalDeptId = addDepartment(
                DepartmentRecord(
                    name = "Fiscal & Tributário",
                    code = "FIS",
                    description = "Apuração DAS, DCTFWeb, EFD-Reinf, SPED Fiscal e obrigações acessórias.",
                    managerName = "Ana Carolina (CRC-DF)",
                    slaHoursDefault = 24,
                    active = true
                )
            ).getOrDefault("")
            val dpDeptId = addDepartment(
                DepartmentRecord(
                    name = "Departamento Pessoal & eSocial",
                    code = "DP",
                    description = "Folha de pagamento, eventos periódicos eSocial, FGTS Digital e SST.",
                    managerName = "Marcos Vinícius Rocha",
                    slaHoursDefault = 48,
                    active = true
                )
            ).getOrDefault("")
            val contabDeptId = addDepartment(
                DepartmentRecord(
                    name = "Contabilidade & SPED ECD",
                    code = "CTB",
                    description = "Balancetes, DRE, conciliação bancária, SPED ECD e ECF.",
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
                    departmentName = "Fiscal & Tributário",
                    specialty = "TAX",
                    active = true
                )
            ).getOrDefault("")
            val marcosStaffId = addStaffMember(
                StaffMember(
                    fullName = "Marcos Vinícius Rocha",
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
                    roleTitle = "Contadora Sênior",
                    crcNumber = "CRC-DF 019733/O",
                    departmentId = contabDeptId,
                    departmentName = "Contabilidade & SPED ECD",
                    specialty = "ACCOUNTING",
                    active = true
                )
            ).getOrDefault("")

            val req1Id = addClientRequest(
                ClientRequest(
                    clientName = "Tech Brasil Soluções Ltda",
                    clientCnpj = "12.345.678/0001-90",
                    title = "Apuração DAS & Retenções ISS",
                    description = "Conferência de notas fiscais de serviço emitidas no DF e apuração Simples Nacional.",
                    category = "TAX",
                    taxRegime = "SIMPLES",
                    priority = "URGENT",
                    status = "IN_PROGRESS",
                    assignedTo = "Ana Carolina Mendes",
                    staffId = anaStaffId,
                    staffName = "Ana Carolina Mendes",
                    departmentId = fiscalDeptId,
                    departmentName = "Fiscal & Tributário",
                    resolutionNotes = "XMLs importados; aguardando validação final de alíquota ISS.",
                    dueDateEpochMs = now + 2 * dayMs
                )
            ).getOrDefault("")
            addClientRequest(
                ClientRequest(
                    clientName = "Grupo Horizonte Engenharia Ltda",
                    clientCnpj = "44.987.321/0001-12",
                    title = "Fechamento Folha & eSocial",
                    description = "Processamento de admissões, férias e envio de eventos periódicos ao eSocial.",
                    category = "PAYROLL",
                    taxRegime = "PRESUMIDO",
                    priority = "HIGH",
                    status = "AWAITING_DOCS",
                    assignedTo = "Marcos Vinícius Rocha",
                    staffId = marcosStaffId,
                    staffName = "Marcos Vinícius Rocha",
                    departmentId = dpDeptId,
                    departmentName = "Departamento Pessoal & eSocial",
                    resolutionNotes = "Solicitado atestado admissional e folha de ponto ao cliente.",
                    dueDateEpochMs = now + 5 * dayMs
                )
            )
            addClientRequest(
                ClientRequest(
                    clientName = "Vértice Logística S.A.",
                    clientCnpj = "33.112.445/0001-05",
                    title = "DRE & Balancete Trimestral",
                    description = "Conciliação bancária e entrega de demonstrações contábeis para auditoria.",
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
                    clientName = "Tech Brasil Soluções Ltda",
                    obligationCode = "DAS",
                    description = "Simples Nacional - Competência Atual",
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
                    description = "Declaração de Débitos e Créditos Tributários Federais",
                    dueDateEpochMs = now - dayMs,
                    amountBrl = 12340.00,
                    status = "OVERDUE",
                    alertSent = true
                )
            )
            addTaxDeadline(
                TaxDeadline(
                    clientName = "Vértice Logística S.A.",
                    obligationCode = "SPED-ECD",
                    description = "Escrituração Contábil Digital",
                    dueDateEpochMs = now + 10 * dayMs,
                    amountBrl = 0.0,
                    status = "UPCOMING",
                    alertSent = false
                )
            )

            addSharedDocument(
                SharedDocument(
                    clientName = "Tech Brasil Soluções Ltda",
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
                    clientName = "Tech Brasil Soluções Ltda",
                    staffId = anaStaffId,
                    staffName = "Ana Carolina Mendes",
                    departmentId = fiscalDeptId,
                    departmentName = "Fiscal & Tributário",
                    channel = "WHATSAPP",
                    direction = "OUTBOUND",
                    subject = "Alerta de Prazo DAS - 24h",
                    summary = "Ana Carolina enviou guia DAS com código de barras e link do Google Drive para o sócio.",
                    requestId = req1Id,
                    requestTitle = "Apuração DAS & Retenções ISS"
                )
            )
            addCommunicationLog(
                CommunicationLog(
                    clientName = "Grupo Horizonte Engenharia Ltda",
                    staffId = marcosStaffId,
                    staffName = "Marcos Vinícius Rocha",
                    departmentId = dpDeptId,
                    departmentName = "Departamento Pessoal & eSocial",
                    channel = "EMAIL",
                    direction = "INBOUND",
                    subject = "Envio parcial de folha de ponto",
                    summary = "RH da Horizonte encaminhou cartões de ponto para conferência do fechamento eSocial.",
                    requestId = "",
                    requestTitle = "Fechamento Folha & eSocial"
                )
            )
            addPaymentTransaction(
                PaymentTransaction(
                    clientName = "Tech Brasil Soluções Ltda",
                    description = "Honorários Contábeis Mensais",
                    amountBrl = 2950.00,
                    method = "PIX",
                    gatewayProvider = "ASAAS",
                    status = "PENDING",
                    dueDateEpochMs = now + 3 * dayMs
                )
            )
            addPaymentTransaction(
                PaymentTransaction(
                    clientName = "Vértice Logística S.A.",
                    description = "Consultoria Tributária Lucro Real",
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

    suspend fun enqueueUpload(
        upload: PendingDriveUpload,
        oauthAccessToken: String = ""
    ): Result<Unit> = documentRepo.enqueueUpload(upload, oauthAccessToken)
}
