package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BibleBookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<BibleVerseEntity>)

    @Query("SELECT COUNT(*) FROM bible_books")
    suspend fun countBooks(): Int

    @Query("SELECT COUNT(*) FROM bible_verses")
    suspend fun countVerses(): Int

    @Query("SELECT COALESCE(SUM(chapterCount), 0) FROM bible_books")
    suspend fun countChapters(): Int

    @Query("SELECT * FROM bible_books ORDER BY id ASC")
    fun observeBooks(): Flow<List<BibleBookEntity>>

    @Query("SELECT * FROM bible_books ORDER BY id ASC")
    suspend fun getAllBooks(): List<BibleBookEntity>

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter ORDER BY verse ASC")
    suspend fun getChapterVerses(bookName: String, chapter: Int): List<BibleVerseEntity>

    @Query(
        """
        SELECT * FROM bible_verses 
        WHERE bookName = :bookName 
          AND (
            (chapter > :startChapter AND chapter < :endChapter)
            OR (:startChapter = :endChapter AND chapter = :startChapter AND verse BETWEEN :startVerse AND :endVerse)
            OR (:startChapter != :endChapter AND chapter = :startChapter AND verse >= :startVerse)
            OR (:startChapter != :endChapter AND chapter = :endChapter AND verse <= :endVerse)
          )
        ORDER BY chapter ASC, verse ASC
        """
    )
    suspend fun getVerseRange(
        bookName: String,
        startChapter: Int,
        startVerse: Int,
        endChapter: Int,
        endVerse: Int
    ): List<BibleVerseEntity>

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter AND verse = :verse LIMIT 1")
    suspend fun getSingleVerse(bookName: String, chapter: Int, verse: Int): BibleVerseEntity?

    @Query("SELECT * FROM bible_verses WHERE text LIKE '%' || :query || '%' ORDER BY bookId ASC, chapter ASC, verse ASC LIMIT 120")
    suspend fun searchVerses(query: String): List<BibleVerseEntity>

    @Query("SELECT MAX(verse) FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter")
    suspend fun getMaxVerseInChapter(bookName: String, chapter: Int): Int?

    @Query("DELETE FROM bible_verses")
    suspend fun clearVerses()

    @Query("DELETE FROM bible_books")
    suspend fun clearBooks()
}

@Dao
interface SceneDao {
    @Query("SELECT * FROM scenes ORDER BY orderIndex ASC")
    fun observeAllScenes(): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes WHERE status != 'Archived' ORDER BY orderIndex ASC")
    fun observeActiveScenes(): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes ORDER BY orderIndex ASC")
    suspend fun getAllScenes(): List<SceneEntity>

    @Query("SELECT * FROM scenes WHERE id = :id LIMIT 1")
    fun observeScene(id: Long): Flow<SceneEntity?>

    @Query("SELECT * FROM scenes WHERE id = :id LIMIT 1")
    suspend fun getScene(id: Long): SceneEntity?

    @Query("SELECT COUNT(*) FROM scenes")
    suspend fun countScenes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScene(scene: SceneEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenes(scenes: List<SceneEntity>)

    @Update
    suspend fun updateScene(scene: SceneEntity)

    @Update
    suspend fun updateScenes(scenes: List<SceneEntity>)

    @Query("DELETE FROM scenes WHERE id = :id")
    suspend fun deleteSceneById(id: Long)

    @Query("DELETE FROM scenes")
    suspend fun clearScenes()

    // Hotspots
    @Query("SELECT * FROM hotspots WHERE sceneId = :sceneId ORDER BY id ASC")
    fun observeHotspots(sceneId: Long): Flow<List<HotspotEntity>>

    @Query("SELECT * FROM hotspots ORDER BY sceneId ASC, id ASC")
    fun observeAllHotspots(): Flow<List<HotspotEntity>>

    @Query("SELECT * FROM hotspots WHERE sceneId = :sceneId ORDER BY id ASC")
    suspend fun getHotspots(sceneId: Long): List<HotspotEntity>

    @Query("SELECT * FROM hotspots ORDER BY sceneId ASC, id ASC")
    suspend fun getAllHotspots(): List<HotspotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspot(hotspot: HotspotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspots(hotspots: List<HotspotEntity>)

    @Update
    suspend fun updateHotspot(hotspot: HotspotEntity)

    @Query("DELETE FROM hotspots WHERE id = :id")
    suspend fun deleteHotspotById(id: Long)

    @Query("DELETE FROM hotspots WHERE sceneId = :sceneId")
    suspend fun deleteHotspotsForScene(sceneId: Long)

    @Query("DELETE FROM hotspots")
    suspend fun clearHotspots()

    // Versions
    @Query("SELECT * FROM scene_versions WHERE sceneId = :sceneId ORDER BY versionNumber DESC")
    fun observeVersions(sceneId: Long): Flow<List<SceneVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: SceneVersionEntity): Long

    @Query("DELETE FROM scene_versions WHERE sceneId = :sceneId")
    suspend fun deleteVersionsForScene(sceneId: Long)
}

@Dao
interface DetourDao {
    @Query("SELECT * FROM detours ORDER BY returnSceneId ASC, orderInScene ASC, id ASC")
    fun observeAllDetours(): Flow<List<DetourEntity>>

