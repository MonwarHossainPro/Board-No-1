package com.example.domain

import java.util.Calendar

/**
 * Lightweight, API-24-compatible civil date without java.time desugaring overhead.
 * Uses Howard Hinnant's civil/epoch-day integer algorithms for exact, fast calendar math.
 */
data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<SimpleDate> {

    fun toEpochDay(): Long {
        val y = if (month <= 2) year - 1 else year
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val m = month
        val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era.toLong() * 146097L + doe.toLong() - 719468L
    }

    fun plusDays(days: Long): SimpleDate = fromEpochDay(toEpochDay() + days)

    fun minusDays(days: Long): SimpleDate = plusDays(-days)

    fun daysUntil(other: SimpleDate): Long = other.toEpochDay() - this.toEpochDay()

    fun toIsoString(): String {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    /** 0 = Sunday, 1 = Monday, ..., 6 = Saturday */
    fun dayOfWeekIndex(): Int {
        // 1970-01-01 (epochDay 0) was Thursday (4)
        val mod = ((toEpochDay() + 4) % 7 + 7) % 7
        return mod.toInt()
    }

    fun formatBengaliShort(): String {
        val monthName = BENGALI_MONTHS_SHORT.getOrElse(month - 1) { "" }
        return "${day.toBengali()} $monthName"
    }

    fun formatBengaliFull(): String {
        val weekday = BENGALI_WEEKDAYS.getOrElse(dayOfWeekIndex()) { "" }
        val monthName = BENGALI_MONTHS_FULL.getOrElse(month - 1) { "" }
        return "$weekday, ${day.toBengali()} $monthName ${year.toBengali()}"
    }

    fun formatBengaliDayMonthYear(): String {
        val monthName = BENGALI_MONTHS_SHORT.getOrElse(month - 1) { "" }
        return "${day.toBengali()} $monthName ${year.toBengali()}"
    }

    override fun compareTo(other: SimpleDate): Int =
        this.toEpochDay().compareTo(other.toEpochDay())

    companion object {
        private val BENGALI_MONTHS_SHORT = listOf(
            "জানু.", "ফেব্রু.", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টে.", "অক্টো.", "নভে.", "ডিসে."
        )
        private val BENGALI_MONTHS_FULL = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        private val BENGALI_WEEKDAYS = listOf(
            "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
        )

        fun fromEpochDay(epochDay: Long): SimpleDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = (z - era * 146097L).toInt()
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era.toInt() * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = mp + (if (mp < 10) 3 else -9)
            val finalYear = y + (if (m <= 2) 1 else 0)
            return SimpleDate(finalYear, m, d)
        }

        fun parseIso(iso: String): SimpleDate? {
            val parts = iso.trim().split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            return SimpleDate(y, m, d)
        }

        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

fun Int.toBengali(): String = this.toString().toBengaliDigits()
fun Long.toBengali(): String = this.toString().toBengaliDigits()

fun String.toBengaliDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        sb.append(
            when (ch) {
                '0' -> '০'
                '1' -> '১'
                '2' -> '২'
                '3' -> '৩'
                '4' -> '৪'
                '5' -> '৫'
                '6' -> '৬'
                '7' -> '৭'
                '8' -> '৮'
                '9' -> '৯'
                else -> ch
            }
        )
    }
    return sb.toString()
}
