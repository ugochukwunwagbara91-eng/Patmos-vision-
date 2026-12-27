package com.example.data.seed

import com.example.data.db.CrossReferenceEntity
import com.example.data.db.PatmosDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CrossRefSeeder(private val database: PatmosDatabase) {

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (database.crossRefDao().count() > 0) return@withContext
        database.crossRefDao().insertAll(curatedReferences())
    }

    private fun curatedReferences(): List<CrossReferenceEntity> = listOf(
        // Rev 1 - Patmos & Son of Man
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 1, sourceStartVerse = 12, sourceEndVerse = 16,
            targetBook = "Daniel", targetChapter = 7, targetStartVerse = 9, targetEndVerse = 14,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "John's vision of one like unto the Son of man with hair white like wool and eyes as flame mirrors Daniel's Ancient of Days and Son of Man.",
            sourceNote = "Curated canonical parallel (Rev 1:13-14 / Dan 7:9,13; 10:5-6)",
            prophetName = "Daniel", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "White hair, fire, Son of Man, voice of waters"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 1, sourceStartVerse = 12, sourceEndVerse = 20,
            targetBook = "Zechariah", targetChapter = 4, targetStartVerse = 1, targetEndVerse = 14,
            connectionType = "Shared Symbol", label = "Shared Symbol", confidence = "High",
            explanation = "The golden candlestick with seven lamps in Zechariah's night vision illuminates the lampstand symbolism representing the seven churches.",
            sourceNote = "Curated OT prophetic symbol parallel (Zech 4:2,10)",
            prophetName = "Zechariah", suggestedPortalType = "Lampstand",
            sharedSymbols = "Golden lampstand, seven lamps, oil, Spirit"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 1, sourceStartVerse = 13, sourceEndVerse = 16,
            targetBook = "Daniel", targetChapter = 10, targetStartVerse = 5, targetEndVerse = 9,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "A figure clothed in linen with a golden girdle, face like lightning, eyes like lamps of fire, and voice of a multitude echoes across Daniel and Patmos.",
            sourceNote = "Curated canonical parallel (Dan 10:5-9)",
            prophetName = "Daniel", suggestedPortalType = "Glowing Symbol",
            sharedSymbols = "Golden girdle, burnished brass, mighty voice"
        ),
        // Rev 2-3 - Seven Churches
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 2, sourceStartVerse = 7, sourceEndVerse = 7,
            targetBook = "Genesis", targetChapter = 2, targetStartVerse = 8, targetEndVerse = 10,
            connectionType = "Shared Symbol", label = "Shared Symbol", confidence = "High",
            explanation = "The promise to eat of the tree of life in the paradise of God points back directly to Eden before the exile.",
            sourceNote = "Curated canonical inclusion (Gen 2:9 / Rev 2:7 / Rev 22:2)",
            prophetName = "Moses", suggestedPortalType = "River",
            sharedSymbols = "Tree of life, garden paradise, river"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 3, sourceStartVerse = 7, sourceEndVerse = 7,
            targetBook = "Isaiah", targetChapter = 22, targetStartVerse = 20, targetEndVerse = 22,
            connectionType = "Direct Quotation", label = "Direct Quotation", confidence = "High",
            explanation = "The phrase 'he that hath the key of David, he that openeth, and no man shutteth' directly quotes Isaiah's oracle concerning Eliakim.",
            sourceNote = "Direct textual allusion to Isaiah 22:22",
            prophetName = "Isaiah", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "Key of David, open door, royal steward"
        ),
        // Rev 4 - Heavenly Throne
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 4, sourceStartVerse = 1, sourceEndVerse = 11,
            targetBook = "Isaiah", targetChapter = 6, targetStartVerse = 1, targetEndVerse = 8,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "Both visions behold the Lord high and lifted up upon a throne, winged heavenly beings, and the unending Sanctus: 'Holy, holy, holy.'",
            sourceNote = "Direct liturgical echo (Isa 6:3 / Rev 4:8)",
            prophetName = "Isaiah", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "Throne, winged beings, Holy Holy Holy, temple smoke"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 4, sourceStartVerse = 2, sourceEndVerse = 7,
            targetBook = "Ezekiel", targetChapter = 1, targetStartVerse = 1, targetEndVerse = 28,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "By the river Chebar Ezekiel saw an opened heaven, a rainbow bow of brightness, a crystal firmament, and four living creatures with faces of lion, ox, man, and eagle.",
            sourceNote = "Curated canonical parallel (Ezek 1:4-28 / Rev 4:3-7)",
            prophetName = "Ezekiel", suggestedPortalType = "Cloud",
            sharedSymbols = "Rainbow, sea of crystal, four living creatures, fire"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 4, sourceStartVerse = 2, sourceEndVerse = 5,
            targetBook = "Daniel", targetChapter = 7, targetStartVerse = 9, targetEndVerse = 14,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "Daniel's vision of thrones set in heaven, fiery streams issuing forth, and thousands ministering before the Ancient of Days underpins the throne room.",
            sourceNote = "Curated canonical parallel (Dan 7:9-10)",
            prophetName = "Daniel", suggestedPortalType = "Star Portal",
            sharedSymbols = "Thrones, fire, elders, heavenly court"
        ),
        // Rev 5 - The Scroll and the Lamb
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 5, sourceStartVerse = 1, sourceEndVerse = 7,
            targetBook = "Ezekiel", targetChapter = 2, targetStartVerse = 9, targetEndVerse = 10,
            connectionType = "Shared Symbol", label = "Shared Symbol", confidence = "High",
            explanation = "John sees a book written within and on the backside, sealed with seven seals, closely paralleling Ezekiel's scroll written within and without.",
            sourceNote = "Curated prophetic parallel (Ezek 2:9-10 / Rev 5:1)",
            prophetName = "Ezekiel", suggestedPortalType = "Open Scroll",
            sharedSymbols = "Scroll written both sides, divine decree"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 5, sourceStartVerse = 5, sourceEndVerse = 6,
            targetBook = "Isaiah", targetChapter = 53, targetStartVerse = 4, targetEndVerse = 7,
            connectionType = "Thematic", label = "Thematic", confidence = "High",
            explanation = "The Lion of Judah appears as a Lamb as it had been slain, recalling Isaiah's silent Suffering Servant led as a lamb to the slaughter.",
            sourceNote = "Curated NT/OT fulfillment motif (Isa 53:7 / Gen 49:9)",
            prophetName = "Isaiah", suggestedPortalType = "Glowing Symbol",
            sharedSymbols = "Lamb, sacrifice, redemption, triumph"
        ),
        // Rev 6 - The Seals & Four Horsemen
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 6, sourceStartVerse = 1, sourceEndVerse = 8,
            targetBook = "Zechariah", targetChapter = 6, targetStartVerse = 1, targetEndVerse = 8,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "Zechariah's four chariots drawn by red, black, white, and grisled bay horses sent across the earth directly inform the four horsemen of the seals.",
            sourceNote = "Curated prophetic parallel (Zech 6:1-8)",
            prophetName = "Zechariah", suggestedPortalType = "Cloud",
            sharedSymbols = "Red, black, white, pale horses, four winds"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 6, sourceStartVerse = 1, sourceEndVerse = 8,
            targetBook = "Zechariah", targetChapter = 1, targetStartVerse = 8, targetEndVerse = 11,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "Among the myrtle trees by night, Zechariah sees red, speckled, and white horses walking to and fro through the earth.",
            sourceNote = "Curated prophetic parallel (Zech 1:8-11)",
            prophetName = "Zechariah", suggestedPortalType = "Glowing Symbol",
            sharedSymbols = "Colored horses, patrol of the earth, peace"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 6, sourceStartVerse = 1, sourceEndVerse = 17,
            targetBook = "Matthew", targetChapter = 24, targetStartVerse = 4, targetEndVerse = 31,
            connectionType = "Thematic", label = "Thematic", confidence = "High",
            explanation = "The sequence of deception, wars, famines, tribulation, darkened sun, falling stars, and shaken heavens parallels the Olivet Discourse.",
            sourceNote = "Curated Gospel parallel (Matt 24:6-8, 29-30)",
            prophetName = "Jesus (Olivet)", suggestedPortalType = "Star Portal",
            sharedSymbols = "War, famine, darkened sun, falling stars"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 6, sourceStartVerse = 12, sourceEndVerse = 14,
            targetBook = "Joel", targetChapter = 2, targetStartVerse = 28, targetEndVerse = 32,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "The sun turned darkened and the moon like blood appear in Joel's prophecy of the great day of the Lord.",
            sourceNote = "Curated prophetic parallel (Joel 2:31 / Isa 34:4)",
            prophetName = "Joel", suggestedPortalType = "Cloud",
            sharedSymbols = "Moon like blood, darkened sun, cosmic signs"
        ),
        // Rev 8-9 - Trumpets
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 8, sourceStartVerse = 1, sourceEndVerse = 13,
            targetBook = "Exodus", targetChapter = 9, targetStartVerse = 22, targetEndVerse = 26,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "Hail and fire mingled with blood echo the plagues of Egypt, framing divine warning and deliverance in Exodus patterns.",
            sourceNote = "Curated Exodus typology parallel (Exod 9:24; 10:12-23)",
            prophetName = "Moses", suggestedPortalType = "Cloud",
            sharedSymbols = "Hail and fire, darkened sky, Exodus warning"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 9, sourceStartVerse = 1, sourceEndVerse = 11,
            targetBook = "Joel", targetChapter = 2, targetStartVerse = 1, targetEndVerse = 11,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "Medium",
            explanation = "A swarm described with the appearance of horses, sounding like chariots and rushing fire, parallels Joel's day-of-the-Lord locust imagery.",
            sourceNote = "Curated symbolic parallel (Joel 2:4-5)",
            prophetName = "Joel", suggestedPortalType = "Cloud",
            sharedSymbols = "Locusts, horses, darkened air, warning"
        ),
        // Rev 11 - Two Witnesses
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 11, sourceStartVerse = 1, sourceEndVerse = 14,
            targetBook = "Zechariah", targetChapter = 4, targetStartVerse = 1, targetEndVerse = 14,
            connectionType = "Direct Quotation", label = "Direct Quotation", confidence = "High",
            explanation = "The two witnesses are explicitly named 'the two olive trees, and the two candlesticks standing before the God of the earth,' directly echoing Zechariah 4.",
            sourceNote = "Curated direct allusion (Zech 4:3,11-14 / Rev 11:4)",
            prophetName = "Zechariah", suggestedPortalType = "Lampstand",
            sharedSymbols = "Two olive trees, two lampstands, Spirit empowerment"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 11, sourceStartVerse = 1, sourceEndVerse = 2,
            targetBook = "Ezekiel", targetChapter = 40, targetStartVerse = 1, targetEndVerse = 6,
            connectionType = "Shared Symbol", label = "Shared Symbol", confidence = "Medium",
            explanation = "Measuring the temple with a reed recalls Ezekiel's measuring angel surveying the sanctuary as a sign of God's preserving order.",
            sourceNote = "Curated symbolic parallel (Ezek 40:3-5)",
            prophetName = "Ezekiel", suggestedPortalType = "Open Scroll",
            sharedSymbols = "Measuring reed, temple sanctuary, preservation"
        ),
        // Rev 12 - Woman and Dragon
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 12, sourceStartVerse = 1, sourceEndVerse = 17,
            targetBook = "Genesis", targetChapter = 3, targetStartVerse = 15, targetEndVerse = 15,
            connectionType = "Thematic", label = "Thematic", confidence = "High",
            explanation = "The enmity between the serpent and the woman's seed in Eden culminates in the ancient serpent making war with the remnant of her seed.",
            sourceNote = "Protoevangelium canonical arc (Gen 3:15 / Rev 12:9,17)",
            prophetName = "Moses", suggestedPortalType = "Star Portal",
            sharedSymbols = "Woman, ancient serpent, seed, conflict, promise"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 12, sourceStartVerse = 1, sourceEndVerse = 6,
            targetBook = "Isaiah", targetChapter = 66, targetStartVerse = 7, targetEndVerse = 9,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "Medium",
            explanation = "Isaiah speaks of Zion bringing forth a man child before her travail, echoing the woman clothed with the sun bearing a child.",
            sourceNote = "Curated prophetic imagery parallel (Isa 66:7)",
            prophetName = "Isaiah", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "Woman, travail, man child, deliverance"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 12, sourceStartVerse = 1, sourceEndVerse = 1,
            targetBook = "Genesis", targetChapter = 37, targetStartVerse = 9, targetEndVerse = 11,
            connectionType = "Shared Symbol", label = "Shared Symbol", confidence = "Medium",
            explanation = "Joseph's dream of the sun, moon, and stars bowing recalls the twelve-star crown motif representing the covenant people.",
            sourceNote = "Traditional typological reading (Gen 37:9)",
            prophetName = "Joseph", suggestedPortalType = "Star Portal",
            sharedSymbols = "Sun, moon, twelve stars"
        ),
        // Rev 13 - Beasts
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 13, sourceStartVerse = 1, sourceEndVerse = 8,
            targetBook = "Daniel", targetChapter = 7, targetStartVerse = 1, targetEndVerse = 8,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "Daniel's four beasts rising from the sea—lion, bear, leopard, and ten-horned beast—are fused into the composite beast rising out of the sea in Patmos.",
            sourceNote = "Direct canonical fusion (Dan 7:2-7 / Rev 13:1-2)",
            prophetName = "Daniel", suggestedPortalType = "Cloud",
            sharedSymbols = "Beasts from sea, leopard, bear, lion, ten horns"
        ),
        // Rev 14 - Harvest
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 14, sourceStartVerse = 14, sourceEndVerse = 20,
            targetBook = "Joel", targetChapter = 3, targetStartVerse = 12, targetEndVerse = 14,
            connectionType = "Direct Quotation", label = "Direct Quotation", confidence = "High",
            explanation = "The call to thrust in the sickle because the harvest is ripe and the winepress is full echoes Joel's valley of decision.",
            sourceNote = "Curated direct textual allusion (Joel 3:13)",
            prophetName = "Joel", suggestedPortalType = "Open Scroll",
            sharedSymbols = "Sharp sickle, ripe harvest, winepress"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 14, sourceStartVerse = 1, sourceEndVerse = 5,
            targetBook = "Psalms", targetChapter = 2, targetStartVerse = 6, targetEndVerse = 12,
            connectionType = "Thematic", label = "Thematic", confidence = "Medium",
            explanation = "The Lamb standing on Mount Sion recalls the psalmist's anointed King established upon God's holy hill.",
            sourceNote = "Curated messianic psalm echo (Ps 2:6)",
            prophetName = "David", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "Mount Zion, King, faithful remnant"
        ),
        // Rev 16 - Bowls
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 16, sourceStartVerse = 1, sourceEndVerse = 16,
            targetBook = "Exodus", targetChapter = 7, targetStartVerse = 19, targetEndVerse = 24,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "Waters turning to blood, darkness over the throne, and frogs reflect the Exodus plagues magnified to universal scope.",
            sourceNote = "Curated Exodus typology parallel (Exod 7:20; 8:2; 10:21)",
            prophetName = "Moses", suggestedPortalType = "Cloud",
            sharedSymbols = "Waters turned to blood, darkness, warning"
        ),
        // Rev 17-18 - Babylon
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 18, sourceStartVerse = 1, sourceEndVerse = 24,
            targetBook = "Jeremiah", targetChapter = 51, targetStartVerse = 6, targetEndVerse = 13,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "'Come out of her, my people,' the golden cup, and the call against Babylon sitting on many waters directly adapt Jeremiah's oracle.",
            sourceNote = "Direct OT echo (Jer 51:6-7,13,63 / Rev 18:4,21)",
            prophetName = "Jeremiah", suggestedPortalType = "Open Scroll",
            sharedSymbols = "Fallen Babylon, many waters, millstone, lament"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 18, sourceStartVerse = 9, sourceEndVerse = 19,
            targetBook = "Ezekiel", targetChapter = 27, targetStartVerse = 26, targetEndVerse = 36,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "The merchants and shipmasters weeping from afar over lost splendor mirror Ezekiel's lamentation over Tyre.",
            sourceNote = "Curated prophetic lament parallel (Ezek 27:28-32)",
            prophetName = "Ezekiel", suggestedPortalType = "Glowing Symbol",
            sharedSymbols = "Sea merchants, fallen wealth, silent music"
        ),
        // Rev 19 - Return of the King
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 19, sourceStartVerse = 11, sourceEndVerse = 16,
            targetBook = "Isaiah", targetChapter = 63, targetStartVerse = 1, targetEndVerse = 4,
            connectionType = "Shared Imagery", label = "Shared Imagery", confidence = "High",
            explanation = "A vesture dipped in blood and mighty deliverance recall Isaiah's watchman seeing one traveling in the greatness of His strength.",
            sourceNote = "Curated OT imagery parallel (Isa 63:1-3 / Rev 19:13,15)",
            prophetName = "Isaiah", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "Dipped vesture, King of kings, righteous judgment"
        ),
        // Rev 20 - Final Judgment
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 20, sourceStartVerse = 11, sourceEndVerse = 15,
            targetBook = "Daniel", targetChapter = 7, targetStartVerse = 9, targetEndVerse = 10,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "The judgment was set, and the books were opened—John's Great White Throne echoes Daniel's heavenly courtroom directly.",
            sourceNote = "Curated textual parallel (Dan 7:10 / Rev 20:12)",
            prophetName = "Daniel", suggestedPortalType = "Open Scroll",
            sharedSymbols = "Throne, opened books, Book of Life"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 20, sourceStartVerse = 1, sourceEndVerse = 6,
            targetBook = "Ezekiel", targetChapter = 38, targetStartVerse = 1, targetEndVerse = 9,
            connectionType = "Debated", label = "Debated", confidence = "Exploratory",
            explanation = "The names Gog and Magog appear in both Ezekiel and Revelation 20:8; interpreters differ on historical versus symbolic readings.",
            sourceNote = "Labeled Debated — multiple Christian interpretive traditions exist.",
            prophetName = "Ezekiel", suggestedPortalType = "Open Scroll",
            sharedSymbols = "Gog and Magog, final gathering, divine deliverance"
        ),
        // Rev 21-22 - New Creation & New Jerusalem
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 21, sourceStartVerse = 1, sourceEndVerse = 5,
            targetBook = "Isaiah", targetChapter = 65, targetStartVerse = 17, targetEndVerse = 25,
            connectionType = "Direct Quotation", label = "Direct Quotation", confidence = "High",
            explanation = "'Behold, I create new heavens and a new earth... and the voice of weeping shall be no more heard in her.'",
            sourceNote = "Direct OT fulfillment parallel (Isa 65:17,19 / Rev 21:1,4)",
            prophetName = "Isaiah", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "New heaven, new earth, no more weeping, joy"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 22, sourceStartVerse = 1, sourceEndVerse = 5,
            targetBook = "Ezekiel", targetChapter = 47, targetStartVerse = 1, targetEndVerse = 12,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "A pure river flowing out from the sanctuary with trees on either bank bearing fruit every month and leaves for healing.",
            sourceNote = "Curated direct temple-river parallel (Ezek 47:1-12 / Rev 22:1-2)",
            prophetName = "Ezekiel", suggestedPortalType = "River",
            sharedSymbols = "River of life, healing leaves, monthly fruit, temple"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 21, sourceStartVerse = 10, sourceEndVerse = 21,
            targetBook = "Ezekiel", targetChapter = 48, targetStartVerse = 30, targetEndVerse = 35,
            connectionType = "Strong Textual", label = "Strong Textual", confidence = "High",
            explanation = "A foursquare city with twelve gates bearing the names of the twelve tribes of Israel and the promise: 'The LORD is there.'",
            sourceNote = "Curated architectural parallel (Ezek 48:30-35 / Rev 21:12-16)",
            prophetName = "Ezekiel", suggestedPortalType = "Doorway of Light",
            sharedSymbols = "Twelve gates, twelve tribes, foursquare city, God's presence"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 21, sourceStartVerse = 23, sourceEndVerse = 26,
            targetBook = "Isaiah", targetChapter = 60, targetStartVerse = 1, targetEndVerse = 20,
            connectionType = "Direct Quotation", label = "Direct Quotation", confidence = "High",
            explanation = "The sun shall be no more thy light by day; nations shall walk in the light of the Lord and gates shall not be shut.",
            sourceNote = "Curated direct parallel (Isa 60:3,11,19 / Rev 21:23-25)",
            prophetName = "Isaiah", suggestedPortalType = "Star Portal",
            sharedSymbols = "No need of sun, open gates, glory of nations"
        ),
        CrossReferenceEntity(
            sourceBook = "Revelation", sourceChapter = 22, sourceStartVerse = 1, sourceEndVerse = 5,
            targetBook = "Genesis", targetChapter = 2, targetStartVerse = 8, targetEndVerse = 10,
            connectionType = "Thematic", label = "Thematic", confidence = "High",
            explanation = "Scripture opens with a garden, a river, and the tree of life, and closes with a garden-city where the curse is removed and God walks with His people.",
            sourceNote = "Canonical bookend parallel (Gen 2:8-10; 3:17 / Rev 22:1-3)",
            prophetName = "Moses", suggestedPortalType = "River",
            sharedSymbols = "River, tree of life, curse removed, Eden restored"
        )
    )
}
