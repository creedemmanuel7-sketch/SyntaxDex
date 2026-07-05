package studio.credson.syntaxdex.domain.srs

object SRSAlgorithm {

    private val INTERVAL_DAYS = mapOf(
        0 to 1L,
        1 to 1L,
        2 to 3L,
        3 to 7L,
        4 to 14L,
        5 to 30L
    )

    fun computeNextReview(currentMastery: Int, wasCorrect: Boolean): Pair<Int, Long> {
        val newMastery = if (wasCorrect) {
            (currentMastery + 1).coerceAtMost(5)
        } else {
            (currentMastery - 1).coerceAtLeast(0)
        }
        val daysUntilReview = INTERVAL_DAYS[newMastery] ?: 1L
        val nextReviewDate = System.currentTimeMillis() +
            (daysUntilReview * 24 * 60 * 60 * 1000L)
        return Pair(newMastery, nextReviewDate)
    }

    fun computeXP(wasCorrect: Boolean, isNewCapture: Boolean): Int = when {
        isNewCapture && wasCorrect -> 10
        wasCorrect -> 5
        else -> 0
    }
}
