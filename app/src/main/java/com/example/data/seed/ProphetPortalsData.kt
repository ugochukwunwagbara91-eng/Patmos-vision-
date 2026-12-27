package com.example.data.seed

import androidx.annotation.DrawableRes
import com.example.R

enum class ProphecyConnectionType(val label: String) {
    PROPHECY("Prophecy"),
    ECHO("Echo"),
    PATTERN("Pattern")
}

enum class PortalCorner {
    TOP_LEFT,
    TOP_RIGHT
}

data class ProphetPortal(
    val id: String,
    val sceneNumber: Int, // 1..64 matching Revelation 64-scene order
    val prophetName: String,
    val monogram: String,
    @DrawableRes val portraitRes: Int?,
    val otBook: String,
    val otChapter: Int,
    val otStartVerse: Int,
    val otEndVerse: Int,
    val connectionType: ProphecyConnectionType,
    val connectionExplanation: String,
    val revelationFulfillment: String,
    val revelationRef: String,
    val corner: PortalCorner = PortalCorner.TOP_RIGHT
) {
    fun otReferenceLabel(): String =
        if (otStartVerse == otEndVerse) "$otBook $otChapter:$otStartVerse"
        else "$otBook $otChapter:$otStartVerse–$otEndVerse"

    fun badgeLabel(): String = "$prophetName • Tap Prophecy"
}

/**
 * Curated Old Testament Prophet Portals mapped to exact Revelation scenes (1..64).
 * Strictly preserves max 2–3 portals per scene with no forced connections where none exist.
 *
 * Coverage requested:
 *  - Daniel: Rev 1, 5, 13, 17–18, 20, 22
 *  - Ezekiel: Rev 4, 7, 10, 11, 18, 21–22
 *  - Isaiah: Rev 3, 6, 7, 14, 19, 21, 22
 *  - Jeremiah: Rev 16, 18
 *  - Zechariah: Rev 1, 5, 11, 19, 21–22
 *  - Joel: Rev 6, 9, 14
 *  - Amos: Rev 8–10
 *  - Micah: Rev 12, 21
 *  - Malachi / Elijah: Rev 11, 22
 *  - Moses: Rev 8–16, 15, 22
 *  - David / Psalms: Rev 2, 5, 19, 21
 *  - Genesis: Rev 12, 21–22
 *  - Exodus: Rev 7, 15, 21
 */
object ProphetPortalsData {

    private fun portraitFor(name: String): Int? = when {
        name.startsWith("Daniel") -> R.drawable.img_prophet_daniel
        name.startsWith("Ezekiel") -> R.drawable.img_prophet_ezekiel
        name.startsWith("Isaiah") -> R.drawable.img_prophet_isaiah
        name.startsWith("Jeremiah") -> R.drawable.img_prophet_jeremiah
        name.startsWith("Zechariah") -> R.drawable.img_prophet_zechariah
        name.startsWith("Moses") -> R.drawable.img_prophet_moses
        name.startsWith("David") -> R.drawable.img_prophet_david
        else -> null // Joel, Amos, Micah, Malachi/Elijah, Genesis, Exodus render antique gold monogram medallions
    }

    private fun monogramFor(name: String): String = when {
        name.startsWith("Malachi") -> "ME"
        name.startsWith("David") -> "DP"
        name.startsWith("Genesis") -> "GN"
        name.startsWith("Exodus") -> "EX"
        else -> name.take(2).uppercase()
    }

    private fun p(
        scene: Int,
        prophet: String,
        book: String,
        ch: Int,
        v1: Int,
        v2: Int,
        type: ProphecyConnectionType,
        connect: String,
        fulfillment: String,
        revRef: String,
        corner: PortalCorner
    ) = ProphetPortal(
        id = "s${scene}_${prophet.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${book.lowercase().replace(" ", "")}_${ch}_$v1",
        sceneNumber = scene,
        prophetName = prophet,
        monogram = monogramFor(prophet),
        portraitRes = portraitFor(prophet),
        otBook = book,
        otChapter = ch,
        otStartVerse = v1,
        otEndVerse = v2,
        connectionType = type,
        connectionExplanation = connect,
        revelationFulfillment = fulfillment,
        revelationRef = revRef,
        corner = corner
    )

