package com.muz.banksoalan.data

import android.content.Context
import com.muz.banksoalan.model.AchievementCatalog
import com.muz.banksoalan.model.AvatarCatalog
import com.muz.banksoalan.model.PlayerProfile
import com.muz.banksoalan.model.SubCategoryStats
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ProfileRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfiles(): List<PlayerProfile> {
        val raw = prefs.getString(KEY_PROFILES, null)
        if (raw.isNullOrBlank()) {
            val defaultProfile = PlayerProfile(
                id = UUID.randomUUID().toString(),
                name = "Adik Pintar",
                avatarEmoji = AvatarCatalog.emojis.first()
            )
            saveProfiles(listOf(defaultProfile))
            setActiveProfileId(defaultProfile.id)
            return listOf(defaultProfile)
        }

        val result = mutableListOf<PlayerProfile>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val claimedSet = mutableSetOf<String>()
                val claimedArr = obj.optJSONArray("claimed")
                if (claimedArr != null) {
                    for (j in 0 until claimedArr.length()) {
                        claimedSet.add(claimedArr.getString(j))
                    }
                }

                val statsMap = mutableMapOf<String, SubCategoryStats>()
                val statsObj = obj.optJSONObject("stats")
                if (statsObj != null) {
                    val keys = statsObj.keys()
                    while (keys.hasNext()) {
                        val subId = keys.next()
                        val sObj = statsObj.getJSONObject(subId)
                        statsMap[subId] = SubCategoryStats(
                            totalCorrect = sObj.optInt("totalCorrect", 0),
                            bestStreak = sObj.optInt("bestStreak", 0),
                            sessionsCompleted = sObj.optInt("sessionsCompleted", 0),
                            perfectSessions = sObj.optInt("perfectSessions", 0)
                        )
                    }
                }

                result.add(
                    PlayerProfile(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        avatarEmoji = obj.optString("avatarEmoji", AvatarCatalog.emojis.first()),
                        claimedAchievementIds = claimedSet,
                        statsBySubCategory = statsMap
                    )
                )
            }
        } catch (_: Exception) {
            // Sandaran jika data rosak
        }

        if (result.isEmpty()) {
            val fallback = PlayerProfile(
                id = UUID.randomUUID().toString(),
                name = "Adik Pintar",
                avatarEmoji = AvatarCatalog.emojis.first()
            )
            saveProfiles(listOf(fallback))
            setActiveProfileId(fallback.id)
            return listOf(fallback)
        }
        return result
    }

    fun getActiveProfileId(profiles: List<PlayerProfile>): String {
        val saved = prefs.getString(KEY_ACTIVE_PROFILE_ID, null)
        return if (saved != null && profiles.any { it.id == saved }) {
            saved
        } else {
            val firstId = profiles.first().id
            setActiveProfileId(firstId)
            firstId
        }
    }

    fun setActiveProfileId(id: String) {
        prefs.edit().putString(KEY_ACTIVE_PROFILE_ID, id).apply()
    }

    fun createProfile(name: String, avatarEmoji: String): Pair<List<PlayerProfile>, PlayerProfile> {
        val cleanName = name.trim().ifEmpty { "Pemain Baru" }
        val newProfile = PlayerProfile(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            avatarEmoji = avatarEmoji
        )
        val updated = loadProfiles() + newProfile
        saveProfiles(updated)
        setActiveProfileId(newProfile.id)
        return updated to newProfile
    }

    fun updateProfile(profileId: String, newName: String, newAvatar: String): List<PlayerProfile> {
        val cleanName = newName.trim().ifEmpty { "Adik Pintar" }
        val updated = loadProfiles().map { profile ->
            if (profile.id == profileId) {
                profile.copy(name = cleanName, avatarEmoji = newAvatar)
            } else {
                profile
            }
        }
        saveProfiles(updated)
        return updated
    }

    /**
     * Syarat ketat: Sekali claim sahaja bagi setiap achievement (Sub-Topik & Jangka Panjang) per profil.
     */
    fun claimAchievementOnce(profileId: String, achievementId: String): List<PlayerProfile>? {
        val def = AchievementCatalog.findById(achievementId) ?: return null
        val currentList = loadProfiles()
        val targetProfile = currentList.find { it.id == profileId } ?: return null

        if (targetProfile.claimedAchievementIds.contains(achievementId)) {
            return null
        }

        val progress = AchievementCatalog.getProgress(targetProfile, def)
        if (progress < def.target) {
            return null
        }

        val updated = currentList.map { profile ->
            if (profile.id == profileId) {
                profile.copy(claimedAchievementIds = profile.claimedAchievementIds + achievementId)
            } else {
                profile
            }
        }
        saveProfiles(updated)
        return updated
    }

    fun recordQuizResult(
        profileId: String,
        subCategoryId: String,
        correctAdded: Int,
        sessionBestStreak: Int,
        isPerfectSession: Boolean = false
    ): List<PlayerProfile> {
        val updated = loadProfiles().map { profile ->
            if (profile.id == profileId) {
                val oldStats = profile.statsBySubCategory[subCategoryId] ?: SubCategoryStats()
                val newStats = oldStats.copy(
                    totalCorrect = oldStats.totalCorrect + correctAdded,
                    bestStreak = maxOf(oldStats.bestStreak, sessionBestStreak),
                    sessionsCompleted = oldStats.sessionsCompleted + 1,
                    perfectSessions = oldStats.perfectSessions + if (isPerfectSession) 1 else 0
                )
                profile.copy(
                    statsBySubCategory = profile.statsBySubCategory + (subCategoryId to newStats)
                )
            } else {
                profile
            }
        }
        saveProfiles(updated)
        return updated
    }

    private fun saveProfiles(profiles: List<PlayerProfile>) {
        val arr = JSONArray()
        for (profile in profiles) {
            val obj = JSONObject()
            obj.put("id", profile.id)
            obj.put("name", profile.name)
            obj.put("avatarEmoji", profile.avatarEmoji)

            val claimedArr = JSONArray()
            for (cid in profile.claimedAchievementIds) {
                claimedArr.put(cid)
            }
            obj.put("claimed", claimedArr)

            val statsObj = JSONObject()
            for ((subId, st) in profile.statsBySubCategory) {
                val sObj = JSONObject()
                sObj.put("totalCorrect", st.totalCorrect)
                sObj.put("bestStreak", st.bestStreak)
                sObj.put("sessionsCompleted", st.sessionsCompleted)
                sObj.put("perfectSessions", st.perfectSessions)
                statsObj.put(subId, sObj)
            }
            obj.put("stats", statsObj)
            arr.put(obj)
        }
        prefs.edit().putString(KEY_PROFILES, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "bank_soalan_profiles_prefs"
        private const val KEY_PROFILES = "profiles_json"
        private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"
    }
}
