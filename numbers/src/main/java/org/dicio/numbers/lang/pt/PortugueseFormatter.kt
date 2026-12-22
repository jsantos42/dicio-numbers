package org.dicio.numbers.lang.pt

import org.dicio.numbers.formatter.Formatter
import org.dicio.numbers.unit.MixedFraction
import org.dicio.numbers.util.Utils
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

class PortugueseFormatter : Formatter("config/pt-pt") {

    override fun niceNumber(mixedFraction: MixedFraction, speech: Boolean): String {
        if (speech) {
            val sign = if (mixedFraction.negative) "menos " else ""
            if (mixedFraction.numerator == 0) {
                return sign + pronouncePositive(mixedFraction.whole, false)
            }

            val plural = mixedFraction.numerator != 1
            val numeratorString = pronouncePositive(mixedFraction.numerator.toLong(), false)
            val denominatorString = formatFractionDenominator(mixedFraction.denominator, plural)

            return if (mixedFraction.whole == 0L) {
                "$sign$numeratorString $denominatorString"
            } else if (mixedFraction.numerator == 1 && mixedFraction.denominator == 2) {
                // e.g. "um e meio", not "um e um meio"
                sign + pronouncePositive(mixedFraction.whole, false) + " e meio"
            } else {
                (sign + pronouncePositive(mixedFraction.whole, false)
                        + " e " + numeratorString + " " + denominatorString)
            }
        } else {
            return niceNumberNotSpeech(mixedFraction)
        }
    }

    private fun formatFractionDenominator(denominator: Int, plural: Boolean): String {
        if (denominator > LARGEST_ORDINAL_DENOMINATOR && !isPowerOfTen(denominator)) {
            // Portuguese context: other denominators are followed by the invariable word "avos"
            return pronouncePositive(denominator.toLong(), false) + " avos"
        }

        val singular = when (denominator) {
            2 -> "meio"
            3 -> "terço"
            else -> pronouncePositive(denominator.toLong(), true)
        }
        return if (plural) singular + "s" else singular
    }

    private fun isPowerOfTen(value: Int): Boolean {
        if (value < 100) return false
        var n = value
        while (n % 10 == 0) {
            n /= 10
        }
        return n == 1
    }

    override fun pronounceNumber(number: Double, places: Int, shortScale: Boolean, scientific: Boolean, ordinal: Boolean): String {
        if (number == Double.POSITIVE_INFINITY) return "infinito"
        if (number == Double.NEGATIVE_INFINITY) return "menos infinito"
        if (java.lang.Double.isNaN(number)) return "não é um número"

        if (scientific || abs(number) >= 9223372036854775808.0) {
            val scientificFormatted = String.format(Locale.ENGLISH, "%E", number)
            val parts = scientificFormatted.split("E".toRegex(), limit = 2).toTypedArray()
            val power = parts[1].toInt().toDouble()
            if (power != 0.0) {
                val n = parts[0].toDouble()
                return String.format(
                    "%s vezes dez elevado a %s",
                    pronounceNumber(n, places, shortScale, false, false),
                    pronounceNumber(power, places, shortScale, false, false)
                )
            }
        }

        val result = StringBuilder()
        var varNumber = number
        if (varNumber < 0) {
            varNumber = -varNumber
            if (places != 0 || varNumber >= 0.5) result.append("menos ")
        }

        val realPlaces = Utils.decimalPlacesNoFinalZeros(varNumber, places)
        val numberIsWhole = realPlaces == 0
        val numberLong = varNumber.toLong() + (if (varNumber % 1 >= 0.5 && numberIsWhole) 1 else 0)

        result.append(pronouncePositive(numberLong, ordinal && numberIsWhole))

        if (realPlaces > 0) {
            if (result.toString() == "menos " || result.isEmpty()) result.append("zero")
            // Portuguese context: "vírgula" is the standard decimal separator
            result.append(" vírgula")
            val fractionalPart = String.format(Locale.ENGLISH, "%." + realPlaces + "f", varNumber % 1)
            for (i in 2 until fractionalPart.length) {
                result.append(" ")
                result.append(NUMBER_NAMES[(fractionalPart[i].code - '0'.code).toLong()])
            }
        }
        return result.toString()
    }

