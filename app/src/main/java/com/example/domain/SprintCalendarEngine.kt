package com.example.domain

import com.example.data.local.DailyLogEntity
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.model.DayMode
import com.example.data.model.DueSrsAlert
import com.example.data.model.RotationPlan
import com.example.data.model.RoutineBlock
import com.example.data.model.SrsInterval

object SprintCalendarEngine {

    val SETUP_DATE = SimpleDate(2026, 12, 7)
    val SPRINT_START = SimpleDate(2026, 12, 8)
    val PHASE_1A_END = SimpleDate(2026, 12, 22)
    val PHASE_1B_END = SimpleDate(2026, 12, 31)
    val PHASE_2_END = SimpleDate(2027, 1, 12)
    val SPRINT_END = SimpleDate(2027, 1, 19)
    val EXAM_DATE = SimpleDate(2027, 1, 20)

    const val TOTAL_SPRINT_DAYS = 43

    /** All 43 sprint dates (Dec 8, 2026 – Jan 19, 2027) */
    val allSprintDates: List<SimpleDate> by lazy {
        (0L until TOTAL_SPRINT_DAYS.toLong()).map { SPRINT_START.plusDays(it) }
    }

    /** Clamps any real-world date to the active sprint selector range (Dec 8 – Jan 19). */
    fun defaultSelectedSprintDate(today: SimpleDate = SimpleDate.today()): SimpleDate {
        return when {
            today < SPRINT_START -> SPRINT_START
            today > SPRINT_END -> SPRINT_END
            else -> today
        }
    }

    /** Days remaining until Exam Day (Jan 20, 2027) from the given reference date. */
    fun daysUntilExam(fromDate: SimpleDate = SimpleDate.today()): Long {
        return fromDate.daysUntil(EXAM_DATE).coerceAtLeast(0L)
    }

    /** 1-based sprint day number (1..43), or 0 if before Dec 8. */
    fun sprintDayNumber(date: SimpleDate): Int {
        val diff = SPRINT_START.daysUntil(date).toInt()
        return when {
            diff < 0 -> 0
            diff >= TOTAL_SPRINT_DAYS -> TOTAL_SPRINT_DAYS
            else -> diff + 1
        }
    }

    fun getActivePhaseId(date: SimpleDate): String = when {
        date < SPRINT_START -> "phase_0"
        date <= PHASE_1A_END -> "phase_1a"
        date <= PHASE_1B_END -> "phase_1b"
        date <= PHASE_2_END -> "phase_2"
        else -> "phase_3"
    }

    fun getActivePhaseLabelBn(date: SimpleDate): String = when (getActivePhaseId(date)) {
        "phase_0" -> "ফেজ ০ — সেটআপ রাত (৭ ডিসে.)"
        "phase_1a" -> "ফেজ ১A — ফাউন্ডেশন ও মানতিক শেষ (৮–২২ ডিসে.)"
        "phase_1b" -> "ফেজ ১B — সিলেবাস ১০০% সম্পন্ন (২৩–৩১ ডিসে.)"
        "phase_2" -> "ফেজ ২ — ফুল রিভিশন ও বোর্ড প্রশ্ন (১–১২ জানু.)"
        else -> "ফেজ ৩ — ফাইনাল অ্যাটাক (১৩–১৯ জানু.)"
    }

    /**
     * 4-Day Subject Rotation Engine (Dec 8 – Jan 19).
     * Auto-switches Night subject on Day 1 & Day 2 after Dec 22.
     */
    fun getRotationForDate(date: SimpleDate): RotationPlan {
        val offset = SPRINT_START.daysUntil(date).toInt()
        val cycleIndex = ((offset % 4) + 4) % 4 // 0..3
        val isPostDec22 = date > PHASE_1A_END

        return when (cycleIndex) {
            0 -> RotationPlan(
                cycleDayNumber = 1,
                morningSubject = "হেদায়াতুন নাহু",
                afternoonSubject = "নূরুল ঈযাহ",
                nightSubject = if (isPostDec22) "আল ইরশাদ ৪" else "তাইসীরুল মানতিক + মাবাদিউল উসুল",
                isPostDec22Switch = isPostDec22
            )
            1 -> RotationPlan(
                cycleDayNumber = 2,
                morningSubject = "নুজহাতুত তারফ ফি ফান্নিস সারফ",
                afternoonSubject = "সীরাতে খাতামুল আম্বিয়া",
                nightSubject = if (isPostDec22) "আল আদাব আর রশীদ" else "তাইসীরুল মানতিক + মাবাদিউল উসুল",
                isPostDec22Switch = isPostDec22
            )
            2 -> RotationPlan(
                cycleDayNumber = 3,
                morningSubject = "হেদায়াতুন নাহু",
                afternoonSubject = "নূরুল ঈযাহ",
                nightSubject = "আল ইরশাদ ৪",
                isPostDec22Switch = false
            )
            else -> RotationPlan(
                cycleDayNumber = 4,
                morningSubject = "নুজহাতুত তারফ ফি ফান্নিস সারফ",
                afternoonSubject = "সীরাতে খাতামুল আম্বিয়া",
                nightSubject = "আল আদাব আর রশীদ",
                isPostDec22Switch = false
            )
        }
    }

