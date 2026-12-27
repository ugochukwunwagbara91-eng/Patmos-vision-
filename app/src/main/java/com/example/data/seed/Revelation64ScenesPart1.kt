package com.example.data.seed

/**
 * Scenes 1 to 32 of the complete 64-scene Patmos Vision pilgrimage (Revelation 1:1–10:7).
 */
internal fun revelationScenesPart1(): List<SeedSceneDef> = listOf(
    SeedSceneDef(
        key = 1,
        scene = revScene(
            1, "scene_01_rev1_1-3_prologue.webp", 1, "Prologue", 1, 1, 3,
            "The Revelation Unveiled",
            "God gives the revelation to Jesus Christ, signified by His angel to John, pronouncing blessing on those who read, hear, and keep its words.",
            "Every pilgrimage begins with a gift of light. Heaven stoops low through Christ and His messenger to bless the listening heart.",
            "Sacred anticipation and golden dawn", "Heavenly archway over ancient stone terrace",
            "John, Messenger Angel", "Scroll, Angel, Light Chain, Stars",
            "patmos", "light_rays,incense_particles,stars_twinkle",
            "An angel in glowing rays delivers a sealed scroll toward John under a starry midnight sky."
        ),
        hotspots = listOf(
            hs("Scroll of Testimony", "scroll", 0.50f, 0.44f, "Revelation literally means 'unveiling.' The chain flows from God to Christ, through His angel, to John, and onward to every faithful reader.", "Commentary"),
            hs("Heavenly Light Chain", "star", 0.50f, 0.22f, "Verse 3 pronounces the first of seven beatitudes in Revelation: blessed is he that readeth, and they that hear and keep those things written therein.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 2,
        scene = revScene(
            2, "scene_02_rev1_4-8_greeting.webp", 1, "Greeting", 1, 4, 8,
            "Grace from the Eternal Throne",
            "Peace is declared from the Eternal One, the seven Spirits before the throne, and Jesus Christ—coming with clouds as the Alpha and Omega.",
            "Before a single vision unfolds, grace and peace anchor the soul to the One who is, who was, and who is to come.",
            "Majestic greeting and cosmic calm", "Elevated cloud terrace before radiant throne light",
            "Seven Spirits, Returning King (symbolic)", "Throne, Seven Flames, Clouds, Light Rays",
            "throne", "light_rays,stars_twinkle,doorway_glow",
            "Seven luminous flames glow before radiant throne clouds descending toward ancient kingdoms."
        ),
        hotspots = listOf(
            hs("Seven Spirits Before the Throne", "lamp", 0.50f, 0.36f, "Seven signifies fullness and perfection, symbolizing the Spirit of God in complete sovereign presence before the throne (cf. Isaiah 11:2).", "Commentary"),
            hs("Coming with Clouds", "star", 0.50f, 0.18f, "Directly echoes Daniel 7:13 and Zechariah 12:10—the promised return visible to every eye.", "Commentary", "DETOUR")
        ),
        detours = listOf(
            detourDef(
                "Daniel Sees One Coming with Clouds", "Daniel", "Night skies over Babylon",
                "Daniel", 7, 13, 7, 14, "violet_dawn", "THRONE",
                "One like the Son of man comes with the clouds of heaven to receive an everlasting dominion.",
                "Clouds of heaven, Dominion, Throne",
                "Step back to Daniel's night vision to recognize the exact phrasing John greets the churches with.",
                "Direct Quotation: Revelation 1:7 unites Daniel 7:13 and Zechariah 12:10.",
                "Direct Quotation", "Cloud", "Radiant throne light breaking through twilight clouds."
            )
        )
    ),
    SeedSceneDef(
        key = 3,
        scene = revScene(
            3, "scene_03_rev1_9-11_patmos_voice.webp", 1, "Patmos", 1, 9, 11,
            "Exile on the Isle of Patmos",
            "On the Lord's Day, exiled on rocky Patmos beside the quiet Aegean, John hears a mighty voice like a trumpet commissioning him to write to seven churches.",
            "Behind lies the sea of exile; behind your shoulder awakens a trumpet voice. Here begins the long road toward the New Jerusalem.",
            "Quiet solitude turning to awe", "Rocky cliff cave overlooking the Aegean Sea, Patmos",
            "John the Apostle", "Cave Lantern, Aegean Sea, Scroll, Trumpet Voice",
            "patmos", "sea_shimmer,lamp_flicker,stars_twinkle",
            "John stands beside a moonlit Patmos cave overlooking shimmering Aegean waters as golden light breaks behind him."
        ),
        hotspots = listOf(
            hs("Cave Lantern", "lamp", 0.28f, 0.46f, "Patmos was a Roman penal island in the Aegean. John testifies he was there 'for the word of God, and for the testimony of Jesus Christ.'", "Commentary"),
            hs("Voice as a Trumpet", "star", 0.68f, 0.26f, "In Scripture, the trumpet summons sacred assembly (Exodus 19:16). It turns John's attention from isolation to heavenly commission.", "Commentary"),
            hs("Scroll for Seven Churches", "scroll", 0.50f, 0.58f, "The seven churches—Ephesus, Smyrna, Pergamos, Thyatira, Sardis, Philadelphia, and Laodicea—lie along a circular postal road in Asia Minor.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 4,
        scene = revScene(
            4, "scene_04_rev1_12-16_son_of_man.webp", 1, "Son of Man", 1, 12, 16,
            "Among the Seven Lampstands",
            "Turning to see the voice, John beholds one like unto the Son of man walking amid seven golden candlesticks, holding seven stars in His right hand.",
            "The exile's night erupts in burnished brass and seven living flames. Every detail whispers holiness, discernment, and unfailing presence.",
            "Reverent glory and dazzling light", "Sanctuary of seven golden lampstands",
            "John, One like unto the Son of Man", "Seven Lampstands, Seven Stars, White Hair, Bronze Feet",
            "lampstands", "lamp_flicker,light_rays,incense_particles",
            "A radiant figure stands among seven burning golden lampstands beneath seven glowing stars."
        ),
        hotspots = listOf(
            hs("Seven Golden Lampstands", "lamp", 0.26f, 0.52f, "Each candlestick holds oil and flame, symbolizing a local church kept burning in the world by Christ walking in their midst.", "Scripture"),
            hs("Seven Stars in Right Hand", "star", 0.72f, 0.30f, "Held securely in the right hand—a vivid sign of Christ's sovereign protection over the messengers of the churches.", "Commentary", "DETOUR"),
            hs("Hair White as Snow", "star", 0.50f, 0.20f, "Echoes the Ancient of Days in Daniel 7:9, emphasizing eternal wisdom and spotless purity.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Zechariah's Golden Lampstand", "Zechariah", "Night vision of a lampstand fed by two olive trees",
                "Zechariah", 4, 1, 4, 14, "lampstands", "PROCEDURAL",
                "Seven lamps shine by the Spirit of the Lord, sustained continually by living oil.",
                "Seven lamps, olive trees, Spirit",
                "Long before Patmos, Zechariah saw seven golden lights powered not by human might, but by God's Spirit.",
                "Shared Symbol: The seven-branched lampstand connects Zechariah 4 and Revelation 1:12–20.",
                "Shared Symbol", "Lampstand", "Golden seven-branched lampstand glowing between twin olive trees."
            )
        )
    ),
    SeedSceneDef(
        key = 5,
        scene = revScene(
            5, "scene_05_rev1_17-20_fear_not.webp", 1, "Fear Not", 1, 17, 20,
            "Fear Not: Keys of Death & Hell",
            "Overwhelmed, John falls at Christ's feet. A gentle right hand restores him: 'Fear not; I am the first and the last,' holding the keys of hell and of death.",
            "Majesty does not crush the faithful. The glorious hand holding seven stars is the same hand laid tenderly upon a trembling apostle.",
            "Tender comfort after awe", "Glowing floor of the lampstand sanctuary",
            "John, The Risen Christ", "Keys of Death, Comforting Hand, Seven Stars, Lampstands",
            "lampstands", "lamp_flicker,light_rays,doorway_glow",
            "John kneels before radiant golden warmth as a comforting hand extends above gleaming bronze keys."
        ),
        hotspots = listOf(
            hs("Keys of Hell and Death", "portal", 0.68f, 0.44f, "Keys signify full authority. Having passed through death and risen alive forevermore, Christ alone unlocks the grave.", "Commentary"),
            hs("Mystery Revealed", "scroll", 0.30f, 0.32f, "Verse 20 interprets its own vision directly: the seven stars are the angels of the seven churches, and the seven candlesticks are the seven churches.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 6,
        scene = revScene(
            6, "scene_06_rev2_1-7_ephesus.webp", 2, "Ephesus", 2, 1, 7,
            "Ephesus: Return to First Love",
            "Commended for labor, patience, and discernment, Ephesus is gently warned not to forsake her first love—and promised the tree of life in the paradise of God.",
            "Orthodoxy can shine brightly yet lose its warmth. The call to Ephesus is tender: remember, repent, and kindle again the first fire.",
            "Warm reflection and earnest grace", "Ancient colonnaded harbor city under dusk lamp",
            "Messenger of Ephesus", "Single Lampstand, Harbor Temple, Tree of Life",
            "patmos", "lamp_flicker,light_rays,sea_shimmer",
            "An illuminated lampstand shines before ancient Ephesian columns and a glowing distant tree of life."
        ),
        hotspots = listOf(
            hs("First Love Lamp", "lamp", 0.34f, 0.48f, "Ephesus excelled in testing false teachers and enduring hardship, yet Christ longs for affectionate devotion at the heart of service.", "Commentary"),
            hs("Tree of Life in Paradise", "tree", 0.68f, 0.34f, "First seen in Genesis 2:9, the tree of life becomes the overcomer's promised home—fully unveiled at Revelation 22:2.", "Commentary", "DETOUR")
        ),
        detours = listOf(
            detourDef(
                "The Garden & Tree of Life", "Moses (Genesis)", "Eastward in Eden beside dividing rivers",
                "Genesis", 2, 8, 2, 10, "new_creation", "NEW_JERUSALEM",
                "God planted the tree of life in the midst of Eden, watered by a flowing river.",
                "Garden, River, Tree of Life",
                "What was lost in the garden is promised anew to the faithful in Ephesus.",
                "Shared Symbol: The tree of life connects Genesis 2:9, Revelation 2:7, and Revelation 22:2.",
                "Shared Symbol", "River", "Luminous garden river lined with flourishing trees beneath golden dawn."
            )
        )
    ),
    SeedSceneDef(
        key = 7,
        scene = revScene(
            7, "scene_07_rev2_8-11_smyrna.webp", 2, "Smyrna", 2, 8, 11,
            "Smyrna: The Crown of Life",
            "To an impoverished, persecuted church facing prison and testing, the First and the Last brings pure encouragement: be faithful unto death, and receive a crown of life.",
            "Nothing of condemnation is spoken to Smyrna—only the quiet honor of endurance and a crown that outshines every Roman laurel.",
            "Quiet courage under midnight sky", "Candlelit stone archway overlooking coastal night",
            "Faithful saints of Smyrna", "Crown of Life, Oil Lamp, Prison Bars",
            "lampstands", "lamp_flicker,stars_twinkle,doorway_glow",
            "A radiant golden crown hovers gently above an ancient shadowed archway illuminated by warm candlelight."
        ),
        hotspots = listOf(
            hs("Crown of Life", "star", 0.50f, 0.28f, "The Greek word 'stephanos' denotes a victor's wreath given to athletes and faithful finishers—contrasting earthly poverty with heavenly richness.", "Commentary"),
            hs("Untouched by Second Death", "lamp", 0.30f, 0.54f, "The second death refers to final separation from God (Rev 20:14); Christ promises Smyrna enduring life beyond temporary suffering.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 8,
        scene = revScene(
            8, "scene_08_rev2_12-17_pergamum.webp", 2, "Pergamum", 2, 12, 17,
            "Pergamum: White Stone & New Name",
            "Dwelling where Satan's seat stands, Pergamum is called to reject compromise and promised hidden manna, a white stone, and a new name known only to the receiver.",
            "In a city crowned with marble idols, Christ offers quieter gifts: nourishing bread from heaven and an intimate identity carved in pure white stone.",
            "Resolute purity against dusk shadows", "High acropolis sanctuary beneath twilight clouds",
            "Antipas & faithful witnesses", "Acropolis, Sharp Sword, Hidden Manna, White Stone",
            "violet_dawn", "light_rays,stars_twinkle,smoke_drift",
            "Steep ancient Pergamum terraces glow beneath twilight clouds as a gleaming white stone catches celestial rays."
        ),
        hotspots = listOf(
            hs("White Stone & New Name", "star", 0.64f, 0.42f, "In antiquity, white stones signified acquittal, entry to a banquet, or friendship—here representing intimate acceptance by Christ.", "Commentary"),
            hs("Hidden Manna", "scroll", 0.32f, 0.36f, "Echoes Exodus 16:33, the miraculous bread kept inside the ark—spiritual nourishment hidden from worldly eyes.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 9,
        scene = revScene(
            9, "scene_09_rev2_18-29_thyatira.webp", 2, "Thyatira", 2, 18, 29,
            "Thyatira: The Morning Star",
            "With eyes like a flame of fire and feet of fine brass, the Son of God commends Thyatira's growing love and patience, urging them to hold fast until the morning star rises.",
            "Even amid compromise, quiet faithfulness grows deeper at the end than at the beginning. Hold fast—the night yields at last to the Morning Star.",
            "Warm amber steadfastness", "Ancient guild terrace at late dusk",
            "Faithful remnant of Thyatira", "Fine Brass, Flame Eyes, Morning Star, Scepter",
            "lampstands", "lamp_flicker,stars_twinkle,light_rays",
            "Glowing bronze lantern light illuminates Thyatira's stone courtyard beneath a brilliant lone morning star."
        ),
        hotspots = listOf(
            hs("The Morning Star", "star", 0.50f, 0.22f, "Later in Revelation 22:16, Jesus identifies Himself as the bright and morning star—heralding an eternal dawn.", "Scripture"),
            hs("Hold Fast Till I Come", "lamp", 0.32f, 0.50f, "Christ's praise notes Thyatira's 'last works to be more than the first,' reminding pilgrims that perseverance matures over time.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 10,
        scene = revScene(
            10, "scene_10_rev3_1-6_sardis.webp", 2, "Sardis", 3, 1, 6,
            "Sardis: Watch & Remember",
            "Warning a city with a reputation for life yet drifting toward slumber, Christ urges Sardis to wake, strengthen what remains, and walk with Him in white garments.",
            "Reputation cannot substitute for living breath. Yet even in a sleeping citadel, a quiet remnant walks in spotless white.",
            "Hushed watchfulness at nightfall", "Ancient citadel balcony overlooking dark hills",
            "Faithful few of Sardis", "White Garment, Book of Life, Seven Spirits",
            "patmos", "stars_twinkle,lamp_flicker,doorway_glow",
            "A radiant white garment glows beside an open book upon a quiet ancient Sardis stone balcony under starlight."
        ),
        hotspots = listOf(
            hs("Book of Life", "scroll", 0.62f, 0.44f, "Echoes Exodus 32:32 and Psalm 69:28—a heavenly register of those who belong to the Lord, never blotted out when faithful.", "Commentary"),
            hs("Walking in White", "star", 0.34f, 0.38f, "White robes symbolize moral purity, victory, and fellowship with the risen King.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 11,
        scene = revScene(
            11, "scene_11_rev3_7-13_philadelphia.webp", 2, "Philadelphia", 3, 7, 13,
            "Philadelphia: The Open Door",
            "To a church of little strength that faithfully kept His word, He who holds the key of David sets an open door no power can shut, promising a pillar in God's temple.",
            "Small strength never limits the Steward of David. Before every persevering pilgrim stands an open arch no earthly gate can bar.",
            "Radiant welcome and unshakeable hope", "Luminous open temple archway in golden dawn",
            "Faithful saints of Philadelphia", "Open Door, Key of David, Temple Pillar",
            "violet_dawn", "doorway_glow,light_rays,incense_particles",
            "A tall glowing doorway framed by golden temple pillars opens into warm radiant light."
        ),
        hotspots = listOf(
            hs("Key of David", "portal", 0.50f, 0.40f, "Directly quotes Isaiah 22:22: sovereign authority to grant access into God's eternal household.", "Commentary", "DETOUR"),
            hs("Pillar in the Temple", "star", 0.24f, 0.34f, "Philadelphia suffered frequent earthquakes; the promise of being an immovable pillar spoke deep assurance of permanence.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Isaiah's Key of David", "Isaiah", "Stone gates of Jerusalem beneath morning light",
                "Isaiah", 22, 20, 22, 22, "lampstands", "PROCEDURAL",
                "The key of the house of David rests upon the shoulder of the faithful steward.",
                "Key, Royal Gate, Authority",
                "No human decree can seal a doorway that the faithful Steward opens.",
                "Direct Quotation: Revelation 3:7 directly echoes Isaiah 22:22.",
                "Direct Quotation", "Doorway of Light", "Golden illuminated arch radiating light across stone steps."
            )
        )
    ),
    SeedSceneDef(
        key = 12,
        scene = revScene(
            12, "scene_12_rev3_14-22_laodicea.webp", 2, "Laodicea", 3, 14, 22,
            "Laodicea: Standing at the Door",
            "Warning against self-satisfied lukewarmness, the Faithful and True Witness offers gold tried in fire, white raiment, and eyesalve—then gently knocks to share table fellowship.",
            "The final letter closes not with rejection, but with a hand knocking in quiet patience. Open the door, and the King enters to sup with you.",
            "Intimate warmth and gentle invitation", "Timber doorway bathed in warm golden evening light",
            "The knocking Christ", "Closed Door, Golden Lamp, White Raiment",
            "lampstands", "doorway_glow,lamp_flicker,incense_particles",
            "Warm golden light streams gently around an ancient wooden doorway awaiting welcome beneath dusk clouds."
        ),
        hotspots = listOf(
            hs("Behold, I Stand at the Door", "portal", 0.50f, 0.44f, "An astonishing picture of humble grace: the risen Lord waits outside a lukewarm heart seeking restored communion.", "Scripture"),
            hs("Gold Tried in the Fire", "lamp", 0.28f, 0.34f, "Laodicea boasted in banking wealth, wool, and eye salve—yet Christ invites them to receive true treasure from Him.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 13,
        scene = revScene(
            13, "scene_13_rev4_1-6_door_throne.webp", 3, "Throne Door", 4, 1, 6,
            "A Door Opened in Heaven",
            "Summoned by the trumpet voice, John steps through an opened door in heaven to behold the sapphire-and-jasper throne encircled by an emerald rainbow and crystal sea.",
            "Above every trembling empire stands an unshaken center. No storm ripples this mirror sea; an unbroken rainbow of mercy frames the throne.",
            "Transcendent majesty and breathless peace", "Throne room above the sea of glass",
            "The One on the Throne, Twenty-Four Elders", "Open Door, Emerald Rainbow, Sea of Glass, Seven Lamps",
            "throne", "doorway_glow,light_rays,river_shimmer",
            "A glowing emerald rainbow arcs around radiant throne light reflected across a tranquil sea of glass."
        ),
        hotspots = listOf(
            hs("Sea of Glass Like Crystal", "river", 0.50f, 0.62f, "Unlike the restless dark sea surrounding Patmos, the sea before God's throne is utterly serene and transparent.", "Commentary"),
            hs("Emerald Rainbow", "ring", 0.50f, 0.26f, "Recalls God's everlasting covenant mercy (Genesis 9:13), surrounding the seat of righteous rule.", "Commentary", "DETOUR"),
            hs("Twenty-Four Elders", "star", 0.22f, 0.46f, "Seated on surrounding thrones in white raiment with golden crowns—often viewed as representing the redeemed of both covenants (12 + 12).", "Interpretation")
        ),
        detours = listOf(
            detourDef(
                "Ezekiel by the River Chebar", "Ezekiel", "Among exiles beside the quiet river Chebar",
                "Ezekiel", 1, 1, 1, 28, "new_creation", "PROCEDURAL",
                "The heavens opened revealing amber glory, sapphire throne, and a rainbow in the cloud.",
                "Crystal, Rainbow, Living Creatures",
                "By the captives' river, Ezekiel beheld the same radiant emerald bow that greets John above the sea of glass.",
                "Strong Textual: Revelation 4:3–7 directly parallels Ezekiel 1:4–28.",
                "Strong Textual", "Cloud", "Amber cloud, sapphire ring, and emerald rainbow shining over a tranquil river."
            )
        )
    ),
    SeedSceneDef(
        key = 14,
        scene = revScene(
            14, "scene_14_rev4_7-11_living_creatures.webp", 3, "Worship", 4, 7, 11,
            "Holy, Holy, Holy",
            "Four living creatures cease not day and night crying Holy, holy, holy, while the twenty-four elders cast their golden crowns before the Creator of all things.",
            "True greatness bows low. Crowns worn with honor are gladly laid down before the One whose will called every galaxy into being.",
            "Unending cosmic adoration", "Grand circular sanctuary around the radiant throne",
            "Four Living Creatures, Twenty-Four Elders", "Golden Crowns, Radiant Wings, Incense Glow",
            "throne", "light_rays,incense_particles,stars_twinkle",
            "Luminous wings and bowed white-robed elders cast golden crowns amid ascending incense beams."
        ),
        hotspots = listOf(
            hs("Threefold Holy Anthem", "star", 0.50f, 0.24f, "Echoes the seraphim of Isaiah 6:3—heaven's eternal liturgy celebrating absolute holiness.", "Commentary", "DETOUR"),
            hs("Crowns Cast Down", "lamp", 0.28f, 0.54f, "Casting crowns acknowledges that every victory, authority, and gift belongs wholly to the Creator.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Isaiah's Temple Vision", "Isaiah", "Incense-filled temple in the year King Uzziah died",
                "Isaiah", 6, 1, 6, 8, "throne", "THRONE",
                "When an earthly king dies, Isaiah lifts his eyes and sees the true King still enthroned.",
                "Throne, Seraphim, Coal from Altar",
                "Listen as the trembling temple echoes the exact unending song John hears in heaven.",
                "Strong Textual: Revelation 4:8 directly echoes Isaiah 6:3.",
                "Strong Textual", "Doorway of Light", "Radiant temple vision with shafts of light and drifting incense."
            )
        )
    ),
    SeedSceneDef(
        key = 15,
        scene = revScene(
            15, "scene_15_rev5_1-5_sealed_scroll.webp", 4, "Sealed Scroll", 5, 1, 5,
            "The Seven-Sealed Scroll",
            "A scroll written within and without sits sealed with seven seals in the right hand of Him on the throne. John weeps until told the Lion of Judah has prevailed to open it.",
            "Silence falls heavy when history seems locked shut. Then comes the elder's whisper: weep not—the Root of David has prevailed.",
            "Hushed longing turning to hope", "Center of the heavenly throne court",
            "John, Elder, Strong Angel", "Seven-Sealed Scroll, Seven Wax Seals, Throne Light",
            "violet_dawn", "light_rays,incense_particles,doorway_glow",
            "A luminous scroll marked with seven glowing seals rests framed against sapphire heavenly rays."
        ),
        hotspots = listOf(
            hs("Scroll Written Both Sides", "scroll", 0.50f, 0.40f, "Recalls Ezekiel 2:9–10—a complete, unalterable decree holding God's redemptive purpose for history.", "Commentary", "DETOUR"),
            hs("Lion of the Tribe of Judah", "star", 0.72f, 0.28f, "Rooted in Jacob's blessing (Genesis 49:9) and Isaiah 11:1—the promised royal descendant of David.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Ezekiel's Double-Sided Scroll", "Ezekiel", "Before the commissioning glory by the river",
                "Ezekiel", 2, 9, 2, 10, "lampstands", "PROCEDURAL",
                "A roll written within and without is extended to the prophet.",
                "Scroll, Prophetic Word",
                "Before declaring God's decree, the prophet must receive it in awe.",
                "Shared Symbol: Scroll written both sides connects Ezekiel 2:10 and Revelation 5:1.",
                "Shared Symbol", "Open Scroll", "Glowing golden scroll suspended in calm twilight light."
            )
        )
    ),
    SeedSceneDef(
        key = 16,
        scene = revScene(
            16, "scene_16_rev5_6-14_lamb_worthy.webp", 4, "Worthy Lamb", 5, 6, 14,
            "The Lamb Who Is Worthy",
            "Turning to see a Lion, John beholds a Lamb as though slain taking the scroll. Ten thousand times ten thousand join a new song filling heaven, earth, and sea.",
            "Here lies the paradox at Revelation's center: the Lion conquers not by crushing, but by laying down His life as a Lamb.",
            "Overwhelming harmonic joy", "Expanding concentric choir before the throne",
            "The Lamb, Elders, Angels, All Creation", "Radiant Lamb, Golden Harps, Bowls of Incense",
            "throne", "light_rays,incense_particles,stars_twinkle",
            "A pure luminous Lamb stands bathed in soaring rays encircled by harps, incense bowls, and bowed elders."
        ),
        hotspots = listOf(
            hs("Golden Vials of Prayers", "lamp", 0.28f, 0.56f, "Verse 8 identifies the fragrant golden bowls explicitly as the prayers of saints—not a single whispered prayer forgotten.", "Scripture"),
            hs("Seven Horns & Seven Eyes", "star", 0.50f, 0.34f, "Biblical symbols of complete royal power (horns) and complete Spirit-filled knowledge (eyes, cf. Zechariah 4:10).", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 17,
        scene = revScene(
            17, "scene_17_rev6_1-2_white_horse.webp", 5, "Seal I", 6, 1, 2,
            "First Seal: The White Horse",
            "As the Lamb breaks the first seal, a rider on a white horse goes forth with a bow and a crown, conquering and to conquer.",
            "The seals do not begin with chaos, but with sovereign permission. One seal at a time, the Lamb unfolds the drama of history.",
            "Sober cinematic anticipation", "Cloud-lined celestial ridge",
            "Crowned Rider (symbolic)", "White Horse, Bow, Crown",
            "violet_dawn", "light_rays,smoke_drift,stars_twinkle",
            "A radiant white horse with crowned rider holding a bow charges forward through twilight clouds."
        ),
        hotspots = listOf(
            hs("Crown & Bow", "star", 0.52f, 0.28f, "Interpretations vary: some see the victorious advance of the Gospel, others a counterfeit conquest preceding conflict (compare Rev 19:11).", "Interpretation"),
            hs("Come and See", "scroll", 0.26f, 0.44f, "Each living creature calls 'Come!'—showing the riders act only under the Lamb's opening of the scroll.", "Commentary", "DETOUR")
        ),
        detours = listOf(
            detourDef(
                "Zechariah's Four Chariots", "Zechariah", "Between two mountains of brass at dawn",
                "Zechariah", 6, 1, 6, 8, "judgment", "JUDGMENT",
                "Four spirits of the heavens patrol the earth with colored horses under God's command.",
                "Brass mountains, Colored horses, Four winds",
                "Zechariah saw colored horses riding forth between mountains of brass—reminding us history never rides unrestrained.",
                "Strong Textual: Zechariah 1:8–11 and 6:1–8 shape Revelation 6:1–8.",
                "Strong Textual", "Cloud", "Bronze mountains parting beneath amber and ash clouds."
            )
        )
    ),
    SeedSceneDef(
        key = 18,
        scene = revScene(
            18, "scene_18_rev6_3-4_red_horse.webp", 5, "Seal II", 6, 3, 4,
            "Second Seal: The Red Horse",
            "Power is given to a rider upon a red horse to take peace from the earth, carrying a great sword—portrayed symbolically without sensationalism.",
            "How fragile earthly peace becomes apart from the Prince of Peace. Yet even this great sword must be 'given' within strict bounds.",
            "Solemn ember twilight", "Smoky bronze ridge along shadowed valley",
            "Rider on Red Horse (symbolic)", "Red Horse, Great Sword, Amber Clouds",
            "judgment", "smoke_drift,light_rays",
            "A fiery crimson-chestnut horse crosses a hazy bronze horizon with rider lifting an ancient sword.",
            "Symbolic biblical imagery of conflict, presented with reverence and without graphic violence."
        ),
        hotspots = listOf(
            hs("Peace Taken from Earth", "star", 0.52f, 0.30f, "Notice the passive verb 'was given'—evil never possesses autonomous sovereignty.", "Commentary"),
            hs("Great Sword", "portal", 0.70f, 0.42f, "A sober symbol of human conflict and division throughout the ages awaiting Christ's kingdom of peace.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 19,
        scene = revScene(
            19, "scene_19_rev6_5-6_black_horse.webp", 5, "Seal III", 6, 5, 6,
            "Third Seal: The Black Horse",
            "A black horse steps forward carrying a pair of balances, announcing scarcity of wheat and barley—yet restrained with the command not to hurt the oil and the wine.",
            "Scarcity casts its long shadow over ancient stone roads, yet a restraining voice marks the limit even in hard seasons.",
            "Sober muted bronze dusk", "Misty ancient stone highway",
            "Rider on Black Horse (symbolic)", "Black Horse, Balance Scales, Wheat",
            "judgment", "smoke_drift,light_rays,stars_twinkle",
            "An obsidian horse pauses on a stone road while its cloaked rider lifts antique bronze balance scales."
        ),
        hotspots = listOf(
            hs("Balances of Rationing", "scale", 0.54f, 0.34f, "Scales measure daily wages spent on basic grain—an unmistakable ancient image of famine and inflation.", "Commentary"),
            hs("Hurt Not Oil & Wine", "lamp", 0.28f, 0.50f, "Even during harsh scarcity, God preserves measured staples and sets a firm boundary on hardship.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 20,
        scene = revScene(
            20, "scene_20_rev6_7-8_pale_horse.webp", 5, "Seal IV", 6, 7, 8,
            "Fourth Seal: The Pale Horse",
            "An ashen-pale horse rides forth with Death and Hell following after, granted limited authority over a fourth part of the earth.",
            "Even the pale shadow of mortality moves strictly inside a measured fraction—never final, for the One holding death's keys stands alive forever.",
            "Hushed solemn mist", "Desolate mountain pass in silver-blue haze",
            "Pale Horse & trailing shadow (symbolic)", "Pale Horse, Misty Veil, Mountain Pass",
            "patmos", "smoke_drift,stars_twinkle",
            "A pale ashen horse moves quietly through silver-blue mountain mist under a calm dark sky.",
            "Symbolic portrayal of mortality; calm, solemn, and free of graphic horror."
        ),
        hotspots = listOf(
            hs("Limited to a Fourth Part", "star", 0.50f, 0.32f, "Repeated fractions (one-fourth, one-third) emphasize that judgment remains partial and mercy still leaves space for repentance.", "Commentary"),
            hs("Keys Already Held", "portal", 0.28f, 0.52f, "Recall Revelation 1:18: Death and Hell follow behind, yet Christ already holds their keys.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 21,
        scene = revScene(
            21, "scene_21_rev6_9-11_martyrs_altar.webp", 5, "Seal V", 6, 9, 11,
            "Fifth Seal: Souls Under the Altar",
            "Beneath the heavenly altar, faithful witnesses clothed in white robes cry for justice and hear tender counsel to rest yet a little season.",
            "Earth remembers empires; heaven remembers every faithful witness. White robes of rest cover those who loved not their lives unto the death.",
            "Quiet reverent longing", "Golden heavenly altar lit by soft incense glow",
            "Martyred witnesses", "Golden Altar, White Robes, Incense Light",
            "throne", "incense_particles,lamp_flicker,light_rays",
            "White-robed luminous figures wait peacefully beneath a glowing golden heavenly altar."
        ),
        hotspots = listOf(
            hs("Under the Altar", "lamp", 0.50f, 0.38f, "In Levitical worship, sacrificial blood was poured at the base of the altar (Leviticus 4:7)—framing faithful witness as an offering dear to God.", "Commentary"),
            hs("White Robes of Rest", "star", 0.30f, 0.56f, "Rather than immediate vengeance, waiting saints receive robes of honor and assured vindication in God's perfect timing.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 22,
        scene = revScene(
            22, "scene_22_rev6_12-17_sixth_seal.webp", 5, "Seal VI", 6, 12, 17,
            "Sixth Seal: The Shaking Sky",
            "A great earthquake rolls, the sun darkens, the moon turns as blood, stars fall like figs, and every proud kingdom trembles before the face of the Lamb.",
            "When earth's foundations shift, every illusion fades. Yet the prophet Joel reminds us that darkened skies herald deliverance for all who call on the Lord.",
            "Cosmic awe and trembling stillness", "Mountain peaks beneath eclipsed sun & crimson moon",
            "Distant earth trembling", "Eclipsed Sun, Crimson Moon, Falling Stars, Mountains",
            "judgment", "stars_twinkle,smoke_drift,light_rays",
            "An eclipsed sun and crimson moon shine above falling starlight streaks and trembling silhouetted mountain peaks."
        ),
        hotspots = listOf(
            hs("Moon as Blood", "star", 0.68f, 0.28f, "Directly recalls Joel 2:31 and Isaiah 34:4—classic prophetic language for decisive divine intervention.", "Commentary", "DETOUR"),
            hs("Who Shall Be Able to Stand?", "portal", 0.34f, 0.44f, "The urgent question of verse 17 is answered immediately in Chapter 7: the sealed servants and the white-robed multitude stand.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Joel's Day of the Lord", "Joel", "Hilltop watch over Zion at twilight",
                "Joel", 2, 28, 2, 32, "judgment", "PROCEDURAL",
                "Cosmic signs precede the reassuring promise: whosoever shall call on the name of the LORD shall be delivered.",
                "Crimson moon, Spirit poured out, Deliverance",
                "Joel reminds every traveler that shaking skies are never the end—they announce rescue.",
                "Shared Imagery: Sun darkened and moon turned to blood connect Joel 2:31 and Revelation 6:12.",
                "Shared Imagery", "Cloud", "Twilight sky glowing bronze and crimson above quiet hills."
            )
        )
    ),
    SeedSceneDef(
        key = 23,
        scene = revScene(
            23, "scene_23_rev7_1-8_sealed_144k.webp", 5, "The Sealed", 7, 1, 8,
            "Sealed Upon Their Foreheads",
            "Four angels hold back the four winds of the earth until another angel ascending from the east seals the servants of our God with the seal of the living God.",
            "Before a single wind is released, heaven pauses to mark its own. God never loses sight of His faithful people amid cosmic upheaval.",
            "Protective dawn serenity", "Four mountain corners overlooking calm eastern sea",
            "Four Angels, Angel of the Seal", "Golden Seal Ring, Four Winds, Eastern Sunrise",
            "new_creation", "light_rays,sea_shimmer,stars_twinkle",
            "Four angels restrain winds above a calm sea as a radiant fifth angel rises from golden dawn holding a glowing seal ring."
        ),
        hotspots = listOf(
            hs("Seal of the Living God", "ring", 0.50f, 0.30f, "Echoes Ezekiel 9:4—a mark of ownership and spiritual preservation given before judgment unfolds.", "Commentary"),
            hs("Four Winds Held Back", "river", 0.24f, 0.48f, "Mercy sets the tempo: winds wait patiently until the sealing is complete.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 24,
        scene = revScene(
            24, "scene_24_rev7_9-17_great_multitude.webp", 5, "Multitude", 7, 9, 17,
            "The Great Multitude in White",
            "An innumerable throng from every nation, kindred, and tongue stands before the throne with palm branches as the Lamb leads them to living fountains of waters.",
            "Who can stand? Look up: every language, every coast, every generation—washed white, waving palms of peace, with every tear gently wiped away.",
            "Joyful celestial peace", "Terraced heavenly sanctuary with flowing turquoise springs",
            "Great Multitude, The Lamb", "Palm Branches, White Robes, Living Fountains",
            "new_creation", "river_shimmer,light_rays,incense_particles",
            "A vast white-robed multitude raises green palm branches before a radiant Lamb and crystal springs of living water."
        ),
        hotspots = listOf(
            hs("Palm Branches", "tree", 0.30f, 0.50f, "Symbols of festal joy and deliverance from the Feast of Tabernacles—celebrating God dwelling among His people.", "Commentary"),
            hs("Fountains of Living Waters", "river", 0.52f, 0.62f, "Quotes Isaiah 25:8 and 49:10—the Lamb Himself shepherds His flock past hunger, thirst, and sorrow.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 25,
        scene = revScene(
            25, "scene_25_rev8_1-5_silence_incense.webp", 6, "Silence", 8, 1, 5,
            "Silence & the Golden Censer",
            "When the seventh seal opens, there is silence in heaven about the space of half an hour. Golden incense rises with the prayers of all saints before the trumpets sound.",
            "Even eternity pauses to listen. Prayers whispered in quiet rooms rise like fragrant smoke before a single trumpet breaks the hush.",
            "Sacred stillness and golden incense", "Heavenly court with golden altar & trumpets",
            "Seven Angels, Angel with Golden Censer", "Golden Censer, Rising Incense, Seven Trumpets",
            "violet_dawn", "incense_particles,light_rays,stars_twinkle",
            "Luminous angels stand with golden trumpets around a glowing altar releasing curling golden incense plumes."
        ),
        hotspots = listOf(
            hs("Half-Hour of Silence", "ring", 0.50f, 0.24f, "All heavenly choirs hush so that the quietest prayers of suffering saints are heard directly before God.", "Commentary"),
            hs("Golden Censer", "lamp", 0.50f, 0.50f, "Echoes Psalm 141:2: 'Let my prayer be set forth before thee as incense.'", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 26,
        scene = revScene(
            26, "scene_26_rev8_6-7_trumpet1.webp", 6, "Trumpet I", 8, 6, 7,
            "First Trumpet: Hail & Fire",
            "The first angel sounds, releasing hail and fire mingled with crimson hues across the earth—echoing Exodus' warning hail over Egypt.",
            "Unlike the final bowl judgments, the trumpets touch only a third part. They sound as solemn alarm bells inviting return before night closes.",
            "Solemn warning storm", "Ancient terraced hills and olive groves under storm sky",
            "First Trumpeter (implied)", "Silver Hail, Celestial Fire, Terraced Hills",
            "judgment", "smoke_drift,light_rays,stars_twinkle",
            "Glowing silver hailstones and amber celestial fire descend from parting midnight clouds over olive valleys.",
            "Symbolic prophetic warning imagery echoing Exodus 9."
        ),
        hotspots = listOf(
            hs("Hail & Fire Mingled", "star", 0.48f, 0.28f, "Directly echoes Exodus 9:24—where warning plagues summoned Pharaoh to release God's captive people.", "Commentary", "DETOUR"),
            hs("A Third Part", "scroll", 0.28f, 0.50f, "Restraint remains intact: only a third is touched, highlighting the patient mercy behind warning.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Warning Hail in Exodus", "Moses", "Storm clouds above ancient Egypt",
                "Exodus", 9, 22, 9, 26, "judgment", "JUDGMENT",
                "Hail and fire fell across Egypt while Goshen remained sheltered in quiet peace.",
                "Hail, Fire, Goshen, Deliverance",
                "The Exodus pattern shows judgment paired with warning and shelter.",
                "Shared Imagery: Hail and fire link Exodus 9:24 and Revelation 8:7.",
                "Shared Imagery", "Cloud", "Storm clouds parting with golden shafts over ancient mountains."
            )
        )
    ),
    SeedSceneDef(
        key = 27,
        scene = revScene(
            27, "scene_27_rev8_8-9_trumpet2.webp", 6, "Trumpet II", 8, 8, 9,
            "Second Trumpet: Sea & Mountain",
            "Something like a great mountain burning with fire plunges into the sea, reminding ancient mariners that the proudest harbors and trade routes remain fragile.",
            "What seems unmovable as a mountain can fall into the waves in a single hour. Only the city founded on jasper remains forever.",
            "Deep copper sea horizon", "Shadowed cliff overlooking distant Mediterranean ships",
            "Ancient sailing vessels (distant)", "Burning Mountain, Crimson-Copper Waves, Sailing Ships",
            "judgment", "sea_shimmer,smoke_drift,stars_twinkle",
            "A blazing volcanic meteor arcs into a dark distant sea ringed with copper reflections and silhouetted ships."
        ),
        hotspots = listOf(
            hs("Burning Mountain", "star", 0.52f, 0.30f, "Echoes Jeremiah 51:25, where proud Babylon is called a 'destroying mountain' cast down to become a burnt mountain.", "Commentary"),
            hs("Distant Ships", "river", 0.30f, 0.54f, "Ancient trade networks—later mourned in Revelation 18—tremble when earthly security fails.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 28,
        scene = revScene(
            28, "scene_28_rev8_10-11_trumpet3.webp", 6, "Trumpet III", 8, 10, 11,
            "Third Trumpet: Bitter Waters",
            "A great fallen star like a burning torch descends upon rivers and springs, turning waters bitter—reminding pilgrims of Marah before its waters were healed.",
            "Without pure water, nations thirst. Yet remember Exodus: beside bitter springs, God always revealed a tree to make the waters sweet.",
            "Eerie glowing canyon dusk", "Winding highland rivers in twilight canyon",
            "Fallen Star (symbolic)", "Blazing Torch Star, Winding Rivers, Springs",
            "witness", "river_shimmer,smoke_drift,stars_twinkle",
            "A bright torch-like star arcs through indigo skies casting pale gold-green sheen over winding canyon rivers."
        ),
        hotspots = listOf(
            hs("Wormwood Springs", "river", 0.46f, 0.54f, "Wormwood is a bitter desert plant symbolizing sorrow and unhealed pride—contrasted sharply with the sweet River of Life in Rev 22:1.", "Commentary"),
            hs("Burning Torch Star", "star", 0.58f, 0.24f, "In apocalyptic imagery, falling stars picture broken pride or displaced heavenly authorities.", "Interpretation")
        )
    ),
    SeedSceneDef(
        key = 29,
        scene = revScene(
            29, "scene_29_rev8_12-13_trumpet4.webp", 6, "Trumpet IV", 8, 12, 13,
            "Fourth Trumpet: Darkened Lights",
            "A third part of sun, moon, and stars grows dim while a lone eagle soars through midheaven announcing three solemn remaining trumpets.",
            "When sky lights dim, creation whispers that the true light is not the sun or moon, but the glory of the Lamb.",
            "Twilight chiaroscuro and stillness", "High mountain ridges under partially eclipsed heavens",
            "Eagle in Midheaven", "Eclipsed Sun, Dimmed Moon, Soaring Eagle",
            "patmos", "stars_twinkle,smoke_drift,light_rays",
            "Partially eclipsed sun and moon hang over shadowed peaks as a bronze-lit eagle glides across midheaven."
        ),
        hotspots = listOf(
            hs("Partial Eclipse", "star", 0.36f, 0.24f, "Echoes Exodus 10:21 (darkness over Egypt) while stopping short of total night—calling listeners to look upward.", "Commentary"),
            hs("Eagle in Midheaven", "portal", 0.66f, 0.38f, "The soaring herald signals the heightened gravity of the fifth, sixth, and seventh trumpets.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 30,
        scene = revScene(
            30, "scene_30_rev9_1-12_trumpet5.webp", 6, "Trumpet V", 9, 1, 12,
            "Fifth Trumpet: The Abyss Shaft",
            "A fallen star receives the key to the bottomless pit. Darkening smoke rises across the horizon while symbolic winged forms reveal humanity's restless torment without God.",
            "Even chaos must be handed a key. No shadow opens except by permission, and no torment can touch those bearing the seal of God.",
            "Solemn desert twilight", "Ancient desert plateau beside shadowed circular shaft",
            "Fallen Star (symbolic)", "Pit Key, Rising Smoke Column, Sealed Protection",
            "judgment", "smoke_drift,stars_twinkle",
            "A towering column of charcoal-amber smoke rises from a circular desert shaft with faint symbolic winged silhouettes.",
            "Solemn symbolic warning imagery; rendered without horror or graphic detail."
        ),
        hotspots = listOf(
            hs("Key of Restraint", "portal", 0.50f, 0.42f, "Notice the strict limit: those wearing God's seal (Rev 7:3) may not be harmed—proving divine protection endures.", "Scripture"),
            hs("Smoke Like a Furnace", "lamp", 0.50f, 0.26f, "Echoes Exodus 19:18 and Joel 2—darkened air symbolizing spiritual confusion when truth is refused.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 31,
        scene = revScene(
            31, "scene_31_rev9_13-21_trumpet6.webp", 6, "Trumpet VI", 9, 13, 21,
            "Sixth Trumpet: The Euphrates",
            "A voice from the four horns of the golden altar releases angels bound at the great river Euphrates. Yet the chapter closes in grief: the rest still repented not.",
            "The deepest sorrow in Revelation 9 is not the thunder on the horizon, but the stubborn heart refusing to lay down idols of gold, silver, stone, and wood.",
            "Sober twilight valley", "Wide Euphrates river valley beneath storm smoke",
            "Four Angels, Distant Symbolic Cavalry", "Euphrates River, Golden Altar Voice, Horizon Haze",
            "judgment", "smoke_drift,river_shimmer,light_rays",
            "Four luminous angels stand beside twilight Euphrates waters as distant silhouetted riders rise amid amber and sapphire haze.",
            "Symbolic apocalyptic warning; serene distance composition without graphic violence."
        ),
        hotspots = listOf(
            hs("Great River Euphrates", "river", 0.48f, 0.56f, "Historically the eastern frontier border separating Israel and Rome from distant empires—here a vivid metaphor of overwhelming crisis.", "Commentary"),
            hs("Yet Repented Not", "scroll", 0.30f, 0.30f, "Verses 20–21 reveal the purpose of every trumpet warning: to call hearts back from hollow idols to the living God.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 32,
        scene = revScene(
            32, "scene_32_rev10_1-7_mighty_angel.webp", 6, "Mighty Angel", 10, 1, 7,
            "The Mighty Angel & Rainbow Halo",
            "Before the seventh trumpet sounds, a mighty angel descends clothed with a cloud, crowned with a rainbow, straddling sea and earth with a sun-bright face and fiery pillars.",
            "Between thunder and mystery stands reassurance: God's covenant rainbow arches over both restless sea and solid earth.",
            "Awe-struck luminous interlude", "Rocky coastline where calm sea meets sunlit clouds",
            "Mighty Angel", "Rainbow Halo, Sun Face, Pillar Legs, Sea & Shore",
            "new_creation", "light_rays,sea_shimmer,doorway_glow",
            "A monumental cloud-draped angel crowned by a translucent rainbow stands with one foot on turquoise sea and one on stone shore."
        ),
        hotspots = listOf(
            hs("Sea and Earth Straddled", "river", 0.52f, 0.54f, "Claiming sovereign dominion over all creation—nothing on land or sea lies outside God's promised mystery.", "Commentary"),
            hs("Rainbow of Mercy", "ring", 0.50f, 0.22f, "Echoes Ezekiel 1:28 and Revelation 4:3, tying the mighty angel's oath directly back to the throne of mercy.", "Commentary")
        )
    )
)
