package br.com.gconta.crm

import br.com.gconta.crm.core.LocalizationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Local unit tests covering core utilities and localization provider initialization.
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun localizationProvider_loadsAllLanguagesCleanly() {
        val pt = LocalizationProvider.forLanguage("pt")
        val en = LocalizationProvider.forLanguage("en")
        val es = LocalizationProvider.forLanguage("es")
        val fallback = LocalizationProvider.forLanguage("fr")

        assertEquals("pt", pt.langCode)
        assertEquals("en", en.langCode)
        assertEquals("es", es.langCode)
        assertEquals("pt", fallback.langCode)

        assertEquals("GConta CRM", pt.appTitle)
        assertEquals("MÃ©tricas Visuais", pt.dashboardViewMetrics)
        assertEquals("Visual Metrics", en.dashboardViewMetrics)
        assertEquals("MÃ©tricas Visuales", es.dashboardViewMetrics)

        assertTrue(pt.faqEntries.size == 8)
        assertTrue(en.faqEntries.size == 8)
        assertTrue(es.faqEntries.size == 8)
    }
}
