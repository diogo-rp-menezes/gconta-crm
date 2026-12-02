package br.com.gconta.crm.core

import android.util.Patterns
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * CNPJ VisualTransformation: formats up to 14 numeric digits as 00.000.000/0000-00
 */
class CnpjVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(14)
        val formatted = buildString {
            digits.forEachIndexed { index, ch ->
                when (index) {
                    2, 5 -> append('.').append(ch)
                    8 -> append('/').append(ch)
                    12 -> append('-').append(ch)
                    else -> append(ch)
                }
            }
        }
        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return when {
                    clamped <= 2 -> clamped
                    clamped <= 5 -> clamped + 1
                    clamped <= 8 -> clamped + 2
                    clamped <= 12 -> clamped + 3
                    else -> clamped + 4
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitCount = 0
                for (i in 0 until clamped) {
                    if (formatted[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetTranslator)
    }
}

/**
 * Brazilian Phone VisualTransformation: formats 10 or 11 digits as (00) 0000-0000 or (00) 00000-0000
 */
class BrazilPhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(11)
        val isMobile = digits.length > 10
        val formatted = buildString {
            digits.forEachIndexed { index, ch ->
                when {
                    index == 0 -> append('(').append(ch)
                    index == 2 -> append(") ").append(ch)
                    isMobile && index == 7 -> append('-').append(ch)
                    !isMobile && index == 6 -> append('-').append(ch)
                    else -> append(ch)
                }
            }
        }
        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                if (clamped == 0) return 0
                val hyphenIdx = if (isMobile) 7 else 6
                return when {
                    clamped <= 2 -> clamped + 1
                    clamped <= hyphenIdx -> clamped + 3
                    else -> clamped + 4
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitCount = 0
                for (i in 0 until clamped) {
                    if (formatted[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetTranslator)
    }
}

/**
 * CNAE VisualTransformation: formats up to 7 numeric digits as 0000-0/00
 */
class CnaeVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(7)
        val formatted = buildString {
            digits.forEachIndexed { index, ch ->
                when (index) {
                    4 -> append('-').append(ch)
                    5 -> append('/').append(ch)
                    else -> append(ch)
                }
            }
        }
        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return when {
                    clamped <= 4 -> clamped
                    clamped == 5 -> clamped + 1
                    else -> clamped + 2
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitCount = 0
                for (i in 0 until clamped) {
                    if (formatted[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetTranslator)
    }
}

/**
 * CEP VisualTransformation: formats up to 8 numeric digits as 00000-000
 */
class CepVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(8)
        val formatted = buildString {
            digits.forEachIndexed { index, ch ->
                if (index == 5) append('-').append(ch) else append(ch)
            }
        }
        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return if (clamped <= 5) clamped else (clamped + 1).coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitCount = 0
                for (i in 0 until clamped) {
                    if (formatted[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetTranslator)
    }
}

/**
 * Date (dd/MM/yyyy) VisualTransformation: formats up to 8 digits as 00/00/0000
 */
class DateBrVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(8)
        val formatted = buildString {
            digits.forEachIndexed { index, ch ->
                when (index) {
                    2, 4 -> append('/').append(ch)
                    else -> append(ch)
                }
            }
        }
        val offsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return when {
                    clamped <= 2 -> clamped
                    clamped <= 4 -> clamped + 1
                    else -> clamped + 2
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digitCount = 0
                for (i in 0 until clamped) {
                    if (formatted[i].isDigit()) digitCount++
                }
                return digitCount.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetTranslator)
    }
}

object InputValidators {
    val BRAZILIAN_UFS = listOf(
        "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
        "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
        "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    )

    fun formatCnpj(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(14)
        if (digits.isEmpty()) return ""
        return buildString {
            digits.forEachIndexed { index, ch ->
                when (index) {
                    2, 5 -> append('.').append(ch)
                    8 -> append('/').append(ch)
                    12 -> append('-').append(ch)
                    else -> append(ch)
                }
            }
        }
    }

    fun formatPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(11)
        if (digits.isEmpty()) return ""
        val isMobile = digits.length > 10
        return buildString {
            digits.forEachIndexed { index, ch ->
                when {
                    index == 0 -> append('(').append(ch)
                    index == 2 -> append(") ").append(ch)
                    isMobile && index == 7 -> append('-').append(ch)
                    !isMobile && index == 6 -> append('-').append(ch)
                    else -> append(ch)
                }
            }
        }
    }

    fun formatCnae(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(7)
        if (digits.isEmpty()) return ""
        return buildString {
            digits.forEachIndexed { index, ch ->
                when (index) {
                    4 -> append('-').append(ch)
                    5 -> append('/').append(ch)
                    else -> append(ch)
                }
            }
        }
    }

    fun formatCep(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(8)
        if (digits.isEmpty()) return ""
        return buildString {
            digits.forEachIndexed { index, ch ->
                if (index == 5) append('-').append(ch) else append(ch)
            }
        }
    }

    fun formatDateBr(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(8)
        if (digits.isEmpty()) return ""
        return buildString {
            digits.forEachIndexed { index, ch ->
                when (index) {
                    2, 4 -> append('/').append(ch)
                    else -> append(ch)
                }
            }
        }
    }

    fun isValidCompanyName(name: String): Boolean =
        name.trim().length in 2..120

    /**
     * Validates Brazilian CNPJ using official Modulo-11 check digits when 14 digits are provided.
     * Rejects partial inputs (1..13 digits) and repeated-digit sequences (e.g. 00000000000000).
     */
    fun isValidCnpj(rawDigits: String, allowBlank: Boolean = false): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        if (digits.length != 14) return false
        if (digits.all { it == digits[0] }) return false

        val weights1 = intArrayOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
        val weights2 = intArrayOf(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)

        val sum1 = (0 until 12).sumOf { (digits[it] - '0') * weights1[it] }
        val mod1 = sum1 % 11
        val dv1 = if (mod1 < 2) 0 else 11 - mod1
        if ((digits[12] - '0') != dv1) return false

        val sum2 = (0 until 13).sumOf { (digits[it] - '0') * weights2[it] }
        val mod2 = sum2 % 11
        val dv2 = if (mod2 < 2) 0 else 11 - mod2
        return (digits[13] - '0') == dv2
    }

    fun isValidEmail(email: String, allowBlank: Boolean = true): Boolean {
        val clean = email.trim()
        if (clean.isEmpty()) return allowBlank
        return Patterns.EMAIL_ADDRESS.matcher(clean).matches()
    }

    fun isValidPhone(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        return digits.length in 10..11
    }

    fun isValidCnae(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        return digits.length == 7
    }

    fun isValidCep(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        return digits.length == 8
    }

    fun isValidIbgeCode(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        return digits.length == 7
    }

    fun isValidUf(uf: String, allowBlank: Boolean = false): Boolean {
        val clean = uf.trim().uppercase()
        if (clean.isEmpty()) return allowBlank
        return clean in BRAZILIAN_UFS
    }

    fun isValidFpas(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        return digits.length == 3
    }

    fun isValidTerceiros(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        return digits.length == 4
    }

    fun isValidDateBr(rawDigits: String, allowBlank: Boolean = true): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.isEmpty()) return allowBlank
        if (digits.length != 8) return false
        val day = digits.substring(0, 2).toIntOrNull() ?: return false
        val month = digits.substring(2, 4).toIntOrNull() ?: return false
        val year = digits.substring(4, 8).toIntOrNull() ?: return false
        return day in 1..31 && month in 1..12 && year in 2000..2100
    }

    fun parseCurrencyAmount(raw: String): Double? {
        val normalized = raw.trim().replace(",", ".")
        return normalized.toDoubleOrNull()?.takeIf { it >= 0.0 }
    }

    fun parseFapFator(raw: String): Double? {
        val normalized = raw.trim().replace(",", ".")
        return normalized.toDoubleOrNull()?.takeIf { it in 0.5..2.0 }
    }
}
