package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AppPrefEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.ErrorNoteEntity
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TimerSessionEntity
import com.example.data.seed.InitialDataSeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Portable JSON backup & restore service (zero external serialization reflection overhead).
 */
class BackupService(private val db: AppDatabase) {

    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("app", "MasterBoardQuranTracker2027")
        root.put("exportedAtMillis", System.currentTimeMillis())

        val subjectsArr = JSONArray()
        for (s in db.subjectDao().getAllOnce()) {
            subjectsArr.put(JSONObject().apply {
                put("id", s.id)
                put("orderIndex", s.orderIndex)
                put("nameBn", s.nameBn)
                put("guideBookBn", s.guideBookBn)
                put("categoryBadgeBn", s.categoryBadgeBn)
                put("priorityGroup", s.priorityGroup)
                put("strategyBn", s.strategyBn)
                put("progressPercent", s.progressPercent)
                put("statusTag", s.statusTag)
                put("mantiqPagesRead", s.mantiqPagesRead)
                put("chaptersJson", s.chaptersJson)
            })
        }
        root.put("subjects", subjectsArr)

        val logsArr = JSONArray()
        for (l in db.dailyLogDao().getAllOnce()) {
            logsArr.put(JSONObject().apply {
                put("dateIso", l.dateIso)
                put("dayModeCode", l.dayModeCode)
                put("checkedBlockIdsCsv", l.checkedBlockIdsCsv)
            })
        }
        root.put("dailyLogs", logsArr)

        val parasArr = JSONArray()
        for (p in db.quranParaDao().getAllOnce()) {
            parasArr.put(JSONObject().apply {
                put("paraNumber", p.paraNumber)
                put("initialCompleted", p.initialCompleted)
                put("initialDateIso", p.initialDateIso ?: JSONObject.NULL)
                put("rev1Done", p.rev1Done)
                put("rev3Done", p.rev3Done)
                put("rev7Done", p.rev7Done)
                put("rev21Done", p.rev21Done)
                put("isWeakPara", p.isWeakPara)
                put("mutashabihatNote", p.mutashabihatNote)
            })
        }
        root.put("quranParas", parasArr)

        val kitabSrsArr = JSONArray()
        for (k in db.kitabSrsDao().getAllOnce()) {
            kitabSrsArr.put(JSONObject().apply {
                put("id", k.id)
                put("subjectId", k.subjectId)
                put("topicTitle", k.topicTitle)
                put("completedDateIso", k.completedDateIso)
                put("rev1Done", k.rev1Done)
                put("rev3Done", k.rev3Done)
                put("rev7Done", k.rev7Done)
                put("rev21Done", k.rev21Done)
            })
        }
        root.put("kitabSrs", kitabSrsArr)

        val errorArr = JSONArray()
        for (e in db.errorNoteDao().getAllOnce()) {
            errorArr.put(JSONObject().apply {
                put("id", e.id)
                put("targetType", e.targetType)
                put("targetKey", e.targetKey)
                put("targetLabelBn", e.targetLabelBn)
                put("categoryCode", e.categoryCode)
                put("title", e.title)
                put("detail", e.detail)
                put("isMastered", e.isMastered)
                put("createdAtMillis", e.createdAtMillis)
            })
        }
        root.put("errorNotes", errorArr)

        val timerArr = JSONArray()
        for (t in db.timerSessionDao().getAllOnce()) {
            timerArr.put(JSONObject().apply {
                put("id", t.id)
                put("presetId", t.presetId)
                put("labelBn", t.labelBn)
                put("durationMinutes", t.durationMinutes)
                put("dateIso", t.dateIso)
                put("completedAtMillis", t.completedAtMillis)
            })
        }
        root.put("timerSessions", timerArr)

        val prefsArr = JSONArray()
        for (p in db.appPrefDao().getAllOnce()) {
            prefsArr.put(JSONObject().apply {
                put("key", p.key)
                put("value", p.value)
            })
        }
        root.put("prefs", prefsArr)

