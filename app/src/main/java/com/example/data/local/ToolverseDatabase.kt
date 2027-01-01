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

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val toolId: String,
    val categoryId: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_tools")
data class RecentToolEntity(
    @PrimaryKey val toolId: String,
    val categoryId: String,
    val lastUsedAt: Long = System.currentTimeMillis(),
    val useCount: Int = 1,
)

@Entity(tableName = "social_links")
data class SocialLinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val platform: String,
    val url: String,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE toolId = :toolId")
    suspend fun deleteById(toolId: String)
}

@Dao
interface RecentToolDao {
    @Query("SELECT * FROM recent_tools ORDER BY lastUsedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<RecentToolEntity>>

    @Query("SELECT * FROM recent_tools WHERE toolId = :toolId LIMIT 1")
    suspend fun getById(toolId: String): RecentToolEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentToolEntity)

    @Query("DELETE FROM recent_tools")
    suspend fun clearAll()
}

@Dao
interface SocialLinkDao {
    @Query("SELECT * FROM social_links ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeAll(): Flow<List<SocialLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(link: SocialLinkEntity): Long

    @Query("DELETE FROM social_links WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE social_links SET sortOrder = :sortOrder, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateOrder(id: Long, sortOrder: Int, updatedAt: Long = System.currentTimeMillis())
}

@Database(
    entities = [FavoriteEntity::class, RecentToolEntity::class, SocialLinkEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ToolverseDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentToolDao(): RecentToolDao
    abstract fun socialLinkDao(): SocialLinkDao

    companion object {
        @Volatile
        private var INSTANCE: ToolverseDatabase? = null

        fun getInstance(context: Context): ToolverseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ToolverseDatabase::class.java,
                    "toolverse_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
