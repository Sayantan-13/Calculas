package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_photos")
data class SavedPhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_settings")
data class VaultSetting(
    @PrimaryKey val key: String,
    val value: String
)

@Dao
interface VaultDao {
    @Query("SELECT * FROM saved_photos ORDER BY timestamp DESC")
    fun getAllPhotos(): Flow<List<SavedPhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: SavedPhoto): Long

    @Query("DELETE FROM saved_photos WHERE id = :photoId")
    suspend fun deletePhotoById(photoId: Long)

    @Query("SELECT * FROM vault_settings WHERE `key` = :settingKey LIMIT 1")
    suspend fun getSetting(settingKey: String): VaultSetting?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: VaultSetting)
}

@Database(entities = [SavedPhoto::class, VaultSetting::class], version = 1, exportSchema = false)
abstract class VaultDatabase : RoomDatabase() {
    abstract val dao: VaultDao
}
