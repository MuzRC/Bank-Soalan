package com.muz.banksoalan.model

data class SubCategoryStats(
    val totalCorrect: Int = 0,
    val bestStreak: Int = 0,
    val sessionsCompleted: Int = 0
)

data class PlayerProfile(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val claimedAchievementIds: Set<String> = emptySet(),
    val statsBySubCategory: Map<String, SubCategoryStats> = emptyMap()
)

enum class AchievementMetric {
    PROFILE_READY,
    TOTAL_CORRECT,
    BEST_STREAK,
    SESSIONS_COMPLETED
}

data class AchievementDef(
    val id: String,
    val subCategoryId: String,
    val title: String,
    val description: String,
    val medalEmoji: String,
    val medalName: String,
    val metric: AchievementMetric,
    val target: Int
)

object AvatarCatalog {
    val emojis: List<String> = listOf(
        "🦁", "🐼", "🦊", "🐰", "🐱", "🐯",
        "🦉", "🐧", "🦄", "🐝", "🌟", "🚀"
    )
}

object AchievementCatalog {
    val allAchievements: List<AchievementDef> = listOf(
        // --- AKIDAH ---
        AchievementDef("akidah_welcome", "akidah", "Langkah Pertama Akidah", "Sedia memulakan pengembaraan ilmu Akidah!", "🌱", "Tunas Iman", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("akidah_correct_10", "akidah", "Bintang Akidah", "Jawab 10 soalan Akidah dengan betul.", "⭐", "Bintang Akidah", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("akidah_streak_5", "akidah", "Pantas & Tepat", "Capai 5 jawapan betul berturut-turut dalam Akidah.", "🔥", "Api Semangat", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("akidah_sessions_3", "akidah", "Murid Rajin Akidah", "Tamatkan 3 sesi kuiz Akidah.", "🏆", "Piala Akidah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("akidah_correct_30", "akidah", "Juara Akidah", "Kumpul 30 jawapan betul dalam Akidah.", "👑", "Mahkota Akidah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- IBADAH ---
        AchievementDef("ibadah_welcome", "ibadah", "Langkah Pertama Ibadah", "Sedia belajar ilmu Ibadah dengan ceria!", "💧", "Titisan Wuduk", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("ibadah_correct_10", "ibadah", "Anak Soleh", "Jawab 10 soalan Ibadah dengan betul.", "🕌", "Lencana Solat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("ibadah_streak_5", "ibadah", "Tekun Beribadah", "Capai 5 jawapan betul berturut-turut dalam Ibadah.", "🌟", "Sinar Ibadah", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("ibadah_sessions_3", "ibadah", "Istiqamah Ibadah", "Tamatkan 3 sesi kuiz Ibadah.", "🏅", "Pingat Istiqamah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("ibadah_correct_30", "ibadah", "Juara Ibadah", "Kumpul 30 jawapan betul dalam Ibadah.", "👑", "Mahkota Ibadah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SIRAH ---
        AchievementDef("sirah_welcome", "sirah", "Pengembara Sirah", "Sedia meneroka kisah Nabi dan Rasul!", "🧭", "Kompas Sirah", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("sirah_correct_10", "sirah", "Pencinta Sirah", "Jawab 10 soalan Sirah dengan betul.", "📜", "Skrol Sirah", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("sirah_streak_5", "sirah", "Ingatan Tajam", "Capai 5 jawapan betul berturut-turut dalam Sirah.", "⚡", "Kilat Sejarah", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("sirah_sessions_3", "sirah", "Pengkaji Sirah", "Tamatkan 3 sesi kuiz Sirah.", "🏆", "Piala Sirah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("sirah_correct_30", "sirah", "Juara Sirah", "Kumpul 30 jawapan betul dalam Sirah.", "👑", "Mahkota Sirah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- ADAB & AKHLAK ---
        AchievementDef("adab_welcome", "adab", "Hati Mulia", "Sedia mengamalkan adab dan akhlak terpuji!", "🌸", "Bunga Adab", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("adab_correct_10", "adab", "Anak Berbudi", "Jawab 10 soalan Adab & Akhlak dengan betul.", "💖", "Lencana Budi", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("adab_streak_5", "adab", "Akhlak Terpuji", "Capai 5 jawapan betul berturut-turut dalam Adab.", "✨", "Kilauan Akhlak", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("adab_sessions_3", "adab", "Sahabat Baik", "Tamatkan 3 sesi kuiz Adab & Akhlak.", "🎖️", "Pingat Akhlak", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("adab_correct_30", "adab", "Ikon Adab", "Kumpul 30 jawapan betul dalam Adab & Akhlak.", "👑", "Mahkota Adab", AchievementMetric.TOTAL_CORRECT, 30),

        // --- AL-QURAN & JAWI ---
        AchievementDef("quran_jawi_welcome", "quran_jawi", "Celik Al-Quran & Jawi", "Sedia menguasai Al-Quran, Tajwid & Jawi!", "📖", "Kitab Ilmu", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("quran_jawi_correct_10", "quran_jawi", "Pintar Jawi", "Jawab 10 soalan Al-Quran & Jawi dengan betul.", "✒️", "Pena Jawi", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("quran_jawi_streak_5", "quran_jawi", "Fasih Tajwid", "Capai 5 jawapan betul berturut-turut dalam Al-Quran & Jawi.", "🌙", "Bulan Tajwid", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("quran_jawi_sessions_3", "quran_jawi", "Rajin Mengaji", "Tamatkan 3 sesi kuiz Al-Quran & Jawi.", "🏆", "Piala Mengaji", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("quran_jawi_correct_30", "quran_jawi", "Juara Al-Quran & Jawi", "Kumpul 30 jawapan betul dalam Al-Quran & Jawi.", "👑", "Mahkota Al-Quran", AchievementMetric.TOTAL_CORRECT, 30)
    )

    fun forSubCategory(subCategoryId: String): List<AchievementDef> {
        return allAchievements.filter { it.subCategoryId == subCategoryId }
    }

    fun findById(id: String): AchievementDef? {
        return allAchievements.find { it.id == id }
    }

    fun getProgress(profile: PlayerProfile, def: AchievementDef): Int {
        val stats = profile.statsBySubCategory[def.subCategoryId] ?: SubCategoryStats()
        return when (def.metric) {
            AchievementMetric.PROFILE_READY -> 1
            AchievementMetric.TOTAL_CORRECT -> stats.totalCorrect
            AchievementMetric.BEST_STREAK -> stats.bestStreak
            AchievementMetric.SESSIONS_COMPLETED -> stats.sessionsCompleted
        }
    }
}
