package com.morningvoca.app.data

/** Ported 1:1 from the 모닝보카.dc.html prototype's default TOEIC word list. */
object SeedWords {
    // Listed in prototype array order (index 0 = "abundant" first);
    // sortOrder is assigned so ORDER BY sortOrder DESC reproduces that same order.
    private val raw: List<Triple<String, String, Pair<String, List<String>>>> = listOf(
        Triple("abundant", "풍부한", "형용사" to listOf("많은")),
        Triple("accelerate", "가속하다", "동사" to listOf("빨라지다")),
        Triple("ambiguous", "모호한", "형용사" to listOf("애매한")),
        Triple("benevolent", "자비로운", "형용사" to listOf("인자한")),
        Triple("collaborate", "협력하다", "동사" to listOf("협업하다")),
        Triple("catastrophe", "재앙", "명사" to listOf("참사")),
        Triple("diligent", "부지런한", "형용사" to listOf("근면한")),
        Triple("eloquent", "유창한", "형용사" to listOf("능변의")),
        Triple("feasible", "실현 가능한", "형용사" to listOf("가능한")),
        Triple("genuine", "진짜의", "형용사" to listOf("진실한")),
        Triple("hinder", "방해하다", "동사" to listOf("막다")),
        Triple("inevitable", "불가피한", "형용사" to listOf("필연적인")),
        Triple("jeopardize", "위태롭게 하다", "동사" to listOf("위협하다")),
        Triple("lucrative", "수익성 있는", "형용사" to listOf("돈벌이가 되는")),
        Triple("meticulous", "꼼꼼한", "형용사" to listOf("세심한")),
        Triple("negotiate", "협상하다", "동사" to emptyList()),
        Triple("obsolete", "구식의", "형용사" to listOf("낡은")),
        Triple("plausible", "그럴듯한", "형용사" to listOf("타당한")),
        Triple("quota", "할당량", "명사" to listOf("정량")),
        Triple("reimburse", "상환하다", "동사" to listOf("환급하다")),
        Triple("subsidiary", "자회사", "명사" to listOf("계열사")),
        Triple("tentative", "잠정적인", "형용사" to listOf("임시의")),
        Triple("unanimous", "만장일치의", "형용사" to emptyList()),
        Triple("versatile", "다재다능한", "형용사" to listOf("다용도의")),
        Triple("although", "비록 ~이지만", "접속사" to listOf("그럼에도")),
        Triple("whereas", "반면에", "접속사" to listOf("~인데 반해")),
        Triple("despite", "~에도 불구하고", "전치사" to listOf("그럼에도 불구하고")),
        Triple("regarding", "~에 관하여", "전치사" to listOf("~에 관해서")),
    )

    fun build(): List<Word> {
        val count = raw.size
        return raw.mapIndexed { index, (english, meaning, posSyn) ->
            Word(
                english = english,
                meaning = meaning,
                pos = posSyn.first,
                starred = english in setOf("accelerate", "ambiguous", "catastrophe"),
                synonyms = posSyn.second,
                sortOrder = (count - index).toLong(),
            )
        }
    }
}
