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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "downloaded_surahs")
data class DownloadedSurahEntity(
    @PrimaryKey val downloadKey: String, // reciterId_surahNum
    val reciterId: String,
    val reciterName: String,
    val surahNumber: Int,
    val surahName: String,
    val localPath: String,
    val sizeBytes: Long,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_favorites")
data class LocalFavoriteEntity(
    @PrimaryKey val favKey: String, // itemType_itemId
    val itemType: String,
    val itemId: String,
    val title: String,
    val subtitle: String,
    val audioUrl: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_notifications")
data class LocalNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val kind: String,
    val createdAt: Long = System.currentTimeMillis(),
    val readFlag: Boolean = false
)

@Entity(tableName = "prayer_records")
data class PrayerRecordEntity(
    @PrimaryKey val recordKey: String, // dateKey_prayerKey
    val dateKey: String,
    val prayerKey: String,
    val oathRecorded: Boolean,
    val oathFilePath: String,
    val oathDurationSec: Int,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_situations")
data class SavedSituationEntity(
    @PrimaryKey val situationIndex: Int,
    val title: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_habits")
data class DailyHabitEntity(
    @PrimaryKey val habitKey: String, // dateKey_habitId
    val dateKey: String,
    val habitId: String,
    val done: Boolean
)

@Dao
interface YaqeenDao {
    @Query("SELECT * FROM downloaded_surahs ORDER BY downloadedAt DESC")
    fun observeDownloads(): Flow<List<DownloadedSurahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(item: DownloadedSurahEntity)

    @Query("DELETE FROM downloaded_surahs WHERE downloadKey = :key")
    suspend fun deleteDownload(key: String)

    @Query("SELECT * FROM local_favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<LocalFavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: LocalFavoriteEntity)

    @Query("DELETE FROM local_favorites WHERE favKey = :key")
    suspend fun deleteFavorite(key: String)

    @Query("SELECT * FROM local_notifications ORDER BY createdAt DESC LIMIT 100")
    fun observeNotifications(): Flow<List<LocalNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(item: LocalNotificationEntity)

    @Query("UPDATE local_notifications SET readFlag = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM local_notifications")
    suspend fun clearNotifications()

    @Query("SELECT * FROM prayer_records WHERE dateKey = :dateKey")
    fun observePrayerRecordsForDate(dateKey: String): Flow<List<PrayerRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerRecord(record: PrayerRecordEntity)

    @Query("SELECT * FROM saved_situations ORDER BY savedAt DESC")
    fun observeSavedSituations(): Flow<List<SavedSituationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedSituation(item: SavedSituationEntity)

    @Query("DELETE FROM saved_situations WHERE situationIndex = :idx")
    suspend fun deleteSavedSituation(idx: Int)

    @Query("SELECT * FROM daily_habits WHERE dateKey = :dateKey")
    fun observeDailyHabits(dateKey: String): Flow<List<DailyHabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyHabit(item: DailyHabitEntity)
}

@Database(
    entities = [
        DownloadedSurahEntity::class,
        LocalFavoriteEntity::class,
        LocalNotificationEntity::class,
        PrayerRecordEntity::class,
        SavedSituationEntity::class,
        DailyHabitEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class YaqeenDatabase : RoomDatabase() {
    abstract fun dao(): YaqeenDao

    companion object {
        @Volatile
        private var instance: YaqeenDatabase? = null

        fun getInstance(context: Context): YaqeenDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    YaqeenDatabase::class.java,
                    "yaqeen_offline.db"
                ).fallbackToDestructiveMigration(false).build().also { instance = it }
            }
        }
    }
}
