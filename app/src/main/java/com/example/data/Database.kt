package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// -------------------------------------------------------------
// MODULES ENTITIES (Room Tables)
// -------------------------------------------------------------

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val date: String, // format: "yyyy-MM-dd" e.g. "2026-06-13"
    val weight: Double = 74.2,
    val bodyFat: Double = 18.0,
    val sleepHours: Double = 7.0,
    val energyLevel: Int = 3, // 1 to 5
    val mood: String = "Neutral", // "Fired Up", "Focused", "Tired", "Motivated", "Neutral"
    val waterIntake: Int = 0, // ml
    val proteinIntake: Int = 0, // g
    val carbsIntake: Int = 0, // g
    val fatsIntake: Int = 0, // g
    val fiberIntake: Int = 0, // g
    val caloriesIntake: Int = 0, // kcal
    val vitaminDSunlight: Int = 0, // minutes
    val vitaminDSupplement: Boolean = false,
    val steps: Int = 0,
    val restingHeartRate: Int = 70,
    
    // Morning Running Session
    val runDistance: Double = 0.0, // km
    val runDuration: Int = 0, // seconds
    val runType: String = "Walk", // "Walk", "Jog", "Run", "Intervals", "Sprint", "Long Run", "Recovery Run"
    val runCalories: Int = 0,
    val runHeartRate: Int = 120,
    
    // Evening Session (Strength Bodyweight)
    val eveningPushups: Int = 0,
    val eveningSquats: Int = 0,
    val eveningLunges: Int = 0,
    val eveningPlank: Int = 0, // seconds
    val eveningBurpees: Int = 0,
    val eveningMountainClimbers: Int = 0,
    val eveningLegRaises: Int = 0,
    val eveningWorkoutDuration: Int = 0, // minutes
    val eveningRpe: Int = 5, // 1 to 10
    
    // Photos & Notes
    val photoFront: String? = null, // base64 or path
    val photoSide: String? = null,
    val photoBack: String? = null,
    val notes: String = ""
) {
    // Score Calculation System (Module 11)
    fun calculateScore(): Int {
        var score = 0
        // 1. Workout Completed = 25 points (Running distance > 0 OR Evening Workout Duration > 0)
        if (runDistance > 0.0 || eveningWorkoutDuration > 0) {
            score += 25
        }
        // 2. Protein Goal (150g tracker) = 20 points
        if (proteinIntake >= 150) {
            score += 20
        } else if (proteinIntake > 0) {
            score += ((proteinIntake.toFloat() / 150.0f) * 20).toInt().coerceIn(0, 20)
        }
        // 3. Water Goal (3000ml tracker) = 15 points
        if (waterIntake >= 3000) {
            score += 15
        } else if (waterIntake > 0) {
            score += ((waterIntake.toFloat() / 3000.0f) * 15).toInt().coerceIn(0, 15)
        }
        // 4. Sleep Goal (7.5 hours tracker) = 15 points
        if (sleepHours >= 7.5) {
            score += 15
        } else if (sleepHours > 0) {
            score += ((sleepHours.toFloat() / 7.5f) * 15).toInt().coerceIn(0, 15)
        }
        // 5. Steps Goal (10,000 tracker) = 15 points
        if (steps >= 10000) {
            score += 15
        } else if (steps > 0) {
            score += ((steps.toFloat() / 10000.0f) * 15).toInt().coerceIn(0, 15)
        }
        // 6. Vitamin D Goal (15 minutes sunlight OR Supplement Taken) = 10 points
        if (vitaminDSunlight >= 15 || vitaminDSupplement) {
            score += 10
        } else if (vitaminDSunlight > 0) {
            score += ((vitaminDSunlight.toFloat() / 15.0f) * 10).toInt().coerceIn(0, 10)
        }
        return score
    }
}

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey val date: String, // format: "yyyy-MM-dd" (logged weekly or of that day)
    val weight: Double = 74.2,
    val neck: Double = 38.0,
    val shoulders: Double = 118.0,
    val chest: Double = 100.0,
    val waist: Double = 88.0,
    val hips: Double = 98.0,
    val biceps: Double = 34.0,
    val forearms: Double = 28.0,
    val thighs: Double = 56.0,
    val calves: Double = 37.0,
    val bodyFat: Double = 18.0
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String, // e.g. "first_workout", "streak_7", "streak_14", "streak_30", "workouts_50", "run_100", "loss_10", "final_goal"
    val title: String,
    val description: String,
    val iconName: String,
    val isUnlocked: Boolean = false,
    val unlockedDate: String? = null
)

