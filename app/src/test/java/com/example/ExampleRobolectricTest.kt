package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import com.example.notifications.SrsNotificationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("বোর্ড ও দোর ট্র্যাকার", appName)
    }

    @Test
    fun `sprint calendar spans 43 days from Dec 8 2026 to Jan 19 2027`() {
        assertEquals(43, SprintCalendarEngine.allSprintDates.size)
        assertEquals(SimpleDate(2026, 12, 8), SprintCalendarEngine.allSprintDates.first())
        assertEquals(SimpleDate(2027, 1, 19), SprintCalendarEngine.allSprintDates.last())
        assertEquals(1, SprintCalendarEngine.sprintDayNumber(SimpleDate(2026, 12, 8)))
        assertEquals(43, SprintCalendarEngine.sprintDayNumber(SimpleDate(2027, 1, 19)))
    }

    @Test
    fun `1-3-7-21 spaced repetition computes upcoming due dates for quran and kitab`() {
        val base = SimpleDate(2026, 12, 8)
        val para1 = QuranParaEntity(
            paraNumber = 1,
            initialCompleted = true,
            initialDateIso = base.toIsoString()
        )
        val kitabTopic = KitabSrsEntity(
            id = 1L,
            subjectId = "w1_hedayatun_nahu",
            topicTitle = "মারফূআত",
            completedDateIso = base.toIsoString(),
            rev1Done = true
        )

        val upcoming = SrsNotificationEngine.computeUpcomingDueDates(
            paras = listOf(para1),
            kitabItems = listOf(kitabTopic),
            fromDate = base
        )
        assertEquals(
            listOf(
                base.plusDays(1),
                base.plusDays(3),
                base.plusDays(7),
                base.plusDays(21)
            ),
            upcoming
        )

        val day3Alerts = SprintCalendarEngine.computeDueSrsAlerts(
            paras = listOf(para1),
            kitabItems = listOf(kitabTopic),
            subjectNameMap = mapOf("w1_hedayatun_nahu" to "হেদায়াতুন নাহু"),
            referenceDate = base.plusDays(3)
        )
        assertTrue(day3Alerts.size >= 3)
    }
}
