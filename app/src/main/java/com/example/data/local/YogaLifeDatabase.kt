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

@Entity(tableName = "cached_progress")
data class CachedProgressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val itemId: String,
    val itemTitle: String,
    val itemType: String,
    val durationMinutes: Int,
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(tableName = "cached_favorites")
data class CachedFavoriteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val itemId: String,
    val itemType: String,
    val title: String
)

@Dao
interface CachedProgressDao {
    @Query("SELECT * FROM cached_progress WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeProgress(userId: String): Flow<List<CachedProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedProgressEntity>)

    @Query("DELETE FROM cached_progress WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}

@Dao
interface CachedFavoriteDao {
    @Query("SELECT * FROM cached_favorites WHERE userId = :userId")
    fun observeFavorites(userId: String): Flow<List<CachedFavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedFavoriteEntity>)

    @Query("DELETE FROM cached_favorites WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}

@Database(
    entities = [CachedProgressEntity::class, CachedFavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class YogaLifeDatabase : RoomDatabase() {
    abstract fun progressDao(): CachedProgressDao
    abstract fun favoriteDao(): CachedFavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: YogaLifeDatabase? = null

        fun getInstance(context: Context): YogaLifeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YogaLifeDatabase::class.java,
                    "yogalife_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
