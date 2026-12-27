package com.example

import com.example.data.db.CrossReferenceEntity
import com.example.data.db.SceneEntity
import com.example.engine.CreatorCommandPreview
import com.example.engine.EditImpactAnalyzer
import com.example.engine.NaturalLanguageCommandParser
import com.example.engine.ProphecyDiscoveryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatmosCoreTest {

    private val rev6 = SceneEntity(
        id = 7, orderIndex = 6, title = "The Four Horsemen", stageNumber = 5, stageLabel = "The Seals",
        bookName = "Revelation", startChapter = 6, startVerse = 1, endChapter = 6, endVerse = 8,
        summary = "Four horsemen ride forth."
    )
    private val rev12 = SceneEntity(
        id = 12, orderIndex = 11, title = "The Woman and the Dragon", stageNumber = 8, stageLabel = "Woman & Dragon",
        bookName = "Revelation", startChapter = 12, startVerse = 1, endChapter = 12, endVerse = 17,
        summary = "A great wonder in heaven."
    )
    private val rev21 = SceneEntity(
        id = 21, orderIndex = 20, title = "The Luminous City of New Jerusalem", stageNumber = 16, stageLabel = "New Jerusalem",
        bookName = "Revelation", startChapter = 21, startVerse = 9, endChapter = 21, endVerse = 27,
        summary = "The holy city descends."
    )
    private val scenes = listOf(rev6, rev12, rev21)

    @Test
    fun nlParser_moveCommand_returnsMovePreview() {
        val res = NaturalLanguageCommandParser.parse("Move Revelation 12 before Revelation 6", scenes, rev6)
        assertTrue(res is CreatorCommandPreview.MoveScene)
        val move = res as CreatorCommandPreview.MoveScene
        assertEquals(12L, move.sceneId)
        assertEquals(7L, move.targetBeforeSceneId)
    }

    @Test
    fun nlParser_addDetour_returnsDetourPreview() {
        val res = NaturalLanguageCommandParser.parse("Add Daniel 7 as detour here", scenes, rev6)
        assertTrue(res is CreatorCommandPreview.AddDetour)
        val d = res as CreatorCommandPreview.AddDetour
        assertEquals("Daniel", d.targetBook)
        assertEquals(7, d.targetChapter)
    }

    @Test
    fun nlParser_peacefulMood_returnsPalettePreview() {
        val res = NaturalLanguageCommandParser.parse("Make this scene more peaceful", scenes, rev6)
        assertTrue(res is CreatorCommandPreview.UpdateMoodPalette)
        assertEquals("new_creation", (res as CreatorCommandPreview.UpdateMoodPalette).newPaletteKey)
    }

    @Test
    fun nlParser_splitIntoThree_returnsSplitPreview() {
        val res = NaturalLanguageCommandParser.parse("Split this passage into three scenes", scenes, rev12)
        assertTrue(res is CreatorCommandPreview.SplitScene)
        assertEquals(3, (res as CreatorCommandPreview.SplitScene).parts)
    }

    @Test
    fun nlParser_connectProphets_returnsConnectPreview() {
        val res = NaturalLanguageCommandParser.parse("Connect to Isaiah and Ezekiel", scenes, rev21)
        assertTrue(res is CreatorCommandPreview.ConnectProphets)
        assertEquals(listOf("Isaiah", "Ezekiel"), (res as CreatorCommandPreview.ConnectProphets).prophetKeywords)
    }

    @Test
    fun nlParser_newJerusalemSunrise_returnsSunrisePreview() {
        val res = NaturalLanguageCommandParser.parse("Show New Jerusalem at sunrise", scenes, rev6)
        assertTrue(res is CreatorCommandPreview.UpdateMoodPalette)
        assertEquals(21L, (res as CreatorCommandPreview.UpdateMoodPalette).sceneId)
    }

    @Test
    fun nlParser_unknownCommand_honestlyReturnsUnrecognized() {
        val res = NaturalLanguageCommandParser.parse("Play jazz music in space", scenes, rev6)
        assertTrue(res is CreatorCommandPreview.Unrecognized)
        assertTrue(res.summary.contains("not understood", ignoreCase = true))
    }

    @Test
    fun prophecyEngine_discoversMatchingChapterAndSymbols() {
        val ref = CrossReferenceEntity(
            id = 1, sourceBook = "Revelation", sourceChapter = 4, sourceStartVerse = 1, sourceEndVerse = 11,
            targetBook = "Isaiah", targetChapter = 6, targetStartVerse = 1, targetEndVerse = 8,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "Holy, holy, holy.", sourceNote = "Isa 6:3", prophetName = "Isaiah",
            suggestedPortalType = "Doorway of Light", sharedSymbols = "Throne, winged beings"
        )
        val throneScene = rev6.copy(
            id = 5, startChapter = 4, endChapter = 4, symbols = "Throne, Rainbow"
        )
        val found = ProphecyDiscoveryEngine.discoverForScene(throneScene, listOf(ref))
        assertEquals(1, found.size)
        assertEquals("Isaiah", found.first().prophetName)
    }

    @Test
    fun impactAnalyzer_detectsChanges() {
        val updated = rev6.copy(title = "Updated Horsemen", paletteKey = "new_creation")
        val report = EditImpactAnalyzer.analyze(rev6, updated, emptyList(), emptyList(), scenes)
        assertTrue(report.hasAnyImpact)
        assertTrue(report.titleChanged)
        assertTrue(report.moodOrPaletteChanged)
    }
}
