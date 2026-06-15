package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recovery_logs")
data class RecoveryLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // format YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val systolic: Int? = null,
    val diastolic: Int? = null,
    val temperature: Float? = null,
    val pulse: Int? = null,
    val moodScore: Int = 3, // 1 (Most depressed) to 5 (Great)
    val bodyPainScore: Int = 1, // 1 (No pain) to 5 (Severe pain)
    val breastfeedingStatus: String = "ปกติ", // "ปกติ", "ติดขัด/เจ็บหัวนม", "ไม่ได้ให้นมบุตร", "ต้องการที่ปรึกษา"
    val symptomNotes: String = "",
    val recoveryProgress: Int = 100 // Out of 100
)
