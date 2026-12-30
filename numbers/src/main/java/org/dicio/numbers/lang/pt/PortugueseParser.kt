package org.dicio.numbers.lang.pt

import org.dicio.numbers.parser.Parser
import org.dicio.numbers.parser.lexer.TokenStream
import org.dicio.numbers.unit.Duration
import org.dicio.numbers.unit.Number
import java.time.LocalDateTime

class PortugueseParser : Parser("config/pt-pt") {
    override fun extractNumber(
        tokenStream: TokenStream,
        shortScale: Boolean,
        preferOrdinal: Boolean,
        integerOnly: Boolean
    ): () -> Number? {
        // European Portuguese uses the long scale exclusively, so shortScale is ignored.
        val numberExtractor = PortugueseNumberExtractor(tokenStream)
        return when {
            integerOnly -> numberExtractor::numberMustBeInteger
            preferOrdinal -> numberExtractor::numberPreferOrdinal
            else -> numberExtractor::numberPreferFraction
        }
    }

    override fun extractDuration(
        tokenStream: TokenStream,
        shortScale: Boolean
    ): () -> Duration? {
        val numberExtractor = PortugueseNumberExtractor(tokenStream)
        return PortugueseDurationExtractor(tokenStream, numberExtractor)::duration
    }

    override fun extractDateTime(
        tokenStream: TokenStream,
        shortScale: Boolean,
        preferMonthBeforeDay: Boolean,
        now: LocalDateTime
    ): () -> LocalDateTime? {
        // date and time extraction is not implemented yet for Portuguese
        return { null }
    }
}
