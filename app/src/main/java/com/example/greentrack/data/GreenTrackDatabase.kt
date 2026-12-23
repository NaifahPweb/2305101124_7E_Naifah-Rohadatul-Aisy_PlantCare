
package com.example.greentrack.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. DATA TANAMAN
// ==========================================

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val location: String,
    val plantedDate: String,
    val photoUri: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 2. DATA MONITORING
// ==========================================

@Entity(
    tableName = "monitoring",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class MonitoringEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,
    val heightCm: Double,
    val leafCondition: String,
    val generalCondition: String,
    val notes: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

// ==========================================
// 3. CATATAN PERAWATAN
// ==========================================

@Entity(
    tableName = "care_records",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class CareRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,
    val careType: String,
    val description: String,
    val recordedAt: Long = System.currentTimeMillis()
)

// ==========================================
// 4. DATA PENGINGAT
// ==========================================

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val plantId: Int,
    val title: String,
    val description: String = "",
    val scheduledAt: Long,
    val repeatType: String = "NONE",
    val isEnabled: Boolean = true
)

// ==========================================
// 5. DATABASE ACCESS OBJECT
// ==========================================

@Dao
interface GreenTrackDao {

    // TANAMAN
    @Query("SELECT * FROM plants ORDER BY createdAt DESC")
    fun getAllPlants(): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plants WHERE id = :id")
    suspend fun getPlantById(id: Int): PlantEntity?
    @Query("SELECT * FROM plants WHERE id = :plantId")
    fun observePlant(plantId: Int): Flow<PlantEntity?>

    @Insert
    suspend fun insertPlant(plant: PlantEntity): Long

    @Update
    suspend fun updatePlant(plant: PlantEntity)

    @Delete
    suspend fun deletePlant(plant: PlantEntity)

    // MONITORING
    @Query("""
        SELECT * FROM monitoring
        WHERE plantId = :plantId
        ORDER BY recordedAt DESC
    """)
    fun getMonitoring(plantId: Int): Flow<List<MonitoringEntity>>
    @Query("SELECT * FROM monitoring ORDER BY recordedAt DESC")
    fun getAllMonitoring(): Flow<List<MonitoringEntity>>

    @Insert
    suspend fun insertMonitoring(data: MonitoringEntity)

    @Update
    suspend fun updateMonitoring(data: MonitoringEntity)

    @Delete
    suspend fun deleteMonitoring(data: MonitoringEntity)

    // PERAWATAN
    @Query("SELECT * FROM care_records ORDER BY recordedAt DESC")
    fun getAllCareRecords(): Flow<List<CareRecordEntity>>

    @Query("""
        SELECT * FROM care_records
        WHERE plantId = :plantId
        ORDER BY recordedAt DESC
    """)
    fun getCareRecords(plantId: Int): Flow<List<CareRecordEntity>>

    @Insert
    suspend fun insertCareRecord(data: CareRecordEntity)

    @Update
    suspend fun updateCareRecord(data: CareRecordEntity)

    @Delete
    suspend fun deleteCareRecord(data: CareRecordEntity)

    // PENGINGAT
    @Query("SELECT * FROM reminders ORDER BY scheduledAt ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Insert
    suspend fun insertReminder(data: ReminderEntity)

    @Update
    suspend fun updateReminder(data: ReminderEntity)

    @Delete
    suspend fun deleteReminder(data: ReminderEntity)
}

// ==========================================
// 6. DATABASE UTAMA
// ==========================================

@Database(
    entities = [
        PlantEntity::class,
        MonitoringEntity::class,
        CareRecordEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GreenTrackDatabase : RoomDatabase() {

    abstract fun greenTrackDao(): GreenTrackDao

    companion object {

        @Volatile
        private var INSTANCE: GreenTrackDatabase? = null

        fun getDatabase(context: Context): GreenTrackDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GreenTrackDatabase::class.java,
                    "greentrack_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}