package br.com.gconta.crm.core

import android.util.Log
import br.com.gconta.crm.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class GContaFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token: $token")
        saveTokenToUserAccount(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "From: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "GConta CRM - Alerta"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Nova notificação do sistema"

        val notificationId = remoteMessage.data["notificationId"]?.toIntOrNull()
            ?: (System.currentTimeMillis() % 10000).toInt()

        LocalNotificationHelper.sendPushNotification(
            context = applicationContext,
            notificationId = notificationId,
            title = title,
            body = body,
            data = remoteMessage.data
        )
    }

    private fun saveTokenToUserAccount(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            val db = FirebaseFirestore.getInstance(
                applicationContext.getString(R.string.firestore_database_id)
            )
            db.collection("users").document(uid)
                .update("fcmToken", token)
                .addOnSuccessListener {
                    Log.d(TAG, "FCM token updated successfully in Firestore for $uid")
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Failed to update FCM token in Firestore", e)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error saving FCM token", e)
        }
    }

    companion object {
        private const val TAG = "GContaFCMService"
    }
}
