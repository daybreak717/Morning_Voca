package com.morningvoca.app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerGraderTest {
    @Test fun exactMatch() = assertTrue(AnswerGrader.isCorrect("부지런한", "부지런한", emptyList()))

    @Test fun suffixIsIgnored() = assertTrue(AnswerGrader.isCorrect("부지런", "부지런한", emptyList()))

    @Test fun commaSeparatedMeaningsAcceptAny() {
        assertTrue(AnswerGrader.isCorrect("근면한", "부지런한, 근면한", emptyList()))
        assertTrue(AnswerGrader.isCorrect("부지런한", "부지런한, 근면한", emptyList()))
    }

    @Test fun synonymListIsAccepted() = assertTrue(AnswerGrader.isCorrect("성실한", "부지런한", listOf("성실한")))

    @Test fun unrelatedAnswerIsRejected() = assertFalse(AnswerGrader.isCorrect("게으른", "부지런한, 근면한", emptyList()))

    @Test fun blankAnswerIsRejected() = assertFalse(AnswerGrader.isCorrect("  ", "부지런한", emptyList()))
}