        root.toString(2)
    }

    suspend fun importFromJson(rawJson: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson.trim())
            if (root.optString("app") != "MasterBoardQuranTracker2027" &&
                !root.has("subjects") && !root.has("quranParas")
            ) {
                throw IllegalArgumentException("ভুল বা অকার্যকর ব্যাকআপ ফাইল")
            }

            val subjects = mutableListOf<SubjectEntity>()
            root.optJSONArray("subjects")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    subjects.add(
                        SubjectEntity(
                            id = o.getString("id"),
                            orderIndex = o.optInt("orderIndex", i + 1),
                            nameBn = o.getString("nameBn"),
                            guideBookBn = o.optString("guideBookBn", ""),
                            categoryBadgeBn = o.optString("categoryBadgeBn", ""),
                            priorityGroup = o.optString("priorityGroup", "WEAK"),
                            strategyBn = o.optString("strategyBn", ""),
                            progressPercent = o.optInt("progressPercent", 0).coerceIn(0, 100),
                            statusTag = o.optString("statusTag", "RED"),
                            mantiqPagesRead = o.optInt("mantiqPagesRead", 0).coerceIn(0, 50),
                            chaptersJson = o.optString("chaptersJson", "[]")
                        )
                    )
                }
            }

            val logs = mutableListOf<DailyLogEntity>()
            root.optJSONArray("dailyLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    logs.add(
                        DailyLogEntity(
                            dateIso = o.getString("dateIso"),
                            dayModeCode = o.optString("dayModeCode", "NORMAL"),
                            checkedBlockIdsCsv = o.optString("checkedBlockIdsCsv", "")
                        )
                    )
                }
            }

            val paras = mutableListOf<QuranParaEntity>()
            root.optJSONArray("quranParas")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val dateVal = if (o.isNull("initialDateIso")) null else o.optString("initialDateIso").ifBlank { null }
                    paras.add(
                        QuranParaEntity(
                            paraNumber = o.getInt("paraNumber"),
                            initialCompleted = o.optBoolean("initialCompleted", false),
                            initialDateIso = dateVal,
                            rev1Done = o.optBoolean("rev1Done", false),
                            rev3Done = o.optBoolean("rev3Done", false),
                            rev7Done = o.optBoolean("rev7Done", false),
                            rev21Done = o.optBoolean("rev21Done", false),
                            isWeakPara = o.optBoolean("isWeakPara", false),
                            mutashabihatNote = o.optString("mutashabihatNote", "")
                        )
                    )
                }
            }

            val kitabSrs = mutableListOf<KitabSrsEntity>()
            root.optJSONArray("kitabSrs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    kitabSrs.add(
                        KitabSrsEntity(
                            id = o.optLong("id", 0L),
                            subjectId = o.getString("subjectId"),
                            topicTitle = o.getString("topicTitle"),
                            completedDateIso = o.getString("completedDateIso"),
                            rev1Done = o.optBoolean("rev1Done", false),
                            rev3Done = o.optBoolean("rev3Done", false),
                            rev7Done = o.optBoolean("rev7Done", false),
                            rev21Done = o.optBoolean("rev21Done", false)
                        )
                    )
                }
            }

            val errors = mutableListOf<ErrorNoteEntity>()
            root.optJSONArray("errorNotes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    errors.add(
                        ErrorNoteEntity(
                            id = o.optLong("id", 0L),
                            targetType = o.optString("targetType", "SUBJECT"),
                            targetKey = o.optString("targetKey", ""),
                            targetLabelBn = o.optString("targetLabelBn", ""),
                            categoryCode = o.optString("categoryCode", "QAIDA_TARKIB"),
                            title = o.getString("title"),
                            detail = o.optString("detail", ""),
                            isMastered = o.optBoolean("isMastered", false),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val timers = mutableListOf<TimerSessionEntity>()
            root.optJSONArray("timerSessions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    timers.add(
                        TimerSessionEntity(
                            id = o.optLong("id", 0L),
                            presetId = o.optString("presetId", "deep_study"),
                            labelBn = o.optString("labelBn", ""),
                            durationMinutes = o.optInt("durationMinutes", 25),
                            dateIso = o.optString("dateIso", "2026-12-08"),
                            completedAtMillis = o.optLong("completedAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val prefs = mutableListOf<AppPrefEntity>()
            root.optJSONArray("prefs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    prefs.add(AppPrefEntity(o.getString("key"), o.getString("value")))
                }
            }

            db.subjectDao().clearAll()
            db.dailyLogDao().clearAll()
            db.quranParaDao().clearAll()
            db.kitabSrsDao().clearAll()
            db.errorNoteDao().clearAll()
            db.timerSessionDao().clearAll()
            db.appPrefDao().clearAll()

            db.subjectDao().insertAll(subjects.ifEmpty { InitialDataSeeder.defaultSubjects() })
            if (logs.isNotEmpty()) db.dailyLogDao().insertAll(logs)
            db.quranParaDao().insertAll(paras.ifEmpty { InitialDataSeeder.defaultQuranParas() })
            if (kitabSrs.isNotEmpty()) db.kitabSrsDao().insertAll(kitabSrs)
            if (errors.isNotEmpty()) db.errorNoteDao().insertAll(errors)
            if (timers.isNotEmpty()) db.timerSessionDao().insertAll(timers)
            if (prefs.isNotEmpty()) db.appPrefDao().insertAll(prefs)
        }
    }
}