    fun getRoutineBlocks(mode: DayMode, rotation: RotationPlan): List<RoutineBlock> {
        return when (mode) {
            DayMode.NORMAL -> listOf(
                RoutineBlock(
                    id = "fajr_daur",
                    timeLabelBn = "ফজরের পর • ২৫ মি.",
                    titleBn = "কুরআন দোর ১ (আধা পারা)",
                    detailBn = ""
                ),
                RoutineBlock(
                    id = "block_1",
                    timeLabelBn = "৬:০০ – ৮:৩০ • ২.৫ ঘণ্টা",
                    titleBn = "ব্লক ১: ${rotation.morningSubject}",
                    detailBn = "",
                    requiredForGaming = true
                ),
                RoutineBlock(
                    id = "buffer_zone",
                    timeLabelBn = "৮:৩০ – ২:৩০",
                    titleBn = "বিরতি ও বাড়ির কাজ / মাদ্রাসা",
                    detailBn = "",
                    isBufferInfo = true
                ),
                RoutineBlock(
                    id = "block_2",
                    timeLabelBn = "৩:০০ – ৫:০০ • ২ ঘণ্টা",
                    titleBn = "ব্লক ২: ${rotation.afternoonSubject}",
                    detailBn = "",
                    requiredForGaming = true
                ),
                RoutineBlock(
                    id = "asr_daur",
                    timeLabelBn = "আসর – মাগরিব",
                    titleBn = "কুরআন দোর ২ (আধা পারা) + গেম",
                    detailBn = ""
                ),
                RoutineBlock(
                    id = "block_3",
                    timeLabelBn = "৭:০০ – ৯:৩০ • ২ ঘণ্টা",
                    titleBn = "ব্লক ৩: ${rotation.nightSubject} + ব্লার্টিং",
                    detailBn = ""
                )
            )

            DayMode.BUSY -> listOf(
                RoutineBlock(
                    id = "fajr_daur",
                    timeLabelBn = "ফজরের পর • ২৫ মি.",
                    titleBn = "কুরআন দোর ১ (আধা পারা)",
                    detailBn = ""
                ),
                RoutineBlock(
                    id = "block_1",
                    timeLabelBn = "৬:০০ – ৮:৩০ • ২.৫ ঘণ্টা",
                    titleBn = "ব্লক ১: ${rotation.morningSubject}",
                    detailBn = "",
                    requiredForGaming = true
                ),
                RoutineBlock(
                    id = "buffer_zone",
                    timeLabelBn = "৮:৩০ – আসর",
                    titleBn = "ব্যস্ততা / মেহমানদারি বিরতি",
                    detailBn = "",
                    isBufferInfo = true
                ),
                RoutineBlock(
                    id = "asr_daur",
                    timeLabelBn = "আসর – মাগরিব",
                    titleBn = "কুরআন দোর ২ (আধা পারা) + ২৫ মি. গেম",
                    detailBn = ""
                ),
                RoutineBlock(
                    id = "block_3",
                    timeLabelBn = "৮:০০ – ৯:৩০ • ১.৫ ঘণ্টা",
                    titleBn = "রাত: ${rotation.nightSubject} + Error খাতা",
                    detailBn = ""
                )
            )

            DayMode.EMERGENCY -> listOf(
                RoutineBlock(
                    id = "emergency_daur",
                    timeLabelBn = "যেকোনো সময় • ২৫ মি.",
                    titleBn = "কুরআন দোর (আধা পারা)",
                    detailBn = ""
                ),
                RoutineBlock(
                    id = "emergency_rev",
                    timeLabelBn = "যেকোনো সময় • ৪৫ মি.",
                    titleBn = "Error খাতা ও ১-৩-৭-২১ রিভিশন",
                    detailBn = ""
                )
            )
        }
    }

    fun isGamingUnlocked(mode: DayMode, checkedIds: Set<String>, rotation: RotationPlan): Boolean {
        if (mode == DayMode.EMERGENCY) return false
        val required = getRoutineBlocks(mode, rotation).filter { it.requiredForGaming }
        return required.isNotEmpty() && required.all { it.id in checkedIds }
    }

