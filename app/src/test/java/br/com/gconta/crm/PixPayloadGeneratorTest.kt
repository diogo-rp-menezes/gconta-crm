package br.com.gconta.crm

import br.com.gconta.crm.core.PixPayloadGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PixPayloadGeneratorTest {

    @Test
    fun `generatePixBrCode returns non-empty payload`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA CONTABILIDADE",
            merchantCity = "BRASILIA",
            amountBrl = 150.00,
            txId = "ABC123"
        )
        assertNotNull(payload)
        assertTrue(payload.isNotEmpty())
    }

    @Test
    fun `generatePixBrCode payload ends with CRC`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA",
            merchantCity = "BRASILIA",
            amountBrl = 10.00,
            txId = "TX001"
        )
        // PIX payload ends with "6304" + 4 hex CRC chars
        val crcSection = payload.substring(payload.length - 8)
        assertTrue(crcSection.matches(Regex("6304[0-9A-F]{4}")))
    }

    @Test
    fun `generatePixBrCode contains required TLV fields`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA CONTABILIDADE",
            merchantCity = "BRASILIA",
            amountBrl = 250.75,
            txId = "TX999"
        )
        assertTrue(payload.startsWith("0002")) // Payload Format Indicator
        assertTrue(payload.contains("5303986")) // Currency BRL
        assertTrue(payload.contains("5802BR")) // Country Code
        assertTrue(payload.contains("6304")) // CRC16
    }

    @Test
    fun `generatePixBrCode includes amount`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA",
            merchantCity = "BRASILIA",
            amountBrl = 123.45,
            txId = "TX001"
        )
        // Amount TLV: id 54, length depends on value string length ("123.45" = 6 chars)
        assertTrue(payload.contains("5406123.45")) // id=54, len=06, value=123.45
    }

    @Test
    fun `generatePixBrCode coerces zero amount to minimum`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA",
            merchantCity = "BRASILIA",
            amountBrl = 0.0,
            txId = "TX001"
        )
        assertTrue(payload.contains("54040.01")) // Minimum amount 0.01: id=54, len=04, value=0.01
    }

    @Test
    fun `generatePixBrCode truncates merchant name to 25 chars`() {
        val longName = "A".repeat(50)
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = longName,
            merchantCity = "BRASILIA",
            amountBrl = 10.00,
            txId = "TX001"
        )
        // Merchant name TLV: id 59, length 02 + up to 25 chars
        assertTrue(payload.contains("59"))
        val nameMatch = Regex("59(\\d{2})([A-Z]{1,25})").find(payload) ?: error("Expected name match")
        val len = nameMatch.groupValues[1].toInt()
        assertEquals(25, len)
        assertEquals("A".repeat(25), nameMatch.groupValues[2])
    }

    @Test
    fun `generatePixBrCode sanitizes txId`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA",
            merchantCity = "BRASILIA",
            amountBrl = 10.00,
            txId = "TX-001!@#"
        )
        // txId should only contain letters/digits: TX001 (5 chars)
        assertTrue(payload.contains("0505TX001")) // id=05, len=05, value=TX001
    }

    @Test
    fun `generatePixBrCode uses default txId when blank`() {
        val payload = PixPayloadGenerator.generatePixBrCode(
            pixKey = "financeiro@gcontadf.com",
            merchantName = "GCONTA",
            merchantCity = "BRASILIA",
            amountBrl = 10.00,
            txId = ""
        )
        // Default txId: GCONTA001 (9 chars)
        assertTrue(payload.contains("0509GCONTA001")) // id=05, len=09, value=GCONTA001
    }

    @Test
    fun `generatePixBrCode is deterministic`() {
        val p1 = PixPayloadGenerator.generatePixBrCode(
            pixKey = "key@test.com",
            merchantName = "TEST",
            merchantCity = "CITY",
            amountBrl = 50.00,
            txId = "TX1"
        )
        val p2 = PixPayloadGenerator.generatePixBrCode(
            pixKey = "key@test.com",
            merchantName = "TEST",
            merchantCity = "CITY",
            amountBrl = 50.00,
            txId = "TX1"
        )
        assertEquals(p1, p2)
    }

    @Test
    fun `generatePixBrCode different inputs produce different payloads`() {
        val p1 = PixPayloadGenerator.generatePixBrCode(
            pixKey = "key@test.com",
            merchantName = "TEST",
            merchantCity = "CITY",
            amountBrl = 50.00,
            txId = "TX1"
        )
        val p2 = PixPayloadGenerator.generatePixBrCode(
            pixKey = "key@test.com",
            merchantName = "TEST",
            merchantCity = "CITY",
            amountBrl = 60.00,
            txId = "TX1"
        )
        assertFalse(p1 == p2)
    }
}
