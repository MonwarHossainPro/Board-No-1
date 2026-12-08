package com.example.data.model

import com.example.domain.SimpleDate

enum class AppTab(val route: String, val labelBn: String) {
    TODAY("today", "আজ"),
    SUBJECTS("subjects", "কিতাব"),
    QURAN_SRS("quran_srs", "কুরআন"),
    TIMER("timer", "টাইমার"),
    ERROR_VAULT("error_vault", "খাতা"),
    TIPS_BACKUP("tips_backup", "টিপস")
}

enum class DayMode(
    val code: String,
    val shortTitleBn: String,
    val fullTitleBn: String,
    val summaryBn: String,
    val gamingMinutes: Int
) {
    NORMAL(
        code = "NORMAL",
        shortTitleBn = "নরমাল",
        fullTitleBn = "নরমাল দিন",
        summaryBn = "৬.৫ ঘণ্টা পড়া + ১ পারা দোর + ৫০ মি. গেম",
        gamingMinutes = 45
    ),
    BUSY(
        code = "BUSY",
        shortTitleBn = "ব্যস্ত দিন",
        fullTitleBn = "ব্যস্ত দিন (মেহমান/বাড়ির কাজ)",
        summaryBn = "৪ ঘণ্টা পড়া + ১ পারা দোর + ২৫ মি. গেম",
        gamingMinutes = 25
    ),
    EMERGENCY(
        code = "EMERGENCY",
        shortTitleBn = "ইমার্জেন্সি",
        fullTitleBn = "ইমার্জেন্সি দিন (চরম ব্যস্ততা)",
        summaryBn = "৪৫ মি. রিভিশন + আধা পারা দোর (স্ট্রিক রক্ষা)",
        gamingMinutes = 0
    );

    companion object {
        fun fromCode(code: String): DayMode = entries.firstOrNull { it.code == code } ?: NORMAL
    }
}

enum class SubjectTag(val code: String, val labelBn: String) {
    RED("RED", "পারি না"),
    YELLOW("YELLOW", "মোটামুটি"),
    GREEN("GREEN", "পারি");

    companion object {
        fun fromCode(code: String): SubjectTag = entries.firstOrNull { it.code == code } ?: YELLOW
    }
}

enum class ErrorCategory(val code: String, val labelBn: String) {
    QAIDA_TARKIB("QAIDA_TARKIB", "কায়দা/তারকীব"),
    TALIL("TALIL", "তা'লীল"),
    MASALA("MASALA", "মাসআলা"),
    DATE_YEAR("DATE_YEAR", "সাল-তারিখ"),
    PARIBHASHA("PARIBHASHA", "পরিভাষা"),
    MUTASHABIHAT("MUTASHABIHAT", "মুতাশাবিহাত");

    companion object {
        fun fromCode(code: String): ErrorCategory =
            entries.firstOrNull { it.code == code } ?: QAIDA_TARKIB
    }
}

enum class TimerPreset(
    val id: String,
    val labelBn: String,
    val subtitleBn: String,
    val durationMinutes: Int
) {
    DEEP_STUDY("deep_study", "৫০ মি. পড়া", "ডিপ স্টাডি ব্লক", 50),
    SHORT_BREAK("short_break", "১০ মি. বিরতি", "ফোন ছাড়া বিরতি", 10),
    ANTI_SLUMP("anti_slump", "১০ মি. রিস্টার্ট", "অ্যান্টি-স্ল্যাম্প কুইক স্টার্ট", 10),
    QURAN_DAUR("quran_daur", "২৫ মি. কুরআন দোর", "আধা পারা (১০ পৃষ্ঠা)", 25),
    GAMING_NORMAL("gaming_normal", "৪৫ মি. গেমিং", "নরমাল দিনের রিওয়ার্ড", 45),
    GAMING_BUSY("gaming_busy", "২৫ মি. গেমিং", "ব্যস্ত দিনের রিওয়ার্ড", 25);

    companion object {
        fun fromId(id: String): TimerPreset = entries.firstOrNull { it.id == id } ?: DEEP_STUDY
    }
}

enum class SrsInterval(val days: Int, val labelBn: String) {
    DAY_1(1, "+১ দিন"),
    DAY_3(3, "+৩ দিন"),
    DAY_7(7, "+৭ দিন"),
    DAY_21(21, "+২১ দিন")
}

data class ChapterItem(
    val id: String,
    val title: String,
    val isDone: Boolean = false,
    val tag: SubjectTag = SubjectTag.RED
)

data class RoutineBlock(
    val id: String,
    val timeLabelBn: String,
    val titleBn: String,
    val detailBn: String,
    val requiredForGaming: Boolean = false,
    val isBufferInfo: Boolean = false
)

data class RotationPlan(
    val cycleDayNumber: Int, // 1..4
    val morningSubject: String,
    val afternoonSubject: String,
    val nightSubject: String,
    val isPostDec22Switch: Boolean
)

data class RoadmapPhase(
    val id: String,
    val badgeBn: String,
    val titleBn: String,
    val dateRangeBn: String,
    val bulletsBn: List<String>
)

sealed class DueSrsAlert {
    abstract val id: String
    abstract val titleBn: String
    abstract val subtitleBn: String
    abstract val interval: SrsInterval
    abstract val dueDate: SimpleDate
    abstract val overdueDays: Long

    data class QuranAlert(
        val paraNumber: Int,
        override val titleBn: String,
        override val subtitleBn: String,
        override val interval: SrsInterval,
        override val dueDate: SimpleDate,
        override val overdueDays: Long
    ) : DueSrsAlert() {
        override val id: String = "quran_${paraNumber}_${interval.days}"
    }

    data class KitabAlert(
        val itemId: Long,
        val subjectNameBn: String,
        override val titleBn: String,
        override val subtitleBn: String,
        override val interval: SrsInterval,
        override val dueDate: SimpleDate,
        override val overdueDays: Long
    ) : DueSrsAlert() {
        override val id: String = "kitab_${itemId}_${interval.days}"
    }
}

data class StrategyTip(
    val id: String,
    val numberBn: String,
    val titleBn: String,
    val subtitleBn: String,
    val pointsBn: List<String>
)