    /** Computes active study streak and whether "Never Miss Twice" guardian banner should appear. */
    fun computeConsistencyMetrics(
        logsByDate: Map<String, DailyLogEntity>,
        selectedDate: SimpleDate
    ): Pair<Int, Boolean> {
        fun hasActivity(date: SimpleDate): Boolean {
            val log = logsByDate[date.toIsoString()] ?: return false
            return log.checkedBlockIdsCsv.split(",").any { it.isNotBlank() }
        }

        // Streak: count backwards from selectedDate (or yesterday if selectedDate hasn't been checked yet)
        var streak = 0
        var cursor = if (hasActivity(selectedDate)) selectedDate else selectedDate.minusDays(1)
        while (cursor >= SETUP_DATE && hasActivity(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }

        // Never Miss Twice Guardian:
        // Show calm encouraging banner if yesterday (>= SPRINT_START) had 0 tasks completed
        // AND today hasn't completed any task yet (or keep gentle reminder until first task today).
        val yesterday = selectedDate.minusDays(1)
        val missedYesterday = yesterday >= SPRINT_START && !hasActivity(yesterday)
        val todayNotStarted = !hasActivity(selectedDate)
        val showNeverMissTwice = missedYesterday && todayNotStarted

        return streak to showNeverMissTwice
    }

    /** Unified 1-3-7-21 due alerts for BOTH Quran Paras and Kitab SRS Topics on or before referenceDate. */
    fun computeDueSrsAlerts(
        paras: List<QuranParaEntity>,
        kitabItems: List<KitabSrsEntity>,
        subjectNameMap: Map<String, String>,
        referenceDate: SimpleDate
    ): List<DueSrsAlert> {
        val alerts = mutableListOf<DueSrsAlert>()

        for (para in paras) {
            val baseDate = para.initialDateIso?.let { SimpleDate.parseIso(it) } ?: continue
            // Only generate SRS reminders once initial Daur is checked (or scheduled <= referenceDate and checked)
            if (!para.initialCompleted) continue

            val intervals = listOf(
                Triple(SrsInterval.DAY_1, para.rev1Done, baseDate.plusDays(1)),
                Triple(SrsInterval.DAY_3, para.rev3Done, baseDate.plusDays(3)),
                Triple(SrsInterval.DAY_7, para.rev7Done, baseDate.plusDays(7)),
                Triple(SrsInterval.DAY_21, para.rev21Done, baseDate.plusDays(21))
            )
            for ((interval, done, dueDate) in intervals) {
                if (!done && dueDate <= referenceDate) {
                    val overdue = dueDate.daysUntil(referenceDate)
                    alerts.add(
                        DueSrsAlert.QuranAlert(
                            paraNumber = para.paraNumber,
                            titleBn = "কুরআন পারা ${para.paraNumber.toBengali()} (${interval.labelBn} রিভিশন)",
                            subtitleBn = if (para.isWeakPara) "দুর্বল পারা • মূল দোর: ${baseDate.formatBengaliShort()}"
                            else "মূল দোর: ${baseDate.formatBengaliShort()}",
                            interval = interval,
                            dueDate = dueDate,
                            overdueDays = overdue
                        )
                    )
                }
            }
        }

        for (item in kitabItems) {
            val baseDate = SimpleDate.parseIso(item.completedDateIso) ?: continue
            val subjectName = subjectNameMap[item.subjectId] ?: item.subjectId
            val intervals = listOf(
                Triple(SrsInterval.DAY_1, item.rev1Done, baseDate.plusDays(1)),
                Triple(SrsInterval.DAY_3, item.rev3Done, baseDate.plusDays(3)),
                Triple(SrsInterval.DAY_7, item.rev7Done, baseDate.plusDays(7)),
                Triple(SrsInterval.DAY_21, item.rev21Done, baseDate.plusDays(21))
            )
            for ((interval, done, dueDate) in intervals) {
                if (!done && dueDate <= referenceDate) {
                    val overdue = dueDate.daysUntil(referenceDate)
                    alerts.add(
                        DueSrsAlert.KitabAlert(
                            itemId = item.id,
                            subjectNameBn = subjectName,
                            titleBn = "${item.topicTitle} (${interval.labelBn})",
                            subtitleBn = "$subjectName • পড়া: ${baseDate.formatBengaliShort()}",
                            interval = interval,
                            dueDate = dueDate,
                            overdueDays = overdue
                        )
                    )
                }
            }
        }

        return alerts.sortedWith(compareByDescending<DueSrsAlert> { it.overdueDays }.thenBy { it.dueDate })
    }
}
