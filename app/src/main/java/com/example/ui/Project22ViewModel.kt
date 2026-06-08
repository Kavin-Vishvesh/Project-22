package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class Project22ViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = Project22Database.getDatabase(application)
    private val repository = Project22Repository(database.dao())
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    
    // Core calendar navigation state
    private val _selectedDate = MutableStateFlow(getCurrentOrStartRangeDate())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()
    
    // Active date state model instances
    val allLogs: StateFlow<List<DailyLogEntity>> = repository.allDailyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val allMeasurements: StateFlow<List<BodyMeasurementEntity>> = repository.allMeasurements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val allAchievements: StateFlow<List<AchievementEntity>> = repository.allAchievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    // Double-buffered current log and current measurement for active date
    private val _currentLog = MutableStateFlow(DailyLogEntity(date = getCurrentOrStartRangeDate()))
    val currentLog: StateFlow<DailyLogEntity> = _currentLog.asStateFlow()
    
    private val _currentMeasurement = MutableStateFlow(BodyMeasurementEntity(date = getCurrentOrStartRangeDate()))
    val currentMeasurement: StateFlow<BodyMeasurementEntity> = _currentMeasurement.asStateFlow()
    
    // AI Coach State Management
    private val _aiCoachState = MutableStateFlow<String>("")
    val aiCoachState: StateFlow<String> = _aiCoachState.asStateFlow()
    
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed achievements table
            repository.initializeAchievementsIfNeeded()
            
            // Seed initial mock timeline data so first launch is spectacular and fully populated!
            seedTimelineData()
            
            // Listen to selectedDate changes to reload child buffers
            combinerNavigationState()
        }
        
        // Auto-refresh AI feedback periodically or on launch
        requestAICoachFeedback(force = false)
    }
    
    private fun getCurrentOrStartRangeDate(): String {
        val today = Calendar.getInstance()
        val formatted = dateFormat.format(today.time)
        // If current date is before Jun 13, 2026, default to start line
        if (formatted < "2026-06-13") {
            return "2026-06-13"
        }
        // If current date is after Oct 22, 2026, default to deadline
        if (formatted > "2026-10-22") {
            return "2026-10-22"
        }
        return formatted
    }
    
    private suspend fun combinerNavigationState() {
        _selectedDate.collect { date ->
            _currentLog.value = repository.getLogByDate(date)
            _currentMeasurement.value = repository.getMeasurementByDate(date)
        }
    }
    
    fun selectDate(date: String) {
        viewModelScope.launch {
            _selectedDate.value = date
        }
    }
    
    fun updateLog(updated: DailyLogEntity) {
        viewModelScope.launch {
            _currentLog.value = updated
            repository.saveDailyLog(updated)
            
            // Re-evaluate automatic achievement badges unlocks
            evaluateBadges(updated)
        }
    }
    
    fun updateMeasurement(updated: BodyMeasurementEntity) {
        viewModelScope.launch {
            _currentMeasurement.value = updated
            repository.saveMeasurement(updated)
            
            // Propagate measurement bodyFat/weight back to log
            val log = repository.getLogByDate(updated.date)
            if (log.weight != updated.weight || log.bodyFat != updated.bodyFat) {
                repository.saveDailyLog(log.copy(weight = updated.weight, bodyFat = updated.bodyFat))
            }
        }
    }
    
    fun requestAICoachFeedback(force: Boolean = true) {
        if (_isAiLoading.value) return
        viewModelScope.launch {
            _isAiLoading.value = true
            
            val log = _currentLog.value
            val daysRem = getMissionDaysRemaining(log.date)
            val schedNutri = "Calories: ${log.caloriesIntake} kcal, Protein: ${log.proteinIntake}g, Water: ${log.waterIntake}ml"
            val workouts = "Morning Run: ${log.runDistance} km (${log.runType}). Evening Workout RPE: ${log.eveningRpe} for ${log.eveningWorkoutDuration} min."
            
            val responseText = GeminiClient.getCoachFeedback(
                currentWeight = log.weight,
                targetWeight = 67.0,
                daysRemaining = daysRem,
                todayScore = log.calculateScore(),
                recentNutrition = schedNutri,
                recentExercises = workouts
            )
            
            _aiCoachState.value = responseText
            _isAiLoading.value = false
        }
    }
    
    private suspend fun evaluateBadges(log: DailyLogEntity) {
        val today = log.date
        
        // 1. First Workout
        if (log.runDistance > 0.0 || log.eveningWorkoutDuration > 0) {
            repository.unlockBadge("first_workout", today)
        }
        
        // 2. 7 Day Streak
        // Let's verify if there are 7 consecutive entries filled above 70% score
        val logs = allLogs.value
        if (logs.size >= 7) {
            val highScores = logs.filter { it.calculateScore() >= 70 }.take(7)
            if (highScores.size >= 7) {
                repository.unlockBadge("streak_7", today)
            }
        }
        
        // 3. Loss of Weight targets
        if (log.weight <= 70.0) {
            repository.unlockBadge("loss_10", today)
        }
        
        // 4. Centurion Gymnastics (50 workouts logged)
        val workoutsCount = logs.count { it.eveningWorkoutDuration > 0 || it.runDistance > 0 }
        if (workoutsCount >= 50) {
            repository.unlockBadge("workouts_50", today)
        }
        
        // 5. Total Running (100km total)
        val totalRunKm = logs.sumOf { it.runDistance }
        if (totalRunKm >= 100.0) {
            repository.unlockBadge("run_100", today)
        }
        
        // 6. Perfect Goal Weight (67.0 KG reached)
        if (log.weight <= 67.0) {
            repository.unlockBadge("final_goal", today)
        }
    }
    
    // Mission Mathematics Helpers
    fun getMissionDayIndex(dateStr: String): Int {
        val startCal = Calendar.getInstance().apply {
            set(2026, Calendar.JUNE, 13, 0, 0, 0)
        }
        try {
            val activeDate = dateFormat.parse(dateStr) ?: return 1
            val diffMs = activeDate.time - startCal.timeInMillis
            val diffDays = (diffMs / (1000 * 60 * 60 * 24)).toInt() + 1
            return diffDays.coerceIn(1, 131)
        } catch (e: Exception) {
            return 1
        }
    }
    
    fun getMissionDaysRemaining(dateStr: String): Int {
        val currentIdx = getMissionDayIndex(dateStr)
        return (131 - currentIdx).coerceAtLeast(0)
    }
    
    /**
     * Seeds initial futuristic timeline entries spanning the past few days of the schedule.
     * This creates pre-populated screens on first launch so the users see gorgeous active curves!
     */
    private suspend fun seedTimelineData() {
        val logs = this.database.dao().getAllDailyLogsFlow().first()
        if (logs.isNotEmpty()) {
            return // Database is already seeded
        }
        
        // Generating progressive tactical weight shred from Day 1 to Day 23
        val calendar = Calendar.getInstance().apply {
            set(2026, Calendar.JUNE, 13, 0, 0, 0)
        }
        
        val baseWeight = 74.2
        val baseFat = 18.0
        
        for (day in 1..23) {
            val targetDate = dateFormat.format(calendar.time)
            
            // Progressive simulated weight decrease
            val decay = (day - 1) * 0.08
            val simulatedWeight = baseWeight - decay + (Math.sin(day.toDouble()) * 0.15)
            val simulatedFat = baseFat - (day * 0.05) + (Math.sin(day.toDouble()) * 0.08)
            
            val log = DailyLogEntity(
                date = targetDate,
                weight = Math.round(simulatedWeight * 10.0) / 10.0,
                bodyFat = Math.round(simulatedFat * 10.0) / 10.0,
                sleepHours = 7.0 + (day % 3) * 0.5,
                energyLevel = (3 + (day % 3)).coerceIn(1, 5),
                mood = when (day % 5) {
                    0 -> "Fired Up"
                    1 -> "Focused"
                    2 -> "Motivated"
                    3 -> "Neutral"
                    else -> "Focused"
                },
                waterIntake = 2500 + (day % 4) * 250,
                proteinIntake = 135 + (day % 3) * 10,
                vitaminDSunlight = 10 + (day % 3) * 5,
                vitaminDSupplement = day % 2 == 0,
                steps = 8000 + (day % 5) * 800,
                restingHeartRate = 72 - (day / 5),
                
                runDistance = if (day % 2 == 0) 3.0 + (day % 4) else 0.0,
                runDuration = if (day % 2 == 0) (15 + (day % 4) * 5) * 60 else 0,
                runType = when (day % 3) {
                    0 -> "Jog"
                    1 -> "Run"
                    else -> "Intervals"
                },
                runCalories = if (day % 2 == 0) 250 + (day % 4) * 50 else 0,
                
                eveningPushups = 20 + day,
                eveningSquats = 25 + day,
                eveningLunges = 15 + day,
                eveningPlank = 60 + day * 2,
                eveningBurpees = day / 2,
                eveningMountainClimbers = 20 + day,
                eveningLegRaises = 10 + day / 2,
                eveningWorkoutDuration = if (day % 2 == 1) 20 + (day % 5) * 2 else 0,
                eveningRpe = 6 + (day % 3),
                notes = "Tactical day $day completed successfully. Target in sight."
            )
            
            repository.saveDailyLog(log)
            
            // Seed weekly body measurement
            if (day % 7 == 1 || day == 23) {
                val measure = BodyMeasurementEntity(
                    date = targetDate,
                    weight = log.weight,
                    neck = 38.0 - (day * 0.02),
                    shoulders = 118.0 + (day * 0.05),
                    chest = 100.0 - (day * 0.03),
                    waist = 88.0 - (day * 0.1),
                    hips = 98.0 - (day * 0.05),
                    biceps = 34.0 + (day * 0.02),
                    forearms = 28.0 + (day * 0.01),
                    thighs = 56.0 - (day * 0.04),
                    calves = 37.0 - (day * 0.01),
                    bodyFat = log.bodyFat
                )
                repository.saveMeasurement(measure)
            }
            
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        
        // Seed some historic unlocked badges automatically to build excitement
        val lastDate = "2026-06-25"
        repository.unlockBadge("first_workout", lastDate)
        repository.unlockBadge("streak_7", lastDate)
    }
}
