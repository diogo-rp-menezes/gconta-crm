package br.com.gconta.crm.core

import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.DeadlineStatus
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.TaxRegime
import java.util.Calendar
import java.util.Locale

data class TaxTemplateSpec(
    val obligationCode: String,
    val descriptionPrefix: String,
    val dueDayOfMonth: Int
)

object FiscalRecurrenceGenerator {

    fun templatesForClient(client: ClientRecord): List<TaxTemplateSpec> {
        val list = mutableListOf<TaxTemplateSpec>()
        when (client.taxRegime) {
            TaxRegime.SIMPLES.name -> list.add(
                TaxTemplateSpec("DAS", "Simples Nacional Mensal", 20)
            )
            TaxRegime.MEI.name -> list.add(
                TaxTemplateSpec("DAS-MEI", "Guia Mensal MEI", 20)
            )
            TaxRegime.PRESUMIDO.name, TaxRegime.REAL.name -> {
                list.add(TaxTemplateSpec("DCTFWeb", "Declaração de Débitos e Créditos", 15))
                if (client.efdReinfObrigatorio) {
                    list.add(TaxTemplateSpec("EFD-Reinf", "Escrituração Fiscal Digital de Retenções", 15))
                }
            }
            else -> list.add(TaxTemplateSpec("DAS", "Apuração Mensal", 20))
        }
        return list
    }

    /**
     * Generates missing recurring [TaxDeadline] entries for active clients in the given [year] and
     * [monthOneBased] (1..12). Existing obligations for the same client, code, and month/year are skipped.
     */
    fun generateMissingForMonth(
        clients: List<ClientRecord>,
        existingDeadlines: List<TaxDeadline>,
        year: Int,
        monthOneBased: Int,
        nowMs: Long = System.currentTimeMillis()
    ): List<TaxDeadline> {
        val monthLabel = String.format(Locale.ROOT, "%02d/%04d", monthOneBased, year)
        val existingKeys = existingDeadlines.map { dl ->
            val (dlYear, dlMonth) = extractYearMonth(dl.dueDateEpochMs)
            Triple(dl.clientName.trim().lowercase(), dl.obligationCode.trim().uppercase(), dlYear * 100 + dlMonth)
        }.toSet()

        val targetKey = year * 100 + monthOneBased
        val created = mutableListOf<TaxDeadline>()

        clients.filter { it.active && it.companyName.isNotBlank() }.forEach { client ->
            templatesForClient(client).forEach { spec ->
                val key = Triple(
                    client.companyName.trim().lowercase(),
                    spec.obligationCode.uppercase(),
                    targetKey
                )
                if (key !in existingKeys) {
                    val dueEpochMs = computeDueDateEpochMs(year, monthOneBased, spec.dueDayOfMonth)
                    val status = when {
                        dueEpochMs < nowMs -> DeadlineStatus.OVERDUE.name
                        dueEpochMs - nowMs <= 48 * 3600 * 1000L -> DeadlineStatus.URGENT.name
                        else -> DeadlineStatus.UPCOMING.name
                    }
                    created.add(
                        TaxDeadline(
                            clientName = client.companyName.trim(),
                            obligationCode = spec.obligationCode,
                            description = "${spec.descriptionPrefix} — Competência $monthLabel",
                            dueDateEpochMs = dueEpochMs,
                            amountBrl = 0.0,
                            status = status,
                            alertSent = false
                        )
                    )
                }
            }
        }
        return created
    }

    internal fun computeDueDateEpochMs(year: Int, monthOneBased: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceIn(1, maxDay))
        cal.set(Calendar.HOUR_OF_DAY, 18)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun extractYearMonth(epochMs: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }
}
