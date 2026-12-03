package br.com.gconta.crm.data.repository

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore

object TenantPathResolver {

    /**
     * Resolves the root document path for business collections.
     * When [officeId] is non-blank, data is scoped to the shared office tenant (`offices/{officeId}`).
     * Otherwise, it falls back to the legacy single-owner user scope (`users/{userId}`).
     */
    fun rootPath(userId: String, officeId: String = ""): String {
        val cleanOffice = officeId.trim()
        return if (cleanOffice.isNotEmpty()) {
            "offices/$cleanOffice"
        } else {
            "users/${userId.trim()}"
        }
    }

    fun collectionPath(userId: String, collection: String, officeId: String = ""): String =
        "${rootPath(userId, officeId)}/$collection"

    fun documentPath(userId: String, collection: String, docId: String, officeId: String = ""): String =
        "${rootPath(userId, officeId)}/$collection/$docId"

    fun rootDoc(db: FirebaseFirestore, userId: String, officeId: String = ""): DocumentReference {
        val cleanOffice = officeId.trim()
        return if (cleanOffice.isNotEmpty()) {
            db.collection("offices").document(cleanOffice)
        } else {
            db.collection("users").document(userId.trim())
        }
    }
}