    private fun pronouncePositive(n: Long, ordinal: Boolean): String {
        if (ordinal) {
            if (n == 0L) return "zero"
            ORDINAL_NAMES[n]?.let { return it }
            return when {
                n >= TRILLION -> pronounceScaleOrdinal(n, TRILLION, "trilionésimo")
                n >= BILLION -> pronounceScaleOrdinal(n, BILLION, "bilionésimo")
                n >= MILLION -> pronounceScaleOrdinal(n, MILLION, "milionésimo")
                n >= THOUSAND -> pronounceScaleOrdinal(n, THOUSAND, "milésimo")
                n >= 100L -> buildString {
                    append(ORDINAL_HUNDREDS[n / 100 * 100])
                    val rem = n % 100
                    if (rem > 0) append(" ").append(pronouncePositive(rem, true))
                }
                else -> buildString {
                    append(ORDINAL_TENS[n / 10 * 10])
                    val rem = n % 10
                    if (rem > 0) append(" ").append(pronouncePositive(rem, true))
                }
            }
        }

        NUMBER_NAMES[n]?.let { return it }
        return when {
            n >= TRILLION -> pronounceScaleCardinal(n, TRILLION, "trilião", "triliões")
            n >= BILLION -> pronounceScaleCardinal(n, BILLION, "bilião", "biliões")
            n >= MILLION -> pronounceScaleCardinal(n, MILLION, "milhão", "milhões")
            n >= THOUSAND -> buildString {
                val q = n / THOUSAND
                if (q == 1L) {
                    append("mil")
                } else {
                    append(pronouncePositive(q, false)).append(" mil")
                }
                appendRemainder(this, n % THOUSAND)
            }
            n >= 100L -> buildString {
                append(HUNDRED_NAMES[n / 100 * 100])
                val rem = n % 100
                if (rem > 0) append(" e ").append(pronouncePositive(rem, false))
            }
            else -> buildString {
                append(NUMBER_NAMES[n / 10 * 10])
                val rem = n % 10
                if (rem > 0) append(" e ").append(pronouncePositive(rem, false))
            }
        }
    }

    private fun pronounceScaleCardinal(n: Long, scale: Long, singular: String, plural: String): String {
        val q = n / scale
        return buildString {
            if (q == 1L) {
                append("um ").append(singular)
            } else {
                append(pronouncePositive(q, false)).append(" ").append(plural)
            }
            appendRemainder(this, n % scale)
        }
    }

    private fun appendRemainder(result: StringBuilder, remainder: Long) {
        if (remainder > 0) {
            result.append(conjunctionBefore(remainder)).append(pronouncePositive(remainder, false))
        }
    }

    // Portuguese context: groups are joined with "e" only before the last non-zero group, and
    // only if it is below one hundred or a round hundred, e.g. "mil e duzentos", "mil e um",
    // "um milhão e duzentos mil", but "dois mil trezentos e quarenta e cinco".
    private fun conjunctionBefore(remainder: Long): String {
        var significantPart = remainder
        while (significantPart % THOUSAND == 0L) {
            significantPart /= THOUSAND
        }
        val isSingleGroup = significantPart < THOUSAND
        val isBelowHundredOrRound = significantPart < 100 || significantPart % 100 == 0L
        return if (isSingleGroup && isBelowHundredOrRound) " e " else " "
    }

    private fun pronounceScaleOrdinal(n: Long, scale: Long, ordinalSuffix: String): String {
        val q = n / scale
        val rem = n % scale
        // e.g. "milésimo", "dois milésimo vigésimo quinto"
        val scaleOrdinal = if (q == 1L) ordinalSuffix else "${pronouncePositive(q, false)} $ordinalSuffix"
        return if (rem == 0L) scaleOrdinal else "$scaleOrdinal ${pronouncePositive(rem, true)}"
    }

    // Portuguese context: "um", "dois" and the hundreds agree with feminine nouns (e.g. "hora"),
    // unless they refer to a scale word, which is always masculine (e.g. "dois milhões").
    private fun pronounceFeminine(n: Long): String {
        val words = pronouncePositive(n, false).split(" ")
        val lastScaleWord = words.indexOfLast { it in MASCULINE_SCALE_WORDS }
        return words.mapIndexed { i, word ->
            if (i > lastScaleWord) FEMININE_NAMES[word] ?: word else word
        }.joinToString(" ")
    }

