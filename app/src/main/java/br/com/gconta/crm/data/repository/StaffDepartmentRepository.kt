package br.com.gconta.crm.data.repository

import android.content.Context
import br.com.gconta.crm.R
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.StaffMember
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StaffDepartmentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val officeIdProvider: () -> String = { "" }
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- Real-time Streams ---

    fun observeDepartments(userId: String, officeId: String = officeIdProvider()): Flow<List<DepartmentRecord>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("departments")
            .snapshots()
            .map { snap ->
                snap.toObjects(DepartmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                throw error
            }

    fun observeStaffMembers(userId: String, officeId: String = officeIdProvider()): Flow<List<StaffMember>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("staff_members")
            .snapshots()
            .map { snap ->
                snap.toObjects(StaffMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                throw error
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
            val docRef = TenantPathResolver.rootDoc(db, uid, officeIdProvider()).collection("departments").document()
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
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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
            path = TenantPathResolver.documentPath(uid, "departments", dept.id, officeIdProvider())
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDepartment(deptId: String): Result<Unit> {
        var path = "users/unauth/departments/$deptId"
        return try {
            val uid = requireUserId()
            require(deptId.isNotBlank())
            path = TenantPathResolver.documentPath(uid, "departments", deptId, officeIdProvider())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Office Staff Full CRUD (/users/{uid}/staff_members) ---

    suspend fun addStaffMember(staff: StaffMember): Result<String> {
        var path = "users/unauth/staff_members"
        return try {
            val uid = requireUserId()
            val cleanName = staff.fullName.trim()
            val cleanRole = staff.roleTitle.trim()
            require(cleanName.length in 2..100) { "Staff full name must be 2..100 chars" }
            require(cleanRole.length in 2..80) { "Role title must be 2..80 chars" }
            val docRef = TenantPathResolver.rootDoc(db, uid, officeIdProvider()).collection("staff_members").document()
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
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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
            path = TenantPathResolver.documentPath(uid, "staff_members", staff.id, officeIdProvider())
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStaffMember(staffId: String): Result<Unit> {
        var path = "users/unauth/staff_members/$staffId"
        return try {
            val uid = requireUserId()
            require(staffId.isNotBlank())
            path = TenantPathResolver.documentPath(uid, "staff_members", staffId, officeIdProvider())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