    @Query("SELECT * FROM detours ORDER BY returnSceneId ASC, orderInScene ASC, id ASC")
    suspend fun getAllDetours(): List<DetourEntity>

    @Query("SELECT * FROM detours WHERE returnSceneId = :sceneId ORDER BY orderInScene ASC, id ASC")
    fun observeDetoursForScene(sceneId: Long): Flow<List<DetourEntity>>

    @Query("SELECT * FROM detours WHERE id = :id LIMIT 1")
    fun observeDetour(id: Long): Flow<DetourEntity?>

    @Query("SELECT * FROM detours WHERE id = :id LIMIT 1")
    suspend fun getDetour(id: Long): DetourEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetour(detour: DetourEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetours(detours: List<DetourEntity>)

    @Update
    suspend fun updateDetour(detour: DetourEntity)

    @Query("DELETE FROM detours WHERE id = :id")
    suspend fun deleteDetourById(id: Long)

    @Query("DELETE FROM detours WHERE returnSceneId = :sceneId")
    suspend fun deleteDetoursForScene(sceneId: Long)

    @Query("DELETE FROM detours")
    suspend fun clearDetours()
}

@Dao
interface CrossRefDao {
    @Query("SELECT * FROM cross_references ORDER BY sourceChapter ASC, sourceStartVerse ASC")
    fun observeAll(): Flow<List<CrossReferenceEntity>>

    @Query("SELECT * FROM cross_references ORDER BY sourceChapter ASC, sourceStartVerse ASC")
    suspend fun getAll(): List<CrossReferenceEntity>

    @Query("SELECT COUNT(*) FROM cross_references")
    suspend fun count(): Int

    @Query(
        """
        SELECT * FROM cross_references
        WHERE sourceBook = :bookName
          AND sourceChapter >= :startChapter
          AND sourceChapter <= :endChapter
        ORDER BY sourceChapter ASC, sourceStartVerse ASC
        """
    )
    suspend fun findForPassage(bookName: String, startChapter: Int, endChapter: Int): List<CrossReferenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(refs: List<CrossReferenceEntity>)

    @Query("UPDATE cross_references SET reviewStatus = :status WHERE id = :id")
    suspend fun updateReviewStatus(id: Long, status: String)
}

@Dao
interface JournalDao {
    // Progress
    @Query("SELECT * FROM scene_progress")
    fun observeAllProgress(): Flow<List<SceneProgressEntity>>

    @Query("SELECT * FROM scene_progress")
    suspend fun getAllProgress(): List<SceneProgressEntity>

    @Query("SELECT * FROM scene_progress WHERE sceneId = :sceneId LIMIT 1")
    suspend fun getProgress(sceneId: Long): SceneProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: SceneProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProgress(items: List<SceneProgressEntity>)

    @Query("DELETE FROM scene_progress")
    suspend fun clearProgress()

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getAllBookmarks(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(bookmarks: List<BookmarkEntity>)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE sceneId = :sceneId ORDER BY updatedAt DESC")
    fun observeNotesForScene(sceneId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    suspend fun getAllNotes(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()
}

@Dao
interface JourneyMetaDao {
    @Query("SELECT * FROM journey_meta WHERE id = 1")
    fun observeMeta(): Flow<JourneyMetaEntity?>

    @Query("SELECT * FROM journey_meta WHERE id = 1")
    suspend fun getMeta(): JourneyMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: JourneyMetaEntity)
}
