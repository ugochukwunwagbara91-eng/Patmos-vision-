package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.PatmosApplication
import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.CrossReferenceEntity
import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.JourneyMetaEntity
import com.example.data.db.NoteEntity
import com.example.data.db.SceneEntity
import com.example.data.db.SceneProgressEntity
import com.example.data.db.SceneVersionEntity
import com.example.data.model.AppMode
import com.example.data.model.VisualStyle
import com.example.data.repository.PatmosRepository
import com.example.data.seed.BibleVerificationItem
import com.example.engine.AutoScenePackage
import com.example.engine.BackupManager
import com.example.engine.CreatorCommandPreview
import com.example.engine.EditImpactAnalyzer
import com.example.engine.ImpactReport
import com.example.engine.NaturalLanguageCommandParser
import com.example.engine.PreferencesManager
import com.example.engine.ProphecyDiscoveryEngine
import com.example.engine.ScenePackageGenerator
import com.example.engine.TtsManager
import com.example.engine.TtsState
import com.example.engine.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InitializationState(
    val isReady: Boolean = false,
    val progress: Float = 0f,
    val statusText: String = "Preparing Patmos Vision…",
    val errorText: String? = null
)

data class ReturnPositionSnapshot(
    val sceneId: Long,
    val scrollOffset: Int = 0,
    val mode: AppMode = AppMode.WALK
)

