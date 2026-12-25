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
  @PrimaryKey val id: String,
  val nameAr: String,
  val nameEn: String,
  val wilayaCode: Int,
  val wilayaNameAr: String,
  val wilayaNameEn: String,
  val lat: Double,
  val lon: Double,
  val addedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
  @PrimaryKey val locationId: String,
  val forecastJson: String,
  val airQualityJson: String?,
  val fetchedAtMillis: Long,
)

@Dao
interface FavoriteDao {
  @Query("SELECT * FROM favorites ORDER BY addedAtMillis DESC")
  fun observeFavorites(): Flow<List<FavoriteEntity>>

  @Query("SELECT * FROM favorites WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): FavoriteEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: FavoriteEntity)

  @Query("DELETE FROM favorites WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("SELECT COUNT(*) FROM favorites")
  suspend fun count(): Int
}

@Dao
interface WeatherCacheDao {
  @Query("SELECT * FROM weather_cache WHERE locationId = :locationId LIMIT 1")
  suspend fun getCache(locationId: String): WeatherCacheEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun putCache(entity: WeatherCacheEntity)

  @Query("DELETE FROM weather_cache")
  suspend fun clearAll()

  @Query("SELECT COUNT(*) FROM weather_cache")
  fun observeCount(): Flow<Int>
}

@Database(
  entities = [FavoriteEntity::class, WeatherCacheEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun favoriteDao(): FavoriteDao
  abstract fun weatherCacheDao(): WeatherCacheDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "meteo_dz_db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
  }
}
