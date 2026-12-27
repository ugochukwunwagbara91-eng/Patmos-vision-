package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BibleBookEntity::class,
        BibleVerseEntity::class,
        SceneEntity::class,
        HotspotEntity::class,
        DetourEntity::class,
        CrossReferenceEntity::class,
        SceneVersionEntity::class,
        SceneProgressEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        JourneyMetaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PatmosDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao
    abstract fun sceneDao(): SceneDao
    abstract fun detourDao(): DetourDao
    abstract fun crossRefDao(): CrossRefDao
    abstract fun journalDao(): JournalDao
    abstract fun journeyMetaDao(): JourneyMetaDao

    companion object {
        @Volatile
        private var INSTANCE: PatmosDatabase? = null

        fun getInstance(context: Context): PatmosDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PatmosDatabase::class.java,
                    "patmos_vision.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