class PatmosViewModel(
    val repository: PatmosRepository,
    val preferencesManager: PreferencesManager,
    val ttsManager: TtsManager,
    val backupManager: BackupManager
) : ViewModel() {

    private val _initState = MutableStateFlow(InitializationState())
    val initState: StateFlow<InitializationState> = _initState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _verificationReport = MutableStateFlow<List<BibleVerificationItem>>(emptyList())
    val verificationReport: StateFlow<List<BibleVerificationItem>> = _verificationReport.asStateFlow()

    private val _commandPreview = MutableStateFlow<CreatorCommandPreview?>(null)
    val commandPreview: StateFlow<CreatorCommandPreview?> = _commandPreview.asStateFlow()

    private val _returnSnapshot = MutableStateFlow<ReturnPositionSnapshot?>(null)
    val returnSnapshot: StateFlow<ReturnPositionSnapshot?> = _returnSnapshot.asStateFlow()

    val books: StateFlow<List<BibleBookEntity>> =
        repository.allBooks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scenes: StateFlow<List<SceneEntity>> =
        repository.allScenes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeScenes: StateFlow<List<SceneEntity>> =
        repository.activeScenes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHotspots: StateFlow<List<HotspotEntity>> =
        repository.allHotspots.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val detours: StateFlow<List<DetourEntity>> =
        repository.allDetours.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val crossRefs: StateFlow<List<CrossReferenceEntity>> =
        repository.allCrossRefs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progressList: StateFlow<List<SceneProgressEntity>> =
        repository.allProgress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> =
        repository.allBookmarks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> =
        repository.allNotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journeyMeta: StateFlow<JourneyMetaEntity?> =
        repository.journeyMeta.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val prefs: StateFlow<UserPreferences> =
        preferencesManager.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val ttsState: StateFlow<TtsState> = ttsManager.state

    init {
        startInitialization()
        viewModelScope.launch {
            preferencesManager.preferences.collect { p ->
                ttsManager.setSpeed(p.ttsSpeed)
                ttsManager.setNarrationVolume(p.narrationVolume)
                ttsManager.setAmbientVolume(p.ambientVolume)
                ttsManager.setMuted(p.isMuted)
            }
        }
    }

    fun startInitialization() {
        viewModelScope.launch {
            try {
                val meta = repository.initializeOfflineData { frac, label ->
                    _initState.value = InitializationState(isReady = false, progress = frac, statusText = label)
                }
                val report = repository.parseVerificationReport(meta.verificationReportJson)
                _verificationReport.value = report.ifEmpty { repository.verifyBibleVerses() }
                _initState.value = InitializationState(isReady = true, progress = 1f, statusText = "Ready")
            } catch (e: Exception) {
                _initState.value = InitializationState(
                    isReady = false,
                    progress = 0f,
                    statusText = "Initialization error",
                    errorText = e.message ?: "Unable to load bundled KJV Bible."
                )
            }
        }
    }

    fun reverifyBible() {
        viewModelScope.launch {
            val report = repository.verifyBibleVerses()
            _verificationReport.value = report
            val okCount = report.count { it.passed }
            showMessage("Verified $okCount/${report.size} required test verses.")
        }
    }

    fun clearMessage() { _toastMessage.value = null }
    fun showMessage(msg: String) { _toastMessage.value = msg }

    // Scripture loaders
    suspend fun loadVersesForScene(scene: SceneEntity): List<BibleVerseEntity> =
        repository.getVerseRange(scene.bookName, scene.startChapter, scene.startVerse, scene.endChapter, scene.endVerse)

    suspend fun loadVersesForDetour(detour: DetourEntity): List<BibleVerseEntity> =
        repository.getVerseRange(detour.bookName, detour.startChapter, detour.startVerse, detour.endChapter, detour.endVerse)

    suspend fun loadVersesForRange(
        bookName: String,
        startChapter: Int,
        startVerse: Int,
        endChapter: Int,
        endVerse: Int
    ): List<BibleVerseEntity> =
        repository.getVerseRange(bookName, startChapter, startVerse, endChapter, endVerse)

    suspend fun loadChapter(bookName: String, chapter: Int): List<BibleVerseEntity> =
        repository.getChapterVerses(bookName, chapter)

    suspend fun searchScripture(query: String): List<BibleVerseEntity> =
        repository.searchVerses(query)

    suspend fun getMaxVerse(bookName: String, chapter: Int): Int =
        repository.getMaxVerseInChapter(bookName, chapter)

    // Scene navigation & state
    fun onEnterScene(sceneId: Long) {
        viewModelScope.launch { repository.recordSceneVisit(sceneId) }
    }

    fun saveSceneScroll(sceneId: Long, offset: Int) {
        viewModelScope.launch { repository.saveScrollOffset(sceneId, offset) }
    }

    fun markSceneCompleted(sceneId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setSceneCompleted(sceneId, completed)
            showMessage(if (completed) "Scene marked complete." else "Scene marked incomplete.")
        }
    }

    fun snapshotBeforeDetour(sceneId: Long, scrollOffset: Int, mode: AppMode, detourId: Long) {
        _returnSnapshot.value = ReturnPositionSnapshot(sceneId, scrollOffset, mode)
        viewModelScope.launch {
            repository.saveScrollOffset(sceneId, scrollOffset)
            repository.setLastDetour(detourId)
        }
    }

    fun clearDetourReturn() {
        viewModelScope.launch { repository.setLastDetour(null) }
    }

    fun setMode(mode: AppMode) {
        viewModelScope.launch { preferencesManager.setActiveMode(mode) }
    }

    // Bookmarks & notes
    fun toggleBookmark(sceneId: Long?, detourId: Long?, refLabel: String, title: String, excerpt: String = "") {
        viewModelScope.launch {
            val existing = bookmarks.value.firstOrNull {
                it.referenceLabel == refLabel && it.sceneId == sceneId && it.detourId == detourId
            }
            if (existing != null) {
                repository.deleteBookmark(existing.id)
                showMessage("Bookmark removed.")
            } else {
                repository.addBookmark(sceneId, detourId, refLabel, title, excerpt)
                showMessage("Saved to bookmarks.")
            }
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { repository.deleteBookmark(id) }
    }

    fun addNote(sceneId: Long?, detourId: Long?, refLabel: String, body: String) {
        viewModelScope.launch {
            repository.addNote(sceneId, detourId, refLabel, body)
            showMessage("Personal note saved.")
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note)
            showMessage("Note updated.")
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repository.deleteNote(id) }
    }

    // Creator operations
    fun saveScene(scene: SceneEntity, note: String, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveSceneWithVersion(scene, note)
            showMessage("Saved '${scene.title}' (v${if (scene.id == 0L) 1 else scene.versionNumber + 1}).")
            onSaved(id)
        }
    }

    fun moveScene(sceneId: Long, delta: Int) {
        viewModelScope.launch { repository.moveScene(sceneId, delta) }
    }

    fun duplicateScene(sceneId: Long) {
        viewModelScope.launch {
            repository.duplicateScene(sceneId)
            showMessage("Scene duplicated as Draft.")
        }
    }

    fun deleteScene(sceneId: Long) {
        viewModelScope.launch {
            repository.deleteScene(sceneId)
            showMessage("Scene removed.")
        }
    }

    fun splitScene(sceneId: Long, parts: Int) {
        viewModelScope.launch {
            val ids = repository.splitScene(sceneId, parts)
            showMessage(if (ids.isNotEmpty()) "Split passage into ${ids.size} scenes." else "Not enough verses to split into $parts scenes.")
        }
    }

    fun combineWithNext(sceneId: Long) {
        viewModelScope.launch {
            val ok = repository.combineWithNextScene(sceneId)
            showMessage(if (ok) "Combined with next passage." else "Can only combine adjacent scenes from the same Bible book.")
        }
    }

    fun restoreVersion(version: SceneVersionEntity) {
        viewModelScope.launch {
            repository.restoreVersion(version)
            showMessage("Restored version v${version.versionNumber}.")
        }
    }

    fun addHotspot(hotspot: HotspotEntity) {
        viewModelScope.launch { repository.addHotspot(hotspot) }
    }

    fun deleteHotspot(id: Long) {
        viewModelScope.launch { repository.deleteHotspot(id) }
    }

    fun createDetour(detour: DetourEntity, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createDetour(detour)
            showMessage("Prophetic detour created.")
            onCreated(id)
        }
    }

    fun deleteDetour(id: Long) {
        viewModelScope.launch { repository.deleteDetour(id) }
    }

    fun acceptCrossRef(ref: CrossReferenceEntity, sceneId: Long) {
        viewModelScope.launch {
            repository.acceptCrossRefAsDetour(ref, sceneId)
            showMessage("Created detour draft for ${ref.prophetName} (${ref.targetRefLabel()}).")
        }
    }

    fun updateCrossRefStatus(id: Long, status: String) {
        viewModelScope.launch {
            repository.updateCrossRefStatus(id, status)
            showMessage("Suggestion marked $status.")
        }
    }

    suspend fun generateAutoPackage(scene: SceneEntity): AutoScenePackage {
        val verses = loadVersesForScene(scene)
        val matchingRefs = ProphecyDiscoveryEngine.discoverForScene(scene, crossRefs.value)
        return ScenePackageGenerator.generate(scene, verses, matchingRefs)
    }

    fun analyzeImpact(original: SceneEntity, updated: SceneEntity): ImpactReport {
        val hs = allHotspots.value.filter { it.sceneId == original.id }
        val ds = detours.value.filter { it.returnSceneId == original.id }
        return EditImpactAnalyzer.analyze(original, updated, hs, ds, scenes.value)
    }

    fun discoverProphecies(scene: SceneEntity): List<CrossReferenceEntity> =
        ProphecyDiscoveryEngine.discoverForScene(scene, crossRefs.value)

    // Natural language creator command parser
    fun previewCreatorCommand(text: String, selectedScene: SceneEntity?) {
        _commandPreview.value = NaturalLanguageCommandParser.parse(text, scenes.value, selectedScene)
    }

    fun dismissCommandPreview() { _commandPreview.value = null }

    fun applyCommandPreview(preview: CreatorCommandPreview) {
        viewModelScope.launch {
            when (preview) {
                is CreatorCommandPreview.MoveScene -> {
                    repository.moveSceneBefore(preview.sceneId, preview.targetBeforeSceneId)
                    showMessage("Updated official creator order.")
                }
                is CreatorCommandPreview.AddDetour -> {
                    repository.createDetour(
                        DetourEntity(
                            returnSceneId = preview.sceneId,
                            title = "${preview.prophetName} — ${preview.targetBook} ${preview.targetChapter}",
                            prophetName = preview.prophetName,
                            setting = "Biblical environment of ${preview.targetBook} ${preview.targetChapter}",
                            bookName = preview.targetBook,
                            startChapter = preview.targetChapter,
                            startVerse = preview.targetStartVerse,
                            endChapter = preview.targetChapter,
                            endVerse = preview.targetEndVerse,
                            visualEnvironment = "Reverent vision scene (Procedural Visual)",
                            paletteKey = "throne",
                            description = "Added via Creator Command: \"${preview.rawCommand}\"",
                            symbols = "Prophetic vision",
                            narration = "Creator Narration: Step into ${preview.targetBook} ${preview.targetChapter}.",
                            connectionExplanation = "Creator Interpretation — verify cross-reference details.",
                            connectionLabel = "Creator Interpretation",
                            portalType = "Doorway of Light",
                            status = "Draft"
                        )
                    )
                    showMessage("Detour draft added to scene.")
                }
                is CreatorCommandPreview.UpdateMoodPalette -> {
                    val scene = scenes.value.firstOrNull { it.id == preview.sceneId }
                    if (scene != null) {
                        repository.saveSceneWithVersion(
                            scene.copy(
                                atmosphere = preview.newAtmosphere,
                                paletteKey = preview.newPaletteKey,
                                artworkKey = preview.newArtworkKey ?: scene.artworkKey,
                                isProceduralVisual = (preview.newArtworkKey ?: scene.artworkKey) == "PROCEDURAL",
                                status = "Creator-Edited"
                            ),
                            "Creator command: ${preview.rawCommand}"
                        )
                        showMessage("Updated atmosphere & palette for '${scene.title}'.")
                    }
                }
                is CreatorCommandPreview.SplitScene -> {
                    val ids = repository.splitScene(preview.sceneId, preview.parts)
                    showMessage(if (ids.isNotEmpty()) "Split into ${ids.size} scenes." else "Unable to split passage further.")
                }
                is CreatorCommandPreview.ConnectProphets -> {
                    val scene = scenes.value.firstOrNull { it.id == preview.sceneId }
                    val matches = if (scene != null) {
                        crossRefs.value.filter { r ->
                            preview.prophetKeywords.any { k ->
                                r.targetBook.equals(k, true) || r.prophetName.contains(k, true)
                            }
                        }
                    } else emptyList()
                    showMessage("Found ${matches.size} curated cross-reference(s) matching ${preview.prophetKeywords.joinToString(", ")}. Open Scene Editor > Discover Prophecies to accept.")
                }
                is CreatorCommandPreview.RenameScene -> {
                    val scene = scenes.value.firstOrNull { it.id == preview.sceneId }
                    if (scene != null) {
                        repository.saveSceneWithVersion(
                            scene.copy(title = preview.newTitle, status = "Creator-Edited"),
                            "Renamed via Creator command"
                        )
                        showMessage("Renamed to '${preview.newTitle}'.")
                    }
                }
                is CreatorCommandPreview.SetStatus -> {
                    val scene = scenes.value.firstOrNull { it.id == preview.sceneId }
                    if (scene != null) {
                        repository.saveSceneWithVersion(
                            scene.copy(status = preview.newStatus),
                            "Status set to ${preview.newStatus}"
                        )
                        showMessage("Status updated to ${preview.newStatus}.")
                    }
                }
                is CreatorCommandPreview.Unrecognized -> Unit
            }
            _commandPreview.value = null
        }
    }

    // Preferences & Accessibility
    fun setCreatorMode(enabled: Boolean) { viewModelScope.launch { preferencesManager.setCreatorMode(enabled) } }
    fun setAutoPublish(enabled: Boolean) { viewModelScope.launch { preferencesManager.setAutoPublish(enabled) } }
    fun setVisualStyle(style: VisualStyle) { viewModelScope.launch { preferencesManager.setVisualStyle(style) } }
    fun setFontScale(scale: Float) { viewModelScope.launch { preferencesManager.setFontScale(scale) } }
    fun setHighContrast(enabled: Boolean) { viewModelScope.launch { preferencesManager.setHighContrast(enabled) } }
    fun setReduceMotion(enabled: Boolean) { viewModelScope.launch { preferencesManager.setReduceMotion(enabled) } }
    fun setAnimationsEnabled(enabled: Boolean) { viewModelScope.launch { preferencesManager.setAnimationsEnabled(enabled) } }
    fun setAmbientVisuals(enabled: Boolean) { viewModelScope.launch { preferencesManager.setAmbientVisuals(enabled) } }
    fun setShowCaptions(show: Boolean) { viewModelScope.launch { preferencesManager.setShowCaptions(show) } }
    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { preferencesManager.setTtsSpeed(speed) }
        ttsManager.setSpeed(speed)
    }
    fun setNarrationVolume(v: Float) {
        viewModelScope.launch { preferencesManager.setNarrationVolume(v) }
        ttsManager.setNarrationVolume(v)
    }
    fun setAmbientVolume(v: Float) {
        viewModelScope.launch { preferencesManager.setAmbientVolume(v) }
        ttsManager.setAmbientVolume(v)
    }
    fun setMuted(muted: Boolean) {
        viewModelScope.launch { preferencesManager.setMuted(muted) }
        ttsManager.setMuted(muted)
    }

    fun markProphetPortalVisited(portalId: String) {
        viewModelScope.launch { preferencesManager.markProphetPortalVisited(portalId) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            showMessage("Journey progress reset.")
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.writeToUri(uri)
                .onSuccess { bytes -> showMessage("Backup exported (${bytes / 1024} KB JSON).") }
                .onFailure { e -> showMessage("Export failed: ${e.message}") }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.importFromUri(uri)
                .onSuccess { msg -> showMessage(msg) }
                .onFailure { e -> showMessage("Import failed: ${e.message}") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }

    companion object {
        fun factory(app: PatmosApplication): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val c = app.container
                return PatmosViewModel(c.repository, c.preferencesManager, c.ttsManager, c.backupManager) as T
            }
        }
    }
}
