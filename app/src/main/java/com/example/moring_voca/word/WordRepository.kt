package com.example.moring_voca.word

object WordRepository {

    val words = listOf(
        Word("apple", "사과"),
        Word("book", "책"),
        Word("water", "물"),
        Word("sleep", "잠"),
        Word("study", "공부하다")
    )

    fun getRandomWord(): Word {
        return words.random()
    }
}
