package br.com.gconta.crm.core

import java.util.Locale

/**
 * Generates standard Brazilian Central Bank EMVCo PIX BR Code (Copia e Cola) with CRC16-CCITT.
 */
object PixPayloadGenerator {
    fun generatePixBrCode(
        pixKey: String = "financeiro@gcontadf.com",
        merchantName: String = "GCONTA CONTABILIDADE",
        merchantCity: String = "BRASILIA",
        amountBrl: Double,
        txId: String
    ): String {
        val safeMerchant = merchantName.take(25).uppercase(Locale.US)
        val safeCity = merchantCity.take(15).uppercase(Locale.US)
        val safeTxId = txId.filter { it.isLetterOrDigit() }.ifBlank { "GCONTA001" }.take(25)
        val amountStr = String.format(Locale.US, "%.2f", amountBrl.coerceAtLeast(0.01))

        val gui = tlv("00", "BR.GOV.BCB.PIX")
        val key = tlv("01", pixKey.take(77))
        val merchantAccount = tlv("26", gui + key)
        val additionalData = tlv("62", tlv("05", safeTxId))

        val payloadWithoutCrc = StringBuilder()
            .append(tlv("00", "01"))
            .append(merchantAccount)
            .append(tlv("52", "0000"))
            .append(tlv("53", "986"))
            .append(tlv("54", amountStr))
            .append(tlv("58", "BR"))
            .append(tlv("59", safeMerchant))
            .append(tlv("60", safeCity))
            .append(additionalData)
            .append("6304")
            .toString()

        val crc = computeCrc16Ccitt(payloadWithoutCrc.toByteArray(Charsets.UTF_8))
        return payloadWithoutCrc + crc
    }

    private fun tlv(id: String, value: String): String {
        val len = value.length.toString().padStart(2, '0')
        return "$id$len$value"
    }

    private fun computeCrc16Ccitt(bytes: ByteArray): String {
        var crc = 0xFFFF
        for (b in bytes) {
            crc = crc xor ((b.toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
            }
        }
        return (crc and 0xFFFF).toString(16).uppercase(Locale.US).padStart(4, '0')
    }
}
