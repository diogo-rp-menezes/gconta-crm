package br.com.gconta.crm

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import br.com.gconta.crm.core.FcmNotificationHelper
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.RequestPriority
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class FcmNotificationTest {

    @Test
    fun `test fcm topic subscription helper`() {
        val adminRole = UserRole.ADMIN.name
        val clientRole = UserRole.CLIENT.name
        val accountantRole = UserRole.ACCOUNTANT.name

        FcmNotificationHelper.syncTopicSubscription(adminRole)
        FcmNotificationHelper.syncTopicSubscription(accountantRole)
        FcmNotificationHelper.syncTopicSubscription(clientRole)

        assertEquals("office_staff", FcmNotificationHelper.TOPIC_OFFICE_STAFF)
    }

    @Test
    fun `test urgent client request push notification trigger`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val urgentRequest = ClientRequest(
            id = "req_12345",
            clientName = "Empresa Teste LTDA",
            title = "EmissÃ£o URGENTE de CertidÃ£o",
            category = "TAX",
            priority = RequestPriority.URGENT.name
        )

        val nonUrgentRequest = ClientRequest(
            id = "req_67890",
            clientName = "Empresa Normal LTDA",
            title = "DÃºvida simples",
            category = "ACCOUNTING",
            priority = RequestPriority.LOW.name
        )

        val urgentNotified = FcmNotificationHelper.notifyUrgentClientRequest(context, urgentRequest)
        val normalNotified = FcmNotificationHelper.notifyUrgentClientRequest(context, nonUrgentRequest)

        assertTrue("Urgent request should trigger push notification", urgentNotified)
        assertFalse("Non-urgent request should not trigger urgent push", normalNotified)
    }

    @Test
    fun `test expiring tax deadline push notification trigger`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dueInOneDay = System.currentTimeMillis() + 24 * 3600 * 1000L

        val urgentDeadline = TaxDeadline(
            id = "tax_999",
            clientName = "Empresa ABC",
            obligationCode = "DAS-SIMPLES",
            dueDateEpochMs = dueInOneDay,
            amountBrl = 1500.0,
            alertSent = false
        )

        val notified = FcmNotificationHelper.notifyExpiringTaxDeadline(context, urgentDeadline)
        assertTrue("Expiring tax deadline should trigger push notification", notified)
    }
}
