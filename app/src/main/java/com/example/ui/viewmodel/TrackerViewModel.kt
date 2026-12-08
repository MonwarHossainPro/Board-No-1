package com.example.ui.viewmodel

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DailyLogEntity
import com.example.data.local.ErrorNoteEntity
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TimerSessionEntity
import com.example.data.model.AppTab
import com.example.data.model.ChapterItem
import com.example.data.model.DayMode
import com.example.data.model.DueSrsAlert
import com.example.data.model.ErrorCategory
import com.example.data.model.RotationPlan
import com.example.data.model.RoutineBlock
import com.example.data.model.SrsInterval
import com.example.data.model.SubjectTag
import com.example.data.model.TimerPreset
import com.example.data.repository.TrackerRepository
import com.example.data.seed.InitialDataSeeder
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimerUiState(
    val activePreset: TimerPreset = TimerPreset.DEEP_STUDY,
    val totalSeconds: Int = TimerPreset.DEEP_STUDY.durationMinutes * 60,
    val remainingSeconds: Int = TimerPreset.DEEP_STUDY.durationMinutes * 60,
    val isRunning: Boolean = false,
    val finishedRecently: Boolean = false,
    val microGoalIndex: Int = 0
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()

    val currentMicroGoalBn: String
        get() = InitialDataSeeder.restartMicroGoals[microGoalIndex % InitialDataSeeder.restartMicroGoals.size]
}

data class TrackerUiState(
    val isReady: Boolean = false,
    val isDarkTheme: Boolean = false,
    val selectedDate: SimpleDate = SprintCalendarEngine.defaultSelectedSprintDate(),
    val daysUntilExam: Long = SprintCalendarEngine.daysUntilExam(),
    val sprintDayNumber: Int = SprintCalendarEngine.sprintDayNumber(SprintCalendarEngine.defaultSelectedSprintDate()),
    val activePhaseId: String = SprintCalendarEngine.getActivePhaseId(SprintCalendarEngine.defaultSelectedSprintDate()),
    val activePhaseLabelBn: String = SprintCalendarEngine.getActivePhaseLabelBn(SprintCalendarEngine.defaultSelectedSprintDate()),
    val dayMode: DayMode = DayMode.NORMAL,
    val rotation: RotationPlan = SprintCalendarEngine.getRotationForDate(SprintCalendarEngine.defaultSelectedSprintDate()),
    val routineBlocks: List<RoutineBlock> = emptyList(),
    val checkedBlockIds: Set<String> = emptySet(),
    val isGamingUnlocked: Boolean = false,
    val streakCount: Int = 0,
    val showNeverMissTwiceBanner: Boolean = false,
    val subjects: List<SubjectEntity> = emptyList(),
    val quranParas: List<QuranParaEntity> = emptyList(),
    val kitabSrsItems: List<KitabSrsEntity> = emptyList(),
    val dueSrsAlerts: List<DueSrsAlert> = emptyList(),
    val errorNotes: List<ErrorNoteEntity> = emptyList(),
    val timerSessions: List<TimerSessionEntity> = emptyList()
)

class TrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TrackerRepository(AppDatabase.getInstance(application))

    private val _activeTab = MutableStateFlow(AppTab.TODAY)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedDate = MutableStateFlow(SprintCalendarEngine.defaultSelectedSprintDate())

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private data class CoreDbBundle(
        val subjects: List<SubjectEntity>,
        val dailyLogs: Map<String, DailyLogEntity>,
        val quranParas: List<QuranParaEntity>,
        val kitabSrs: List<KitabSrsEntity>,
        val errorNotes: List<ErrorNoteEntity>
    )

    private val coreDbFlow = combine(
        repository.subjects,
        repository.dailyLogs,
        repository.quranParas,
        repository.kitabSrsItems,
        repository.errorNotes
    ) { subjects, logs, paras, kitabSrs, errors ->
        CoreDbBundle(subjects, logs, paras, kitabSrs, errors)
    }

    val uiState: StateFlow<TrackerUiState> = combine(
        coreDbFlow,
        repository.timerSessions,
        repository.prefs,
        _selectedDate
    ) { core, sessions, prefs, selectedDate ->
        val darkTheme = prefs[TrackerRepository.PREF_DARK_THEME] == "true"
        val dateIso = selectedDate.toIsoString()
        val dayLog = core.dailyLogs[dateIso]
        val dayMode = dayLog?.let { DayMode.fromCode(it.dayModeCode) } ?: DayMode.NORMAL
        val checkedIds = dayLog?.checkedBlockIdsCsv
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()

        val rotation = SprintCalendarEngine.getRotationForDate(selectedDate)
        val blocks = SprintCalendarEngine.getRoutineBlocks(dayMode, rotation)
        val gamingUnlocked = SprintCalendarEngine.isGamingUnlocked(dayMode, checkedIds, rotation)
        val (streak, showNeverMissTwice) = SprintCalendarEngine.computeConsistencyMetrics(
            logsByDate = core.dailyLogs,
            selectedDate = selectedDate
        )
        val subjectMap = core.subjects.associate { it.id to it.nameBn }
        val dueAlerts = SprintCalendarEngine.computeDueSrsAlerts(
            paras = core.quranParas,
            kitabItems = core.kitabSrs,
            subjectNameMap = subjectMap,
            referenceDate = selectedDate
        )

        TrackerUiState(
            isReady = core.subjects.isNotEmpty(),
            isDarkTheme = darkTheme,
            selectedDate = selectedDate,
            daysUntilExam = SprintCalendarEngine.daysUntilExam(SimpleDate.today()),
            sprintDayNumber = SprintCalendarEngine.sprintDayNumber(selectedDate),
            activePhaseId = SprintCalendarEngine.getActivePhaseId(selectedDate),
            activePhaseLabelBn = SprintCalendarEngine.getActivePhaseLabelBn(selectedDate),
            dayMode = dayMode,
            rotation = rotation,
            routineBlocks = blocks,
            checkedBlockIds = checkedIds,
            isGamingUnlocked = gamingUnlocked,
            streakCount = streak,
            showNeverMissTwiceBanner = showNeverMissTwice,
            subjects = core.subjects,
            quranParas = core.quranParas,
            kitabSrsItems = core.kitabSrs,
            dueSrsAlerts = dueAlerts,
            errorNotes = core.errorNotes,
            timerSessions = sessions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrackerUiState()
    )

    // --- Navigation ---
    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    // --- Date & Theme ---
    fun selectDate(date: SimpleDate) {
        val clamped = when {
            date < SprintCalendarEngine.SPRINT_START -> SprintCalendarEngine.SPRINT_START
            date > SprintCalendarEngine.SPRINT_END -> SprintCalendarEngine.SPRINT_END
            else -> date
        }
        _selectedDate.value = clamped
    }

    fun shiftDate(deltaDays: Long) {
        selectDate(_selectedDate.value.plusDays(deltaDays))
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            repository.setPref(TrackerRepository.PREF_DARK_THEME, enabled.toString())
        }
    }

    // --- Routine & Day Modes ---
    fun setDayMode(mode: DayMode) {
        val dateIso = _selectedDate.value.toIsoString()
        viewModelScope.launch {
            repository.setDayMode(dateIso, mode)
        }
    }

    fun toggleRoutineBlock(blockId: String) {
        val dateIso = _selectedDate.value.toIsoString()
        val mode = uiState.value.dayMode
        viewModelScope.launch {
            repository.toggleRoutineBlock(dateIso, blockId, mode)
        }
    }

    // --- Subjects & Chapters ---
    fun updateSubjectProgress(subject: SubjectEntity, progress: Int) {
        viewModelScope.launch {
            repository.updateSubjectProgress(subject, progress)
        }
    }

    fun updateSubjectTag(subject: SubjectEntity, tag: SubjectTag) {
        viewModelScope.launch {
            repository.updateSubjectTag(subject, tag)
        }
    }

    fun updateMantiqPages(subject: SubjectEntity, pages: Int) {
        viewModelScope.launch {
            repository.updateMantiqPages(subject, pages)
        }
    }

    fun addChapter(subject: SubjectEntity, title: String, tag: SubjectTag) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        val existing = InitialDataSeeder.decodeChapters(subject.chaptersJson)
        val newItem = ChapterItem(
            id = "ch_${System.currentTimeMillis()}",
            title = trimmed,
            isDone = false,
            tag = tag
        )
        viewModelScope.launch {
            repository.updateSubjectChapters(subject, existing + newItem)
        }
    }

    fun toggleChapterDone(subject: SubjectEntity, chapterId: String) {
        val updated = InitialDataSeeder.decodeChapters(subject.chaptersJson).map {
            if (it.id == chapterId) it.copy(isDone = !it.isDone) else it
        }
        viewModelScope.launch {
            repository.updateSubjectChapters(subject, updated)
        }
    }

    fun cycleChapterTag(subject: SubjectEntity, chapterId: String) {
        val updated = InitialDataSeeder.decodeChapters(subject.chaptersJson).map {
            if (it.id == chapterId) {
                val next = when (it.tag) {
                    SubjectTag.RED -> SubjectTag.YELLOW
                    SubjectTag.YELLOW -> SubjectTag.GREEN
                    SubjectTag.GREEN -> SubjectTag.RED
                }
                it.copy(tag = next)
            } else it
        }
        viewModelScope.launch {
            repository.updateSubjectChapters(subject, updated)
        }
    }

    fun deleteChapter(subject: SubjectEntity, chapterId: String) {
        val updated = InitialDataSeeder.decodeChapters(subject.chaptersJson)
            .filterNot { it.id == chapterId }
        viewModelScope.launch {
            repository.updateSubjectChapters(subject, updated)
        }
    }

    // --- Quran Daur & 1-3-7-21 ---
    fun autoSchedule30Paras() {
        viewModelScope.launch {
            repository.autoSchedule30Paras()
            _snackbarEvents.tryEmit("৩০ পারার অটো শিডিউল (৮ ডিসে. – ৬ জানু.) সেট হয়েছে!")
        }
    }

    fun toggleParaInitial(para: QuranParaEntity) {
        viewModelScope.launch {
            repository.toggleParaInitial(para, _selectedDate.value)
        }
    }

    fun toggleParaSrs(para: QuranParaEntity, interval: SrsInterval) {
        viewModelScope.launch {
            repository.toggleParaSrs(para, interval)
        }
    }

    fun toggleWeakPara(para: QuranParaEntity) {
        viewModelScope.launch {
            repository.toggleWeakPara(para)
        }
    }

    fun updateParaNote(para: QuranParaEntity, note: String) {
        viewModelScope.launch {
            repository.updateParaNote(para, note)
            _snackbarEvents.tryEmit("মুতাশাবিহাত নোট সেভ হয়েছে।")
        }
    }

    // --- Kitab 1-3-7-21 ---
    fun addKitabSrsItem(subjectId: String, topicTitle: String, dateIso: String) {
        if (topicTitle.isBlank()) return
        viewModelScope.launch {
            repository.addKitabSrsItem(subjectId, topicTitle, dateIso)
            _snackbarEvents.tryEmit("কিতাব ১-৩-৭-২১ তালিকায় যোগ হয়েছে!")
        }
    }

    fun toggleKitabSrs(item: KitabSrsEntity, interval: SrsInterval) {
        viewModelScope.launch {
            repository.toggleKitabSrs(item, interval)
        }
    }

    fun deleteKitabSrs(id: Long) {
        viewModelScope.launch {
            repository.deleteKitabSrs(id)
        }
    }

    fun completeDueAlert(alert: DueSrsAlert) {
        viewModelScope.launch {
            when (alert) {
                is DueSrsAlert.QuranAlert -> repository.markParaSrsDone(alert.paraNumber, alert.interval)
                is DueSrsAlert.KitabAlert -> repository.markKitabSrsDone(alert.itemId, alert.interval)
            }
            _snackbarEvents.tryEmit("মাশাআল্লাহ! রিভিশন সম্পন্ন হয়েছে।")
        }
    }

    // --- Error Notebook & Mutashabihat Vault ---
    fun addErrorNote(
        targetType: String,
        targetKey: String,
        targetLabelBn: String,
        category: ErrorCategory,
        title: String,
        detail: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addErrorNote(
                targetType = targetType,
                targetKey = targetKey,
                targetLabelBn = targetLabelBn,
                categoryCode = category.code,
                title = title,
                detail = detail
            )
            _snackbarEvents.tryEmit("Error খাতায় সংরক্ষণ হয়েছে।")
        }
    }

    fun toggleErrorMastered(note: ErrorNoteEntity) {
        viewModelScope.launch {
            repository.toggleErrorMastered(note)
        }
    }

    fun deleteErrorNote(id: Long) {
        viewModelScope.launch {
            repository.deleteErrorNote(id)
        }
    }

    // --- Focus Timer Engine ---
    fun selectTimerPreset(preset: TimerPreset, autoStart: Boolean = false) {
        timerJob?.cancel()
        val secs = preset.durationMinutes * 60
        _timerState.update { current ->
            current.copy(
                activePreset = preset,
                totalSeconds = secs,
                remainingSeconds = secs,
                isRunning = false,
                finishedRecently = false,
                microGoalIndex = if (preset == TimerPreset.ANTI_SLUMP) {
                    (current.microGoalIndex + 1) % InitialDataSeeder.restartMicroGoals.size
                } else current.microGoalIndex
            )
        }
        if (autoStart) startTimer()
    }

    fun launchTenMinuteRestart() {
        _activeTab.value = AppTab.TIMER
        selectTimerPreset(TimerPreset.ANTI_SLUMP, autoStart = true)
    }

    fun launchGamingTimer() {
        val preset = if (uiState.value.dayMode == DayMode.BUSY) {
            TimerPreset.GAMING_BUSY
        } else {
            TimerPreset.GAMING_NORMAL
        }
        _activeTab.value = AppTab.TIMER
        selectTimerPreset(preset, autoStart = true)
    }

    fun nextMicroGoal() {
        _timerState.update {
            it.copy(microGoalIndex = (it.microGoalIndex + 1) % InitialDataSeeder.restartMicroGoals.size)
        }
    }

    fun startTimer() {
        val current = _timerState.value
        if (current.isRunning) return
        val startRem = if (current.remainingSeconds <= 0) current.totalSeconds else current.remainingSeconds
        _timerState.update { it.copy(remainingSeconds = startRem, isRunning = true, finishedRecently = false) }

        val endRealtimeMs = SystemClock.elapsedRealtime() + startRem * 1000L
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val leftMs = endRealtimeMs - SystemClock.elapsedRealtime()
                val leftSec = ((leftMs + 999L) / 1000L).toInt().coerceAtLeast(0)
                _timerState.update { it.copy(remainingSeconds = leftSec) }
                if (leftSec <= 0) {
                    onTimerCompleted()
                    break
                }
                delay(250L)
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timerState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.update {
            it.copy(
                remainingSeconds = it.totalSeconds,
                isRunning = false,
                finishedRecently = false
            )
        }
    }

    private fun onTimerCompleted() {
        val finished = _timerState.value
        _timerState.update { it.copy(isRunning = false, remainingSeconds = 0, finishedRecently = true) }
        playCompletionChime()
        viewModelScope.launch {
            repository.logTimerSession(
                presetId = finished.activePreset.id,
                labelBn = finished.activePreset.labelBn,
                durationMinutes = finished.activePreset.durationMinutes,
                dateIso = _selectedDate.value.toIsoString()
            )
            _snackbarEvents.tryEmit("আলহামদুলিল্লাহ! ${finished.activePreset.labelBn} সেশন সম্পন্ন হয়েছে।")
        }
    }

    private fun playCompletionChime() {
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 450)
            viewModelScope.launch {
                delay(600)
                runCatching { tg.release() }
            }
        }
    }

    // --- Backup & Restore ---
    suspend fun exportBackupJson(): String = repository.backupService.exportToJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.backupService.importFromJson(rawJson)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("ব্যাকআপ সফলভাবে রিস্টোর হয়েছে!")
            } else {
                _snackbarEvents.tryEmit("ইমপোর্ট ব্যর্থ: সঠিক JSON ব্যাকআপ ফাইল দিন।")
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _selectedDate.value = SprintCalendarEngine.defaultSelectedSprintDate()
            _snackbarEvents.tryEmit("সব ডেটা রিসেট হয়ে নতুনভাবে সেট হয়েছে।")
        }
    }

    fun notifyMessage(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