// -------------------------------------------------------------
// ROOM DATABASE ACCESS OBJECTS (DAO)
// -------------------------------------------------------------

@Dao
interface Project22Dao {
    
    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllDailyLogsFlow(): Flow<List<DailyLogEntity>>
    
    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getDailyLogByDate(date: String): DailyLogEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLogEntity)
    
    // Body Measurements
    @Query("SELECT * FROM body_measurements ORDER BY date DESC")
    fun getAllMeasurementsFlow(): Flow<List<BodyMeasurementEntity>>
    
    @Query("SELECT * FROM body_measurements WHERE date = :date LIMIT 1")
    suspend fun getMeasurementByDate(date: String): BodyMeasurementEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity)
    
    // Achievements
    @Query("SELECT * FROM achievements")
    fun getAllAchievementsFlow(): Flow<List<AchievementEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)
    
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :date WHERE id = :id")
    suspend fun unlockAchievement(id: String, date: String)
}

// -------------------------------------------------------------
// DATABASE DECLARATION
// -------------------------------------------------------------

@Database(
    entities = [DailyLogEntity::class, BodyMeasurementEntity::class, AchievementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Project22Database : RoomDatabase() {
    abstract fun dao(): Project22Dao
    
    companion object {
        @Volatile
        private var INSTANCE: Project22Database? = null
        
        fun getDatabase(context: Context): Project22Database {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Project22Database::class.java,
                    "project22_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// -------------------------------------------------------------
// REPOSITORY (Encapsulates Data Sources)
// -------------------------------------------------------------

class Project22Repository(private val dao: Project22Dao) {
    val allDailyLogs: Flow<List<DailyLogEntity>> = dao.getAllDailyLogsFlow()
    val allMeasurements: Flow<List<BodyMeasurementEntity>> = dao.getAllMeasurementsFlow()
    val allAchievements: Flow<List<AchievementEntity>> = dao.getAllAchievementsFlow()
    
    suspend fun getLogByDate(date: String): DailyLogEntity {
        return dao.getDailyLogByDate(date) ?: DailyLogEntity(date = date)
    }
    
    suspend fun saveDailyLog(log: DailyLogEntity) {
        dao.insertDailyLog(log)
    }
    
    suspend fun getMeasurementByDate(date: String): BodyMeasurementEntity {
        return dao.getMeasurementByDate(date) ?: BodyMeasurementEntity(date = date)
    }
    
    suspend fun saveMeasurement(measurement: BodyMeasurementEntity) {
        dao.insertMeasurement(measurement)
    }
    
    suspend fun initializeAchievementsIfNeeded() {
        val defaultAchievements = listOf(
            AchievementEntity("first_workout", "First Blood", "Complete your first running session or strength workout.", "fitness_center"),
            AchievementEntity("streak_7", "Day 7 Shield", "Achieve a 7-day tactical streak above 70% mission score.", "shield"),
            AchievementEntity("streak_14", "Fortress 14", "Reach a 14-day consecutive habit loop score.", "fortress"),
            AchievementEntity("streak_30", "Iron Will 30", "Secure 30 consecutive days of operational discipline.", "military_tech"),
            AchievementEntity("workouts_50", "Centurion Gym", "Log 50 completed morning or evening workout sessions.", "bolt"),
            AchievementEntity("run_100", "Centurion Run", "Achieve a total of 100 KM in standard field running.", "directions_run"),
            AchievementEntity("loss_10", "Tactical Shred", "Lose custom or forecast cumulative weight target.", "speed"),
            AchievementEntity("final_goal", "Mission Accomplished", "Secure target weight of 67 KG before October 22, 2026.", "emoji_events")
        )
        dao.insertAchievements(defaultAchievements)
    }
    
    suspend fun unlockBadge(id: String, date: String) {
        dao.unlockAchievement(id, date)
    }
}
