package br.com.gconta.crm

import br.com.gconta.crm.core.FiscalRecurrenceGenerator
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.TaxDeadline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FiscalRecurrenceTest {

    @Test
    fun generateMissingForMonth_createsObligationsByTaxRegimeAndSkipsInactive() {
        val clients = listOf(
            ClientRecord(id = "c1", companyName = "Alpha Simples Ltda", taxRegime = "SIMPLES", active = true),
            ClientRecord(id = "c2", companyName = "Beta Lucro Real S.A.", taxRegime = "REAL", efdReinfObrigatorio = true, active = true),
            ClientRecord(id = "c3", companyName = "Inativa MEI", taxRegime = "MEI", active = false)
        )

        val generated = FiscalRecurrenceGenerator.generateMissingForMonth(
            clients = clients,
            existingDeadlines = emptyList(),
            year = 2026,
            monthOneBased = 12,
            nowMs = 1_764_800_000_000L
        )

        assertEquals(3, generated.size)
        assertTrue(generated.any { it.clientName == "Alpha Simples Ltda" && it.obligationCode == "DAS" })
        assertTrue(generated.any { it.clientName == "Beta Lucro Real S.A." && it.obligationCode == "DCTFWeb" })
        assertTrue(generated.any { it.clientName == "Beta Lucro Real S.A." && it.obligationCode == "EFD-Reinf" })
    }

    @Test
    fun generateMissingForMonth_isIdempotentWhenObligationAlreadyExists() {
        val clients = listOf(
            ClientRecord(id = "c1", companyName = "Alpha Simples Ltda", taxRegime = "SIMPLES", active = true)
        )
        val existingDueMs = FiscalRecurrenceGenerator.computeDueDateEpochMs(2026, 12, 20)
        val existing = listOf(
            TaxDeadline(
                id = "td1",
                clientName = "Alpha Simples Ltda",
                obligationCode = "DAS",
                dueDateEpochMs = existingDueMs
            )
        )

        val generated = FiscalRecurrenceGenerator.generateMissingForMonth(
            clients = clients,
            existingDeadlines = existing,
            year = 2026,
            monthOneBased = 12,
            nowMs = existingDueMs - 10 * 86_400_000L
        )

        assertTrue(generated.isEmpty())
    }
}
