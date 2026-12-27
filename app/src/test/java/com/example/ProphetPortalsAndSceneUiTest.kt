package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VpnKey
import com.example.data.db.HotspotEntity
import com.example.data.seed.ProphetPortalsData
import com.example.data.seed.revelationScenesPart1
import com.example.data.seed.revelationScenesPart2
import com.example.ui.screens.hotspotIconFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProphetPortalsAndSceneUiTest {

    @Test
    fun prophetPortalsRespectMaxThreePerSceneAndUniqueIds() {
        val all = ProphetPortalsData.allPortals
        assertTrue("Expected curated prophet portals", all.isNotEmpty())
        assertEquals("All portal IDs must be unique", all.size, all.map { it.id }.toSet().size)

        (1..64).forEach { sceneNum ->
            val portals = ProphetPortalsData.portalsForSceneNumber(sceneNum)
            assertTrue("Scene $sceneNum has ${portals.size} portals (max 3)", portals.size <= 3)
        }
    }

    @Test
    fun allRequestedProphetsAreMapped() {
        val names = ProphetPortalsData.allPortals.map { it.prophetName }.toSet()
        listOf(
            "Daniel", "Ezekiel", "Isaiah", "Jeremiah", "Zechariah",
            "Joel", "Amos", "Micah", "Malachi/Elijah", "Moses",
            "David/Psalms", "Genesis", "Exodus"
        ).forEach { expected ->
            assertTrue("Missing prophet/book portal: $expected", expected in names)
        }
    }

    @Test
    fun scene4HotspotIconsMatchSymbolsExactly() {
        val sevenStars = HotspotEntity(
            sceneId = 4, label = "Seven Stars in Right Hand", symbolName = "star",
            xFraction = 0.72f, yFraction = 0.30f, targetType = "DETOUR", description = ""
        )
        val lampstands = HotspotEntity(
            sceneId = 4, label = "Seven Golden Lampstands", symbolName = "lamp",
            xFraction = 0.26f, yFraction = 0.52f, targetType = "SYMBOL", description = ""
        )
        val scroll = HotspotEntity(
            sceneId = 1, label = "Scroll of Testimony", symbolName = "scroll",
            xFraction = 0.50f, yFraction = 0.44f, targetType = "SYMBOL", description = ""
        )
        val keyOfDavid = HotspotEntity(
            sceneId = 11, label = "Key of David", symbolName = "portal",
            xFraction = 0.50f, yFraction = 0.40f, targetType = "DETOUR", description = ""
        )

        assertEquals(Icons.Filled.Star, hotspotIconFor(sevenStars))
        assertEquals(Icons.Filled.LocalFireDepartment, hotspotIconFor(lampstands))
        assertEquals(Icons.AutoMirrored.Filled.MenuBook, hotspotIconFor(scroll))
        assertEquals(Icons.Filled.VpnKey, hotspotIconFor(keyOfDavid))
    }

    @Test
    fun all64ScenesStillIntactInExactOrderWithAtLeastTwoHotspots() {
        val defs = (revelationScenesPart1() + revelationScenesPart2()).sortedBy { it.key }
        assertEquals(64, defs.size)
        assertEquals((1..64).toList(), defs.map { it.key })
        defs.forEach { d ->
            assertTrue("Scene ${d.key} needs >= 2 hotspots", d.hotspots.size >= 2)
        }
    }
}
