package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class RoundRewardResult(
    val earnedStars: Int,
    val earnedCoins: Int,
    val bonusDailyCoins: Int,
    val newlyUnlockedBadges: List<BadgeType>
)

class GameRepository(private val dao: GameDao) {

    fun todayKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(cal.time)
    }

    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map {
        it ?: PlayerProfileEntity()
    }

    val scoresFlow: Flow<List<GameScoreEntity>> = dao.observeScores()

    val badgesFlow: Flow<Set<BadgeType>> = dao.observeBadges().map { rows ->
        rows.mapNotNull { runCatching { BadgeType.valueOf(it.badgeId) }.getOrNull() }.toSet()
    }

    val unlockedCompanionsFlow: Flow<Set<CompanionId>> = dao.observeCompanions().map { rows ->
        val set = rows.mapNotNull { runCatching { CompanionId.valueOf(it.companionId) }.getOrNull() }.toMutableSet()
        set.add(CompanionId.SUNNY_BUNNY)
        set
    }

    val alphabetProgressFlow: Flow<Map<Char, AlphabetProgressEntity>> = dao.observeAlphabetProgress().map { rows ->
        rows.mapNotNull { row ->
            row.letter.firstOrNull()?.let { it to row }
        }.toMap()
    }

    fun observeTodayChallenge(): Flow<DailyChallengeEntity> {
        val dateKey = todayKey()
        return dao.observeDailyChallenge(dateKey).map { it ?: defaultDailyChallenge(dateKey) }
    }

    private fun defaultDailyChallenge(dateKey: String): DailyChallengeEntity {
        val dayIndex = Math.abs(dateKey.hashCode()) % 4
        return when (dayIndex) {
            0 -> DailyChallengeEntity(dateKey, GameMode.FRUIT_CATCHER.id, targetCount = 1, bonusCoins = 45)
            1 -> DailyChallengeEntity(dateKey, GameMode.MATH_CHALLENGE.id, targetCount = 1, bonusCoins = 45)
            2 -> DailyChallengeEntity(dateKey, GameMode.ANIMAL_QUIZ.id, targetCount = 1, bonusCoins = 45)
            else -> DailyChallengeEntity(dateKey, GameMode.MEMORY_MATCH.id, targetCount = 1, bonusCoins = 50)
        }
    }

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        dao.insertCompanion(CompanionUnlockEntity(CompanionId.SUNNY_BUNNY.name))
        val today = todayKey()
        if (dao.getDailyChallengeOnce(today) == null) {
            dao.upsertDailyChallenge(defaultDailyChallenge(today))
        }
    }

    suspend fun updateAgeMode(ageMode: AgeMode) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(current.copy(ageModeName = ageMode.name))
    }

    suspend fun updateAudioSettings(
        voiceEnabled: Boolean? = null,
        sfxEnabled: Boolean? = null,
        musicEnabled: Boolean? = null,
        speechRate: Float? = null
    ) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                voiceEnabled = voiceEnabled ?: current.voiceEnabled,
                sfxEnabled = sfxEnabled ?: current.sfxEnabled,
                musicEnabled = musicEnabled ?: current.musicEnabled,
                speechRate = speechRate ?: current.speechRate
            )
        )
    }

    suspend fun recordAlphabetExplored(letter: Char, masteredQuiz: Boolean = false) {
        val key = letter.uppercaseChar().toString()
        val existing = alphabetProgressFlow.firstOrNull()?.get(letter.uppercaseChar())
        dao.upsertAlphabetProgress(
            AlphabetProgressEntity(
                letter = key,
                explored = true,
                masteredQuiz = masteredQuiz || (existing?.masteredQuiz == true),
                lastSeenAt = System.currentTimeMillis()
            )
        )
        val count = alphabetProgressFlow.firstOrNull()?.values?.count { it.explored } ?: 0
        if (count >= 10) {
            dao.insertBadge(BadgeUnlockEntity(BadgeType.ABC_EXPLORER.name))
        }
    }

    suspend fun recordRoundResult(
        mode: GameMode,
        ageMode: AgeMode,
        score: Int,
        stars: Int,
        coins: Int,
        perfectRun: Boolean = false
    ): RoundRewardResult {
        val existingScore = dao.getScoreOnce(mode.id, ageMode.name)
        val newBestScore = maxOf(existingScore?.bestScore ?: 0, score)
        val newBestStars = maxOf(existingScore?.bestStars ?: 0, stars)
        dao.upsertScore(
            GameScoreEntity(
                modeId = mode.id,
                ageModeName = ageMode.name,
                bestScore = newBestScore,
                bestStars = newBestStars,
                playCount = (existingScore?.playCount ?: 0) + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
        )

        val currentProfile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val existingBadges = badgesFlow.firstOrNull() ?: emptySet()
        val newlyUnlocked = mutableListOf<BadgeType>()

        suspend fun tryUnlock(badge: BadgeType) {
            if (badge !in existingBadges && badge !in newlyUnlocked) {
                dao.insertBadge(BadgeUnlockEntity(badge.name))
                newlyUnlocked.add(badge)
            }
        }

        // Daily challenge progression
        var bonusDailyCoins = 0
        val today = todayKey()
        val challenge = dao.getDailyChallengeOnce(today) ?: defaultDailyChallenge(today)
        var newStreak = currentProfile.dailyStreak
        var newLastDate = currentProfile.lastCompletedDate

        if (!challenge.completed && challenge.modeId == mode.id) {
            val updatedProgress = challenge.currentProgress + 1
            val isNowDone = updatedProgress >= challenge.targetCount
            dao.upsertDailyChallenge(
                challenge.copy(
                    currentProgress = minOf(updatedProgress, challenge.targetCount),
                    completed = isNowDone
                )
            )
            if (isNowDone) {
                bonusDailyCoins = challenge.bonusCoins
                if (newLastDate != today) {
                    newStreak = if (newLastDate == yesterdayKey()) newStreak + 1 else 1
                    newLastDate = today
                }
                tryUnlock(BadgeType.DAILY_STAR)
            }
        }

        val updatedCoins = currentProfile.totalCoins + coins + bonusDailyCoins
        val updatedStars = currentProfile.totalStars + stars
        dao.upsertProfile(
            currentProfile.copy(
                totalStars = updatedStars,
                totalCoins = updatedCoins,
                dailyStreak = newStreak,
                lastCompletedDate = newLastDate
            )
        )

        // Evaluate badge unlocks
        tryUnlock(BadgeType.FIRST_STAR)
        if (mode == GameMode.FRUIT_CATCHER && score >= 100) tryUnlock(BadgeType.FRUIT_HERO)
        if (mode == GameMode.MATH_CHALLENGE && stars >= 3) tryUnlock(BadgeType.MATH_WHIZ)
        if (mode == GameMode.ANIMAL_QUIZ && perfectRun) tryUnlock(BadgeType.ANIMAL_FRIEND)
        if (mode == GameMode.MEMORY_MATCH && stars >= 1) tryUnlock(BadgeType.MEMORY_MASTER)
        if (updatedCoins >= 150) tryUnlock(BadgeType.COIN_COLLECTOR)
        if (mode == GameMode.ALPHABET_ADVENTURE) {
            val count = alphabetProgressFlow.firstOrNull()?.values?.count { it.explored } ?: 0
            if (count >= 10) tryUnlock(BadgeType.ABC_EXPLORER)
        }

        return RoundRewardResult(
            earnedStars = stars,
            earnedCoins = coins,
            bonusDailyCoins = bonusDailyCoins,
            newlyUnlockedBadges = newlyUnlocked
        )
    }

    suspend fun buyOrSelectCompanion(companionId: CompanionId): Boolean {
        val unlocked = unlockedCompanionsFlow.firstOrNull() ?: setOf(CompanionId.SUNNY_BUNNY)
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (companionId in unlocked) {
            dao.upsertProfile(profile.copy(activeCompanionId = companionId.name))
            return true
        }
        if (profile.totalCoins >= companionId.costCoins) {
            dao.insertCompanion(CompanionUnlockEntity(companionId.name))
            dao.upsertProfile(
                profile.copy(
                    totalCoins = profile.totalCoins - companionId.costCoins,
                    activeCompanionId = companionId.name
                )
            )
            return true
        }
        return false
    }

    suspend fun resetAllProgress() {
        dao.clearScores()
        dao.clearBadges()
        dao.clearCompanions()
        dao.clearAlphabetProgress()
        dao.clearDailyChallenges()
        dao.upsertProfile(PlayerProfileEntity())
        dao.insertCompanion(CompanionUnlockEntity(CompanionId.SUNNY_BUNNY.name))
        dao.upsertDailyChallenge(defaultDailyChallenge(todayKey()))
    }
}
