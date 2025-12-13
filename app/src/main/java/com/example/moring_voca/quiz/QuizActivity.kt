package com.example.moring_voca.quiz

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.moring_voca.R
import com.example.moring_voca.word.Word
import com.example.moring_voca.word.WordRepository

class QuizActivity : ComponentActivity() {

    private lateinit var currentWord: Word

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        val tvWord = findViewById<TextView>(R.id.tvWord)
        val etAnswer = findViewById<EditText>(R.id.etAnswer)
        val btnCheck = findViewById<Button>(R.id.btnCheck)

        currentWord = WordRepository.getRandomWord()
        tvWord.text = currentWord.word

        btnCheck.setOnClickListener {
            val input = etAnswer.text.toString().trim()
            if (input == currentWord.meaning) {
                Toast.makeText(this, "정답입니다 🎉", Toast.LENGTH_SHORT).show()
                finish() // 다음 단계에서 알람 해제로 연결
            } else {
                Toast.makeText(this, "오답이에요 😅 다시 시도!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
