package br.com.gconta.crm.core

import android.content.Context
import android.util.Log
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.RequestPriority
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UserRole
import com.google.firebase.messaging.FirebaseMessaging
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FcmNotificationHelper {
    private const val TAG = "FcmNotificationHelper"
    const val TOPIC_OFFICE_STAFF = "office_staff"

    fun syncTopicSubscription(role: String) {
        val isOfficeStaff = (role == UserRole.ADMIN.name ||
                role == UserRole.ACCOUNTANT.name ||
                role == UserRole.AUDITOR.name)

        try {
            if (isOfficeStaff) {
                FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_OFFICE_STAFF)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Subscribed office staff user ($role) to FCM topic: $TOPIC_OFFICE_STAFF")
                        } else {
                            Log.w(TAG, "Failed to subscribe to FCM topic: $TOPIC_OFFICE_STAFF", task.exception)
                        }
                    }
            } else {
                FirebaseMessaging.getInstance().unsubscribeFromTopic(TOPIC_OFFICE_STAFF)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d(TAG, "Unsubscribed non-staff user ($role) from FCM topic: $TOPIC_OFFICE_STAFF")
                        }
                    }
            }
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseMessaging not available or uninitialized: ${e.message}")
        }
    }

    fun fetchFcmToken(onTokenRetrieved: (String) -> Unit) {
        try {
            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    if (task.isSuccessful && !task.result.isNullOrEmpty()) {
                        val token = task.result!!
                        Log.d(TAG, "Fetched FCM token: $token")
                        onTokenRetrieved(token)
                    } else {
                        Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseMessaging token fetch unavailable: ${e.message}")
        }
    }

    fun notifyUrgentClientRequest(context: Context, request: ClientRequest): Boolean {
        if (request.priority != RequestPriority.URGENT.name) return false

        val title = "Nova SolicitaÃ§Ã£o Urgente â€¢ ${request.clientName}"
        val body = "SolicitaÃ§Ã£o #${request.id.takeLast(6).uppercase()}: ${request.title} (${request.category})"
        val notifId = (request.id.hashCode() and 0x7FFFFFFF) % 10000 + 2000

        val dataMap = mapOf(
            "type" to "URGENT_CLIENT_REQUEST",
            "requestId" to request.id,
            "clientId" to request.clientId,
            "clientName" to request.clientName,
            "priority" to request.priority,
            "title" to title,
            "body" to body,
        )

        Log.d(TAG, "Triggering FCM real-time push for urgent request: ${request.title}")
        return LocalNotificationHelper.sendPushNotification(
            context = context,
            notificationId = notifId,
            title = title,
            body = body,
            data = dataMap
        )
    }

    fun notifyExpiringTaxDeadline(context: Context, deadline: TaxDeadline): Boolean {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val dueDateStr = sdf.format(Date(deadline.dueDateEpochMs))
        val title = "Vencimento Fiscal PrÃ³ximo â€¢ ${deadline.obligationCode}"
        val body = "Guia ${deadline.obligationCode} da empresa ${deadline.clientName} vence em $dueDateStr."
        val notifId = (deadline.id.hashCode() and 0x7FFFFFFF) % 10000 + 5000

        val dataMap = mapOf(
            "type" to "EXPIRING_TAX_DEADLINE",
            "deadlineId" to deadline.id,
            "obligationCode" to deadline.obligationCode,
            "clientName" to deadline.clientName,
            "title" to title,
            "body" to body,
        )

        Log.d(TAG, "Triggering FCM real-time push for tax deadline near expiration: ${deadline.obligationCode}")
        return LocalNotificationHelper.sendPushNotification(
            context = context,
            notificationId = notifId,
            title = title,
            body = body,
            data = dataMap
        )
    }
}
