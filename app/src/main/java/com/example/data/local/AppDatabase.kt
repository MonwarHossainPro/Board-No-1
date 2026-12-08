package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SubjectEntity::class,
        DailyLogEntity::class,
        QuranParaEntity::class,
        KitabSrsEntity::class,
        ErrorNoteEntity::class,
        TimerSessionEntity::class,
        AppPrefEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun quranParaDao(): QuranParaDao
    abstract fun kitabSrsDao(): KitabSrsDao
    abstract fun errorNoteDao(): ErrorNoteDao
    abstract fun timerSessionDao(): TimerSessionDao
    abstract fun appPrefDao(): AppPrefDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "board_quran_tracker_2027.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
