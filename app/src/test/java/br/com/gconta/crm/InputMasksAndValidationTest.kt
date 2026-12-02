package br.com.gconta.crm

import br.com.gconta.crm.core.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputMasksAndValidationTest {

    // --- CNPJ validation ---

    @Test
    fun `isValidCnpj accepts valid CNPJ`() {
        assertTrue(InputValidators.isValidCnpj("11222333000181"))
        assertTrue(InputValidators.isValidCnpj("04252011000110"))
    }

    @Test
    fun `isValidCnpj rejects wrong length`() {
        assertFalse(InputValidators.isValidCnpj("1122233300018"))
        assertFalse(InputValidators.isValidCnpj("112223330001811"))
    }

    @Test
    fun `isValidCnpj rejects repeated digits`() {
        assertFalse(InputValidators.isValidCnpj("00000000000000"))
        assertFalse(InputValidators.isValidCnpj("11111111111111"))
    }

    @Test
    fun `isValidCnpj empty with allowBlank true returns true`() {
        assertTrue(InputValidators.isValidCnpj("", allowBlank = true))
    }

    @Test
    fun `isValidCnpj empty with allowBlank false returns false`() {
        assertFalse(InputValidators.isValidCnpj("", allowBlank = false))
    }

    // --- CEP validation ---

    @Test
    fun `isValidCep accepts valid 8-digit CEP`() {
        assertTrue(InputValidators.isValidCep("70000000"))
        assertTrue(InputValidators.isValidCep("01001000"))
    }

    @Test
    fun `isValidCep rejects wrong length`() {
        assertFalse(InputValidators.isValidCep("7000000"))
        assertFalse(InputValidators.isValidCep("700000000"))
    }

    @Test
    fun `isValidCep empty with allowBlank true returns true`() {
        assertTrue(InputValidators.isValidCep("", allowBlank = true))
    }

    // --- CNAE validation ---

    @Test
    fun `isValidCnae accepts valid 7-digit CNAE`() {
        assertTrue(InputValidators.isValidCnae("6201501"))
        assertTrue(InputValidators.isValidCnae("4711301"))
    }

    @Test
    fun `isValidCnae rejects wrong length`() {
        assertFalse(InputValidators.isValidCnae("620150"))
        assertFalse(InputValidators.isValidCnae("62015011"))
    }

    // --- Phone validation ---

    @Test
    fun `isValidPhone accepts 10 and 11 digits`() {
        assertTrue(InputValidators.isValidPhone("1133334444"))
        assertTrue(InputValidators.isValidPhone("11987654321"))
    }

    @Test
    fun `isValidPhone rejects wrong length`() {
        assertFalse(InputValidators.isValidPhone("113333444"))
        assertFalse(InputValidators.isValidPhone("119876543211"))
    }

    // --- IBGE code validation ---

    @Test
    fun `isValidIbgeCode accepts valid 7-digit code`() {
        assertTrue(InputValidators.isValidIbgeCode("5300108"))
        assertTrue(InputValidators.isValidIbgeCode("3550308"))
    }

    @Test
    fun `isValidIbgeCode rejects wrong length`() {
        assertFalse(InputValidators.isValidIbgeCode("530010"))
        assertFalse(InputValidators.isValidIbgeCode("53001088"))
    }

    // --- UF validation ---

    @Test
    fun `isValidUf accepts all Brazilian UFs`() {
        assertTrue(InputValidators.isValidUf("DF"))
        assertTrue(InputValidators.isValidUf("SP"))
        assertTrue(InputValidators.isValidUf("AC"))
        assertTrue(InputValidators.isValidUf("TO"))
    }

    @Test
    fun `isValidUf rejects invalid UF`() {
        assertFalse(InputValidators.isValidUf("XX"))
        assertFalse(InputValidators.isValidUf("BR"))
        assertFalse(InputValidators.isValidUf(""))
    }

    @Test
    fun `isValidUf is case insensitive`() {
        assertTrue(InputValidators.isValidUf("sp"))
        assertTrue(InputValidators.isValidUf("Sp"))
    }

    // --- FPAS validation ---

    @Test
    fun `isValidFpas accepts valid 3-digit code`() {
        assertTrue(InputValidators.isValidFpas("515"))
        assertTrue(InputValidators.isValidFpas("001"))
    }

    @Test
    fun `isValidFpas rejects wrong length`() {
        assertFalse(InputValidators.isValidFpas("51"))
        assertFalse(InputValidators.isValidFpas("5151"))
    }

    // --- Terceiros validation ---

    @Test
    fun `isValidTerceiros accepts valid 4-digit code`() {
        assertTrue(InputValidators.isValidTerceiros("0115"))
        assertTrue(InputValidators.isValidTerceiros("0001"))
    }

    @Test
    fun `isValidTerceiros rejects wrong length`() {
        assertFalse(InputValidators.isValidTerceiros("011"))
        assertFalse(InputValidators.isValidTerceiros("01151"))
    }

    // --- Date BR validation ---

    @Test
    fun `isValidDateBr accepts valid dates`() {
        assertTrue(InputValidators.isValidDateBr("01012020"))
        assertTrue(InputValidators.isValidDateBr("31122099"))
        assertTrue(InputValidators.isValidDateBr("29022024"))
    }

    @Test
    fun `isValidDateBr rejects invalid dates`() {
        assertFalse(InputValidators.isValidDateBr("32012020"))
        assertFalse(InputValidators.isValidDateBr("01132020"))
        assertFalse(InputValidators.isValidDateBr("01011999"))
        assertFalse(InputValidators.isValidDateBr("01012101"))
    }

    @Test
    fun `isValidDateBr rejects wrong length`() {
        assertFalse(InputValidators.isValidDateBr("0101202"))
        assertFalse(InputValidators.isValidDateBr("010120200"))
    }

    // --- Currency parsing ---

    @Test
    fun `parseCurrencyAmount accepts valid amounts`() {
        assertEquals(100.0, InputValidators.parseCurrencyAmount("100,00") ?: -1.0, 0.001)
        assertEquals(10.5, InputValidators.parseCurrencyAmount("10.5") ?: -1.0, 0.001)
        assertEquals(0.0, InputValidators.parseCurrencyAmount("0") ?: -1.0, 0.001)
    }

    @Test
    fun `parseCurrencyAmount rejects negative and invalid`() {
        assertEquals(null, InputValidators.parseCurrencyAmount("-10,00"))
        assertEquals(null, InputValidators.parseCurrencyAmount("abc"))
        assertEquals(null, InputValidators.parseCurrencyAmount(""))
    }

    // --- FAP factor parsing ---

    @Test
    fun `parseFapFator accepts valid range`() {
        assertEquals(0.5, InputValidators.parseFapFator("0,5") ?: -1.0, 0.001)
        assertEquals(1.0, InputValidators.parseFapFator("1.0") ?: -1.0, 0.001)
        assertEquals(2.0, InputValidators.parseFapFator("2,0") ?: -1.0, 0.001)
    }

    @Test
    fun `parseFapFator rejects out of range`() {
        assertEquals(null, InputValidators.parseFapFator("0,4"))
        assertEquals(null, InputValidators.parseFapFator("2,1"))
        assertEquals(null, InputValidators.parseFapFator("abc"))
    }

    // --- Company name validation ---

    @Test
    fun `isValidCompanyName accepts valid names`() {
        assertTrue(InputValidators.isValidCompanyName("GConta Contabilidade"))
        assertTrue(InputValidators.isValidCompanyName("AB"))
    }

    @Test
    fun `isValidCompanyName rejects too short or too long`() {
        assertFalse(InputValidators.isValidCompanyName("A"))
        assertFalse(InputValidators.isValidCompanyName("A".repeat(121)))
    }

    // --- Formatters ---

    @Test
    fun `formatCnpj formats digits`() {
        assertEquals("11.222.333/0001-81", InputValidators.formatCnpj("11222333000181"))
        // 13 digits: separator at index 12 exists
        assertEquals("11.222.333/0001-8", InputValidators.formatCnpj("1122233300018"))
    }

    @Test
    fun `formatCep formats digits`() {
        assertEquals("70000-000", InputValidators.formatCep("70000000"))
        // 6 digits: separator at index 5 not yet reached
        assertEquals("70000-0", InputValidators.formatCep("700000"))
    }

    @Test
    fun `formatCnae formats digits`() {
        assertEquals("6201-5/01", InputValidators.formatCnae("6201501"))
        // 5 digits: separator at index 4
        assertEquals("6201-5", InputValidators.formatCnae("62015"))
    }

    @Test
    fun `formatPhone formats mobile and landline`() {
        assertEquals("(11) 98765-4321", InputValidators.formatPhone("11987654321"))
        assertEquals("(11) 3333-4444", InputValidators.formatPhone("1133334444"))
    }

    @Test
    fun `formatDateBr formats digits`() {
        assertEquals("01/01/2020", InputValidators.formatDateBr("01012020"))
        assertEquals("01/01/20", InputValidators.formatDateBr("010120"))
    }

    @Test
    fun `formatters return empty for empty input`() {
        assertEquals("", InputValidators.formatCnpj(""))
        assertEquals("", InputValidators.formatCep(""))
        assertEquals("", InputValidators.formatCnae(""))
        assertEquals("", InputValidators.formatPhone(""))
        assertEquals("", InputValidators.formatDateBr(""))
    }
}
