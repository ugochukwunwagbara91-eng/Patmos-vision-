package com.example.data.seed

import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.JourneyMetaEntity
import com.example.data.db.PatmosDatabase
import com.example.data.db.SceneEntity
import com.example.data.db.SceneVersionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class JourneySeeder(private val database: PatmosDatabase) {

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val sceneDao = database.sceneDao()
        val detourDao = database.detourDao()
        val metaDao = database.journeyMetaDao()
        if (sceneDao.countScenes() > 0) return@withContext

        val defs = defaultJourneyDefinitions()
        val insertedSceneIds = mutableMapOf<Int, Long>()

        defs.forEachIndexed { idx, def ->
            val sceneId = sceneDao.insertScene(
                def.scene.copy(orderIndex = idx)
            )
            insertedSceneIds[def.key] = sceneId

            // Initial version snapshot
            val snapshot = JSONObject().apply {
                put("title", def.scene.title)
                put("bookName", def.scene.bookName)
                put("startChapter", def.scene.startChapter)
                put("startVerse", def.scene.startVerse)
                put("endChapter", def.scene.endChapter)
                put("endVerse", def.scene.endVerse)
                put("summary", def.scene.summary)
                put("narrationDraft", def.scene.narrationDraft)
                put("paletteKey", def.scene.paletteKey)
            }.toString()
            sceneDao.insertVersion(
                SceneVersionEntity(
                    sceneId = sceneId,
                    versionNumber = 1,
                    status = "Published",
                    snapshotJson = snapshot,
                    note = "Initial seeded pilgrimage scene"
                )
            )

            // Detours for this scene
            val firstDetourId = def.detours.mapIndexed { dIdx, d ->
                detourDao.insertDetour(
                    d.copy(returnSceneId = sceneId, orderInScene = dIdx)
                )
            }.firstOrNull()

            // Hotspots (link first detour-type hotspot if detour exists)
            def.hotspots.forEach { h ->
                val linkedId = if (h.targetType == "DETOUR") firstDetourId else null
                sceneDao.insertHotspot(
                    h.copy(sceneId = sceneId, linkedDetourId = linkedId)
                )
            }
        }

        val firstSceneId = insertedSceneIds[1]
        val existingMeta = metaDao.getMeta() ?: JourneyMetaEntity()
        metaDao.upsertMeta(
            existingMeta.copy(
                lastSceneId = existingMeta.lastSceneId ?: firstSceneId,
                seededVersion = 1
            )
        )
    }

    private data class SeedSceneDef(
        val key: Int,
        val scene: SceneEntity,
        val hotspots: List<HotspotEntity>,
        val detours: List<DetourEntity>
    )

    private fun defaultJourneyDefinitions(): List<SeedSceneDef> = listOf(
        // Stage 1: Patmos Rev 1:9-20 (split at major vision turn)
        SeedSceneDef(
            key = 1,
            scene = SceneEntity(
                orderIndex = 0,
                title = "Exile on the Isle of Patmos",
                stageNumber = 1,
                stageLabel = "Patmos",
                bookName = "Revelation", startChapter = 1, startVerse = 9, endChapter = 1, endVerse = 11,
                summary = "On the Lord's Day, exiled on rocky Patmos beside the quiet Aegean, John hears a mighty voice like a trumpet commissioning him to write what he sees.",
                creatorInstruction = "Establish quiet solitude, moonlight on stone and sea, then a sudden reverent summons.",
                atmosphere = "Quiet solitude turning to awe",
                mainLocation = "Rocky cliff cave overlooking the Aegean Sea, Patmos",
                characters = "John the Apostle",
                symbols = "Sea, Scroll, Trumpet Voice, Moonlight",
                paletteKey = "patmos",
                cameraDirection = "Slow push toward the lantern-lit cave arch",
                movementStyle = "Gentle water shimmer and drifting night clouds",
                interactionInstructions = "Tap the lantern, open scroll, or trumpet wave before walking forward.",
                narrationDraft = "Begin upon a quiet ridge of stone. Behind you lies the sea of exile; before you, a voice like a trumpet awakens the night. Here begins the pilgrimage toward the New Jerusalem.",
                narrationStyle = "Warm, hushed, contemplative",
                durationSeconds = 75,
                transitionType = "Golden light swell",
                artworkKey = "PATMOS",
                isProceduralVisual = false,
                altText = "Moonlit limestone cliffs of Patmos overlooking the dark Aegean Sea with a glowing lantern in a hillside cave.",
                accessibilityDescription = "Nighttime scene of the Isle of Patmos. Deep blue sky, silver moon, calm sea waves, warm amber cave light. Interactive hotspots lead to the exile scroll and trumpet call.",
                mapLabel = "1. Patmos",
                mapXFraction = 0.25f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Cave Lantern", symbolName = "lamp", xFraction = 0.26f, yFraction = 0.56f, targetType = "INFO", description = "Patmos was a Roman penal island in the Aegean. John testifies he was there 'for the word of God, and for the testimony of Jesus Christ.'", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Voice as a Trumpet", symbolName = "star", xFraction = 0.72f, yFraction = 0.26f, targetType = "SYMBOL", description = "In Scripture, the trumpet signals divine assembly and announcement (Exodus 19:16). It turns John's attention from exile to vision.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Scroll of Command", symbolName = "scroll", xFraction = 0.54f, yFraction = 0.68f, targetType = "DETOUR", description = "Enter Zechariah's night vision of the golden lampstand to see the prophetic background for the seven churches.", contentLabel = "Auto Suggestion")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Zechariah's Golden Lampstand",
                    prophetName = "Zechariah",
                    setting = "A quiet night vision of a seven-branched golden lampstand fed by two olive trees",
                    bookName = "Zechariah", startChapter = 4, startVerse = 1, endChapter = 4, endVerse = 14,
                    visualEnvironment = "Midnight sky with radiant brass-and-gold lampstand glowing between olive boughs",
                    paletteKey = "lampstands",
                    artworkKey = "PROCEDURAL",
                    description = "Long before Patmos, Zechariah saw seven golden lamps powered not by human might, but by the Spirit of the Lord.",
                    symbols = "Seven lamps, olive trees, oil, Spirit",
                    narration = "Step aside into the prophet Zechariah's night watch. The same golden light that sustained a rebuilding temple now shines across the seven churches.",
                    connectionExplanation = "Shared Symbol: The seven-branched golden lampstand symbolizes God's enduring light and Spirit-empowered witness.",
                    connectionLabel = "Shared Symbol",
                    portalType = "Lampstand",
                    altText = "Golden seven-branched lampstand glowing between twin olive trees beneath a night sky."
                )
            )
        ),
        SeedSceneDef(
            key = 2,
            scene = SceneEntity(
                orderIndex = 1,
                title = "Among the Seven Lampstands",
                stageNumber = 1,
                stageLabel = "Patmos",
                bookName = "Revelation", startChapter = 1, startVerse = 12, endChapter = 1, endVerse = 20,
                summary = "Turning to see the voice, John beholds the risen Christ walking amid seven golden candlesticks, holding seven stars in His right hand.",
                creatorInstruction = "Transition from cool Aegean silver to luminous burnished bronze and warm gold.",
                atmosphere = "Reverent glory and comforting awe",
                mainLocation = "Radiant sanctuary of seven golden lampstands",
                characters = "John, One like unto the Son of Man",
                symbols = "Seven Lampstands, Seven Stars, White Hair, Keys of Death",
                paletteKey = "lampstands",
                cameraDirection = "Slow upward tilt toward radiant golden crest",
                movementStyle = "Gentle flame flicker and ascending embers",
                interactionInstructions = "Tap the golden lampstands or the Daniel detour portal to explore the Son of Man imagery.",
                narrationDraft = "When John turns, the darkness fills with seven living flames. He falls as dead at the splendor, yet a gentle right hand rests upon him: Fear not.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural scene: deep bronze-to-midnight sky with seven radiant golden lampstand flames and luminous halo rays.",
                accessibilityDescription = "Reverent procedural visual depicting seven golden flames arranged in a semicircle beneath seven bright stars.",
                mapLabel = "1b. Lampstands",
                mapXFraction = 0.42f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Seven Golden Lampstands", symbolName = "lamp", xFraction = 0.50f, yFraction = 0.52f, targetType = "SYMBOL", description = "Revelation 1:20 explicitly explains: the seven candlesticks are the seven churches of Asia Minor.", contentLabel = "Scripture"),
                HotspotEntity(sceneId = 0, label = "Seven Stars", symbolName = "star", xFraction = 0.68f, yFraction = 0.28f, targetType = "SYMBOL", description = "Held firmly in the right hand of Christ—symbolizing His sustaining care over the messengers of the churches.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Daniel's Night Vision", symbolName = "portal", xFraction = 0.26f, yFraction = 0.36f, targetType = "DETOUR", description = "Journey back to Babylon where Daniel saw the Ancient of Days and one like the Son of man.", contentLabel = "Interpretation")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "The Ancient of Days & Son of Man",
                    prophetName = "Daniel",
                    setting = "By the night sky over Babylon as thrones of fire are set in heaven",
                    bookName = "Daniel", startChapter = 7, startVerse = 9, endChapter = 7, endVerse = 14,
                    visualEnvironment = "Deep indigo heavens, white snow-light, amber wheels of fire",
                    paletteKey = "violet_dawn",
                    artworkKey = "THRONE",
                    description = "Daniel witnesses a kingdom that shall never be destroyed given to one like the Son of man.",
                    symbols = "White garment, fiery throne, clouds of heaven",
                    narration = "In Babylon's exile, Daniel beheld white hair as pure wool and a kingdom without end. Centuries later, John hears the same eternal voice.",
                    connectionExplanation = "Strong Textual: Revelation 1:13-14 draws directly from Daniel 7:9,13 and 10:5-6.",
                    connectionLabel = "Strong Textual",
                    portalType = "Doorway of Light",
                    altText = "Radiant throne vision with emerald and gold shafts of light echoing Daniel 7."
                )
            )
        ),
        // Stage 2: Seven Churches Rev 2-3 (split into two scenes)
        SeedSceneDef(
            key = 3,
            scene = SceneEntity(
                orderIndex = 2,
                title = "Letters to Ephesus, Smyrna, Pergamos & Thyatira",
                stageNumber = 2,
                stageLabel = "Seven Churches",
                bookName = "Revelation", startChapter = 2, startVerse = 1, endChapter = 2, endVerse = 29,
                summary = "Four ancient cities receive searching words of commendation, warning, and promise: the tree of life, a crown of life, hidden manna, and the morning star.",
                atmosphere = "Candlelit discernment and tender calling",
                mainLocation = "Coastal stone road across Asia Minor at dusk",
                characters = "Messengers of the four churches",
                symbols = "Lamp, Crown of Life, Morning Star, Tree of Life",
                paletteKey = "patmos",
                cameraDirection = "Gentle lateral glide across distant lamps",
                movementStyle = "Drifting dusk haze and warm amber sparks",
                narrationDraft = "Before the heavens open, the pilgrimage walks through ordinary cities of faith, weariness, courage, and compromise. Every letter ends with an ear tuned to the Spirit.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: twilight road lined with four glowing golden lanterns representing the first four churches.",
                accessibilityDescription = "Warm dusk procedural scene with gold light nodes representing Ephesus, Smyrna, Pergamos, and Thyatira.",
                mapLabel = "2. Churches I",
                mapXFraction = 0.65f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Tree of Life Promise", symbolName = "tree", xFraction = 0.30f, yFraction = 0.44f, targetType = "DETOUR", description = "Ephesus hears the promise of paradise restored—the tree of life first planted in Eden.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Morning Star", symbolName = "star", xFraction = 0.72f, yFraction = 0.25f, targetType = "SYMBOL", description = "To Thyatira is promised the morning star—the herald of dawn after a long night.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "The Garden & Tree of Life",
                    prophetName = "Moses (Genesis)",
                    setting = "The eastward garden of Eden where a river divides into four streams",
                    bookName = "Genesis", startChapter = 2, startVerse = 8, endChapter = 2, endVerse = 10,
                    visualEnvironment = "Turquoise dawn mist, living river, emerald foliage",
                    paletteKey = "new_creation",
                    artworkKey = "NEW_JERUSALEM",
                    description = "From the very beginning, the tree of life stood at the center of God's dwelling with humanity.",
                    symbols = "Garden, River, Tree of Life",
                    narration = "Before exile, before tears, God planted a garden eastward in Eden. What is lost in Genesis is already promised to the overcomer in Ephesus.",
                    connectionExplanation = "Shared Symbol: The tree of life in paradise connects Genesis 2:9, Revelation 2:7, and Revelation 22:2.",
                    connectionLabel = "Shared Symbol",
                    portalType = "River",
                    altText = "Luminous garden river lined with flourishing green trees beneath golden morning light."
                )
            )
        ),
        SeedSceneDef(
            key = 4,
            scene = SceneEntity(
                orderIndex = 3,
                title = "Sardis, Philadelphia & Laodicea",
                stageNumber = 2,
                stageLabel = "Seven Churches",
                bookName = "Revelation", startChapter = 3, startVerse = 1, endChapter = 3, endVerse = 22,
                summary = "Three final churches hear calls to wakefulness, steadfastness before an open door, and humble hospitality as Christ stands knocking.",
                atmosphere = "Watchful hope before an open door",
                mainLocation = "Courtyard doorway illuminated by silver-gold dawn",
                characters = "Messengers of Sardis, Philadelphia, and Laodicea",
                symbols = "Open Door, Key of David, White Garment",
                paletteKey = "violet_dawn",
                cameraDirection = "Slow focus on the bright ajar doorway",
                movementStyle = "Soft beams widening slightly from center door",
                narrationDraft = "Behold, I have set before thee an open door. Here the earthly path turns upward, and the voice knocking at the heart prepares us to step through heaven's arch.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: serene violet-and-silver sanctuary framing a tall luminous golden doorway.",
                accessibilityDescription = "Calm violet and antique gold scene highlighting an open door symbolizing Philadelphia and the knocking invitation of Laodicea.",
                mapLabel = "2b. Churches II",
                mapXFraction = 0.74f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Key of David", symbolName = "portal", xFraction = 0.50f, yFraction = 0.45f, targetType = "DETOUR", description = "Step into Isaiah's oracle of the Key of David given to Eliakim.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Supper at the Door", symbolName = "lamp", xFraction = 0.25f, yFraction = 0.62f, targetType = "INFO", description = "Laodicea's stern rebuke ends with intimate fellowship: 'I will come in to him, and will sup with him.'", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Isaiah's Key of David",
                    prophetName = "Isaiah",
                    setting = "The stone gates of Jerusalem beneath morning sunlight",
                    bookName = "Isaiah", startChapter = 22, startVerse = 20, endChapter = 22, endVerse = 22,
                    visualEnvironment = "Warm limestone arches, dawn gold, open courtyard gate",
                    paletteKey = "lampstands",
                    artworkKey = "PROCEDURAL",
                    description = "Isaiah foretells a faithful steward bearing the key of the house of David upon his shoulder.",
                    symbols = "Key, Royal Gate, Authority",
                    narration = "No human opposition can bolt a door that the faithful Steward opens.",
                    connectionExplanation = "Direct Quotation: Revelation 3:7 directly echoes Isaiah 22:22.",
                    connectionLabel = "Direct Quotation",
                    portalType = "Doorway of Light",
                    altText = "Golden illuminated arch radiating light across stone steps."
                )
            )
        ),
        // Stage 3: Heavenly Throne Rev 4
        SeedSceneDef(
            key = 5,
            scene = SceneEntity(
                orderIndex = 4,
                title = "The Heavenly Throne",
                stageNumber = 3,
                stageLabel = "Heavenly Throne",
                bookName = "Revelation", startChapter = 4, startVerse = 1, endChapter = 4, endVerse = 11,
                summary = "A door opens in heaven. John beholds a sapphire-and-emerald throne, a sea of glass like crystal, twenty-four elders, and four living creatures singing Holy, holy, holy.",
                creatorInstruction = "Maximum visual awe and serenity. This is the spiritual center of Revelation.",
                atmosphere = "Transcendent majesty and eternal worship",
                mainLocation = "The throne room above the sea of glass",
                characters = "The One on the Throne, Twenty-Four Elders, Four Living Creatures",
                symbols = "Rainbow, Sea of Glass, Throne, Seven Lamps, Crowns",
                paletteKey = "throne",
                cameraDirection = "Slow majestic ascent above the mirror sea",
                movementStyle = "Radiant light rays rotating subtly behind the rainbow arc",
                interactionInstructions = "Enter the prophetic detours of Isaiah, Ezekiel, and Daniel to see how the prophets beheld this same throne.",
                narrationDraft = "After this I looked, and, behold, a door was opened in heaven. Above the trembling of empires stands an unshaken throne encircled by an emerald rainbow of mercy.",
                artworkKey = "THRONE",
                isProceduralVisual = false,
                altText = "Classical sacred painting of radiant white and golden light descending through an emerald rainbow arc over a mirror-like sea of glass.",
                accessibilityDescription = "Luminous heavenly throne vision with sapphire clouds, golden arches, emerald rainbow, and calm crystal sea reflections.",
                mapLabel = "3. Throne",
                mapXFraction = 0.50f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Isaiah's Temple Vision", symbolName = "portal", xFraction = 0.23f, yFraction = 0.34f, targetType = "DETOUR", description = "Step through the doorway of light to stand beside Isaiah as the seraphim cry Holy, holy, holy.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Sea of Glass", symbolName = "river", xFraction = 0.50f, yFraction = 0.72f, targetType = "SYMBOL", description = "No longer the restless, dark sea of Patmos—before the throne, the waters are still and clear as crystal.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Emerald Rainbow", symbolName = "ring", xFraction = 0.76f, yFraction = 0.32f, targetType = "SYMBOL", description = "An unbroken circle of emerald reminds pilgrims of God's covenant mercy surrounding His sovereignty.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Isaiah Sees the Lord High and Lifted Up",
                    prophetName = "Isaiah",
                    setting = "The incense-filled temple of Jerusalem in the year King Uzziah died",
                    bookName = "Isaiah", startChapter = 6, startVerse = 1, endChapter = 6, endVerse = 8,
                    visualEnvironment = "Tall gilded sanctuary columns, drifting white incense, radiant upper glory",
                    paletteKey = "throne",
                    artworkKey = "THRONE",
                    description = "When an earthly king dies, Isaiah lifts his eyes and discovers the true King still reigns on high.",
                    symbols = "Throne, Seraphim, Coal from Altar, Holy Holy Holy",
                    narration = "In the year that king Uzziah died, Isaiah stepped into the trembling temple and heard the same unending anthem that John hears above the crystal sea.",
                    connectionExplanation = "Strong Textual: The threefold 'Holy, holy, holy' links Isaiah 6:3 directly with Revelation 4:8.",
                    connectionLabel = "Strong Textual",
                    portalType = "Doorway of Light",
                    altText = "Radiant temple vision with bright light shafts and serene blue-gold incense clouds."
                ),
                DetourEntity(
                    returnSceneId = 0,
                    title = "Ezekiel by the River Chebar",
                    prophetName = "Ezekiel",
                    setting = "Among the exiles beside the quiet river Chebar beneath an opened storm sky",
                    bookName = "Ezekiel", startChapter = 1, startVerse = 1, endChapter = 1, endVerse = 28,
                    visualEnvironment = "Amber whirlwind, sapphire throne likeness, bright rainbow over crystal firmament",
                    paletteKey = "new_creation",
                    artworkKey = "PROCEDURAL",
                    description = "Ezekiel sees the mobile glory of God arriving even in exile, encircled by the brightness of a bow in the cloud.",
                    symbols = "Four living creatures, wheels, crystal, rainbow",
                    narration = "By the captives' river, the heavens opened. The same four living creatures and radiant emerald bow greet John centuries later.",
                    connectionExplanation = "Strong Textual: Revelation 4:3-7 strongly parallels Ezekiel 1:4-28.",
                    connectionLabel = "Strong Textual",
                    portalType = "Cloud",
                    altText = "Amber cloud, sapphire ring, and emerald rainbow shining over a tranquil river."
                )
            )
        ),
        // Stage 4: The Scroll / Lamb Rev 5
        SeedSceneDef(
            key = 6,
            scene = SceneEntity(
                orderIndex = 5,
                title = "The Sealed Scroll & the Worthy Lamb",
                stageNumber = 4,
                stageLabel = "Scroll & Lamb",
                bookName = "Revelation", startChapter = 5, startVerse = 1, endChapter = 5, endVerse = 14,
                summary = "No one in heaven or earth can open the seven-sealed scroll until the Lion of the tribe of Judah appears as a Lamb standing as though slain, receiving the new song of all creation.",
                atmosphere = "Silence turning into cosmic song",
                mainLocation = "Center of the heavenly throne court",
                characters = "The Lamb, Mighty Angel, Elders, Ten Thousand Times Ten Thousand",
                symbols = "Seven-Sealed Scroll, Lamb, Golden Bowls of Incense, Harp",
                paletteKey = "throne",
                cameraDirection = "Intimate focus on the radiant scroll",
                movementStyle = "Gentle gold motes expanding outward in harmonic waves",
                narrationDraft = "John weeps because history appears locked shut. Then an elder whispers comfort: Weep not. The Lion prevails by appearing as a Lamb.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: glowing golden scroll encircled by seven bright seal stars against deep sapphire light.",
                accessibilityDescription = "Centered radiant scroll ringed by seven luminous points representing the seals, surrounded by soft worship light.",
                mapLabel = "4. Scroll & Lamb",
                mapXFraction = 0.28f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Ezekiel's Scroll", symbolName = "scroll", xFraction = 0.50f, yFraction = 0.44f, targetType = "DETOUR", description = "Step into Ezekiel's vision of a scroll written within and without.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Golden Vials of Prayers", symbolName = "lamp", xFraction = 0.72f, yFraction = 0.62f, targetType = "SYMBOL", description = "Revelation 5:8 identifies the fragrant golden bowls as the prayers of saints—not one forgotten.", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Ezekiel's Scroll Written Both Sides",
                    prophetName = "Ezekiel",
                    setting = "Before the commissioning glory by the river",
                    bookName = "Ezekiel", startChapter = 2, startVerse = 9, endChapter = 2, endVerse = 10,
                    visualEnvironment = "Warm gold vellum light emerging from twilight cloud",
                    paletteKey = "lampstands",
                    artworkKey = "PROCEDURAL",
                    description = "A hand reaches out to Ezekiel holding a roll written within and without.",
                    symbols = "Double-sided scroll, prophetic word",
                    narration = "Before the scroll can be declared, it must be received into the prophet's heart.",
                    connectionExplanation = "Shared Symbol: A scroll written on both sides links Ezekiel 2:10 with Revelation 5:1.",
                    connectionLabel = "Shared Symbol",
                    portalType = "Open Scroll",
                    altText = "Luminous open scroll glowing softly in warm gold."
                )
            )
        ),
        // Stage 5: Seals Rev 6 (split into Horsemen & Sixth Seal)
        SeedSceneDef(
            key = 7,
            scene = SceneEntity(
                orderIndex = 6,
                title = "The Four Horsemen of the Seals",
                stageNumber = 5,
                stageLabel = "The Seals",
                bookName = "Revelation", startChapter = 6, startVerse = 1, endChapter = 6, endVerse = 8,
                summary = "As the Lamb opens the first four seals, four horses ride out across human history—white, red, black, and pale—echoing Zechariah's night patrols.",
                atmosphere = "Solemn urgency and sobering clarity",
                mainLocation = "Sweeping mountain ridges beneath bronze storm clouds",
                characters = "The Four Living Creatures, Four Riders (symbolic)",
                symbols = "Bow, Sword, Balances, Four Winds",
                paletteKey = "judgment",
                cameraDirection = "Wide horizon sweep through parting storm clouds",
                movementStyle = "Low ash mist drifting across ancient hills",
                narrationDraft = "No sensational spectacle—only the sober unfolding of conquest, conflict, scarcity, and mortality under the sovereign hand that permits and limits every seal.",
                artworkKey = "JUDGMENT",
                isProceduralVisual = false,
                altText = "Solemn sacred painting of bronze and muted crimson storm clouds parting over ancient mountain ridges.",
                accessibilityDescription = "Reverent storm landscape in charcoal, bronze, and muted crimson without violent imagery.",
                mapLabel = "5. Four Seals",
                mapXFraction = 0.24f,
                contentWarning = "Contains biblical imagery of war, famine, and mortality presented symbolically and without graphic imagery."
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Zechariah's Four Chariots", symbolName = "portal", xFraction = 0.72f, yFraction = 0.36f, targetType = "DETOUR", description = "Visit Zechariah's vision of colored horses patrolling between mountains of brass.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Balances of Scarcity", symbolName = "scale", xFraction = 0.30f, yFraction = 0.54f, targetType = "INFO", description = "The pair of balances recalls ancient grain rationing during siege and famine, yet olive oil and wine remain restrained.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Zechariah's Four Chariots & Colored Horses",
                    prophetName = "Zechariah",
                    setting = "Between two mountains of brass under dawn-lit storm skies",
                    bookName = "Zechariah", startChapter = 6, startVerse = 1, endChapter = 6, endVerse = 8,
                    visualEnvironment = "Bronze cliffs parting to reveal red, black, white, and dappled light streaks",
                    paletteKey = "judgment",
                    artworkKey = "JUDGMENT",
                    description = "Four spirits of the heavens go forth from standing before the Lord of all the earth.",
                    symbols = "Mountains of brass, four winds, colored horses",
                    narration = "Long before Patmos, Zechariah saw colored horses riding forth between mountains of brass—reminding pilgrims that history never rides unrestrained.",
                    connectionExplanation = "Strong Textual: Zechariah 1:8-11 and 6:1-8 directly illuminate the colored horses of Revelation 6.",
                    connectionLabel = "Strong Textual",
                    portalType = "Cloud",
                    altText = "Bronze mountains beneath parting amber and ash clouds."
                )
            )
        ),
        SeedSceneDef(
            key = 8,
            scene = SceneEntity(
                orderIndex = 7,
                title = "The Altar & the Shaking Sky",
                stageNumber = 5,
                stageLabel = "The Seals",
                bookName = "Revelation", startChapter = 6, startVerse = 9, endChapter = 6, endVerse = 17,
                summary = "Beneath the heavenly altar, faithful witnesses cry 'How long?' Then the sixth seal shakes earth and sky as every mountain feels the presence of the Lamb.",
                atmosphere = "Deep longing under crimson dusk",
                mainLocation = "Altar beneath twilight heavens",
                characters = "Souls under the altar",
                symbols = "Altar, White Robes, Darkened Sun, Crimson Moon",
                paletteKey = "judgment",
                cameraDirection = "Slow vertical pull from altar toward stars",
                movementStyle = "Gentle ember rise and fading crimson horizon",
                narrationDraft = "White robes are given to the waiting saints: rest yet a little season. Earth shakes as the heavens remind every kingdom that its towers are temporary.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: ash-and-crimson twilight sky with glowing altar flame and drifting silver embers.",
                accessibilityDescription = "Reverent crimson-bronze dusk sky with a calm altar light at the center and faint stars.",
                mapLabel = "5b. Sixth Seal",
                mapXFraction = 0.45f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "White Robes", symbolName = "star", xFraction = 0.48f, yFraction = 0.56f, targetType = "SYMBOL", description = "A sign of vindication, rest, and purity granted to those who endured faithfully.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Joel's Day of the Lord", symbolName = "portal", xFraction = 0.72f, yFraction = 0.28f, targetType = "DETOUR", description = "Hear Joel's call to hope amid darkened skies.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Joel's Signs & Poured-Out Spirit",
                    prophetName = "Joel",
                    setting = "Hilltop watch over Zion at twilight",
                    bookName = "Joel", startChapter = 2, startVerse = 28, endChapter = 2, endVerse = 32,
                    visualEnvironment = "Deep dusk crimson and amber sky breaking with silver dawn",
                    paletteKey = "judgment",
                    artworkKey = "PROCEDURAL",
                    description = "Cosmic trembling precedes the promise: whosoever shall call on the name of the LORD shall be delivered.",
                    symbols = "Spirit poured out, crimson moon, deliverance",
                    narration = "In Joel, the shaking sky is never the end of the story—it announces rescue for all who call upon the Lord.",
                    connectionExplanation = "Shared Imagery: The sun darkened and moon turned to blood connect Joel 2:31 and Revelation 6:12.",
                    connectionLabel = "Shared Imagery",
                    portalType = "Cloud",
                    altText = "Twilight sky glowing bronze and crimson above quiet hills."
                )
            )
        ),
        // Stage 6: Trumpets Rev 8-9
        SeedSceneDef(
            key = 9,
            scene = SceneEntity(
                orderIndex = 8,
                title = "Silence & the Seven Trumpets",
                stageNumber = 6,
                stageLabel = "Trumpets",
                bookName = "Revelation", startChapter = 8, startVerse = 1, endChapter = 8, endVerse = 13,
                summary = "When the seventh seal opens, heaven keeps silence for about half an hour. Incense rises with the prayers of all saints before the first four trumpets awaken sea, sky, and earth.",
                atmosphere = "Hushed silence giving way to warning",
                mainLocation = "Golden altar of incense above storm clouds",
                characters = "Angel with golden censer, Seven Trumpeters",
                symbols = "Silence, Golden Censer, Trumpet, Rising Incense",
                paletteKey = "violet_dawn",
                cameraDirection = "Slow drift upward with rising smoke",
                movementStyle = "Soft upward incense particles in bronze haze",
                narrationDraft = "Even eternity pauses to listen. Prayers ascend silently before a single trumpet sounds—mercy warns the world so it might turn back.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: deep violet-to-bronze sky illuminated by delicate golden ascending incense streams.",
                accessibilityDescription = "Quiet violet and gold procedural visual representing the half-hour of silence and rising prayers.",
                mapLabel = "6. Trumpets",
                mapXFraction = 0.68f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Silence in Heaven", symbolName = "ring", xFraction = 0.50f, yFraction = 0.36f, targetType = "INFO", description = "A solemn hush so the prayers of God's people might be heard before the trumpets begin.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Exodus Warning Pattern", symbolName = "portal", xFraction = 0.25f, yFraction = 0.52f, targetType = "DETOUR", description = "Recall the hail and fire over Egypt—plagues intended to summon Pharaoh to release the captive.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Plagues of Warning in Exodus",
                    prophetName = "Moses",
                    setting = "Outstretched staff overlooking storm clouds in Egypt",
                    bookName = "Exodus", startChapter = 9, startVerse = 22, endChapter = 9, endVerse = 26,
                    visualEnvironment = "Dark storm clouds streaked with distant amber lightning",
                    paletteKey = "judgment",
                    artworkKey = "JUDGMENT",
                    description = "Hail and fire fell across Egypt while Goshen remained sheltered in quiet peace.",
                    symbols = "Hail, fire, Goshen, deliverance",
                    narration = "Like the plagues of Egypt, the trumpets sound as a warning meant to call captives home.",
                    connectionExplanation = "Shared Imagery: Hail and fire mingled echo Exodus 9:24 and Revelation 8:7.",
                    connectionLabel = "Shared Imagery",
                    portalType = "Cloud",
                    altText = "Storm clouds parting with golden shafts over ancient mountains."
                )
            )
        ),
        SeedSceneDef(
            key = 10,
            scene = SceneEntity(
                orderIndex = 9,
                title = "The Deepened Warning (5th & 6th Trumpets)",
                stageNumber = 6,
                stageLabel = "Trumpets",
                bookName = "Revelation", startChapter = 9, startVerse = 1, endChapter = 9, endVerse = 21,
                summary = "The fifth and sixth trumpets sound solemn woes over a restless world, calling nations to turn from idols of gold, silver, brass, stone, and wood.",
                atmosphere = "Sober twilight vigilance",
                mainLocation = "Ash-veiled valley under darkening sky",
                characters = "Sounding Angels",
                symbols = "Bottomless Pit Key, Horn, Smoke, Repentance Call",
                paletteKey = "judgment",
                cameraDirection = "Slow distant pan across horizon mist",
                movementStyle = "Drifting dark clouds lit softly by amber rim light",
                narrationDraft = "These solemn passages refuse to flatter human pride. Their deepest sorrow lies in the final verses: yet they repented not.",
                artworkKey = "JUDGMENT",
                isProceduralVisual = false,
                altText = "Dramatic bronze and ash thunderclouds parting over quiet mountain ridges.",
                accessibilityDescription = "Solemn storm landscape conveying warning without sensationalism or horror.",
                mapLabel = "6b. Woes",
                mapXFraction = 0.72f,
                contentWarning = "Contains solemn apocalyptic warning imagery portrayed with restraint and reverence."
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Key of Restraint", symbolName = "portal", xFraction = 0.50f, yFraction = 0.42f, targetType = "SYMBOL", description = "Even darkness must be 'given' a key—chaos never reigns unchecked.", contentLabel = "Commentary")
            ),
            detours = emptyList()
        ),
        // Stage 7: Two Witnesses Rev 11
        SeedSceneDef(
            key = 11,
            scene = SceneEntity(
                orderIndex = 10,
                title = "The Two Witnesses",
                stageNumber = 7,
                stageLabel = "Two Witnesses",
                bookName = "Revelation", startChapter = 11, startVerse = 1, endChapter = 11, endVerse = 19,
                summary = "Measured sanctuary, two olive trees and lampstands testifying in sackcloth, resurrection breath, and the seventh trumpet proclaiming: The kingdoms of this world are become the kingdoms of our Lord.",
                atmosphere = "Steadfast candlelit witness breaking into triumph",
                mainLocation = "Courtyard of the sanctuary between twin olive trees",
                characters = "The Two Witnesses",
                symbols = "Measuring Reed, Two Olive Trees, Two Lampstands, Ark of Covenant",
                paletteKey = "witness",
                cameraDirection = "Steady centered framing rising toward seventh trumpet glow",
                movementStyle = "Twin flame glows swaying softly beside olive leaves",
                narrationDraft = "Two quiet lights stand before the God of the earth. Though silenced briefly in the city street, the breath of life lifts them up, and the seventh trumpet heralds God's eternal reign.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: twin warm golden flames and olive branches framed against dark slate sky with subtle emerald dawn.",
                accessibilityDescription = "Composed procedural image showing two enduring golden lampstand lights symbolizing faithful witness.",
                mapLabel = "7. Witnesses",
                mapXFraction = 0.50f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Measuring Reed", symbolName = "scroll", xFraction = 0.28f, yFraction = 0.56f, targetType = "DETOUR", description = "Visit Ezekiel's temple measuring vision to understand preservation.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Seventh Trumpet Chorus", symbolName = "star", xFraction = 0.50f, yFraction = 0.28f, targetType = "SYMBOL", description = "Revelation 11:15 echoes the glorious announcement: 'He shall reign for ever and ever.'", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Ezekiel Measures the Sanctuary",
                    prophetName = "Ezekiel",
                    setting = "A very high mountain before the framework of a city",
                    bookName = "Ezekiel", startChapter = 40, startVerse = 1, endChapter = 40, endVerse = 6,
                    visualEnvironment = "Quiet stone geometry lit by crisp golden morning rays",
                    paletteKey = "patmos",
                    artworkKey = "PROCEDURAL",
                    description = "A man with the appearance of brass holds a line of flax and a measuring reed at the gate.",
                    symbols = "Measuring reed, eastern gate, sacred order",
                    narration = "Measuring marks what belongs to God—what He promises to preserve amidst exile.",
                    connectionExplanation = "Shared Symbol: Measuring the temple with a reed links Ezekiel 40 and Revelation 11:1.",
                    connectionLabel = "Shared Symbol",
                    portalType = "Open Scroll",
                    altText = "Geometric golden lines of sanctuary gates resting in morning mist."
                )
            )
        ),
        // Stage 8: Woman and Dragon Rev 12
        SeedSceneDef(
            key = 12,
            scene = SceneEntity(
                orderIndex = 11,
                title = "The Woman, the Child & the Dragon",
                stageNumber = 8,
                stageLabel = "Woman & Dragon",
                bookName = "Revelation", startChapter = 12, startVerse = 1, endChapter = 12, endVerse = 17,
                summary = "A great wonder appears in heaven: a woman clothed with the sun, the moon under her feet, crowned with twelve stars, opposite the ancient serpent cast down by the blood of the Lamb.",
                atmosphere = "Cosmic struggle grounded in victory",
                mainLocation = "Starlit expanse above the wilderness",
                characters = "The Woman Clothed with the Sun, The Child, Michael, The Dragon",
                symbols = "Sun, Moon, Twelve Stars, Ancient Serpent, Wings of Eagle",
                paletteKey = "violet_dawn",
                cameraDirection = "Expansive celestial pull-back",
                movementStyle = "Twelve star crown glimmering slowly around a solar halo",
                narrationDraft = "Here John pulls back the curtain behind earthly empires. A long conflict begun in Eden reaches its decisive turn: they overcame him by the blood of the Lamb, and by the word of their testimony.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: deep celestial violet sky glowing with a golden sun halo, silver crescent moon, and ring of twelve stars.",
                accessibilityDescription = "Cosmic celestial scene with a radiant halo, twelve bright star points, and subtle deep crimson horizon below.",
                mapLabel = "8. Woman & Dragon",
                mapXFraction = 0.28f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Eden's First Promise", symbolName = "portal", xFraction = 0.72f, yFraction = 0.56f, targetType = "DETOUR", description = "Step back to Genesis 3:15—the ancient promise between the woman's seed and the serpent.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Crown of Twelve Stars", symbolName = "star", xFraction = 0.50f, yFraction = 0.24f, targetType = "SYMBOL", description = "Echoes Joseph's dream (Genesis 37:9) and the faithful covenant people of God.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Genesis 3:15 — The First Gospel",
                    prophetName = "Moses (Genesis)",
                    setting = "The shadowed edge of Eden under dusk sky",
                    bookName = "Genesis", startChapter = 3, startVerse = 15, endChapter = 3, endVerse = 15,
                    visualEnvironment = "Twilight shadows meeting a single slender beam of silver hope",
                    paletteKey = "patmos",
                    artworkKey = "PROCEDURAL",
                    description = "At the darkest hour of exile, the first promise of victory is spoken.",
                    symbols = "Serpent, woman, seed, promise",
                    narration = "All of Revelation 12 remembers this ancient vow spoken at the gate of Eden.",
                    connectionExplanation = "Thematic: Revelation 12:9,17 traces the dragon directly back to the ancient serpent of Genesis 3.",
                    connectionLabel = "Thematic",
                    portalType = "Star Portal",
                    altText = "Silver starlight piercing deep dusk shadows."
                ),
                DetourEntity(
                    returnSceneId = 0,
                    title = "Isaiah 66 — Zion's Joyful Birth",
                    prophetName = "Isaiah",
                    setting = "Dawn breaking across the hills of Zion",
                    bookName = "Isaiah", startChapter = 66, startVerse = 7, endChapter = 66, endVerse = 9,
                    visualEnvironment = "Warm golden sunrise over quiet hills",
                    paletteKey = "new_jerusalem",
                    artworkKey = "PROCEDURAL",
                    description = "Before she travailed, she brought forth a man child.",
                    symbols = "Zion, birth, deliverance, sunrise",
                    narration = "What Isaiah envisioned as sudden joy for Zion resonates through Revelation's heavenly sign.",
                    connectionExplanation = "Shared Imagery: Zion bringing forth a man child links Isaiah 66:7 with Revelation 12:5.",
                    connectionLabel = "Shared Imagery",
                    portalType = "Doorway of Light",
                    altText = "Warm dawn light lifting above quiet mountain peaks."
                )
            )
        ),
        // Stage 9: Beasts Rev 13
        SeedSceneDef(
            key = 13,
            scene = SceneEntity(
                orderIndex = 12,
                title = "The Beasts from Sea & Earth",
                stageNumber = 9,
                stageLabel = "The Beasts",
                bookName = "Revelation", startChapter = 13, startVerse = 1, endChapter = 13, endVerse = 18,
                summary = "Standing on the sand of the sea, John sees distorted empires rising like composite creatures out of restless waters—calling the saints to patience and discernment.",
                atmosphere = "Sober discernment amidst dark waters",
                mainLocation = "Wind-swept shoreline facing dark rising tides",
                characters = "John standing on the sand of the sea",
                symbols = "Restless Sea, Ten Horns, Patience of Saints",
                paletteKey = "babylon",
                cameraDirection = "Low shoreline perspective toward rolling horizon haze",
                movementStyle = "Dark crimson-lit wave undulations",
                narrationDraft = "Here is the patience and the faith of the saints. Where worldly power counterfeits the Lamb, Revelation asks pilgrims to discern whose mark they bear—truth or convenience.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: dark restless scarlet-tinged sea beneath heavy charcoal clouds and a thin line of steady gold light.",
                accessibilityDescription = "Solemn shoreline atmosphere reminding the pilgrim of endurance and discernment without graphic monster depiction.",
                mapLabel = "9. Beasts",
                mapXFraction = 0.44f,
                contentWarning = "Symbolic critique of corrupt earthly power; depicted reverently without grotesque imagery."
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Daniel's Four Beasts", symbolName = "portal", xFraction = 0.65f, yFraction = 0.36f, targetType = "DETOUR", description = "See the original vision of four empires emerging from the great sea in Daniel 7.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Patience of the Saints", symbolName = "lamp", xFraction = 0.30f, yFraction = 0.64f, targetType = "INFO", description = "Revelation 13:10 anchors this solemn chapter in steady faithfulness rather than fear.", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Daniel's Four Beasts from the Great Sea",
                    prophetName = "Daniel",
                    setting = "By night as the four winds strive upon the great sea",
                    bookName = "Daniel", startChapter = 7, startVerse = 1, endChapter = 7, endVerse = 8,
                    visualEnvironment = "Midnight indigo sea churning under swirling wind streaks",
                    paletteKey = "patmos",
                    artworkKey = "PROCEDURAL",
                    description = "Daniel saw empires rise like lion, bear, leopard, and a fourth beast—all temporary before the Ancient of Days.",
                    symbols = "Four winds, great sea, passing kingdoms",
                    narration = "Every kingdom that rises from the restless sea will eventually give way to the everlasting kingdom.",
                    connectionExplanation = "Strong Textual: Revelation 13:1-2 combines imagery directly from Daniel 7:2-7.",
                    connectionLabel = "Strong Textual",
                    portalType = "Cloud",
                    altText = "Dark waves beneath swirling indigo wind clouds."
                )
            )
        ),
        // Stage 10: Harvest Rev 14
        SeedSceneDef(
            key = 14,
            scene = SceneEntity(
                orderIndex = 13,
                title = "Mount Sion & the Harvest",
                stageNumber = 10,
                stageLabel = "Harvest",
                bookName = "Revelation", startChapter = 14, startVerse = 1, endChapter = 14, endVerse = 20,
                summary = "Above the turmoil stands the Lamb upon Mount Sion with the redeemed singing a new song. Three angels proclaim the everlasting gospel before the white cloud harvest.",
                atmosphere = "Luminous clarity and everlasting gospel hope",
                mainLocation = "Radiant summit of Mount Sion above low clouds",
                characters = "The Lamb, Redeemed Multitude, Three Angels",
                symbols = "Mount Sion, New Song, White Cloud, Sickle",
                paletteKey = "throne",
                cameraDirection = "Gentle upward lift toward sunlit white cloud",
                movementStyle = "Soft silver radiance and drifting cloud crests",
                narrationDraft = "After the dark shore of chapter thirteen comes a sudden song upon Mount Sion. A white cloud floats low, announcing that every seed planted in tears will surely be gathered.",
                artworkKey = "THRONE",
                isProceduralVisual = false,
                altText = "Heavenly painting of bright light descending over clear blue and golden clouds.",
                accessibilityDescription = "Uplifting vision of Mount Sion, radiant white light, and peaceful skies representing the everlasting gospel.",
                mapLabel = "10. Harvest",
                mapXFraction = 0.68f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Everlasting Gospel", symbolName = "star", xFraction = 0.50f, yFraction = 0.30f, targetType = "SYMBOL", description = "Before the harvest, an angel flies through midheaven bearing 'the everlasting gospel' to every nation.", contentLabel = "Scripture"),
                HotspotEntity(sceneId = 0, label = "Joel's Sickle", symbolName = "portal", xFraction = 0.72f, yFraction = 0.56f, targetType = "DETOUR", description = "Connect to Joel's prophecy of the ripe harvest.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Joel's Valley of Decision",
                    prophetName = "Joel",
                    setting = "Golden wheat fields under evening storm clouds",
                    bookName = "Joel", startChapter = 3, startVerse = 12, endChapter = 3, endVerse = 14,
                    visualEnvironment = "Amber sunset glow over expansive plains",
                    paletteKey = "lampstands",
                    artworkKey = "PROCEDURAL",
                    description = "Put ye in the sickle, for the harvest is ripe.",
                    symbols = "Sickle, ripe harvest, valley of decision",
                    narration = "Joel reminds every pilgrim that history moves toward a truthful reckoning.",
                    connectionExplanation = "Direct Quotation: Revelation 14:15 directly echoes Joel 3:13.",
                    connectionLabel = "Direct Quotation",
                    portalType = "Open Scroll",
                    altText = "Amber golden harvest light spreading beneath tranquil clouds."
                )
            )
        ),
        // Stage 11: Bowls Rev 16
        SeedSceneDef(
            key = 15,
            scene = SceneEntity(
                orderIndex = 14,
                title = "The Seven Golden Bowls",
                stageNumber = 11,
                stageLabel = "The Bowls",
                bookName = "Revelation", startChapter = 16, startVerse = 1, endChapter = 16, endVerse = 21,
                summary = "Seven golden vials pour out the final warning judgments from the temple before a great voice declares from the throne: 'It is done.'",
                atmosphere = "Final solemn clarity before dawn",
                mainLocation = "Darkening horizon cleared by lightning and voice",
                characters = "Seven Angels from the Temple",
                symbols = "Golden Bowls, Voice from Temple, It Is Done",
                paletteKey = "judgment",
                cameraDirection = "Slow expansive sweep across receding storm",
                movementStyle = "Parting clouds revealing thin golden edge",
                narrationDraft = "These bowls echo the final release of Exodus: the night before liberation. From the sanctuary sounds one unmistakable assurance: It is done.",
                artworkKey = "JUDGMENT",
                isProceduralVisual = false,
                altText = "Parting storm clouds illuminated by bronze and golden rays over ancient ridges.",
                accessibilityDescription = "Solemn parting storm landscape in bronze, charcoal, and warm amber.",
                mapLabel = "11. Bowls",
                mapXFraction = 0.72f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Voice: It Is Done", symbolName = "star", xFraction = 0.50f, yFraction = 0.34f, targetType = "INFO", description = "The same declaration of completion echoes from the Cross to the throne of heaven.", contentLabel = "Commentary")
            ),
            detours = emptyList()
        ),
        // Stage 12: Babylon Rev 17-18 (split into two scenes)
        SeedSceneDef(
            key = 16,
            scene = SceneEntity(
                orderIndex = 15,
                title = "The Mystery of Babylon",
                stageNumber = 12,
                stageLabel = "Babylon",
                bookName = "Revelation", startChapter = 17, startVerse = 1, endChapter = 17, endVerse = 18,
                summary = "In the wilderness John beholds the alluring gilded façade of empire draped in scarlet and purple—and hears the angel explain its fleeting fragility before the Lamb.",
                atmosphere = "Scarlet splendor unmasking into smoke",
                mainLocation = "Desert edge looking toward distant crimson towers",
                characters = "Guiding Angel, John",
                symbols = "Scarlet, Golden Cup, Many Waters, Victorious Lamb",
                paletteKey = "babylon",
                cameraDirection = "Slow pullback revealing desert emptiness around the mirage",
                movementStyle = "Hazy warm smoke curling over scarlet horizon",
                narrationDraft = "Every age has its Babylon—a glittering city promising security without truth. Yet even in chapter seventeen, the promise rings clear: the Lamb shall overcome them.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: deep scarlet and antique gold dusk sky filled with rising charcoal smoke curls.",
                accessibilityDescription = "Symbolic scarlet, gold, and smoke composition illustrating the passing glamour of Babylon.",
                mapLabel = "12. Babylon",
                mapXFraction = 0.48f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "The Lamb Shall Overcome", symbolName = "star", xFraction = 0.50f, yFraction = 0.25f, targetType = "SYMBOL", description = "Revelation 17:14 declares the heart of hope: He is Lord of lords, and King of kings.", contentLabel = "Scripture")
            ),
            detours = emptyList()
        ),
        SeedSceneDef(
            key = 17,
            scene = SceneEntity(
                orderIndex = 16,
                title = "The Fall of Babylon",
                stageNumber = 12,
                stageLabel = "Babylon",
                bookName = "Revelation", startChapter = 18, startVerse = 1, endChapter = 18, endVerse = 24,
                summary = "A mighty voice cries 'Come out of her, my people.' Merchants mourn from afar while a millstone sinks into the sea—making room for the true eternal city.",
                atmosphere = "Quiet smoke clearing before sunrise",
                mainLocation = "Distant harbor fading into twilight haze",
                characters = "Angel of Light, Voices of Lament, Heaven Rejoicing",
                symbols = "Millstone, Silent Harp, Rising Smoke, Exodus Call",
                paletteKey = "babylon",
                cameraDirection = "Slow descent as smoke clears into clear night",
                movementStyle = "Fading ember flecks settling downward",
                narrationDraft = "Babylon falls in an hour so that the pilgrim may walk away free. Let go of what cannot last, and turn toward the city whose builder is God.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: fading scarlet embers drifting over calm darkened sea beneath clear indigo sky.",
                accessibilityDescription = "Solemn twilight scene showing Babylon's silence before heaven's new song begins.",
                mapLabel = "12b. Fall",
                mapXFraction = 0.30f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Jeremiah's Oracle", symbolName = "portal", xFraction = 0.32f, yFraction = 0.45f, targetType = "DETOUR", description = "Read Jeremiah's ancient lament over Babylon sinking like a stone.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Ezekiel's Lament for Tyre", symbolName = "scroll", xFraction = 0.72f, yFraction = 0.56f, targetType = "INFO", description = "Merchant ships mourning cargo echoes Ezekiel 27 nearly phrase for phrase.", contentLabel = "Commentary")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Jeremiah's Scroll Cast into the Euphrates",
                    prophetName = "Jeremiah",
                    setting = "By the banks of the Euphrates at dusk",
                    bookName = "Jeremiah", startChapter = 51, startVerse = 6, endChapter = 51, endVerse = 13,
                    visualEnvironment = "Deep dusk amber reflecting on slow dark waters",
                    paletteKey = "babylon",
                    artworkKey = "PROCEDURAL",
                    description = "Flee out of the midst of Babylon—Jeremiah's call echoes across centuries into Revelation 18:4.",
                    symbols = "Stone in river, golden cup, deliverance",
                    narration = "Just as Jeremiah tied a stone to the scroll and sank it in the Euphrates, John sees a mighty angel cast a millstone into the sea.",
                    connectionExplanation = "Strong Textual: Revelation 18:4,21 adapts Jeremiah 51:6,63-64 directly.",
                    connectionLabel = "Strong Textual",
                    portalType = "Open Scroll",
                    altText = "Quiet river at dusk under dark crimson and amber sky."
                )
            )
        ),
        // Stage 13: Return of the King Rev 19
        SeedSceneDef(
            key = 18,
            scene = SceneEntity(
                orderIndex = 17,
                title = "Marriage Supper & Return of the King",
                stageNumber = 13,
                stageLabel = "Return of the King",
                bookName = "Revelation", startChapter = 19, startVerse = 1, endChapter = 19, endVerse = 21,
                summary = "Fourfold Alleluia thunders through heaven for the marriage supper of the Lamb. Then heaven opens, and the Faithful and True rides forth in righteousness.",
                atmosphere = "Breakthrough light and radiant victory",
                mainLocation = "Wide opened heaven streaming with white-gold dawn",
                characters = "Great Multitude, King of Kings and Lord of Lords",
                symbols = "Alleluia, Fine Linen, Many Crowns, White Horse",
                paletteKey = "throne",
                cameraDirection = "Majestic upward reveal as clouds part",
                movementStyle = "Radiant gold shafts expanding from center sky",
                narrationDraft = "After the silence of Babylon comes heaven's brightest chorus: Alleluia! Now the sky parts cleanly—not in defeat, but with the Faithful and True King.",
                artworkKey = "THRONE",
                isProceduralVisual = false,
                altText = "Luminous white and gold light rays breaking majestically through celestial clouds over mirror water.",
                accessibilityDescription = "Triumphant golden and sapphire heaven opening in light, representing the marriage supper and return of Christ.",
                mapLabel = "13. Return",
                mapXFraction = 0.45f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Isaiah 63 Watchman", symbolName = "portal", xFraction = 0.28f, yFraction = 0.40f, targetType = "DETOUR", description = "Hear Isaiah behold the mighty Redeemer approaching in righteousness.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Fine Linen", symbolName = "star", xFraction = 0.72f, yFraction = 0.50f, targetType = "SYMBOL", description = "Clean and white: Revelation 19:8 defines fine linen as the righteousness of saints.", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Isaiah Sees the Mighty Deliverer",
                    prophetName = "Isaiah",
                    setting = "A watchman's ridge overlooking the eastern desert at sunrise",
                    bookName = "Isaiah", startChapter = 63, startVerse = 1, endChapter = 63, endVerse = 4,
                    visualEnvironment = "Deep crimson dawn giving way to radiant gold",
                    paletteKey = "judgment",
                    artworkKey = "PROCEDURAL",
                    description = "Who is this that cometh... travelling in the greatness of his strength? Mighty to save.",
                    symbols = "Glorious apparel, righteous deliverance, dawn",
                    narration = "Isaiah asked who comes in the greatness of His strength. Revelation answers: Faithful and True.",
                    connectionExplanation = "Shared Imagery: Revelation 19:13,15 echoes Isaiah 63:1-3.",
                    connectionLabel = "Shared Imagery",
                    portalType = "Doorway of Light",
                    altText = "Eastern desert sky breaking with bold crimson and golden sunrise rays."
                )
            )
        ),
        // Stage 14: Final Judgment Rev 20
        SeedSceneDef(
            key = 19,
            scene = SceneEntity(
                orderIndex = 18,
                title = "The Great White Throne",
                stageNumber = 14,
                stageLabel = "Final Judgment",
                bookName = "Revelation", startChapter = 20, startVerse = 1, endChapter = 20, endVerse = 15,
                summary = "The dragon is restrained and finally undone. Before a great white throne, heaven and earth stand silent while the books are opened—and another book, the Book of Life.",
                atmosphere = "Pure luminous stillness and ultimate truth",
                mainLocation = "Vast expanse of silver-white light without shadow",
                characters = "The One on the White Throne, All Generations",
                symbols = "Great White Throne, Opened Books, Book of Life",
                paletteKey = "violet_dawn",
                cameraDirection = "Calm symmetrical wide view of luminous white plane",
                movementStyle = "Minimal serene drift—truth needs no clamor",
                narrationDraft = "No storm, no noise—only a great white throne of clarity where every hidden tear and deed stands unveiled, and the Book of Life holds the last word of mercy.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: calm radiant silver-white glow rising above dark indigo horizon with a subtle open scroll motif.",
                accessibilityDescription = "Minimal, reverent silver-and-white scene expressing stillness and truth before the Great White Throne.",
                mapLabel = "14. Judgment",
                mapXFraction = 0.65f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Book of Life", symbolName = "scroll", xFraction = 0.50f, yFraction = 0.44f, targetType = "DETOUR", description = "Step into Daniel 7's courtroom where the books are opened.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Gog & Magog Note", symbolName = "info", xFraction = 0.25f, yFraction = 0.65f, targetType = "INFO", description = "Labeled Debated: Interpreters hold diverse views on the thousand years and Gog and Magog (see Cross-References).", contentLabel = "Interpretation")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Daniel's Opened Books",
                    prophetName = "Daniel",
                    setting = "Heavenly courtroom of fire and light",
                    bookName = "Daniel", startChapter = 7, startVerse = 9, endChapter = 7, endVerse = 10,
                    visualEnvironment = "White radiant throne with shimmering amber glow",
                    paletteKey = "violet_dawn",
                    artworkKey = "THRONE",
                    description = "The judgment was set, and the books were opened.",
                    symbols = "Books opened, heavenly court, everlasting justice",
                    narration = "Daniel saw the same courtroom John now witnesses at the edge of the new creation.",
                    connectionExplanation = "Strong Textual: Daniel 7:10 closely parallels Revelation 20:12.",
                    connectionLabel = "Strong Textual",
                    portalType = "Open Scroll",
                    altText = "White radiant light descending over crystal stillness."
                )
            )
        ),
        // Stage 15: New Creation Rev 21:1-8
        SeedSceneDef(
            key = 20,
            scene = SceneEntity(
                orderIndex = 19,
                title = "New Heaven & New Earth",
                stageNumber = 15,
                stageLabel = "New Creation",
                bookName = "Revelation", startChapter = 21, startVerse = 1, endChapter = 21, endVerse = 8,
                summary = "The first heaven and earth pass away. God Himself dwells with humanity, wiping away every tear from their eyes: 'Behold, I make all things new.'",
                atmosphere = "Fresh dawn wonder, healing, and deep peace",
                mainLocation = "Luminous new horizon of turquoise waters and pearl light",
                characters = "The Alpha and Omega, Dwellers of the New Earth",
                symbols = "No More Sea, Tears Wiped Away, Fountain of Water of Life",
                paletteKey = "new_creation",
                cameraDirection = "Gentle forward glide into open turquoise dawn",
                movementStyle = "Soft rippling pearl-and-emerald light motes",
                narrationDraft = "And there was no more sea—no more restless exile dividing shore from shore. Every tear is remembered long enough to be tenderly wiped away forever.",
                artworkKey = "PROCEDURAL",
                isProceduralVisual = true,
                altText = "Procedural visual: calm crystal turquoise sea transitioning into luminous pearl and emerald sunrise.",
                accessibilityDescription = "Peaceful sunrise in turquoise, emerald, and warm white expressing the promise that all things are made new.",
                mapLabel = "15. New Creation",
                mapXFraction = 0.50f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Isaiah's New Creation", symbolName = "portal", xFraction = 0.72f, yFraction = 0.36f, targetType = "DETOUR", description = "Hear Isaiah proclaim new heavens and a new earth where weeping is heard no more.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "No More Tears", symbolName = "river", xFraction = 0.30f, yFraction = 0.58f, targetType = "SYMBOL", description = "Not merely the absence of sorrow—God Himself tenderly wipes every tear from their eyes.", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Isaiah 65 — New Heavens & New Earth",
                    prophetName = "Isaiah",
                    setting = "Peaceful restored hills bathed in morning gold",
                    bookName = "Isaiah", startChapter = 65, startVerse = 17, endChapter = 65, endVerse = 25,
                    visualEnvironment = "Gentle emerald fields and soft warm sky",
                    paletteKey = "new_creation",
                    artworkKey = "NEW_JERUSALEM",
                    description = "The voice of weeping shall be no more heard in her, nor the voice of crying.",
                    symbols = "New earth, joy, peace, dwelling together",
                    narration = "Every exile's prayer finds its home in Isaiah's promise—fulfilled beyond imagining in Revelation twenty-one.",
                    connectionExplanation = "Direct Quotation: Revelation 21:1,4 directly echoes Isaiah 65:17,19.",
                    connectionLabel = "Direct Quotation",
                    portalType = "Doorway of Light",
                    altText = "Peaceful river winding toward a bright celestial city at sunrise."
                )
            )
        ),
        // Stage 16: New Jerusalem Rev 21:9-22:21 (split into City & River/Benediction)
        SeedSceneDef(
            key = 21,
            scene = SceneEntity(
                orderIndex = 20,
                title = "The Luminous City of New Jerusalem",
                stageNumber = 16,
                stageLabel = "New Jerusalem",
                bookName = "Revelation", startChapter = 21, startVerse = 9, endChapter = 21, endVerse = 27,
                summary = "Carried to a great and high mountain, John beholds the holy city descending from God—crystal jasper, twelve pearly gates always open, needing no sun because the Lamb is its light.",
                creatorInstruction = "Sunrise warmth, crystalline radiance, inviting open gates.",
                atmosphere = "Transcendent welcome and quiet radiance",
                mainLocation = "Great mountain overlooking the descending celestial city",
                characters = "Angel with golden reed, John",
                symbols = "Twelve Gates of Pearl, Jasper Walls, Open Gates, Lamb as Light",
                paletteKey = "new_jerusalem",
                cameraDirection = "Expansive gentle glide toward open pearl gate",
                movementStyle = "Soft sunrise halos and shimmering gold reflections",
                narrationDraft = "Behold the destination of the pilgrimage. Its gates shall not be shut at all by day, for there is no night there. Walk gently toward the light that never fades.",
                artworkKey = "NEW_JERUSALEM",
                isProceduralVisual = false,
                altText = "Luminous classical sacred painting of the New Jerusalem at sunrise with a turquoise river and flowering gardens.",
                accessibilityDescription = "Radiant celestial city of pearl and gold above a winding turquoise river and lush green trees at dawn.",
                mapLabel = "16. Holy City",
                mapXFraction = 0.50f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Open Gates", symbolName = "portal", xFraction = 0.50f, yFraction = 0.36f, targetType = "SYMBOL", description = "Twelve gates—three on each compass point—remain perpetually open to welcome the nations.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Isaiah's Light", symbolName = "star", xFraction = 0.74f, yFraction = 0.24f, targetType = "INFO", description = "Isaiah 60:19 foretold a day when the Lord Himself becomes everlasting light.", contentLabel = "Commentary")
            ),
            detours = emptyList()
        ),
        SeedSceneDef(
            key = 22,
            scene = SceneEntity(
                orderIndex = 21,
                title = "The River & Tree of Life",
                stageNumber = 16,
                stageLabel = "New Jerusalem",
                bookName = "Revelation", startChapter = 22, startVerse = 1, endChapter = 22, endVerse = 21,
                summary = "A pure river of water of life flows from the throne beneath the tree of life whose leaves heal the nations. The pilgrimage ends where it began: 'The grace of our Lord Jesus Christ be with you all. Amen.'",
                atmosphere = "Eternal peace, healing, and benediction",
                mainLocation = "Riverbank garden inside the New Jerusalem",
                characters = "The Redeemed, John, Voice of the Bride & Spirit",
                symbols = "River of Life, Tree of Life, Healing Leaves, No More Curse, Bright Morning Star",
                paletteKey = "new_jerusalem",
                cameraDirection = "Slow tranquil rise following the river toward morning light",
                movementStyle = "Gentle water sparkles and ascending golden pollen",
                narrationDraft = "And there shall be no more curse. The exile of Patmos ends in a garden-city where the water is free and the grace of our Lord Jesus Christ goes with you all. Amen.",
                artworkKey = "NEW_JERUSALEM",
                isProceduralVisual = false,
                altText = "Turquoise river of living water winding through blossoming fruit trees toward the luminous golden city of New Jerusalem.",
                accessibilityDescription = "Tranquil dawn garden with clear flowing river, fruit trees, and radiant pearl city symbolizing eternal restoration.",
                mapLabel = "16b. River of Life",
                mapXFraction = 0.50f
            ),
            hotspots = listOf(
                HotspotEntity(sceneId = 0, label = "Ezekiel's Healing River", symbolName = "river", xFraction = 0.44f, yFraction = 0.62f, targetType = "DETOUR", description = "Step into Ezekiel 47 to see this river first flowing from beneath the sanctuary threshold.", contentLabel = "Commentary"),
                HotspotEntity(sceneId = 0, label = "Leaves for Healing", symbolName = "tree", xFraction = 0.72f, yFraction = 0.54f, targetType = "SYMBOL", description = "Every month bears fruit; the leaves bring gentle healing to the nations.", contentLabel = "Scripture"),
                HotspotEntity(sceneId = 0, label = "Final Benediction", symbolName = "star", xFraction = 0.50f, yFraction = 0.25f, targetType = "INFO", description = "Revelation 22:21 closes the entire canon with grace.", contentLabel = "Scripture")
            ),
            detours = listOf(
                DetourEntity(
                    returnSceneId = 0,
                    title = "Ezekiel 47 — The Healing River",
                    prophetName = "Ezekiel",
                    setting = "Beside the eastern threshold as living waters deepen ankle to waist to river",
                    bookName = "Ezekiel", startChapter = 47, startVerse = 1, endChapter = 47, endVerse = 12,
                    visualEnvironment = "Clear turquoise river flowing between lush emerald fruit trees",
                    paletteKey = "new_creation",
                    artworkKey = "NEW_JERUSALEM",
                    description = "Everything shall live whither the river cometh.",
                    symbols = "Threshold stream, deep living water, healing leaves",
                    narration = "Walk beside Ezekiel along the ever-deepening water—the very river that greets John inside the New Jerusalem.",
                    connectionExplanation = "Strong Textual: Revelation 22:1-2 directly parallels Ezekiel 47:1-12.",
                    connectionLabel = "Strong Textual",
                    portalType = "River",
                    altText = "Clear turquoise river flowing between lush green fruit trees beneath morning light."
                )
            )
        )
    )
}
