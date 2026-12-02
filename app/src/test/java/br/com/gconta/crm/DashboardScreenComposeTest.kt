package br.com.gconta.crm

import androidx.compose.ui.test.junit4.createComposeRule
import br.com.gconta.crm.core.LocalizationProvider
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.ui.screens.DashboardScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DashboardScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `DashboardScreen renders without crashing`() {
        composeTestRule.setContent {
            DashboardScreen(
                strings = LocalizationProvider.forLanguage("pt"),
                userEmail = "admin@gcontadf.com",
                clientsState = UiState.Success(emptyList()),
                staffState = UiState.Success(emptyList()),
                departmentsState = UiState.Success(emptyList()),
                requestsState = UiState.Success(emptyList()),
                deadlinesState = UiState.Success(emptyList()),
                paymentsState = UiState.Success(emptyList()),
                onLoadStarterTemplates = { },
                onMarkDeadlineAlertSent = { },
                onRecordExportAudit = { },
                onPostMessage = { },
                onNavigateToClients = { },
                onNavigateToStaffDepartments = { },
                onNavigateToWorkspace = { },
                onNavigateToPayments = { },
                onNavigateToAdmin = { }
            )
        }

        // Verify the screen composes without throwing
        composeTestRule.waitForIdle()
    }
}
