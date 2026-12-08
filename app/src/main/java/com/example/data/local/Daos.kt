package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY orderIndex ASC")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY orderIndex ASC")
    suspend fun getAllOnce(): List<SubjectEntity>

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subjects: List<SubjectEntity>)

    @Update
    suspend fun update(subject: SubjectEntity)

    @Query("DELETE FROM subjects")
    suspend fun clearAll()
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs")
    fun observeAll(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs")
    suspend fun getAllOnce(): List<DailyLogEntity>

    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<DailyLogEntity>)

    @Query("DELETE FROM daily_logs")
    suspend fun clearAll()
}

@Dao
interface QuranParaDao {
    @Query("SELECT * FROM quran_paras ORDER BY paraNumber ASC")
    fun observeAll(): Flow<List<QuranParaEntity>>

    @Query("SELECT * FROM quran_paras ORDER BY paraNumber ASC")
    suspend fun getAllOnce(): List<QuranParaEntity>

    @Query("SELECT COUNT(*) FROM quran_paras")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(paras: List<QuranParaEntity>)

    @Update
    suspend fun update(para: QuranParaEntity)

    @Query("DELETE FROM quran_paras")
    suspend fun clearAll()
}

@Dao
interface KitabSrsDao {
    @Query("SELECT * FROM kitab_srs ORDER BY completedDateIso DESC, id DESC")
    fun observeAll(): Flow<List<KitabSrsEntity>>

    @Query("SELECT * FROM kitab_srs ORDER BY id ASC")
    suspend fun getAllOnce(): List<KitabSrsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: KitabSrsEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<KitabSrsEntity>)

    @Update
    suspend fun update(item: KitabSrsEntity)

    @Query("DELETE FROM kitab_srs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM kitab_srs")
    suspend fun clearAll()
}

@Dao
interface ErrorNoteDao {
    @Query("SELECT * FROM error_notes ORDER BY isMastered ASC, createdAtMillis DESC")
    fun observeAll(): Flow<List<ErrorNoteEntity>>

    @Query("SELECT * FROM error_notes ORDER BY id ASC")
    suspend fun getAllOnce(): List<ErrorNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: ErrorNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<ErrorNoteEntity>)

    @Update
    suspend fun update(note: ErrorNoteEntity)

    @Query("DELETE FROM error_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM error_notes")
    suspend fun clearAll()
}

@Dao
interface TimerSessionDao {
    @Query("SELECT * FROM timer_sessions ORDER BY completedAtMillis DESC LIMIT 60")
    fun observeRecent(): Flow<List<TimerSessionEntity>>

    @Query("SELECT * FROM timer_sessions ORDER BY id ASC")
    suspend fun getAllOnce(): List<TimerSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TimerSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<TimerSessionEntity>)

    @Query("DELETE FROM timer_sessions")
    suspend fun clearAll()
}

@Dao
interface AppPrefDao {
    @Query("SELECT * FROM app_prefs")
    fun observeAll(): Flow<List<AppPrefEntity>>

    @Query("SELECT * FROM app_prefs")
    suspend fun getAllOnce(): List<AppPrefEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pref: AppPrefEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prefs: List<AppPrefEntity>)

    @Query("DELETE FROM app_prefs")
    suspend fun clearAll()
}
