

package com.example.iceage

import android.content.Context

data class PlayerProgress(
    val xp: Int = 0,
    val coins: Int = 0,
    val completedMissions: Set<Int> = emptySet(),
    val missionStars: Map<Int, Int> = emptyMap(),

    // Kawasan yang sudah dipulihkan
    val restoredAreas: Set<String> = emptySet()
) {
    val level: Int
        get() = (xp / 100) + 1

    val currentLevelXp: Int
        get() = xp % 100

    val xpToNextLevel: Int
        get() = 100 - currentLevelXp
}




object GameProgress {

    private const val PREF_NAME = "ice_age_progress"

    // LOAD PLAYER PROGRESS
    fun load(context: Context): PlayerProgress {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val missions = prefs.getStringSet(
            "completed_missions",
            emptySet()
        ) ?: emptySet()

        val stars = mutableMapOf<Int, Int>()

        for (i in 1..4) {
            val value = prefs.getInt("mission_$i", 0)
            if (value > 0) {
                stars[i] = value
            }
        }

        val restoredAreas = prefs.getStringSet(
            "restored_areas",
            emptySet()
        ) ?: emptySet()

        return PlayerProgress(
            xp = prefs.getInt("xp", 0),
            coins = prefs.getInt("coins", 0),
            completedMissions = missions.mapNotNull {
                it.toIntOrNull()
            }.toSet(),
            missionStars = stars,
            restoredAreas = restoredAreas.toSet()
        )
    }

    // SAVE PLAYER PROGRESS
    fun save(
        context: Context,
        progress: PlayerProgress
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putInt("xp", progress.xp)
            .putInt("coins", progress.coins)
            .putStringSet(
                "completed_missions",
                progress.completedMissions.map { it.toString() }.toSet()
            )
            .putInt("mission_1", progress.missionStars[1] ?: 0)
            .putInt("mission_2", progress.missionStars[2] ?: 0)
            .putInt("mission_3", progress.missionStars[3] ?: 0)
            .putInt("mission_4", progress.missionStars[4] ?: 0)
            .putStringSet(
                "restored_areas",
                progress.restoredAreas.toSet()
            )
            .apply()
    }

    // COMPLETE MISSION
    fun completeMission(
        progress: PlayerProgress,
        missionId: Int,
        score: Int
    ): PlayerProgress {

        if (missionId in progress.completedMissions) return progress
        if (score < 7) return progress

        val stars = when {
            score >= 9 -> 3
            score >= 8 -> 2
            score >= 7 -> 1
            else -> 0
        }

        return progress.copy(
            xp = progress.xp + (score * 10),
            coins = progress.coins + (score * 5),
            completedMissions = progress.completedMissions + missionId,
            missionStars = progress.missionStars + (missionId to stars)
        )
    }

    // RESTORE AREA
    fun restoreArea(
        progress: PlayerProgress,
        areaId: String,
        cost: Int
    ): PlayerProgress {

        if (areaId in progress.restoredAreas) return progress
        if (progress.coins < cost) return progress

        return progress.copy(
            coins = progress.coins - cost,
            restoredAreas = progress.restoredAreas + areaId
        )
    }

    // RESET ALL PROGRESS
    fun resetProgress(context: Context) {
        save(context, PlayerProgress())
    }
}




