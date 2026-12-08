package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val nameBn: String,
    val guideBookBn: String,
    val categoryBadgeBn: String,
    val priorityGroup: String,
    val strategyBn: String,
    val progressPercent: Int,
    val statusTag: String, // RED, YELLOW, GREEN
    val mantiqPagesRead: Int = 0, // Special 0..50 counter for Mantiq + Usul
    val chaptersJson: String = "[]"
)

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val dateIso: String, // yyyy-MM-dd
    val dayModeCode: String,         // NORMAL, BUSY, EMERGENCY
    val checkedBlockIdsCsv: String   // comma-separated routine block IDs
)

@Entity(tableName = "quran_paras")
data class QuranParaEntity(
    @PrimaryKey val paraNumber: Int, // 1..30
    val initialCompleted: Boolean = false,
    val initialDateIso: String? = null,
    val rev1Done: Boolean = false,
    val rev3Done: Boolean = false,
    val rev7Done: Boolean = false,
    val rev21Done: Boolean = false,
    val isWeakPara: Boolean = false,
    val mutashabihatNote: String = ""
)

@Entity(tableName = "kitab_srs")
data class KitabSrsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String,
    val topicTitle: String,
    val completedDateIso: String,
    val rev1Done: Boolean = false,
    val rev3Done: Boolean = false,
    val rev7Done: Boolean = false,
    val rev21Done: Boolean = false
)

@Entity(tableName = "error_notes")
data class ErrorNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetType: String, // "SUBJECT" or "QURAN_PARA"
    val targetKey: String,  // subjectId or paraNumber string
    val targetLabelBn: String,
    val categoryCode: String,
    val title: String,
    val detail: String,
    val isMastered: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "timer_sessions")
data class TimerSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val presetId: String,
    val labelBn: String,
    val durationMinutes: Int,
    val dateIso: String,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_prefs")
data class AppPrefEntity(
    @PrimaryKey val key: String,
    val value: String
)
