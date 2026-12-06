package com.muz.banksoalan.model

data class QuizQuestion(
    val id: String,
    val tahap: Int,
    val soalan: String,
    val pilihan: List<String>,
    val jawapanIndex: Int,
    val notaIlmu: String,
    val gambar: String? = null
)

data class QuestionBank(
    val kategori: String,
    val subKategori: String,
    val tajuk: String,
    val soalan: List<QuizQuestion>,
    val sourceLabel: String
)

data class QuizSessionConfig(
    val questionCount: Int = 10,
    val timerEnabled: Boolean = true,
    val secondsPerQuestion: Int = 30
)

data class QuizSessionSummary(
    val totalQuestions: Int,
    val correctCount: Int,
    val bestStreak: Int,
    val starsEarned: Int
)
