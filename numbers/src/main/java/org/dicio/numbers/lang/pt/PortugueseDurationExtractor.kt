package org.dicio.numbers.lang.pt

import org.dicio.numbers.parser.lexer.TokenStream
import org.dicio.numbers.unit.Duration
import org.dicio.numbers.util.DurationExtractorUtils

class PortugueseDurationExtractor internal constructor(
    private val ts: TokenStream,
    private val numberExtractor: PortugueseNumberExtractor
) {

    fun duration(): Duration? {
        val duration = DurationExtractorUtils(ts, numberExtractor::numberNoOrdinal).duration()
            ?: return null
        val lastUnit = ts[-1].asDurationToken
        if (lastUnit == null || !isFollowedByHalf()) {
            return duration
        }

        // e.g. "uma hora e meia", "dois minutos e meio": half of the last unit is added
        val half = ts[1].number!!
        ts.movePositionForwardBy(2)
        val durationWithHalf = duration.plus(lastUnit.durationMultiplier.multiply(half))

        // e.g. "uma hora e meia e dez minutos": the duration may go on after the half
        val followingDuration = ts.tryOrSkipCategory("ignore", true, ::duration)
        return followingDuration?.let { durationWithHalf.plus(it) } ?: durationWithHalf
    }

    private fun isFollowedByHalf(): Boolean {
        return ts[0].isValue(CONJUNCTION)
                && ts[1].hasCategory("half")
                && !ts[2].hasCategory("suffix_multiplier") // e.g. not "e meia dúzia"
    }

    companion object {
        private const val CONJUNCTION = "e"
    }
}
