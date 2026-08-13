package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.SavedBuildEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildDao {
    @Query("SELECT * FROM saved_builds ORDER BY createdAt DESC")
    fun getAllBuilds(): Flow<List<SavedBuildEntity>>

    @Query("SELECT * FROM saved_builds WHERE id = :id LIMIT 1")
    suspend fun getBuildById(id: String): SavedBuildEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuild(build: SavedBuildEntity)

    @Query("DELETE FROM saved_builds WHERE id = :id")
    suspend fun deleteBuild(id: String)
}

@Database(entities = [SavedBuildEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun buildDao(): BuildDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "blockcraft_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
