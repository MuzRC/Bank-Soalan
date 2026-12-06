package com.muz.banksoalan.data

import android.content.Context
import com.muz.banksoalan.model.QuestionBank
import com.muz.banksoalan.model.QuizQuestion
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class QuestionRepository(private val context: Context) {
    private val appContext = context.applicationContext
    private val shufflePrefs = appContext.getSharedPreferences(PREFS_SHUFFLE_BAG, Context.MODE_PRIVATE)

    fun getOverrideFile(relativePath: String): File {
        return File(File(appContext.filesDir, "bank_soalan"), relativePath)
    }

    fun hasOverride(relativePath: String): Boolean {
        val file = getOverrideFile(relativePath)
        return file.exists() && file.length() > 0L
    }

    fun loadQuestionBank(relativePath: String): QuestionBank {
        val overrideFile = getOverrideFile(relativePath)
        if (overrideFile.exists() && overrideFile.length() > 0L) {
            try {
                val raw = overrideFile.readText(Charsets.UTF_8)
                return parseQuestionBank(raw, sourceLabel = "Kemaskini Tempatan")
            } catch (_: Exception) {
                // Sandaran ke assets jika fail tempatan rosak
            }
        }

        val assetRaw = appContext.assets.open("bank_soalan/$relativePath")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        return parseQuestionBank(assetRaw, sourceLabel = "Bank Asal")
    }

    fun parseQuestionBank(rawJson: String, sourceLabel: String = "JSON"): QuestionBank {
        val root = JSONObject(rawJson)
        val kategori = root.optString("kategori", "umum")
        val subKategori = root.optString("sub_kategori", "kuiz")
        val tajuk = root.optString("tajuk", "Bank Soalan")
        val arr = root.getJSONArray("soalan")
        val questions = mutableListOf<QuizQuestion>()

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val pilihanArr = obj.getJSONArray("pilihan")
            val pilihanList = mutableListOf<String>()
            for (j in 0 until pilihanArr.length()) {
                pilihanList.add(pilihanArr.getString(j))
            }
            val ansIdx = obj.getInt("jawapan_index")
            if (pilihanList.size >= 2 && ansIdx in 0 until pilihanList.size) {
                questions.add(
                    QuizQuestion(
                        id = obj.getString("id"),
                        tahap = obj.optInt("tahap", 1),
                        soalan = obj.getString("soalan"),
                        pilihan = pilihanList,
                        jawapanIndex = ansIdx,
                        notaIlmu = obj.optString("nota_ilmu", "")
                    )
                )
            }
        }

        return QuestionBank(
            kategori = kategori,
            subKategori = subKategori,
            tajuk = tajuk,
            soalan = questions,
            sourceLabel = sourceLabel
        )
    }

    /**
     * Sistem Shuffle Bag (Anti-Ulang):
     * Memilih soalan yang belum dijawab oleh profil ini terlebih dahulu.
     * Apabila semua soalan telah dijawab, beg akan ditetapkan semula secara automatik.
     */
    fun drawQuestionsForSession(
        profileId: String,
        subCategoryId: String,
        allQuestions: List<QuizQuestion>,
        requestedCount: Int
    ): List<QuizQuestion> {
        if (allQuestions.isEmpty()) return emptyList()
        val targetCount = requestedCount.coerceAtMost(allQuestions.size)
        val usedIds = loadUsedIds(profileId, subCategoryId).toMutableSet()

        val unseen = allQuestions.filter { it.id !in usedIds }.shuffled()
        val chosen = mutableListOf<QuizQuestion>()
        chosen.addAll(unseen.take(targetCount))

        if (chosen.size < targetCount) {
            // Semua soalan belum dijawab sudah habis -> reset beg dan tambah baki tanpa ulang dalam sesi sama
            val chosenIds = chosen.map { it.id }.toSet()
            val refillPool = allQuestions.filter { it.id !in chosenIds }.shuffled()
            chosen.addAll(refillPool.take(targetCount - chosen.size))
            clearUsedIds(profileId, subCategoryId)
        }

        return chosen.shuffled()
    }

    fun markQuestionAnswered(profileId: String, subCategoryId: String, questionId: String) {
        val current = loadUsedIds(profileId, subCategoryId).toMutableSet()
        current.add(questionId)
        saveUsedIds(profileId, subCategoryId, current)
    }

    fun getRemainingUnseenCount(
        profileId: String,
        subCategoryId: String,
        allQuestions: List<QuizQuestion>
    ): Int {
        val usedIds = loadUsedIds(profileId, subCategoryId)
        return allQuestions.count { it.id !in usedIds }
    }

    private fun bagKey(profileId: String, subCategoryId: String): String {
        return "bag_${profileId}_${subCategoryId}"
    }

    private fun loadUsedIds(profileId: String, subCategoryId: String): Set<String> {
        val raw = shufflePrefs.getString(bagKey(profileId, subCategoryId), null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            val set = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                set.add(arr.getString(i))
            }
            set
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun saveUsedIds(profileId: String, subCategoryId: String, ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        shufflePrefs.edit().putString(bagKey(profileId, subCategoryId), arr.toString()).apply()
    }

    private fun clearUsedIds(profileId: String, subCategoryId: String) {
        shufflePrefs.edit().remove(bagKey(profileId, subCategoryId)).apply()
    }

    companion object {
        private const val PREFS_SHUFFLE_BAG = "bank_soalan_shuffle_bag_prefs"
    }
}
