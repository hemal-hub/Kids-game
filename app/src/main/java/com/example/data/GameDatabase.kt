package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val ageModeName: String = AgeMode.AGE_4_6.name,
    val activeCompanionId: String = CompanionId.SUNNY_BUNNY.name,
    val totalStars: Int = 0,
    val totalCoins: Int = 0,
    val voiceEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val speechRate: Float = 0.95f,
    val dailyStreak: Int = 0,
    val lastCompletedDate: String = ""
)

@Entity(tableName = "game_scores", primaryKeys = ["modeId", "ageModeName"])
data class GameScoreEntity(
    val modeId: String,
    val ageModeName: String,
    val bestScore: Int = 0,
    val bestStars: Int = 0,
    val playCount: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "badge_unlocks")
data class BadgeUnlockEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "companion_unlocks")
data class CompanionUnlockEntity(
    @PrimaryKey val companionId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alphabet_progress")
data class AlphabetProgressEntity(
    @PrimaryKey val letter: String,
    val explored: Boolean = false,
    val masteredQuiz: Boolean = false,
    val lastSeenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_challenge")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String,
    val modeId: String,
    val targetCount: Int,
    val currentProgress: Int = 0,
    val completed: Boolean = false,
    val bonusCoins: Int = 40
)

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM game_scores")
    fun observeScores(): Flow<List<GameScoreEntity>>

    @Query("SELECT * FROM game_scores WHERE modeId = :modeId AND ageModeName = :ageModeName")
    suspend fun getScoreOnce(modeId: String, ageModeName: String): GameScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScore(score: GameScoreEntity)

    @Query("SELECT * FROM badge_unlocks")
    fun observeBadges(): Flow<List<BadgeUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: BadgeUnlockEntity)

    @Query("SELECT * FROM companion_unlocks")
    fun observeCompanions(): Flow<List<CompanionUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompanion(companion: CompanionUnlockEntity)

    @Query("SELECT * FROM alphabet_progress")
    fun observeAlphabetProgress(): Flow<List<AlphabetProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlphabetProgress(progress: AlphabetProgressEntity)

    @Query("SELECT * FROM daily_challenge WHERE dateKey = :dateKey")
    fun observeDailyChallenge(dateKey: String): Flow<DailyChallengeEntity?>

    @Query("SELECT * FROM daily_challenge WHERE dateKey = :dateKey")
    suspend fun getDailyChallengeOnce(dateKey: String): DailyChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(challenge: DailyChallengeEntity)

    @Query("DELETE FROM game_scores")
    suspend fun clearScores()

    @Query("DELETE FROM badge_unlocks")
    suspend fun clearBadges()

    @Query("DELETE FROM companion_unlocks")
    suspend fun clearCompanions()

    @Query("DELETE FROM alphabet_progress")
    suspend fun clearAlphabetProgress()

    @Query("DELETE FROM daily_challenge")
    suspend fun clearDailyChallenges()
}

@Database(
    entities = [
        PlayerProfileEntity::class,
        GameScoreEntity::class,
        BadgeUnlockEntity::class,
        CompanionUnlockEntity::class,
        AlphabetProgressEntity::class,
        DailyChallengeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "happy_kids_adventure.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