    override fun niceTime(time: LocalTime, speech: Boolean, use24Hour: Boolean, showAmPm: Boolean): String {
        if (speech) {
            return if (use24Hour) {
                niceTime24HourSpeech(time)
            } else {
                niceTime12HourSpeech(time, showAmPm)
            }
        } else {
            if (use24Hour) {
                return time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH))
            } else {
                val result = time.format(
                    DateTimeFormatter.ofPattern(
                        if (showAmPm) "K:mm a" else "K:mm",
                        Locale.ENGLISH
                    )
                )
                return if (result.startsWith("0:")) {
                    "12:" + result.substring(2)
                } else {
                    result
                }
            }
        }
    }

    private fun niceTime24HourSpeech(time: LocalTime): String {
        return when {
            time.minute != 0 -> pronounceFeminine(time.hour.toLong()) + " e " + pronouncePositive(time.minute.toLong(), false)
            time.hour == 1 -> "uma hora"
            else -> pronounceFeminine(time.hour.toLong()) + " horas"
        }
    }

    private fun niceTime12HourSpeech(time: LocalTime, showAmPm: Boolean): String {
        val result = StringBuilder()
        val displayedHour = if (time.minute == MINUTE_QUARTER_TO) (time.hour + 1) % 24 else time.hour
        result.append(getHourName12(displayedHour))
        when (time.minute) {
            0 -> if (!isNoonOrMidnight(displayedHour)) result.append(" em ponto")
            MINUTE_QUARTER_PAST -> result.append(" e um quarto")
            MINUTE_HALF_PAST -> result.append(" e meia")
            MINUTE_QUARTER_TO -> result.append(" menos um quarto")
            else -> result.append(" e ").append(pronouncePositive(time.minute.toLong(), false))
        }

        // "meio-dia" and "meia-noite" already tell the moment of the day
        if (showAmPm && !isNoonOrMidnight(displayedHour)) {
            when {
                time.hour < 6 -> result.append(" da madrugada")
                time.hour < 12 -> result.append(" da manhã")
                time.hour < 20 -> result.append(" da tarde")
                else -> result.append(" da noite")
            }
        }
        return result.toString()
    }

    private fun isNoonOrMidnight(hour: Int): Boolean {
        return hour % 12 == 0
    }

    private fun getHourName12(hour: Int): String {
        return when (hour) {
            0 -> "meia-noite"
            12 -> "meio-dia"
            else -> pronounceFeminine((hour % 12).toLong())
        }
    }

    override fun pronounceNumberDuration(number: Long): String {
        return pronouncePositive(number, false)
    }

    override fun pronounceNumberDuration(number: Long, unit: ChronoUnit): String {
        if (unit == ChronoUnit.HOURS) {
            return pronounceFeminine(number)
        }
        return pronounceNumberDuration(number)
    }

    companion object {
        private const val THOUSAND = 1_000L
        private const val MILLION = 1_000_000L
        private const val BILLION = 1_000_000_000_000L // long scale: bilião = 10^12
        private const val TRILLION = 1_000_000_000_000_000_000L // long scale: trilião = 10^18

        private const val LARGEST_ORDINAL_DENOMINATOR = 10 // décimo

        private const val MINUTE_QUARTER_PAST = 15
        private const val MINUTE_HALF_PAST = 30
        private const val MINUTE_QUARTER_TO = 45

        private val NUMBER_NAMES = mapOf(
            0L to "zero", 1L to "um", 2L to "dois", 3L to "três", 4L to "quatro", 5L to "cinco",
            6L to "seis", 7L to "sete", 8L to "oito", 9L to "nove", 10L to "dez",
            11L to "onze", 12L to "doze", 13L to "treze", 14L to "catorze", 15L to "quinze",
            16L to "dezasseis", 17L to "dezassete", 18L to "dezoito", 19L to "dezanove",
            20L to "vinte", 30L to "trinta", 40L to "quarenta", 50L to "cinquenta", 60L to "sessenta",
            70L to "setenta", 80L to "oitenta", 90L to "noventa", 100L to "cem"
        )
        // Portuguese context: Hundreds have special names, e.g. 500 is "quinhentos", not "cinco centos".
        private val HUNDRED_NAMES = mapOf(
            100L to "cento", 200L to "duzentos", 300L to "trezentos", 400L to "quatrocentos", 500L to "quinhentos",
            600L to "seiscentos", 700L to "setecentos", 800L to "oitocentos", 900L to "novecentos"
        )
        private val FEMININE_NAMES = mapOf(
            "um" to "uma", "dois" to "duas", "duzentos" to "duzentas", "trezentos" to "trezentas",
            "quatrocentos" to "quatrocentas", "quinhentos" to "quinhentas", "seiscentos" to "seiscentas",
            "setecentos" to "setecentas", "oitocentos" to "oitocentas", "novecentos" to "novecentas"
        )
        private val MASCULINE_SCALE_WORDS = setOf(
            "milhão", "milhões", "bilião", "biliões", "trilião", "triliões"
        )
        private val ORDINAL_NAMES = mapOf(
            1L to "primeiro", 2L to "segundo", 3L to "terceiro", 4L to "quarto", 5L to "quinto",
            6L to "sexto", 7L to "sétimo", 8L to "oitavo", 9L to "nono"
        )
        // Portuguese context: includes 10, so 11 to 19 are "décimo primeiro" ... "décimo nono".
        private val ORDINAL_TENS = mapOf(
            10L to "décimo", 20L to "vigésimo", 30L to "trigésimo", 40L to "quadragésimo", 50L to "quinquagésimo",
            60L to "sexagésimo", 70L to "septuagésimo", 80L to "octogésimo", 90L to "nonagésimo"
        )
        private val ORDINAL_HUNDREDS = mapOf(
            100L to "centésimo", 200L to "ducentésimo", 300L to "trecentésimo",
            400L to "quadringentésimo", 500L to "quingentésimo", 600L to "sexcentésimo",
            700L to "septingentésimo", 800L to "octingentésimo", 900L to "nongentésimo"
        )
    }
}
