package com.example.safetyapp.data.database

import android.content.Context
import androidx.room.*
import com.example.safetyapp.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NormativeDao {
    @Insert
    suspend fun insert(norm: NormativeEntity)

    @Query("SELECT * FROM normatives")
    fun getAllNorms(): Flow<List<NormativeEntity>>
}

@Dao
interface ChecklistDao {
    @Insert
    suspend fun insert(item: ChecklistItemEntity)

    @Query("SELECT * FROM checklist_items")
    fun getAllItems(): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items WHERE category = :category")
    fun getItemsByCategory(category: Category): Flow<List<ChecklistItemEntity>>
}

@Dao
interface InspectionDao {
    @Insert
    suspend fun insert(inspection: InspectionEntity): Long

    @Query("SELECT * FROM inspections ORDER BY timestamp DESC")
    fun getAllInspections(): Flow<List<InspectionEntity>>
}

@Dao
interface IncidenceDao {
    @Insert
    suspend fun insert(incidence: IncidenceEntity)

    @Update
    suspend fun update(incidence: IncidenceEntity)

    @Query("SELECT * FROM incidences")
    fun getAllIncidences(): Flow<List<IncidenceEntity>>
    
    @Query("SELECT * FROM incidences WHERE inspectionId = :inspectionId")
    fun getIncidencesByInspection(inspectionId: Long): Flow<List<IncidenceEntity>>
}

class Converters {
    @TypeConverter
    fun fromCriticality(value: Criticality) = value.name
    @TypeConverter
    fun toCriticality(value: String) = Criticality.valueOf(value)

    @TypeConverter
    fun fromCategory(value: Category) = value.name
    @TypeConverter
    fun toCategory(value: String) = Category.valueOf(value)

    @TypeConverter
    fun fromStatus(value: IncidenceStatus) = value.name
    @TypeConverter
    fun toStatus(value: String) = IncidenceStatus.valueOf(value)
}

@Database(
    entities = [NormativeEntity::class, ChecklistItemEntity::class, IncidenceEntity::class, InspectionEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class InspectionDatabase : RoomDatabase() {
    abstract fun normativeDao(): NormativeDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun incidenceDao(): IncidenceDao
    abstract fun inspectionDao(): InspectionDao

    companion object {
        @Volatile
        private var INSTANCE: InspectionDatabase? = null

        fun getDatabase(context: Context): InspectionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InspectionDatabase::class.java,
                    "inspection_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
