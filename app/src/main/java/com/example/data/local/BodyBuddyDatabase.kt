package com.example.data.local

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
import com.example.data.model.DifficultyLevel
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "system_mastery")
data class SystemMasteryEntity(
  @PrimaryKey val systemId: String,
  val completedCheckpointsMask: Int = 0,
  val isMastered: Boolean = false,
  val lastStudiedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "organs_explored")
data class OrganExploredEntity(
  @PrimaryKey val organId: String,
  val exploredAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "challenge_records")
data class ChallengeRecordEntity(
  @PrimaryKey val difficultyName: String,
  val bestScore: Int = 0,
  val bestStreak: Int = 0,
  val totalCorrect: Int = 0,
  val totalAttempted: Int = 0,
  val lastPlayedAt: Long = System.currentTimeMillis(),
)

@Dao
interface ProgressDao {
  @Query("SELECT * FROM system_mastery")
  fun observeSystemMastery(): Flow<List<SystemMasteryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSystemMastery(entity: SystemMasteryEntity)

  @Query("SELECT * FROM organs_explored")
  fun observeExploredOrgans(): Flow<List<OrganExploredEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun markOrganExplored(entity: OrganExploredEntity)

  @Query("SELECT * FROM challenge_records")
  fun observeChallengeRecords(): Flow<List<ChallengeRecordEntity>>

  @Query("SELECT * FROM challenge_records WHERE difficultyName = :difficultyName")
  suspend fun getChallengeRecord(difficultyName: String): ChallengeRecordEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertChallengeRecord(entity: ChallengeRecordEntity)
}

@Database(
  entities = [
    SystemMasteryEntity::class,
    OrganExploredEntity::class,
    ChallengeRecordEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class BodyBuddyDatabase : RoomDatabase() {
  abstract fun progressDao(): ProgressDao

  companion object {
    @Volatile
    private var INSTANCE: BodyBuddyDatabase? = null

    fun getInstance(context: Context): BodyBuddyDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          BodyBuddyDatabase::class.java,
          "bodybuddy_local.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}

class BodyBuddyRepository(private val dao: ProgressDao) {
  val systemMastery: Flow<List<SystemMasteryEntity>> = dao.observeSystemMastery()
  val exploredOrgans: Flow<List<OrganExploredEntity>> = dao.observeExploredOrgans()
  val challengeRecords: Flow<List<ChallengeRecordEntity>> = dao.observeChallengeRecords()

  suspend fun toggleCheckpoint(
    systemId: String,
    checkpointIndex: Int,
    totalCheckpoints: Int,
    currentMask: Int,
    currentMastered: Boolean,
  ) {
    val bit = 1 shl checkpointIndex
    val newMask = currentMask xor bit
    val allChecked = (0 until totalCheckpoints).all { idx -> (newMask and (1 shl idx)) != 0 }
    dao.upsertSystemMastery(
      SystemMasteryEntity(
        systemId = systemId,
        completedCheckpointsMask = newMask,
        isMastered = allChecked || (currentMastered && newMask == currentMask),
      )
    )
  }

  suspend fun setSystemMastered(
    systemId: String,
    mastered: Boolean,
    totalCheckpoints: Int,
  ) {
    val mask = if (mastered) (1 shl totalCheckpoints) - 1 else 0
    dao.upsertSystemMastery(
      SystemMasteryEntity(
        systemId = systemId,
        completedCheckpointsMask = mask,
        isMastered = mastered,
      )
    )
  }

  suspend fun markOrganExplored(organId: String) {
    dao.markOrganExplored(OrganExploredEntity(organId = organId))
  }

  suspend fun recordChallengeResult(
    difficulty: DifficultyLevel,
    roundScore: Int,
    roundBestStreak: Int,
    correctCount: Int,
    attemptedCount: Int,
  ) {
    val existing = dao.getChallengeRecord(difficulty.name)
    dao.upsertChallengeRecord(
      ChallengeRecordEntity(
        difficultyName = difficulty.name,
        bestScore = maxOf(existing?.bestScore ?: 0, roundScore),
        bestStreak = maxOf(existing?.bestStreak ?: 0, roundBestStreak),
        totalCorrect = (existing?.totalCorrect ?: 0) + correctCount,
        totalAttempted = (existing?.totalAttempted ?: 0) + attemptedCount,
      )
    )
  }
}
