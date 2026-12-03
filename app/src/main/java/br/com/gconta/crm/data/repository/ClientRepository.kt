package br.com.gconta.crm.data.repository

import android.content.Context
import br.com.gconta.crm.R
import br.com.gconta.crm.data.model.ClientRecord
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

class ClientRepository(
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

    fun observeClients(userId: String, officeId: String = officeIdProvider()): Flow<List<ClientRecord>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("clients")
            .snapshots()
            .map { snap ->
                snap.toObjects(ClientRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                throw error
            }

    // --- Clients Full CRUD (/users/{uid}/clients) ---

    suspend fun addClient(client: ClientRecord): Result<Unit> {
        var path = "users/unauth/clients"
        return try {
            val uid = requireUserId()
            val cleanCompany = client.companyName.trim()
            require(cleanCompany.length in 2..120) { "Razão Social must be 2..120 chars" }
            val docRef = TenantPathResolver.rootDoc(db, uid, officeIdProvider()).collection("clients").document()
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateClient(client: ClientRecord): Result<Unit> {
        var path = "users/unauth/clients/${client.id}"
        return try {
            val uid = requireUserId()
            require(client.id.isNotBlank()) { "Client ID required for update" }
            val cleanCompany = client.companyName.trim()
            require(cleanCompany.length in 2..120) { "Razão Social must be 2..120 chars" }
            path = TenantPathResolver.documentPath(uid, "clients", client.id, officeIdProvider())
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteClient(clientId: String): Result<Unit> {
        var path = "users/unauth/clients/$clientId"
        return try {
            val uid = requireUserId()
            require(clientId.isNotBlank())
            path = TenantPathResolver.documentPath(uid, "clients", clientId, officeIdProvider())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
