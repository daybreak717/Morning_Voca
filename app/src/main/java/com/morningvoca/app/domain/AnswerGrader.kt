package com.morningvoca.app.domain

/**
 * Ported 1:1 from the isAnswerCorrect() fuzzy matcher validated in the
 * 모닝보카.dc.html prototype: strips whitespace/punctuation and common Korean
 * suffixes, then accepts an exact stem match or a substantial substring match
 * against the meaning or any listed synonym.
 */
object AnswerGrader {
    private val stripChars = Regex("[\\s.,!?~·\"']")
    private val suffixPattern =
        Regex("(스럽다|스러운|스럽게|하다|되다|하게|한|히|는|은|을|를|이|가|와|과|의|도)$")

    private val meaningSeparator = Regex("[,;/、]")

    private fun normalize(s: String) = stripChars.replace(s.trim().lowercase(), "")
    private fun stem(s: String) = suffixPattern.replace(normalize(s), "")

    fun isCorrect(userAnswer: String, meaning: String, synonyms: List<String>): Boolean {
        val userStem = stem(userAnswer)
        if (userStem.isEmpty()) return false
        val candidates = meaning.split(meaningSeparator).filter { it.isNotBlank() } + synonyms
        return candidates.any { candidate ->
            val cStem = stem(candidate)
            if (cStem.isEmpty()) return@any false
            if (userStem == cStem) return@any true
            val shorter: String
            val longer: String
            if (userStem.length <= cStem.length) {
                shorter = userStem; longer = cStem
            } else {
                shorter = cStem; longer = userStem
            }
            shorter.length >= 2 && longer.contains(shorter)
        }
    }
}
