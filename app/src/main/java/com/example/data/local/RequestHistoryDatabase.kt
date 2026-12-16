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

@Entity(tableName = "request_history")
data class RequestHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val guildId: String,
    val countryCode: String,
    val bdDirectActive: Boolean,
    val overlayActive: Boolean,
    val success: Boolean,
    val httpStatusCode: Int?,
    val latencyMs: Long,
    val endpointHost: String,
    val statusSummary: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Dao
interface RequestHistoryDao {
    @Query("SELECT * FROM request_history ORDER BY timestampMillis DESC LIMIT 100")
    fun observeHistory(): Flow<List<RequestHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: RequestHistoryEntity)

    @Query("DELETE FROM request_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM request_history")
    suspend fun clearAll()
}

@Database(entities = [RequestHistoryEntity::class], version = 1, exportSchema = false)
abstract class ZXGloryDatabase : RoomDatabase() {
    abstract fun requestHistoryDao(): RequestHistoryDao

    companion object {
        fun create(context: Context): ZXGloryDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ZXGloryDatabase::class.java,
                "zx_glory_ob56.db"
            ).build()
    }
}
