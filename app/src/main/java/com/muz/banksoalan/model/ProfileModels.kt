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
        AchievementDef(
            id = "akidah_welcome",
            subCategoryId = "akidah",
            title = "Langkah Pertama Akidah",
            description = "Sedia memulakan pengembaraan ilmu Akidah!",
            medalEmoji = "🌱",
            medalName = "Tunas Iman",
            metric = AchievementMetric.PROFILE_READY,
            target = 1
        ),
        AchievementDef(
            id = "akidah_correct_10",
            subCategoryId = "akidah",
            title = "Bintang Akidah",
            description = "Jawab 10 soalan Akidah dengan betul.",
            medalEmoji = "⭐",
            medalName = "Bintang Akidah",
            metric = AchievementMetric.TOTAL_CORRECT,
            target = 10
        ),
        AchievementDef(
            id = "akidah_streak_5",
            subCategoryId = "akidah",
            title = "Pantas & Tepat",
            description = "Capai 5 jawapan betul berturut-turut dalam Akidah.",
            medalEmoji = "🔥",
            medalName = "Api Semangat",
            metric = AchievementMetric.BEST_STREAK,
            target = 5
        ),
        AchievementDef(
            id = "akidah_sessions_3",
            subCategoryId = "akidah",
            title = "Murid Rajin",
            description = "Tamatkan 3 sesi kuiz Akidah.",
            medalEmoji = "🏆",
            medalName = "Piala Rajin",
            metric = AchievementMetric.SESSIONS_COMPLETED,
            target = 3
        ),
        AchievementDef(
            id = "akidah_correct_30",
            subCategoryId = "akidah",
            title = "Juara Akidah",
            description = "Kumpul 30 jawapan betul dalam Akidah.",
            medalEmoji = "👑",
            medalName = "Mahkota Akidah",
            metric = AchievementMetric.TOTAL_CORRECT,
            target = 30
        )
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
