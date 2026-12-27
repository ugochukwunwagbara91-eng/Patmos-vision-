package com.example.di

import android.content.Context
import com.example.data.db.PatmosDatabase
import com.example.data.repository.PatmosRepository
import com.example.data.seed.BibleLoader
import com.example.data.seed.CrossRefSeeder
import com.example.data.seed.JourneySeeder
import com.example.engine.BackupManager
import com.example.engine.PreferencesManager
import com.example.engine.TtsManager

class AppContainer(context: Context) {
    val database: PatmosDatabase = PatmosDatabase.getInstance(context)
    val bibleLoader: BibleLoader = BibleLoader(context, database)
    val crossRefSeeder: CrossRefSeeder = CrossRefSeeder(database)
    val journeySeeder: JourneySeeder = JourneySeeder(database)
    val repository: PatmosRepository = PatmosRepository(database, bibleLoader, crossRefSeeder, journeySeeder)
    val preferencesManager: PreferencesManager = PreferencesManager(context)
    val ttsManager: TtsManager = TtsManager(context)
    val backupManager: BackupManager = BackupManager(context, database)
}