    val allPortals: List<ProphetPortal> = listOf(
        // Rev 1 (Scene 2: 1:4–8) — Daniel + Zechariah
        p(2, "Daniel", "Daniel", 7, 13, 14, ProphecyConnectionType.PROPHECY,
            "Daniel sees one like the Son of man coming with the clouds of heaven to receive everlasting dominion.",
            "John greets the churches with this exact promise: Jesus Christ cometh with clouds.", "Rev 1:4–8", PortalCorner.TOP_RIGHT),
        p(2, "Zechariah", "Zechariah", 12, 10, 10, ProphecyConnectionType.PROPHECY,
            "Zechariah foretells the day they shall look upon Him whom they have pierced.",
            "Revelation 1:7 unites Daniel 7:13 and Zechariah 12:10: every eye shall see Him, and they also which pierced Him.", "Rev 1:4–8", PortalCorner.TOP_LEFT),

        // Rev 1 (Scene 4: 1:12–16) — Daniel + Zechariah
        p(4, "Daniel", "Daniel", 7, 9, 10, ProphecyConnectionType.ECHO,
            "Daniel's Ancient of Days appears with garments white as snow and hair like pure wool upon a fiery throne.",
            "John beholds the risen Son of man sharing this very glory: head and hair white like wool, eyes as a flame of fire.", "Rev 1:12–16", PortalCorner.TOP_RIGHT),
        p(4, "Zechariah", "Zechariah", 4, 2, 6, ProphecyConnectionType.ECHO,
            "Zechariah sees a candlestick all of gold with seven lamps sustained not by might, but by the Spirit of the LORD.",
            "Christ walks amid seven golden candlesticks, sustaining His churches by His living presence.", "Rev 1:12–16", PortalCorner.TOP_LEFT),

        // Rev 2 (Scene 9: 2:18–29) — David/Psalms
        p(9, "David/Psalms", "Psalms", 2, 8, 9, ProphecyConnectionType.PROPHECY,
            "Psalm 2 promises the anointed King rule over the nations with a rod of iron.",
            "In Revelation 2:26–27, Christ shares His Messianic authority with the faithful overcomers of Thyatira.", "Rev 2:18–29", PortalCorner.TOP_RIGHT),

        // Rev 3 (Scene 11: 3:7–13) — Isaiah
        p(11, "Isaiah", "Isaiah", 22, 22, 22, ProphecyConnectionType.PROPHECY,
            "Isaiah places the key of the house of David upon the faithful steward: he opens and none shuts; shuts and none opens.",
            "Christ speaks these exact words to Philadelphia, setting before them an open door no power can close.", "Rev 3:7–13", PortalCorner.TOP_RIGHT),

        // Rev 4 (Scene 13: 4:1–6) — Ezekiel
        p(13, "Ezekiel", "Ezekiel", 1, 26, 28, ProphecyConnectionType.ECHO,
            "By the river Chebar, Ezekiel beholds a sapphire throne encircled by the brightness of a rainbow in the cloud.",
            "Through the open door in heaven, John sees the throne ringed with an emerald rainbow above the sea of glass.", "Rev 4:1–6", PortalCorner.TOP_RIGHT),

        // Rev 4 (Scene 14: 4:7–11) — Ezekiel
        p(14, "Ezekiel", "Ezekiel", 1, 5, 10, ProphecyConnectionType.ECHO,
            "Ezekiel describes four living creatures bearing the likeness of a man, lion, ox, and eagle surrounding the glory.",
            "John hears these four living creatures around the throne crying unceasingly: Holy, holy, holy.", "Rev 4:7–11", PortalCorner.TOP_RIGHT),

        // Rev 5 (Scene 15: 5:1–5) — Daniel
        p(15, "Daniel", "Daniel", 7, 13, 14, ProphecyConnectionType.PROPHECY,
            "One like the Son of man approaches the Ancient of Days to receive sovereign rule and everlasting glory.",
            "In Revelation 5, the Lion of Judah approaches the throne to take the seven-sealed scroll of history.", "Rev 5:1–5", PortalCorner.TOP_RIGHT),

        // Rev 5 (Scene 16: 5:6–14) — Zechariah + David/Psalms
        p(16, "Zechariah", "Zechariah", 4, 10, 10, ProphecyConnectionType.ECHO,
            "Zechariah declares the seven lamps are the eyes of the LORD, which run to and fro through the whole earth.",
            "The slain Lamb bears seven horns and seven eyes, the seven Spirits of God sent forth into all the earth.", "Rev 5:6–14", PortalCorner.TOP_RIGHT),
        p(16, "David/Psalms", "Psalms", 98, 1, 1, ProphecyConnectionType.ECHO,
            "The psalmist summons creation to sing unto the LORD a new song for His marvellous victory.",
            "The elders and angels sing a new song celebrating redemption through the blood of the Lamb.", "Rev 5:6–14", PortalCorner.TOP_LEFT),

        // Rev 6 (Scene 22: 6:12–17) — Joel + Isaiah
        p(22, "Joel", "Joel", 2, 30, 31, ProphecyConnectionType.PROPHECY,
            "Joel foretells the sun turned into darkness and the moon into blood before the great day of the LORD.",
            "At the opening of the sixth seal, the sun becomes black and the moon becomes as blood.", "Rev 6:12–17", PortalCorner.TOP_RIGHT),
        p(22, "Isaiah", "Isaiah", 34, 4, 4, ProphecyConnectionType.ECHO,
            "Isaiah pictures the heavens rolled together as a scroll and their host falling like figs from a tree.",
            "Revelation 6:13–14 echoes Isaiah's exact imagery as the sky departs like a rolled scroll.", "Rev 6:12–17", PortalCorner.TOP_LEFT),

        // Rev 7 (Scene 23: 7:1–8) — Ezekiel + Exodus
        p(23, "Ezekiel", "Ezekiel", 9, 4, 4, ProphecyConnectionType.PATTERN,
            "In Ezekiel, a protective mark is placed upon the foreheads of those who sigh and grieve for injustice.",
            "Before winds of trial blow, God's angel seals the faithful upon their foreheads.", "Rev 7:1–8", PortalCorner.TOP_RIGHT),
        p(23, "Exodus", "Exodus", 12, 23, 23, ProphecyConnectionType.PATTERN,
            "On Passover night, the covenant mark upon the doorpost shielded Israel when judgment passed over.",
            "Revelation repeats this preservation pattern: those sealed by the living God are kept safe.", "Rev 7:1–8", PortalCorner.TOP_LEFT),

        // Rev 7 (Scene 24: 7:9–17) — Isaiah
        p(24, "Isaiah", "Isaiah", 49, 10, 10, ProphecyConnectionType.PROPHECY,
            "Isaiah promises the redeemed shall neither hunger nor thirst, led gently beside springs of water.",
            "The Lamb shepherds the white-robed multitude to living fountains of waters and wipes away every tear.", "Rev 7:9–17", PortalCorner.TOP_RIGHT),

        // Rev 8 (Scene 26: 8:6–7) — Moses
        p(26, "Moses", "Exodus", 9, 23, 25, ProphecyConnectionType.PATTERN,
            "Through Moses, warning hail mingled with fire fell upon Egypt to summon release for God's captives.",
            "The first trumpet sounds with hail and fire, echoing Exodus as a partial warning inviting repentance.", "Rev 8:6–7", PortalCorner.TOP_RIGHT),

        // Rev 8 (Scene 29: 8:12–13) — Amos
        p(29, "Amos", "Amos", 8, 9, 9, ProphecyConnectionType.ECHO,
            "Amos announces the sun going down at noon and darkening the earth in solemn reckoning.",
            "At the fourth trumpet, a third part of sun, moon, and stars is darkened—echoing Amos' alarm.", "Rev 8:12–13", PortalCorner.TOP_RIGHT),

        // Rev 9 (Scene 30: 9:1–12) — Joel + Moses
        p(30, "Joel", "Joel", 2, 2, 5, ProphecyConnectionType.ECHO,
            "Joel depicts a day of darkness and smoke accompanying a vast advancing swarm.",
            "The fifth trumpet releases furnace-like smoke and symbolic locusts strictly bounded by divine command.", "Rev 9:1–12", PortalCorner.TOP_RIGHT),
        p(30, "Moses", "Exodus", 10, 12, 15, ProphecyConnectionType.PATTERN,
            "The eighth plague through Moses brought locusts that darkened the land of Egypt under God's word.",
            "Revelation recasts this Exodus pattern—now restrained from harming those wearing God's seal.", "Rev 9:1–12", PortalCorner.TOP_LEFT),

        // Rev 10 (Scene 32: 10:1–7) — Amos
        p(32, "Amos", "Amos", 3, 7, 7, ProphecyConnectionType.PATTERN,
            "Surely the Lord GOD will do nothing, but he revealeth his secret unto his servants the prophets.",
            "The mighty angel swears the mystery of God shall be finished, as He hath declared to His servants the prophets.", "Rev 10:1–7", PortalCorner.TOP_RIGHT),

        // Rev 10 (Scene 33: 10:8–11) — Ezekiel
        p(33, "Ezekiel", "Ezekiel", 3, 1, 3, ProphecyConnectionType.ECHO,
            "Ezekiel is commanded to eat the scroll of God's word, tasting honey-sweetness inside his mouth.",
            "John eats the little open book—sweet as honey to read, yet bitter in carrying solemn witness.", "Rev 10:8–11", PortalCorner.TOP_RIGHT),

        // Rev 11 (Scene 34: 11:1–6) — Zechariah + Ezekiel + Malachi/Elijah
        p(34, "Zechariah", "Zechariah", 4, 11, 14, ProphecyConnectionType.PROPHECY,
            "Zechariah identifies two olive trees beside the lampstand as the two anointed ones standing by the Lord of the whole earth.",
            "John beholds the two faithful witnesses directly named as the two olive trees and two candlesticks.", "Rev 11:1–6", PortalCorner.TOP_RIGHT),
        p(34, "Ezekiel", "Ezekiel", 40, 3, 5, ProphecyConnectionType.PATTERN,
            "An angelic figure holds a measuring reed to mark the true boundary of God's restored sanctuary.",
            "John is handed a reed like unto a rod to measure the temple, altar, and worshippers.", "Rev 11:1–6", PortalCorner.TOP_LEFT),
        p(34, "Malachi/Elijah", "Malachi", 4, 5, 6, ProphecyConnectionType.PROPHECY,
            "Malachi promises the prophetic spirit of Elijah before the great day, calling hearts to return.",
            "The two witnesses echo Elijah's authority to shut heaven during their appointed days of testimony.", "Rev 11:1–6", PortalCorner.TOP_RIGHT),

        // Rev 11 (Scene 35: 11:7–14) — Ezekiel + Malachi/Elijah
        p(35, "Ezekiel", "Ezekiel", 37, 9, 10, ProphecyConnectionType.ECHO,
            "Breath enters the fallen host in Ezekiel's valley, and they stand upon their feet alive.",
            "After three days and a half, the Spirit of life from God enters the witnesses and they stand upon their feet.", "Rev 11:7–14", PortalCorner.TOP_RIGHT),
        p(35, "Malachi/Elijah", "2 Kings", 2, 11, 11, ProphecyConnectionType.PATTERN,
            "Elijah's earthly ministry ends as he is caught up into heaven in radiant glory.",
            "The faithful witnesses hear 'Come up hither' and ascend into heaven in a cloud.", "Rev 11:7–14", PortalCorner.TOP_LEFT),

        // Rev 12 (Scene 37: 12:1–6) — Genesis + Micah
        p(37, "Genesis", "Genesis", 37, 9, 9, ProphecyConnectionType.PATTERN,
            "In Joseph's dream, the sun, moon, and eleven stars bowed in a portrait of the covenant household of Israel.",
            "The woman appears clothed with the sun, moon underfoot, and a crown of twelve stars.", "Rev 12:1–6", PortalCorner.TOP_RIGHT),
        p(37, "Micah", "Micah", 5, 2, 3, ProphecyConnectionType.PROPHECY,
            "Micah foretells her which travaileth bringing forth the Ruler out of Bethlehem in Israel.",
            "Revelation 12 pictures the covenant woman giving birth to the Child destined to rule all nations.", "Rev 12:1–6", PortalCorner.TOP_LEFT),

        // Rev 12 (Scene 38: 12:7–12) — Genesis
        p(38, "Genesis", "Genesis", 3, 15, 15, ProphecyConnectionType.PROPHECY,
            "God's very first promise foretells enmity between the serpent and the woman's Seed, ending in victory.",
            "Revelation 12:9 explicitly names the dragon 'that old serpent,' now cast down by the blood of the Lamb.", "Rev 12:7–12", PortalCorner.TOP_RIGHT),

        // Rev 13 (Scene 40: 13:1–10) — Daniel
        p(40, "Daniel", "Daniel", 7, 3, 7, ProphecyConnectionType.PROPHECY,
            "Four great beasts—lion, bear, leopard, and ten-horned empire—emerge from the winds over the great sea.",
            "Revelation 13 merges Daniel's traits into one sea beast opposing God's saints for an appointed season.", "Rev 13:1–10", PortalCorner.TOP_RIGHT),

        // Rev 13 (Scene 41: 13:11–18) — Daniel
        p(41, "Daniel", "Daniel", 3, 1, 6, ProphecyConnectionType.PATTERN,
            "King Nebuchadnezzar raised an imposing image on Dura's plain, compelling worship under threat.",
            "The earth beast echoes Dura's test, raising an image demanding false allegiance from all.", "Rev 13:11–18", PortalCorner.TOP_RIGHT),

        // Rev 14 (Scene 43: 14:6–13) — Isaiah
        p(43, "Isaiah", "Isaiah", 21, 9, 9, ProphecyConnectionType.ECHO,
            "Isaiah's watchman cries across the desert: Babylon is fallen, is fallen!",
            "The second angel flying through midheaven proclaims the exact verdict: Babylon is fallen, is fallen.", "Rev 14:6–13", PortalCorner.TOP_RIGHT),

        // Rev 14 (Scene 44: 14:14–20) — Joel
        p(44, "Joel", "Joel", 3, 13, 13, ProphecyConnectionType.PROPHECY,
            "Joel sounds the harvest summons: Put ye in the sickle, for the harvest is ripe.",
            "Thrust in thy sickle, and reap—the harvest of the earth is fulfilled at the appointed hour.", "Rev 14:14–20", PortalCorner.TOP_RIGHT),

        // Rev 15 (Scene 45: 15:1–8) — Moses + Exodus
        p(45, "Moses", "Deuteronomy", 32, 3, 4, ProphecyConnectionType.ECHO,
            "Moses sings of God's greatness: a God of truth and without iniquity, just and right is He.",
            "Overcomers by the crystal sea sing the Song of Moses and of the Lamb: just and true are Thy ways.", "Rev 15:1–8", PortalCorner.TOP_RIGHT),
        p(45, "Exodus", "Exodus", 15, 1, 2, ProphecyConnectionType.ECHO,
            "Safe on the far shore of the Red Sea, redeemed Israel sang their song of deliverance.",
            "Standing beside the glassy sea mingled with fire, the rescued sing redemption's unbroken anthem.", "Rev 15:1–8", PortalCorner.TOP_LEFT),

        // Rev 16 (Scene 46: 16:1–9) — Moses
        p(46, "Moses", "Exodus", 7, 20, 21, ProphecyConnectionType.PATTERN,
            "In Egypt, Moses' rod turned the waters into crimson warning as Pharaoh refused to yield.",
            "The golden bowls echo Exodus' solemn reckoning—now universal rather than partial.", "Rev 16:1–9", PortalCorner.TOP_RIGHT),

        // Rev 16 (Scene 48: 16:17–21) — Jeremiah
        p(48, "Jeremiah", "Jeremiah", 25, 15, 17, ProphecyConnectionType.PATTERN,
            "Jeremiah receives the cup of righteous judgment poured out among proud resisting nations.",
            "With the seventh bowl, the final decree sounds: 'It is done,' answering the nations' proud cup.", "Rev 16:17–21", PortalCorner.TOP_RIGHT),

        // Rev 17 (Scene 50: 17:7–18) — Daniel
        p(50, "Daniel", "Daniel", 7, 19, 22, ProphecyConnectionType.PROPHECY,
            "Daniel interprets the ten horns and promises the Ancient of Days vindicates the saints.",
            "Ten powers unite briefly, yet the Lamb—Lord of lords and King of kings—overcomes them.", "Rev 17:7–18", PortalCorner.TOP_RIGHT),

        // Rev 18 (Scene 51: 18:1–8) — Jeremiah + Daniel
        p(51, "Jeremiah", "Jeremiah", 51, 45, 45, ProphecyConnectionType.ECHO,
            "My people, go ye out of the midst of her, and deliver ye every man his soul.",
            "A voice from heaven echoes Jeremiah verbatim: Come out of her, my people!", "Rev 18:1–8", PortalCorner.TOP_RIGHT),
        p(51, "Daniel", "Daniel", 4, 30, 32, ProphecyConnectionType.PATTERN,
            "Proud Babylon boasted 'Is not this great Babylon?'—and was humbled instantly by heaven's word.",
            "Revelation 18 portrays Babylon's self-boasting overthrown in a single hour.", "Rev 18:1–8", PortalCorner.TOP_LEFT),

        // Rev 18 (Scene 52: 18:9–24) — Ezekiel + Jeremiah
        p(52, "Ezekiel", "Ezekiel", 27, 29, 34, ProphecyConnectionType.ECHO,
            "Mariners and merchants wept from their ships over Tyre's fallen sea commerce and luxury.",
            "Kings and shipmasters stand afar weeping over the fading harbor smoke of fallen Babylon.", "Rev 18:9–24", PortalCorner.TOP_RIGHT),
        p(52, "Jeremiah", "Jeremiah", 51, 63, 64, ProphecyConnectionType.PATTERN,
            "Jeremiah tied a stone to the scroll and sank it in the Euphrates: thus shall Babylon sink.",
            "A mighty angel casts a stone like a great millstone into the sea, sealing Babylon's fall forever.", "Rev 18:9–24", PortalCorner.TOP_LEFT),

        // Rev 19 (Scene 53: 19:1–5) — David/Psalms
        p(53, "David/Psalms", "Psalms", 150, 1, 6, ProphecyConnectionType.ECHO,
            "The final psalm erupts in repeated Hallelujah praise filling heaven's sanctuary.",
            "Revelation 19 echoes this resounding anthem: Alleluia; salvation, glory, and power unto God!", "Rev 19:1–5", PortalCorner.TOP_RIGHT),

        // Rev 19 (Scene 55: 19:11–16) — Isaiah + Zechariah
        p(55, "Isaiah", "Isaiah", 63, 1, 3, ProphecyConnectionType.ECHO,
            "Isaiah sees the mighty Redeemer arriving in apparel stained crimson from righteous judgment.",
            "The King called Faithful and True rides in a vesture dipped in blood, King of kings and Lord of lords.", "Rev 19:11–16", PortalCorner.TOP_RIGHT),
        p(55, "Zechariah", "Zechariah", 14, 4, 9, ProphecyConnectionType.PROPHECY,
            "And the LORD shall be king over all the earth: in that day shall there be one LORD.",
            "Heavens part as the true King arrives wearing many crowns to reign in peace.", "Rev 19:11–16", PortalCorner.TOP_LEFT),

        // Rev 20 (Scene 58: 20:4–6) — Daniel
        p(58, "Daniel", "Daniel", 7, 22, 22, ProphecyConnectionType.PROPHECY,
            "Judgment was given to the saints of the most High; and the time came that they possessed the kingdom.",
            "John sees thrones set, and judgment given unto the faithful saints who reign with Christ.", "Rev 20:4–6", PortalCorner.TOP_RIGHT),

        // Rev 20 (Scene 60: 20:11–15) — Daniel
        p(60, "Daniel", "Daniel", 7, 9, 10, ProphecyConnectionType.ECHO,
            "Daniel writes: the judgment was set, and the books were opened before the fiery throne.",
            "Before the Great White Throne, the books are opened—and another book, the Book of Life.", "Rev 20:11–15", PortalCorner.TOP_RIGHT),

        // Rev 21 (Scene 61: 21:1–8) — Isaiah + Genesis + David/Psalms
        p(61, "Isaiah", "Isaiah", 65, 17, 19, ProphecyConnectionType.PROPHECY,
            "Behold, I create new heavens and a new earth... and the voice of weeping shall be no more heard.",
            "John beholds the new heaven and earth as God vows to wipe away all tears from every eye.", "Rev 21:1–8", PortalCorner.TOP_RIGHT),
        p(61, "Genesis", "Genesis", 1, 1, 2, ProphecyConnectionType.PATTERN,
            "In the beginning God created heaven and earth out of the deep waters.",
            "The final chapter fulfills the first: a renewed heaven and earth, with no more restless sea.", "Rev 21:1–8", PortalCorner.TOP_LEFT),
        p(61, "David/Psalms", "Psalms", 46, 4, 4, ProphecyConnectionType.ECHO,
            "There is a river, the streams whereof shall make glad the city of God, the holy place.",
            "The holy city descends bringing living water freely to all who thirst.", "Rev 21:1–8", PortalCorner.TOP_RIGHT),

        // Rev 21 (Scene 62: 21:9–21) — Ezekiel + Exodus
        p(62, "Ezekiel", "Ezekiel", 48, 30, 35, ProphecyConnectionType.PROPHECY,
            "Ezekiel names twelve tribal gates around the holy city: The LORD is there.",
            "Twelve pearl gates bear the names of the twelve tribes of Israel upon gemstone foundations.", "Rev 21:9–21", PortalCorner.TOP_RIGHT),
        p(62, "Exodus", "Exodus", 28, 17, 21, ProphecyConnectionType.PATTERN,
            "Twelve precious stones adorned the high priest's breastplate, carrying Israel's tribes before God.",
            "Those covenant gems now anchor the eternal foundations of the New Jerusalem.", "Rev 21:9–21", PortalCorner.TOP_LEFT),

        // Rev 21 (Scene 63: 21:22–27) — Zechariah + Micah + Isaiah
        p(63, "Zechariah", "Zechariah", 14, 7, 7, ProphecyConnectionType.PROPHECY,
            "One day known to the LORD—neither day nor night, for at evening time it shall be light.",
            "No sun or moon is needed, and there shall be no night in the New Jerusalem.", "Rev 21:22–27", PortalCorner.TOP_RIGHT),
        p(63, "Micah", "Micah", 4, 1, 2, ProphecyConnectionType.PROPHECY,
            "Many nations stream upward in peace to the mountain of the house of the LORD.",
            "The nations walk in the light of the city, and kings bring their glory through ever-open gates.", "Rev 21:22–27", PortalCorner.TOP_LEFT),
        p(63, "Isaiah", "Isaiah", 60, 19, 20, ProphecyConnectionType.PROPHECY,
            "The LORD shall be unto thee an everlasting light, and thy God thy glory.",
            "The Lamb Himself is the light of the city, whose gates never shut.", "Rev 21:22–27", PortalCorner.TOP_RIGHT),

        // Rev 22 (Scene 64: 22:1–21) — Ezekiel + Genesis + Daniel (3 max per scene; Rev 22 connects to whole Bible)
        p(64, "Ezekiel", "Ezekiel", 47, 1, 12, ProphecyConnectionType.PROPHECY,
            "Waters issue from the sanctuary threshold, nourishing trees bearing monthly fruit and healing leaves.",
            "A crystal river of water of life flows from the throne past the Tree of Life for the healing of the nations.", "Rev 22:1–21", PortalCorner.TOP_RIGHT),
        p(64, "Genesis", "Genesis", 2, 9, 10, ProphecyConnectionType.PATTERN,
            "In Eden stood the tree of life and a dividing river watering the garden of God's fellowship.",
            "Eden is fully restored—no more curse, and the faithful behold His face forever.", "Rev 22:1–21", PortalCorner.TOP_LEFT),
        p(64, "Daniel", "Daniel", 12, 2, 4, ProphecyConnectionType.ECHO,
            "Daniel was told to seal the words until the time of the end, promising resurrection to everlasting life.",
            "In Revelation 22:10, the angel commands John: Seal not the sayings of the prophecy—the time is at hand!", "Rev 22:1–21", PortalCorner.TOP_RIGHT)
    )

    private val byScene: Map<Int, List<ProphetPortal>> = allPortals.groupBy { it.sceneNumber }

    fun portalsForSceneNumber(sceneNumber: Int): List<ProphetPortal> =
        byScene[sceneNumber].orEmpty().take(3)

    fun scenesWithPortals(): List<Int> = byScene.keys.sorted()
}
