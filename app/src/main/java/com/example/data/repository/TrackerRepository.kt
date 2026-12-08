package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AppPrefEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.ErrorNoteEntity
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TimerSessionEntity
import com.example.data.model.ChapterItem
import com.example.data.model.DayMode
import com.example.data.model.SrsInterval
import com.example.data.model.SubjectTag
import com.example.data.seed.InitialDataSeeder
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TrackerRepository(private val db: AppDatabase) {

    val backupService = BackupService(db)

    val subjects: Flow<List<SubjectEntity>> = db.subjectDao().observeAll()
    val dailyLogs: Flow<Map<String, DailyLogEntity>> = db.dailyLogDao().observeAll().map { list ->
        list.associateBy { it.dateIso }
    }
    val quranParas: Flow<List<QuranParaEntity>> = db.quranParaDao().observeAll()
    val kitabSrsItems: Flow<List<KitabSrsEntity>> = db.kitabSrsDao().observeAll()
    val errorNotes: Flow<List<ErrorNoteEntity>> = db.errorNoteDao().observeAll()
    val timerSessions: Flow<List<TimerSessionEntity>> = db.timerSessionDao().observeRecent()
    val prefs: Flow<Map<String, String>> = db.appPrefDao().observeAll().map { list ->
        list.associate { it.key to it.value }
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.subjectDao().count() == 0) {
            db.subjectDao().insertAll(InitialDataSeeder.defaultSubjects())
        }
        if (db.quranParaDao().count() == 0) {
            db.quranParaDao().insertAll(InitialDataSeeder.defaultQuranParas())
        }
    }

    // --- Preferences ---
    suspend fun setPref(key: String, value: String) = withContext(Dispatchers.IO) {
        db.appPrefDao().upsert(AppPrefEntity(key, value))
    }

    // --- Daily Routine & Modes ---
    suspend fun setDayMode(dateIso: String, mode: DayMode) = withContext(Dispatchers.IO) {
        val existing = db.dailyLogDao().getByDate(dateIso)
        val updated = existing?.copy(dayModeCode = mode.code)
            ?: DailyLogEntity(dateIso = dateIso, dayModeCode = mode.code, checkedBlockIdsCsv = "")
        db.dailyLogDao().upsert(updated)
    }

    suspend fun toggleRoutineBlock(dateIso: String, blockId: String, currentMode: DayMode) =
        withContext(Dispatchers.IO) {
            val existing = db.dailyLogDao().getByDate(dateIso)
            val currentSet = existing?.checkedBlockIdsCsv
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (blockId in currentSet) currentSet.remove(blockId) else currentSet.add(blockId)
            val updated = DailyLogEntity(
                dateIso = dateIso,
                dayModeCode = existing?.dayModeCode ?: currentMode.code,
                checkedBlockIdsCsv = currentSet.joinToString(",")
            )
            db.dailyLogDao().upsert(updated)
        }

    // --- Subjects & Chapters ---
    suspend fun updateSubjectProgress(subject: SubjectEntity, progress: Int) =
        withContext(Dispatchers.IO) {
            db.subjectDao().update(subject.copy(progressPercent = progress.coerceIn(0, 100)))
        }

    suspend fun updateSubjectTag(subject: SubjectEntity, tag: SubjectTag) =
        withContext(Dispatchers.IO) {
            db.subjectDao().update(subject.copy(statusTag = tag.code))
        }

    suspend fun updateMantiqPages(subject: SubjectEntity, pages: Int) =
        withContext(Dispatchers.IO) {
            val clamped = pages.coerceIn(0, 50)
            val autoProgress = (clamped * 100) / 50
            db.subjectDao().update(
                subject.copy(
                    mantiqPagesRead = clamped,
                    progressPercent = autoProgress
                )
            )
        }

    suspend fun updateSubjectChapters(subject: SubjectEntity, chapters: List<ChapterItem>) =
        withContext(Dispatchers.IO) {
            db.subjectDao().update(
                subject.copy(chaptersJson = InitialDataSeeder.encodeChapters(chapters))
            )
        }

    // --- Quran Daur & 1-3-7-21 ---
    suspend fun autoSchedule30Paras() = withContext(Dispatchers.IO) {
        val current = db.quranParaDao().getAllOnce().ifEmpty { InitialDataSeeder.defaultQuranParas() }
        val scheduled = current.map { para ->
            // Para 1 -> Dec 8, 2026 ... Para 30 -> Jan 6, 2027
            val assignedDate = SprintCalendarEngine.SPRINT_START.plusDays((para.paraNumber - 1).toLong())
            para.copy(initialDateIso = assignedDate.toIsoString())
        }
        db.quranParaDao().insertAll(scheduled)
    }

    suspend fun toggleParaInitial(para: QuranParaEntity, selectedDate: SimpleDate) =
        withContext(Dispatchers.IO) {
            val nextCompleted = !para.initialCompleted
            val nextDate = if (nextCompleted && para.initialDateIso == null) {
                selectedDate.toIsoString()
            } else {
                para.initialDateIso
            }
            db.quranParaDao().update(
                para.copy(initialCompleted = nextCompleted, initialDateIso = nextDate)
            )
        }

    suspend fun toggleParaSrs(para: QuranParaEntity, interval: SrsInterval) =
        withContext(Dispatchers.IO) {
            val updated = when (interval) {
                SrsInterval.DAY_1 -> para.copy(rev1Done = !para.rev1Done)
                SrsInterval.DAY_3 -> para.copy(rev3Done = !para.rev3Done)
                SrsInterval.DAY_7 -> para.copy(rev7Done = !para.rev7Done)
                SrsInterval.DAY_21 -> para.copy(rev21Done = !para.rev21Done)
            }
            db.quranParaDao().update(updated)
        }

    suspend fun markParaSrsDone(paraNumber: Int, interval: SrsInterval) =
        withContext(Dispatchers.IO) {
            val para = db.quranParaDao().getAllOnce().firstOrNull { it.paraNumber == paraNumber }
                ?: return@withContext
            val updated = when (interval) {
                SrsInterval.DAY_1 -> para.copy(rev1Done = true)
                SrsInterval.DAY_3 -> para.copy(rev3Done = true)
                SrsInterval.DAY_7 -> para.copy(rev7Done = true)
                SrsInterval.DAY_21 -> para.copy(rev21Done = true)
            }
            db.quranParaDao().update(updated)
        }

    suspend fun toggleWeakPara(para: QuranParaEntity) = withContext(Dispatchers.IO) {
        db.quranParaDao().update(para.copy(isWeakPara = !para.isWeakPara))
    }

    suspend fun updateParaNote(para: QuranParaEntity, note: String) = withContext(Dispatchers.IO) {
        db.quranParaDao().update(para.copy(mutashabihatNote = note.trim()))
    }

    // --- Kitab 1-3-7-21 ---
    suspend fun addKitabSrsItem(subjectId: String, topicTitle: String, completedDateIso: String) =
        withContext(Dispatchers.IO) {
            db.kitabSrsDao().insert(
                KitabSrsEntity(
                    subjectId = subjectId,
                    topicTitle = topicTitle.trim(),
                    completedDateIso = completedDateIso
                )
            )
        }

    suspend fun toggleKitabSrs(item: KitabSrsEntity, interval: SrsInterval) =
        withContext(Dispatchers.IO) {
            val updated = when (interval) {
                SrsInterval.DAY_1 -> item.copy(rev1Done = !item.rev1Done)
                SrsInterval.DAY_3 -> item.copy(rev3Done = !item.rev3Done)
                SrsInterval.DAY_7 -> item.copy(rev7Done = !item.rev7Done)
                SrsInterval.DAY_21 -> item.copy(rev21Done = !item.rev21Done)
            }
            db.kitabSrsDao().update(updated)
        }

    suspend fun markKitabSrsDone(itemId: Long, interval: SrsInterval) =
        withContext(Dispatchers.IO) {
            val item = db.kitabSrsDao().getAllOnce().firstOrNull { it.id == itemId }
                ?: return@withContext
            val updated = when (interval) {
                SrsInterval.DAY_1 -> item.copy(rev1Done = true)
                SrsInterval.DAY_3 -> item.copy(rev3Done = true)
                SrsInterval.DAY_7 -> item.copy(rev7Done = true)
                SrsInterval.DAY_21 -> item.copy(rev21Done = true)
            }
            db.kitabSrsDao().update(updated)
        }

    suspend fun deleteKitabSrs(id: Long) = withContext(Dispatchers.IO) {
        db.kitabSrsDao().deleteById(id)
    }

    // --- Error Notebook & Mutashabihat Vault ---
    suspend fun addErrorNote(
        targetType: String,
        targetKey: String,
        targetLabelBn: String,
        categoryCode: String,
        title: String,
        detail: String
    ) = withContext(Dispatchers.IO) {
        db.errorNoteDao().insert(
            ErrorNoteEntity(
                targetType = targetType,
                targetKey = targetKey,
                targetLabelBn = targetLabelBn,
                categoryCode = categoryCode,
                title = title.trim(),
                detail = detail.trim()
            )
        )
    }

    suspend fun toggleErrorMastered(note: ErrorNoteEntity) = withContext(Dispatchers.IO) {
        db.errorNoteDao().update(note.copy(isMastered = !note.isMastered))
    }

    suspend fun deleteErrorNote(id: Long) = withContext(Dispatchers.IO) {
        db.errorNoteDao().deleteById(id)
    }

    // --- Timer Sessions ---
    suspend fun logTimerSession(presetId: String, labelBn: String, durationMinutes: Int, dateIso: String) =
        withContext(Dispatchers.IO) {
            db.timerSessionDao().insert(
                TimerSessionEntity(
                    presetId = presetId,
                    labelBn = labelBn,
                    durationMinutes = durationMinutes,
                    dateIso = dateIso
                )
            )
        }

    // --- Factory Reset ---
    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        db.subjectDao().clearAll()
        db.dailyLogDao().clearAll()
        db.quranParaDao().clearAll()
        db.kitabSrsDao().clearAll()
        db.errorNoteDao().clearAll()
        db.timerSessionDao().clearAll()
        db.appPrefDao().clearAll()
        db.subjectDao().insertAll(InitialDataSeeder.defaultSubjects())
        db.quranParaDao().insertAll(InitialDataSeeder.defaultQuranParas())
    }

    companion object {
        const val PREF_DARK_THEME = "dark_theme"
        const val PREF_SELECTED_DATE = "selected_date_iso"
        const val PREF_SRS_NOTIF_ENABLED = "srs_notif_enabled"
        const val PREF_SRS_NOTIF_HOUR = "srs_notif_hour"
        const val PREF_SRS_NOTIF_MINUTE = "srs_notif_minute"
    }
}
