package com.example.platform.android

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
import com.example.shared.model.SessionRecord
import com.example.shared.platform.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "breath_sessions")
data class BreathSessionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val modeId: String,
  val modeTitleZh: String,
  val modeTitleEn: String,
  val reachedLevel: Int,
  val maxLevel: Int,
  val totalSeconds: Float,
  val longestInhaleSeconds: Float,
  val completedAll: Boolean,
  val timestampMillis: Long,
) {
  fun toDomain(): SessionRecord =
    SessionRecord(
      id = id,
      modeId = modeId,
      modeTitleZh = modeTitleZh,
      modeTitleEn = modeTitleEn,
      reachedLevel = reachedLevel,
      maxLevel = maxLevel,
      totalSeconds = totalSeconds,
      longestInhaleSeconds = longestInhaleSeconds,
      completedAll = completedAll,
      timestampMillis = timestampMillis,
    )

  companion object {
    fun fromDomain(record: SessionRecord): BreathSessionEntity =
      BreathSessionEntity(
        id = record.id,
        modeId = record.modeId,
        modeTitleZh = record.modeTitleZh,
        modeTitleEn = record.modeTitleEn,
        reachedLevel = record.reachedLevel,
        maxLevel = record.maxLevel,
        totalSeconds = record.totalSeconds,
        longestInhaleSeconds = record.longestInhaleSeconds,
        completedAll = record.completedAll,
        timestampMillis = record.timestampMillis,
      )
  }
}

@Dao
interface BreathSessionDao {
  @Query("SELECT * FROM breath_sessions ORDER BY timestampMillis DESC")
  fun observeAll(): Flow<List<BreathSessionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: BreathSessionEntity)

  @Query("DELETE FROM breath_sessions WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Database(entities = [BreathSessionEntity::class], version = 1, exportSchema = false)
abstract class XijingDatabase : RoomDatabase() {
  abstract fun sessionDao(): BreathSessionDao

  companion object {
    @Volatile private var instance: XijingDatabase? = null

    fun getInstance(context: Context): XijingDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                XijingDatabase::class.java,
                "xijing_breath.db",
              )
              .build()
              .also { instance = it }
        }
  }
}

class RoomSessionRepository(private val dao: BreathSessionDao) : SessionRepository {
  override val sessions: Flow<List<SessionRecord>> =
    dao.observeAll().map { list -> list.map { it.toDomain() } }

  override suspend fun recordSession(record: SessionRecord) {
    dao.insert(BreathSessionEntity.fromDomain(record))
  }

  override suspend fun deleteSession(id: Long) {
    dao.deleteById(id)
  }
}
