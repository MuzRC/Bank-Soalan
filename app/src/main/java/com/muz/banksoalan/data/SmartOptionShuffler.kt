package com.muz.banksoalan.data

import com.muz.banksoalan.model.QuizQuestion
import kotlin.random.Random

/**
 * Enjin Smart Shuffle pilihan jawapan untuk setiap pusingan kuiz.
 *
 * Prinsip keselamatan:
 * 1. Mengikat setiap teks pilihan dengan indeks asalnya sebelum dirombak supaya
 *    [QuizQuestion.jawapanIndex] sentiasa 100% sepadan dengan jawapan tepat.
 * 2. Skip rombak jika mana-mana pilihan merujuk huruf kedudukan (cth. "A dan B",
 *    "Pilihan B dan C sahaja", "Both A and B") tanpa mengganggu kes biasa seperti
 *    "Not B, A, dan G" atau "Kedua-duanya sama berat".
 * 3. Kunci pilihan terakhir di bawah (pin last) jika ia frasa pengumpul seperti
 *    "Semua di atas", "Tiada di atas", "All of the above", atau "None of the above",
 *    dan rombak pilihan lain di atasnya sahaja.
 */
object SmartOptionShuffler {

    private val POSITIONAL_LETTER_REF_REGEX = Regex(
        pattern = """^(?:(?:pilihan|jawapan|kedua-dua(?:nya)?|both|options?|answers?)\s+)?[A-D](?:\s*,\s*[A-D])*(?:\s*,?\s*(?:dan|atau|&|and|or)\s+[A-D])(?:\s+(?:sahaja|only))?\.?$""",
        option = RegexOption.IGNORE_CASE
    )

    private val PIN_LAST_OPTION_REGEX = Regex(
        pattern = """^(?:(?:semua|tiada(?:\s+satu\s+pun)?|bukan\s+mana-mana)(?:\s+(?:jawapan|pilihan|pernyataan|fakta|yang))?\s+di\s+atas(?:\s+(?:adalah\s+)?(?:betul|benar|tepat|salah))?|tiada(?:\s+satu\s+pun)?\s+(?:jawapan|pilihan)\s+yang\s+(?:betul|tepat)|(?:all|none)\s+(?:of\s+)?(?:the\s+above|of\s+these)(?:\s+(?:are|is)\s+(?:correct|true))?)\.?$""",
        option = RegexOption.IGNORE_CASE
    )

    fun shuffle(
        question: QuizQuestion,
        random: Random = Random.Default
    ): QuizQuestion {
        val options = question.pilihan
        if (options.size < 2) return question
        if (question.jawapanIndex !in options.indices) return question

        // Peraturan 1: Skip rombak jika ada rujukan huruf kedudukan (A/B/C/D)
        if (options.any { POSITIONAL_LETTER_REF_REGEX.matches(it.trim()) }) {
            return question
        }

        val indexedOptions = options.mapIndexed { idx, text -> idx to text }

        // Peraturan 2: Kunci pilihan terakhir jika ia frasa "Semua/Tiada di atas"
        val shouldPinLast = options.size >= 3 &&
            PIN_LAST_OPTION_REGEX.matches(options.last().trim())

        val reordered = if (shouldPinLast) {
            indexedOptions.dropLast(1).shuffled(random) + indexedOptions.last()
        } else {
            indexedOptions.shuffled(random)
        }

        val newAnswerIndex = reordered.indexOfFirst { it.first == question.jawapanIndex }
        if (newAnswerIndex !in reordered.indices) return question

        return question.copy(
            pilihan = reordered.map { it.second },
            jawapanIndex = newAnswerIndex
        )
    }

    fun shuffleAll(
        questions: List<QuizQuestion>,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        return questions.map { shuffle(it, random) }
    }
}
