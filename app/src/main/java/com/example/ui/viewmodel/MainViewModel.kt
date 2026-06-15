package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.FavoriteKnowledge
import com.example.data.model.RecoveryLog
import com.example.data.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Navigation bar screen states
enum class AppScreen {
    EDUCATION,
    TRACKER,
    GUIDELINES,
    PROFILE
}

// User profile state
data class UserProfile(
    val motherName: String = "คุณแม่พร้อมดูแล",
    val babyName: String = "น้องพร้อมรัก",
    val birthDateString: String = "", // YYYY-MM-DD
    val daysPostpartum: Int = 1
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = HealthRepository(database.recoveryDao(), database.favoriteDao())

    // App navigational states
    private val _currentScreen = MutableStateFlow(AppScreen.EDUCATION)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Articles search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Selected content item for detail view
    private val _selectedItemId = MutableStateFlow<String?>(null)
    val selectedItemId: StateFlow<String?> = _selectedItemId.asStateFlow()

    // Selected video ID for simulated visual playback
    private val _activeVideoId = MutableStateFlow<String?>(null)
    val activeVideoId: StateFlow<String?> = _activeVideoId.asStateFlow()

    // Shared preferences for persistent profiling
    private val sharedPrefs = application.getSharedPreferences("maeprom_prefs", Context.MODE_PRIVATE)

    // User profile state flow
    private val _profile = MutableStateFlow(UserProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    // Database flow inputs
    val recoveryLogs: StateFlow<List<RecoveryLog>> = repository.allLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favorites: StateFlow<List<FavoriteKnowledge>> = repository.allFavorites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadUserProfile()
    }

    // Navigation trigger methods
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectItem(itemId: String?) {
        _selectedItemId.value = itemId
    }

    fun playVideo(videoId: String?) {
        _activeVideoId.value = videoId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // DB Operations
    fun saveLog(
        systolic: Int?,
        diastolic: Int?,
        temperature: Float?,
        pulse: Int?,
        moodScore: Int,
        bodyPainScore: Int,
        breastfeedingStatus: String,
        symptomNotes: String
    ) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            // Core safety index calculation:
            // High blood pressure, fever, or extreme body pains lower the progress score.
            var index = 100
            if (systolic != null && (systolic >= 140 || systolic < 90)) index -= 20
            if (diastolic != null && (diastolic >= 90 || diastolic < 60)) index -= 15
            if (temperature != null && temperature >= 37.5f) index -= 25
            if (bodyPainScore >= 4) index -= 20
            if (moodScore <= 2) index -= 15
            if (index < 20) index = 20

            val log = RecoveryLog(
                dateString = dateStr,
                systolic = systolic,
                diastolic = diastolic,
                temperature = temperature,
                pulse = pulse,
                moodScore = moodScore,
                bodyPainScore = bodyPainScore,
                breastfeedingStatus = breastfeedingStatus,
                symptomNotes = symptomNotes,
                recoveryProgress = index
            )
            repository.insertLog(log)
        }
    }

    fun deleteLog(id: Int) {
        viewModelScope.launch {
            repository.deleteLogById(id)
        }
    }

    fun toggleFavorite(articleId: String) {
        viewModelScope.launch {
            val currentFavs = favorites.value
            val exists = currentFavs.any { it.articleId == articleId }
            if (exists) {
                repository.deleteFavoriteById(articleId)
            } else {
                repository.insertFavorite(FavoriteKnowledge(articleId = articleId))
            }
        }
    }

    // User Profile Management
    private fun loadUserProfile() {
        val motherName = sharedPrefs.getString("mother_name", "")
        val babyName = sharedPrefs.getString("baby_name", "")
        val birthDate = sharedPrefs.getString("birth_date", "")

        val today = Calendar.getInstance()
        var days = 1

        if (!birthDate.isNullOrEmpty()) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val parsedDate = sdf.parse(birthDate)
                if (parsedDate != null) {
                    val diff = today.timeInMillis - parsedDate.time
                    days = (diff / (1000 * 60 * 60 * 24)).toInt() + 1
                    if (days < 1) days = 1
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        _profile.value = UserProfile(
            motherName = if (motherName.isNullOrEmpty()) "คุณแม่ไข่มุก" else motherName,
            babyName = if (babyName.isNullOrEmpty()) "น้องมีคุณ" else babyName,
            birthDateString = if (birthDate.isNullOrEmpty()) {
                // Initialize to 3 days ago as default helpful starting point
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -3)
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
            } else birthDate,
            daysPostpartum = days
        )
    }

    fun saveUserProfile(motherName: String, babyName: String, birthDateString: String) {
        val editor = sharedPrefs.edit()
        editor.putString("mother_name", motherName)
        editor.putString("baby_name", babyName)
        editor.putString("birth_date", birthDateString)
        editor.apply()

        loadUserProfile()
    }

    // Automatic Personalized Clinical Phase Suggestion
    fun getSuggestedPhase(): String {
        val days = profile.value.daysPostpartum
        return when {
            days <= 1 -> "24HOURS"
            days <= 7 -> "1WEEK"
            else -> "1MONTH"
        }
    }

    fun getSuggestedPhaseLabel(): String {
        return when (getSuggestedPhase()) {
            "24HOURS" -> "24 ชั่วโมงแรกหลังคลอด"
            "1WEEK" -> "สัปดาห์แรกหลังคลอด"
            else -> "เดือนแรกหลังคลอด"
        }
    }

    // Safety checks logic based on historic entries (vitals/mood)
    fun getMoodHealthAlert(): MoodWarningStatus {
        val logs = recoveryLogs.value
        if (logs.isEmpty()) return MoodWarningStatus.NORMAL
        
        // Take average of last 3 logs
        val recentLogs = logs.take(3)
        val avgMood = recentLogs.map { it.moodScore }.average()
        
        return when {
            avgMood <= 2.1 -> MoodWarningStatus.DEPRESSION_RISK // Highly depressed
            avgMood <= 3.3 -> MoodWarningStatus.STRESS_WARNING // Moderately stressed
            else -> MoodWarningStatus.NORMAL
        }
    }

    fun getPhysiologicalAlert(): PhysiologicalWarningStatus {
        val logs = recoveryLogs.value
        if (logs.isEmpty()) return PhysiologicalWarningStatus.NORMAL

        val latest = logs.first()
        val temp = latest.temperature
        val sys = latest.systolic
        val dia = latest.diastolic

        var hasFever = false
        var hasHighBP = false

        if (temp != null && temp >= 37.5f) {
            hasFever = true
        }
        if (sys != null && sys >= 140) {
            hasHighBP = true
        }
        if (dia != null && dia >= 90) {
            hasHighBP = true
        }

        return when {
            hasFever && hasHighBP -> PhysiologicalWarningStatus.CRITICAL_EMERGENCY
            hasHighBP -> PhysiologicalWarningStatus.HIGH_BLOOD_PRESSURE
            hasFever -> PhysiologicalWarningStatus.FEVER_DETECTED
            else -> PhysiologicalWarningStatus.NORMAL
        }
    }
}

enum class MoodWarningStatus {
    NORMAL,
    STRESS_WARNING, // Baby blues transition warning
    DEPRESSION_RISK // PPD screening risk
}

enum class PhysiologicalWarningStatus {
    NORMAL,
    FEVER_DETECTED,
    HIGH_BLOOD_PRESSURE,
    CRITICAL_EMERGENCY
}
