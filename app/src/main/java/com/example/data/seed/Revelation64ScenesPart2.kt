package com.example.data.seed

/**
 * Scenes 33 to 64 of the complete 64-scene Patmos Vision pilgrimage (Revelation 10:8–22:21).
 */
internal fun revelationScenesPart2(): List<SeedSceneDef> = listOf(
    SeedSceneDef(
        key = 33,
        scene = revScene(
            33, "scene_33_rev10_8-11_little_book.webp", 6, "Little Book", 10, 8, 11,
            "The Open Little Book",
            "John is told to take the small open scroll from the mighty angel and eat it—sweet as honey in his mouth, yet bitter in his stomach as he prophesies again.",
            "God's word tastes like honey because His promise is good; it feels bitter because truth still passes through a weeping world.",
            "Intimate seaside commissioning", "Rocky shoreline beside twilight turquoise waves",
            "John, Mighty Angel", "Open Scroll, Rainbow Halo, Turquoise Sea",
            "patmos", "sea_shimmer,light_rays,incense_particles",
            "John reaches reverently to receive a small glowing open scroll from a tall angel standing by the sea."
        ),
        hotspots = listOf(
            hs("Sweet as Honey, Bitter Inside", "scroll", 0.50f, 0.42f, "Directly echoes Ezekiel 3:1–3—truth brings joy to the soul while burdening the prophet with compassion for the nations.", "Commentary"),
            hs("Prophesy Again", "star", 0.28f, 0.28f, "Re-commissions John for the second half of Revelation, looking beyond warning to Christ's victorious kingdom.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 34,
        scene = revScene(
            34, "scene_34_rev11_1-6_two_witnesses.webp", 7, "Witnesses", 11, 1, 6,
            "The Two Witnesses & Olive Trees",
            "John receives a measuring reed for the temple altar, then beholds two humble witnesses in sackcloth standing as twin olive trees and golden lampstands before the Lord.",
            "Measuring marks what God promises to preserve. Two steady lamps burn quietly in sackcloth, sustained by living oil that empires cannot extinguish.",
            "Steadfast candlelit courage", "Twilight temple courtyard between twin olive trees",
            "Two Witnesses", "Measuring Reed, Two Olive Trees, Twin Lampstands",
            "witness", "lamp_flicker,incense_particles,stars_twinkle",
            "Two dignified witnesses in humble sackcloth stand with a bronze measuring rod between glowing olive trees and golden lampstands."
        ),
        hotspots = listOf(
            hs("Measuring Reed", "scroll", 0.50f, 0.52f, "Echoes Ezekiel 40:1–6—measuring declares sacred ownership and spiritual preservation amidst exile.", "Commentary", "DETOUR"),
            hs("Twin Olive Trees", "tree", 0.26f, 0.36f, "Quotes Zechariah 4:14: 'the two anointed ones, that stand by the Lord of the whole earth.'", "Scripture")
        ),
        detours = listOf(
            detourDef(
                "Ezekiel Measures the Sanctuary", "Ezekiel", "High mountain before the framework of a city",
                "Ezekiel", 40, 1, 40, 6, "patmos", "PROCEDURAL",
                "A man holding a measuring reed traces the sacred gates of the restored temple.",
                "Measuring reed, Eastern gate, Order",
                "Measuring marks what belongs wholly to God—protected through exile and fire.",
                "Shared Symbol: Measuring the temple with a reed links Ezekiel 40 and Revelation 11:1.",
                "Shared Symbol", "Open Scroll", "Golden geometric sanctuary lines resting in morning mist."
            )
        )
    ),
    SeedSceneDef(
        key = 35,
        scene = revScene(
            35, "scene_35_rev11_7-14_witnesses_rise.webp", 7, "Resurrection", 11, 7, 14,
            "The Witnesses Rise in a Cloud",
            "Though silenced briefly in the city street, the Spirit of life from God enters the two witnesses. They stand upon their feet and ascend into heaven in a bright cloud.",
            "What looks like defeat on Friday is never heaven's final word. The breath of life raises faithful testimony straight into the dawn.",
            "Triumphant upward ascent", "Ancient city plaza beneath golden ascending cloud column",
            "Two Ascending Witnesses", "Luminous Cloud, Rising Shafts, City Walls",
            "throne", "light_rays,doorway_glow,incense_particles",
            "Two radiant white-robed figures ascend upward in golden beams of light above an ancient walled city plaza."
        ),
        hotspots = listOf(
            hs("Spirit of Life", "star", 0.50f, 0.32f, "Echoes Ezekiel 37:5–10 (the valley of dry bones)—God breathes resurrection life into silenced witness.", "Commentary"),
            hs("Come Up Hither", "portal", 0.50f, 0.16f, "Echoes the same upward summons John heard in Revelation 4:1, vindicating faithfulness openly.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 36,
        scene = revScene(
            36, "scene_36_rev11_15-19_trumpet7.webp", 7, "Trumpet VII", 11, 15, 19,
            "Seventh Trumpet: The Ark Unveiled",
            "Great voices proclaim: 'The kingdoms of this world are become the kingdoms of our Lord.' Above, heaven's temple swings open unveiling the golden Ark of the Covenant.",
            "Every warning finds its crescendo in covenant faithfulness. Behind the open doors gleams the Ark—proof that God keeps every promise He made.",
            "Majestic triumphant glory", "Open heavenly sanctuary doors revealing golden Ark",
            "Twenty-Four Elders, Heavenly Voices", "Open Temple Doors, Ark of Covenant, Lightning",
            "throne", "doorway_glow,light_rays,incense_particles",
            "Monumental heavenly doors swing open revealing the radiant golden Ark of the Covenant framed in lightning clouds."
        ),
        hotspots = listOf(
            hs("Ark of His Testament", "portal", 0.50f, 0.40f, "Long lost from earthly sight, the heavenly Ark stands unveiled—the eternal emblem of God's mercy and covenant faithfulness.", "Commentary"),
            hs("He Shall Reign For Ever", "star", 0.50f, 0.18f, "Quotes Exodus 15:18 and Daniel 7:14—echoed triumphantly in sacred music across the centuries.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 37,
        scene = revScene(
            37, "scene_37_rev12_1-6_woman_child.webp", 8, "Woman & Sign", 12, 1, 6,
            "The Woman Clothed with the Sun",
            "A great wonder appears in heaven: a woman clothed with the sun, moon underfoot, crowned with twelve stars, opposite the distant shadow of a red dragon, sheltered in the wilderness.",
            "Look behind earthly history into its spiritual roots: covenant light shines fragile yet fiercely guarded in a refuge prepared by God.",
            "Luminous cosmic wonder", "Starry celestial vault over serene desert refuge",
            "Sun-Clothed Woman, Distant Dragon Silhouette", "Sun Cloak, Crescent Moon, Twelve Stars, Desert Refuge",
            "violet_dawn", "stars_twinkle,light_rays,doorway_glow",
            "A radiant woman clothed in golden sunlight stands upon a silver crescent moon crowned with twelve stars beneath distant stars."
        ),
        hotspots = listOf(
            hs("Twelve-Star Crown", "star", 0.50f, 0.22f, "Recalls Joseph's dream (Genesis 37:9)—connecting the covenant people of Israel to the Messiah and the Church.", "Commentary"),
            hs("Prepared Place in Wilderness", "tree", 0.30f, 0.56f, "Echoes Exodus deliverance: God feeds and shelters His faithful even in barren seasons.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 38,
        scene = revScene(
            38, "scene_38_rev12_7-12_war_heaven.webp", 8, "Overcoming", 12, 7, 12,
            "War in Heaven: Light Prevails",
            "Michael and his angels fight against the dragon and prevail. The accuser is cast down, and heaven rejoices: 'They overcame him by the blood of the Lamb, and by the word of their testimony.'",
            "Notice how the dragon is defeated—not by human fury, but by the blood of the Lamb, faithful witness, and quiet courage unto death.",
            "Noble sweeping heavenly triumph", "Starlit cloud canyons above shadowed earth",
            "Archangel Michael, Angels, Cast-Down Shadow", "Golden Light Shaft, Angel Wings, Starlit Sky",
            "throne", "light_rays,stars_twinkle,smoke_drift",
            "Archangel Michael in burnished gold armor leads bright angels driving down a shadowed dragon silhouette."
        ),
        hotspots = listOf(
            hs("Blood of the Lamb", "star", 0.50f, 0.28f, "Verse 11 reveals the secret weapon of every pilgrim: Christ's finished sacrifice, not self-reliance.", "Scripture"),
            hs("Michael the Archangel", "portal", 0.36f, 0.42f, "Recalls Daniel 12:1—the heavenly guardian who stands for God's covenant people.", "Commentary", "DETOUR")
        ),
        detours = listOf(
            detourDef(
                "Daniel's Guardian Michael", "Daniel", "Beside the clear Tigris river at twilight",
                "Daniel", 12, 1, 12, 3, "violet_dawn", "PROCEDURAL",
                "Michael stands up for God's people, and the wise shine as the brightness of the firmament.",
                "Michael, Book, Shining Stars",
                "Long before Patmos, Daniel heard that deliverance comes—and faithful witnesses shine like stars forever.",
                "Strong Textual: Revelation 12:7 directly echoes Daniel 12:1.",
                "Strong Textual", "Star Portal", "Radiant stars shining above a calm twilight river."
            )
        )
    ),
    SeedSceneDef(
        key = 39,
        scene = revScene(
            39, "scene_39_rev12_13-17_dragon_persecutes.webp", 8, "Eagle Wings", 12, 13, 17,
            "Borne on Great Eagle's Wings",
            "Two wings of a great eagle carry the woman into her wilderness refuge as the earth opens to swallow the roaring flood poured out behind her.",
            "Like Exodus of old, God lifts His people upon eagles' wings and opens the earth itself to swallow the tide.",
            "Graceful soaring deliverance", "Sunlit desert canyon cliffs above rushing flood crevice",
            "Woman borne on Eagle Wings", "Eagle Wings, Canyon Refuge, Flood Swallowed",
            "new_creation", "light_rays,river_shimmer,smoke_drift",
            "A sun-clothed woman borne on giant golden-white eagle wings glides safely toward sunlit canyon cliffs."
        ),
        hotspots = listOf(
            hs("Two Wings of a Great Eagle", "star", 0.50f, 0.30f, "Directly quotes Exodus 19:4: 'I bare you on eagles' wings, and brought you unto myself.'", "Scripture"),
            hs("Earth Helped the Woman", "river", 0.48f, 0.62f, "Creation itself cooperates with the Creator to defend vulnerable faithfulness from overwhelming floods.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 40,
        scene = revScene(
            40, "scene_40_rev13_1-10_beast_sea.webp", 8, "Sea Beast", 13, 1, 10,
            "The Beast from the Sea",
            "Rising symbolically from turbulent waters, a seven-headed, ten-crowned beast echoes Daniel's four empires. John concludes calmly: 'Here is the patience and the faith of the saints.'",
            "Empires swell loudly like the sea, demanding worship and permanence. Yet heaven sets their hours—and writes patience across the hearts of the saints.",
            "Solemn moonlit coastal allegory", "Dark moonlit shoreline beneath turbulent waves",
            "Symbolic Seven-Headed Beast", "Turbulent Sea, Seven Heads, Ten Diadems",
            "patmos", "sea_shimmer,smoke_drift,stars_twinkle",
            "A sculpted basalt-like symbolic silhouette of a seven-headed crowned beast rises from a moonlit stormy sea.",
            "Symbolic apocalyptic allegory adapted from Daniel 7; non-graphic classical rendering."
        ),
        hotspots = listOf(
            hs("Echoes of Daniel 7", "portal", 0.50f, 0.32f, "Unites leopard, bear, and lion motifs from Daniel 7:3–7—portraying tyrannical power that resists God.", "Commentary", "DETOUR"),
            hs("Patience & Faith of Saints", "lamp", 0.28f, 0.56f, "Verse 10 calls believers not to violent retaliation, but steadfast endurance and fidelity.", "Scripture")
        ),
        detours = listOf(
            detourDef(
                "Daniel's Beasts from the Sea", "Daniel", "Stormy night over the great sea",
                "Daniel", 7, 1, 7, 8, "patmos", "JUDGMENT",
                "Four great beasts arise from the windswept sea, only to lose dominion before the Ancient of Days.",
                "Great sea, Four winds, Kingdoms",
                "Every empire that swells out of the sea meets its boundary before God's throne.",
                "Strong Textual: Revelation 13:1–2 directly combines Daniel 7:3–7.",
                "Strong Textual", "Cloud", "Dark sea waves illuminated beneath bronze storm clouds."
            )
        )
    ),
    SeedSceneDef(
        key = 41,
        scene = revScene(
            41, "scene_41_rev13_11-18_beast_earth.webp", 8, "Earth Beast", 13, 11, 18,
            "The Beast from the Earth",
            "A counterfeit lamb-like figure with two horns emerges from the earth, mimicking wonder to compel allegiance to the towering image—inviting pilgrims to true wisdom.",
            "Deception often dresses softly, bearing gentle horns while speaking another voice. Discernment keeps the eye fixed on the true Lamb.",
            "Brooding twilight allegory", "Fissured plain overlooking distant bronze statue",
            "Two-Horned Beast Silhouette", "Two Horns, Looming Statue, Ember Sky",
            "babylon", "smoke_drift,light_rays,stars_twinkle",
            "A dark two-horned lamb-like silhouette rises from twilight earth beside a distant towering ancient bronze statue.",
            "Symbolic apocalyptic allegory portraying false allegiance calmly and without graphic imagery."
        ),
        hotspots = listOf(
            hs("Image of the Statue", "portal", 0.68f, 0.34f, "Recalls Nebuchadnezzar's golden image on the plain of Dura (Daniel 3)—where three faithful youths refused to bow.", "Commentary"),
            hs("Counterfeit Lamb Horns", "star", 0.34f, 0.44f, "False religion imitates the outward shape of gentleness while demanding ultimate loyalty belonging to God alone.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 42,
        scene = revScene(
            42, "scene_42_rev14_1-5_lamb_zion.webp", 9, "Mount Zion", 14, 1, 5,
            "The Lamb Upon Mount Zion",
            "Immediately after the beast's roar, John turns to behold the true Lamb standing serenely atop Mount Zion, surrounded by 144,000 singing a new song no counterfeit can learn.",
            "Notice Revelation's contrast: noisy shadows rise from sea and earth, yet the true Lamb stands quietly in dawn light on Mount Zion.",
            "Peaceful golden sunrise victory", "Sunlit terraced peak of Mount Zion",
            "The Lamb, Redeemed Multitude", "Mount Zion, White Garments, Golden Dawn",
            "new_creation", "light_rays,stars_twinkle,incense_particles",
            "A pure luminous white Lamb stands atop sunlit Mount Zion surrounded by a peaceful multitude in white linen."
        ),
        hotspots = listOf(
            hs("His Father's Name", "star", 0.50f, 0.28f, "In direct contrast to the beast's mark, the redeemed bear the loving ownership of the Father and the Lamb.", "Scripture"),
            hs("A New Song", "lamp", 0.28f, 0.52f, "Echoes Psalm 98:1—deliverance births fresh worship rising from mountain heights.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 43,
        scene = revScene(
            43, "scene_43_rev14_6-13_three_angels.webp", 9, "Three Angels", 14, 6, 13,
            "The Everlasting Gospel",
            "Three angels fly across midheaven proclaiming the everlasting gospel to every nation, announcing Babylon's fall, and declaring blessed those who die in the Lord.",
            "No earthly border can fence out the everlasting gospel. High above falling towers, grace still calls every nation home.",
            "Sweeping luminous midheaven flight", "High sunlit clouds above distant valleys & ruins",
            "Three Luminous Angels", "Everlasting Scroll, Falling City Glow, Turquoise Aura",
            "throne", "light_rays,stars_twinkle,incense_particles",
            "Three bright winged angels glide across midheaven above valleys and a distant fading city glow."
        ),
        hotspots = listOf(
            hs("Everlasting Gospel", "scroll", 0.30f, 0.30f, "Calls all peoples to worship the Creator of heaven, earth, sea, and fountains of waters—echoing Exodus 20:11.", "Scripture"),
            hs("Rest from Their Labours", "star", 0.68f, 0.42f, "Verse 13 delivers the second beatitude of Revelation: 'Blessed are the dead which die in the Lord from henceforth.'", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 44,
        scene = revScene(
            44, "scene_44_rev14_14-20_harvest.webp", 9, "Harvest", 14, 14, 20,
            "The Harvest of the Earth",
            "Seated upon a bright white cloud, one like the Son of man wears a golden crown and holds a sharp sickle as the golden harvest of the earth grows fully ripe.",
            "Patient seasons reach their appointed hour. The wheat is gathered with gentle sovereignty beneath dusk's crimson sky.",
            "Golden autumn twilight", "High cloud above ripe golden wheat fields & dusk vineyards",
            "Crowned Figure on White Cloud", "White Cloud, Golden Crown, Sickle, Ripe Wheat",
            "lampstands", "light_rays,incense_particles,smoke_drift",
            "A crowned figure enthroned upon a luminous white cloud holds a golden sickle over sweeping ripe wheat fields."
        ),
        hotspots = listOf(
            hs("Ripe Grain Harvest", "tree", 0.42f, 0.54f, "Directly echoes Joel 3:13 and Jesus' parable of the wheat and tares (Matthew 13:30).", "Commentary"),
            hs("One Like Son of Man", "star", 0.50f, 0.26f, "Echoes Revelation 1:13 and Daniel 7:13—the sovereign harvester who judges with perfect righteousness.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 45,
        scene = revScene(
            45, "scene_45_rev15_1-8_sea_glass_bowls.webp", 9, "Sea of Glass", 15, 1, 8,
            "Sea of Glass & Seven Golden Bowls",
            "Overcomers stand beside a crystal sea mingled with fire singing the song of Moses and of the Lamb as seven angels emerge from the glory-filled temple holding golden bowls.",
            "Even at the threshold of final justice, heaven pauses to sing the ancient song of deliverance by the sea.",
            "Crystal mirror radiance", "Open heavenly temple overlooking glassy fire-lit sea",
            "Overcomers with Harps, Seven Angels", "Sea of Glass, Harps, Seven Golden Bowls, Temple Smoke",
            "new_creation", "river_shimmer,incense_particles,light_rays",
            "Seven luminous angels holding golden bowls stand before a fire-lit crystal sea and smoke-filled sanctuary doorway."
        ),
        hotspots = listOf(
            hs("Song of Moses & the Lamb", "star", 0.26f, 0.42f, "Unites Exodus 15 (Red Sea rescue) with Christ's cross—one unbroken song of redemption.", "Commentary"),
            hs("Temple Filled with Smoke", "lamp", 0.50f, 0.26f, "Recalls Exodus 40:34 and Isaiah 6:4—signifying the unapproachable glory of God's final justice.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 46,
        scene = revScene(
            46, "scene_46_rev16_1-9_bowls1-4.webp", 10, "Bowls I–IV", 16, 1, 9,
            "The First Four Golden Bowls",
            "Four bowls pour forth across land, sea, rivers, and sun—bringing Exodus-like culmination without partial fractions, affirming that God's judgments are true and righteous.",
            "Where warning trumpets touched a third, the final bowls leave no corner untouched—calling history to honest accounting.",
            "Solemn sweeping storm light", "Coastal ancient landscape under four tilted golden bowls",
            "Four Angels (midheaven)", "Golden Bowls, Copper Sea, Blazing Sun",
            "judgment", "smoke_drift,light_rays,sea_shimmer",
            "Four angels suspended in parting indigo clouds gently tilt glowing golden bowls over hills, sea, rivers, and blazing sun.",
            "Symbolic prophetic judgment imagery presented solemnly without graphic detail."
        ),
        hotspots = listOf(
            hs("Righteous Art Thou", "scroll", 0.34f, 0.34f, "The angel of the waters affirms in verse 5 that God's judgments never bend out of fairness or malice.", "Scripture"),
            hs("Flares of the Sun", "star", 0.66f, 0.24f, "Recalls Malachi 4:1—heat exposing pride when shelter beneath the Lamb is refused.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 47,
        scene = revScene(
            47, "scene_47_rev16_10-16_bowls5-6.webp", 10, "Bowls V–VI", 16, 10, 16,
            "Darkened Throne & Dried Euphrates",
            "The fifth bowl plunges the beast's throne into eclipse darkness; the sixth dries the wide Euphrates riverbed, preparing the valley for the final assembly as Christ whispers: 'Blessed is he that watcheth.'",
            "Earth's proudest throne fades into shadow; its deepest river parts dry. Right in the middle of the storm comes a gentle beatitude: stay awake and keep your garments.",
            "Brooding parched twilight", "Cracked Euphrates riverbed beneath empty dark cliff throne",
            "Empty Throne Silhouette", "Darkened Throne, Dried Euphrates, Eastern Pass",
            "babylon", "smoke_drift,river_shimmer,light_rays",
            "A vast parched Euphrates riverbed winds toward an eastern pass past a darkened empty throne silhouette on a cliff."
        ),
        hotspots = listOf(
            hs("Blessed Is He That Watcheth", "lamp", 0.50f, 0.26f, "Verse 15 breaks into the storm with Revelation's third beatitude: quiet readiness outlives gathering storms.", "Scripture"),
            hs("Dried Euphrates", "river", 0.48f, 0.58f, "Echoes Isaiah 11:15 and Cyrus' historic conquest of ancient Babylon by diverting the Euphrates.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 48,
        scene = revScene(
            48, "scene_48_rev16_17-21_bowl7.webp", 10, "Bowl VII", 16, 17, 21,
            "Seventh Bowl: It Is Done",
            "The seventh bowl pours into the air and a great voice from the throne declares: 'It is done.' Lightning flashes, islands flee, and ancient mountains bow.",
            "Echoing the cross's victorious cry, a single voice declares the old order complete—clearing the horizon for all things new.",
            "Monumental cosmic clearing", "Jagged distant peaks under sapphire lightning break",
            "Angel pouring Seventh Bowl", "Golden Bowl, Sapphire Lightning, Silver Hail",
            "judgment", "light_rays,smoke_drift,stars_twinkle",
            "A golden bowl tilts from a blazing sky break sending sapphire lightning and silver hail over trembling mountain peaks."
        ),
        hotspots = listOf(
            hs("Voice from the Throne", "star", 0.50f, 0.20f, "'It is done!' parallels Jesus' words on Calvary (John 19:30)—accomplishing the final vindication of justice.", "Scripture"),
            hs("Mountains & Islands Fled", "portal", 0.34f, 0.50f, "Anticipates Revelation 20:11 and 21:1, clearing the canvas for a new heaven and new earth.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 49,
        scene = revScene(
            49, "scene_49_rev17_1-6_woman_beast.webp", 11, "Mystery", 17, 1, 6,
            "The Scarlet City on Many Waters",
            "An angel carries John to a desert vista to witness a sober symbolic allegory: imperial splendor clothed in purple and scarlet holding a golden cup above many waters.",
            "All that glitters in Babylon hides emptiness inside a golden cup. Prophetic discernment sees beneath silk and spectacle.",
            "Dignified dark scarlet twilight", "Reflective desert waters beneath brooding purple clouds",
            "Distant Symbolic Silhouette", "Golden Cup, Purple & Scarlet, Many Waters",
            "babylon", "sea_shimmer,smoke_drift,stars_twinkle",
            "A distant purple-and-crimson robed silhouette holds a gleaming golden cup beside a dark seven-headed shadow over twilight waters.",
            "Classical symbolic allegory of corrupt imperial power; dignified and non-explicit."
        ),
        hotspots = listOf(
            hs("Golden Cup", "lamp", 0.36f, 0.38f, "Alludes to Jeremiah 51:7—ancient Babylon portrayed as a golden cup intoxicating the nations.", "Commentary"),
            hs("Many Waters", "river", 0.54f, 0.60f, "Verse 15 defines the waters explicitly: 'peoples, and multitudes, and nations, and tongues.'", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 50,
        scene = revScene(
            50, "scene_50_rev17_7-18_mystery_beast.webp", 11, "Seven Hills", 17, 7, 18,
            "The Lamb Shall Overcome",
            "Standing beside the angel above seven twilight hills, John learns the mystery—culminating in verse 14's unmistakable assurance: the Lamb shall overcome them.",
            "Read past every riddle to the anchor of verse 14: Lord of lords and King of kings—and those with Him are called, and chosen, and faithful.",
            "Dawn breaking above shadowed hills", "Cliffside overlook above seven winding river hills",
            "John, Guiding Angel", "Seven Hills, Winding Waters, Dawn Breakthrough",
            "patmos", "light_rays,river_shimmer,stars_twinkle",
            "John and a luminous guiding angel look out from a dark cliff across seven twilight hills as triumphant dawn light breaks."
        ),
        hotspots = listOf(
            hs("Lord of Lords & King of Kings", "star", 0.54f, 0.24f, "Revelation 17:14 announces the decisive victory long before the final battle begins.", "Scripture"),
            hs("Seven Hills & Waters", "river", 0.44f, 0.54f, "Historically evocative of Rome's seven hills ruling trade routes across Mediterranean peoples.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 51,
        scene = revScene(
            51, "scene_51_rev18_1-8_babylon_fallen.webp", 11, "Fallen", 18, 1, 8,
            "Come Out of Her, My People",
            "A radiant angel lights the earth announcing Babylon's fall, followed by a tender voice from heaven calling God's people out along a shining golden road toward dawn.",
            "Every tower built on pride collapses in ash. Yet right beside the falling walls runs a luminous road leading home.",
            "Embers yielding to golden exit dawn", "Crumbling distant towers beside bright pilgrim road",
            "Mighty Luminous Angel", "Falling Towers, Golden Exit Road, Dawn Rays",
            "babylon", "smoke_drift,light_rays,doorway_glow",
            "A blazing angel illuminates collapsing distant stone towers while a peaceful golden pilgrim road leads outward toward dawn."
        ),
        hotspots = listOf(
            hs("Come Out of Her", "portal", 0.50f, 0.54f, "Directly echoes Isaiah 48:20 and Jeremiah 51:45—a summons to freedom before collapse.", "Scripture"),
            hs("Lightened Earth", "star", 0.50f, 0.22f, "Notice how a single messenger of heaven outshines the entire empire below.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 52,
        scene = revScene(
            52, "scene_52_rev18_9-24_merchants_mourn.webp", 11, "Millstone", 18, 9, 24,
            "The Sinking Millstone",
            "Distant kings and merchants mourn the fading smoke of earthly luxury as a mighty angel casts a great stone like a millstone into the sea—silencing Babylon forever.",
            "Luxury fades like harbor smoke; a heavy millstone sinks beneath silver foam. What endures is only what is built on Christ.",
            "Melancholy twilight harbor calm", "Cliff overlooking harbor ships & sinking millstone",
            "Silhouetted Watchers, Merchant Ships", "Merchant Ships, Sinking Millstone, Fading Smoke",
            "patmos", "sea_shimmer,smoke_drift,stars_twinkle",
            "Ancient ships drift quietly past fading coastal smoke while a carved stone millstone plunges into silver harbor splash arcs."
        ),
        hotspots = listOf(
            hs("Great Millstone", "river", 0.50f, 0.56f, "Echoes Jeremiah 51:63–64, where a stone tied to a scroll sinks in the Euphrates symbolizing permanent fall.", "Commentary"),
            hs("Silent Harbor Ships", "lamp", 0.28f, 0.40f, "Verses 11–13 list twenty-eight luxuries ending with 'the souls of men'—a sober critique of exploiting human lives.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 53,
        scene = revScene(
            53, "scene_53_rev19_1-5_hallelujah.webp", 12, "Alleluia", 19, 1, 5,
            "Heaven's Great Chorus",
            "After the lament on the harbor cliff comes heaven's roaring chorus: 'Alleluia; Salvation, and glory, and honour, and power, unto the Lord our God.'",
            "Every lament in the story yields at last to Alleluia. High above the fading curl of twilight smoke, countless voices lift praise without end.",
            "Soaring golden jubilee", "Concentric vaulted cloud choirs under starlit zenith",
            "Celestial Choirs & Elders", "Golden Chorus Rays, Pearl Zenith, Fading Smoke",
            "throne", "light_rays,incense_particles,stars_twinkle",
            "Vast concentric heavenly choirs lift golden rays of light upward toward a radiant pearl zenith as faint smoke fades far below."
        ),
        hotspots = listOf(
            hs("Fourfold Alleluia", "star", 0.50f, 0.26f, "The only chapter in the New Testament containing the Hebrew word 'Hallelujah'—'Praise the LORD!'", "Commentary"),
            hs("Fading Smoke Below", "portal", 0.50f, 0.62f, "The darkness of chapter 18 recedes completely into memory as praise fills the cosmos.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 54,
        scene = revScene(
            54, "scene_54_rev19_6-10_marriage_lamb.webp", 12, "Marriage", 19, 6, 10,
            "The Marriage Supper of the Lamb",
            "Like the voice of many waters rings the joy: the marriage of the Lamb is come! His bride is arrayed in fine white linen, clean and white—the righteousness of saints.",
            "Here is the fourth beatitude of Revelation: blessed are they who are called unto the marriage supper. Every pilgrim seat is already laid in candlelight.",
            "Luminous sanctuary feast & peace", "Alabaster marble banquet hall opening to dawn sky",
            "Radiant Linen Table & Candlelight", "White Linen, Golden Candles, Pearl Arches",
            "new_jerusalem", "doorway_glow,lamp_flicker,incense_particles",
            "A grand candlelit alabaster banquet hall draped in luminous white linen opens onto a starry pearl dawn sky."
        ),
        hotspots = listOf(
            hs("Fine Linen, Clean & White", "star", 0.50f, 0.42f, "Verse 8 explains the symbol directly: 'the fine linen is the righteousness of saints.'", "Scripture"),
            hs("Spirit of Prophecy", "scroll", 0.72f, 0.30f, "When John bows to the angel, he is gently redirected: 'Worship God: for the testimony of Jesus is the spirit of prophecy.'", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 55,
        scene = revScene(
            55, "scene_55_rev19_11-16_king_white_horse.webp", 12, "Faithful & True", 19, 11, 16,
            "King of Kings on the White Horse",
            "Heaven opens and behold a white horse: He that sits upon him is called Faithful and True, wearing many crowns, followed peacefully by the armies of heaven in fine white linen.",
            "No longer veiled in patmos exile, the heavens part wide. The King rides not to conquer with borrowed strength, but as the living Word of God.",
            "Blazing royal majesty", "Opened starry heavens parting to pure golden glory",
            "Faithful & True King, Heavenly Host", "White Horse, Many Crowns, Crimson Cloak, Open Heavens",
            "throne", "light_rays,doorway_glow,stars_twinkle",
            "The starry sky opens wide revealing a noble crowned King in crimson cloak on a pure white stallion followed by white-robed hosts."
        ),
        hotspots = listOf(
            hs("Many Crowns", "star", 0.50f, 0.24f, "Unlike the beast's limited ten diadems, the returning King wears 'many crowns'—uncontested authority over all realms.", "Commentary"),
            hs("The Word of God", "scroll", 0.32f, 0.44f, "Echoes John 1:1 and Isaiah 63:1–3—the Word who spoke light now returns in radiant faithfulness.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 56,
        scene = revScene(
            56, "scene_56_rev19_17-21_armageddon_victory.webp", 12, "Victory", 19, 17, 21,
            "Light Disperses the Valley",
            "An angel stands serenely in the sun as pure radiant victory disperses the opposing beast and false prophet—ending their deception peacefully with the breath of truth.",
            "Notice there is no desperate clash of arms. Against the blinding brightness of sunrise, shadow simply dissolves.",
            "Radiant dawn triumph over quiet valley", "Sunlit valley where golden beams clear dark clouds",
            "Angel in the Sun", "Rising Sun, Dispersing Clouds, Victory Beams",
            "lampstands", "light_rays,stars_twinkle,smoke_drift",
            "A luminous angel framed against the radiant sun sends pure golden beams dispersing receding dark clouds over a quiet valley.",
            "Symbolic victory of light over darkness presented peacefully without graphic violence."
        ),
        hotspots = listOf(
            hs("Angel Standing in the Sun", "star", 0.50f, 0.26f, "Evokes Malachi 4:2—the Sun of righteousness rising with healing and decisive justice.", "Commentary"),
            hs("Deception Ended", "portal", 0.34f, 0.54f, "Both the beast and false prophet are removed together, clearing the path for peace.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 57,
        scene = revScene(
            57, "scene_57_rev20_1-3_dragon_bound.webp", 13, "Bound", 20, 1, 3,
            "The Key & the Golden Chain",
            "An angel descends from heaven holding the key of the bottomless pit and a great chain, binding the dragon for a thousand years so the nations shall not be deceived.",
            "A single heavenly messenger needs no army—only one key and one golden chain to restrain the ancient accuser.",
            "Solemn quiet mastery of light", "Circular chasm portal beneath starry midnight beam",
            "Angel with Key & Chain", "Golden Key, Heavy Chain, Sealed Portal",
            "patmos", "doorway_glow,light_rays,stars_twinkle",
            "A winged angel descends in white-gold light holding a giant gleaming key and golden chain above a sealed stone portal."
        ),
        hotspots = listOf(
            hs("Key & Great Chain", "portal", 0.50f, 0.34f, "Reaffirms Revelation 1:18: every lock in creation belongs to heaven's authorized stewardship.", "Commentary"),
            hs("Seal Over the Abyss", "ring", 0.50f, 0.56f, "Recalls Daniel 6:17—a sealed restraint ensuring lasting peace for the nations.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 58,
        scene = revScene(
            58, "scene_58_rev20_4-6_first_resurrection.webp", 13, "Thrones", 20, 4, 6,
            "The First Resurrection",
            "Thrones are set on a peaceful sapphire ridge. Blessed and holy is he that hath part in the first resurrection—priests of God and of Christ, reigning in quiet peace.",
            "Remember the waiting martyrs under the altar in chapter 6? Now they sit enthroned at sunrise—the fifth beatitude of Revelation fulfilled.",
            "Tranquil sapphire dawn majesty", "High mountain ridge lined with gilded thrones",
            "White-Robed Saints", "Circle of Thrones, Sapphire Dawn, White Robes",
            "throne", "light_rays,stars_twinkle,incense_particles",
            "A semicircle of glowing gilded thrones holds peaceful white-robed saints atop a sapphire dawn mountain ridge."
        ),
        hotspots = listOf(
            hs("Thrones of Judgment", "star", 0.50f, 0.38f, "Directly echoes Daniel 7:22—judgment is given at last to the saints of the Most High.", "Commentary"),
            hs("Blessed and Holy", "lamp", 0.28f, 0.50f, "Revelation's fifth beatitude promises that the second death holds no power over those raised with Christ.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 59,
        scene = revScene(
            59, "scene_59_rev20_7-10_gog_magog.webp", 13, "Sanctuary", 20, 7, 10,
            "The Beloved City Protected",
            "When final rebellion surrounds the camp of the saints and the beloved city across the distant horizon, purifying fire falls swiftly from God out of heaven—ending deception forever.",
            "Even surrounded by shadowed horizons, the beloved city never panics. One silent column of light descends from above and peace endures forever.",
            "Stark stillness & protective fire", "Hilltop sanctuary city encircled by distant twilight valley",
            "Sanctuary City (distant)", "Hilltop City, Purifying Pillar of Fire, Starry Sky",
            "judgment", "light_rays,smoke_drift,stars_twinkle",
            "A glowing hilltop sanctuary city stands untouched beneath a towering purifying pillar of golden-white light from heaven.",
            "Symbolic portrayal of final deliverance; serene wide shot without graphic violence."
        ),
        hotspots = listOf(
            hs("The Beloved City", "portal", 0.50f, 0.50f, "Echoes Ezekiel 38–39, assuring pilgrims that God personally guards His dwelling among His people.", "Commentary"),
            hs("Fire from Heaven", "star", 0.50f, 0.22f, "Swift and decisive—evil collapses instantly at the word of God without prolonged warfare.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 60,
        scene = revScene(
            60, "scene_60_rev20_11-15_white_throne.webp", 13, "White Throne", 20, 11, 15,
            "The Great White Throne",
            "Earth and heaven flee before the dazzling purity of the Great White Throne. Books are opened—and another book, the book of life—before death and hell are ended forever.",
            "Pure white pearl light, absolute truth, and open books. At last, sorrow, injustice, and death itself are cast behind us forever.",
            "Infinite awe & crystalline stillness", "Endless sapphire stillness around monumental white throne",
            "The Great White Throne", "Pearl Throne, Open Books, Book of Life",
            "new_creation", "light_rays,doorway_glow,stars_twinkle",
            "A colossal radiant pearl-white throne glows above endless cosmic stillness flanked by glowing open blank books."
        ),
        hotspots = listOf(
            hs("The Book of Life", "scroll", 0.50f, 0.52f, "Echoes Daniel 7:10 and Exodus 32:32—destiny anchored ultimately in grace written in the Lamb's book.", "Scripture"),
            hs("Death Cast Away", "star", 0.50f, 0.24f, "Fulfills 1 Corinthians 15:26: 'The last enemy that shall be destroyed is death.'", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 61,
        scene = revScene(
            61, "scene_61_rev21_1-8_new_heaven_earth.webp", 14, "New Creation", 21, 1, 8,
            "A New Heaven & a New Earth",
            "The former things pass away, and there is no more sea. The holy city descends from heaven like a bride adorned as a tender voice vows: God Himself shall wipe away all tears.",
            "Take a deep breath. Every storm of Patmos has vanished. The dwelling of God is now with humanity—death, sorrow, crying, and pain gone forever.",
            "Fresh radiant sunrise renewal", "Lush sunlit valley meadow beneath descending pearl city",
            "Descending New Jerusalem", "No More Sea, Descending City, Radiant New Dawn",
            "new_creation", "light_rays,doorway_glow,river_shimmer",
            "A luminous pearl-and-gold city descends softly over a lush sunlit meadow valley with no dark sea beneath a dawn sky."
        ),
        hotspots = listOf(
            hs("No More Sea", "river", 0.30f, 0.54f, "Throughout Revelation, the restless sea signified exile and chaos—now completely replaced by settled peace.", "Commentary"),
            hs("All Tears Wiped Away", "star", 0.50f, 0.28f, "Quotes Isaiah 25:8 and 65:17—the tenderest promise of the pilgrimage fulfilled face to face.", "Scripture")
        )
    ),
    SeedSceneDef(
        key = 62,
        scene = revScene(
            62, "scene_62_rev21_9-21_city_gates_walls.webp", 15, "Pearl Gates", 21, 9, 21,
            "Gates of Pearl & Gemstone Walls",
            "Carried to a great and high mountain, John gazes upon the translucent crystal-jasper city resting on twelve glowing gemstone foundations entered through twelve single pearls.",
            "Every sorrow shaped a pearl; every covenant tribe names a gate. Twelve gemstones blaze like a rainbow anchoring the city that can never fall.",
            "Iridescent gemstone dawn", "High sunrise mountain peak cradling translucent city",
            "John, Guiding Angel (implied)", "Crystal-Jasper Wall, Pearl Gates, Twelve Gemstones",
            "new_jerusalem", "doorway_glow,light_rays,stars_twinkle",
            "The translucent crystal-jasper New Jerusalem gleams atop a sunrise mountain with iridescent pearl gates and multicolored gemstone foundations."
        ),
        hotspots = listOf(
            hs("Twelve Gemstone Foundations", "star", 0.34f, 0.52f, "Echoes the high priest's breastplate (Exodus 28:17–21) and Isaiah 54:11—every apostle's witness set in eternal light.", "Commentary", "DETOUR"),
            hs("Gates of Single Pearl", "portal", 0.54f, 0.40f, "Each gate is carved from one luminous pearl—honoring beauty born of endurance.", "Commentary")
        ),
        detours = listOf(
            detourDef(
                "Ezekiel's Mountain City", "Ezekiel", "A very high mountain bathed in dawn",
                "Ezekiel", 48, 30, 48, 35, "new_jerusalem", "NEW_JERUSALEM",
                "Twelve gates bear the tribes of Israel, and the city's name is forever: The LORD is there.",
                "Twelve gates, High mountain, God's presence",
                "Ezekiel closed his entire prophecy with this same city name—The LORD is there.",
                "Strong Textual: Revelation 21:12–13 directly echoes Ezekiel 48:30–35.",
                "Strong Textual", "Doorway of Light", "Luminous city gates glowing softly atop a sunrise mountain."
            )
        )
    ),
    SeedSceneDef(
        key = 63,
        scene = revScene(
            63, "scene_63_rev21_22-27_glory_city.webp", 15, "Glory Light", 21, 22, 27,
            "No Temple, No Night",
            "No temple stands inside, for the Lord God Almighty and the Lamb are the temple. No sun or moon is needed, and its pearly gates stand open eternally—there shall be no night there.",
            "Walk straight down the avenue of gold. No lock bars these pearl gates; no sunset dims the warm white glory shining from the Lamb.",
            "Welcoming eternal golden stillness", "Golden avenue entering eternally open pearl gates",
            "Pilgrim road into the city", "Open Pearl Gates, Golden Avenue, Unsetting Glory",
            "new_jerusalem", "doorway_glow,light_rays,incense_particles",
            "A peaceful golden-stone avenue leads straight through eternally open iridescent pearl gates glowing brightly from within under a calm starry sky."
        ),
        hotspots = listOf(
            hs("The Lamb Is the Light", "star", 0.50f, 0.30f, "Quotes Isaiah 60:19—the sun and moon are surpassed by uncreated glory shining from within.", "Scripture"),
            hs("Gates Never Shut", "portal", 0.50f, 0.50f, "In ancient cities, gates locked at dusk for fear; here eternal peace leaves every entrance wide open.", "Commentary")
        )
    ),
    SeedSceneDef(
        key = 64,
        scene = revScene(
            64, "scene_64_rev22_1-21_river_come.webp", 16, "River of Life", 22, 1, 21,
            "River of Life & Morning Star",
            "A crystal river of water of life flows from the throne through the blossoming tree of life whose leaves heal the nations. The Spirit and the bride say, Come. Amen. Even so, come, Lord Jesus.",
            "Your pilgrimage has reached home. Eden is restored, exile is ended, the Morning Star shines bright, and grace abides with you all. Amen.",
            "Serene eternal morning radiance", "Golden promenade beside crystal river & fruiting trees",
            "The Throne, Tree of Life, Morning Star", "River of Life, Tree of Life, Morning Star, Healing Leaves",
            "new_jerusalem", "river_shimmer,light_rays,stars_twinkle",
            "A crystal turquoise River of Life flows from a glowing golden throne between fruiting Trees of Life beneath the brilliant Morning Star."
        ),
        hotspots = listOf(
            hs("River of Water of Life", "river", 0.50f, 0.56f, "Unites Genesis 2:10, Ezekiel 47:1–12, and Psalm 46:4—living water flowing clear as crystal straight from the throne.", "Commentary", "DETOUR"),
            hs("Tree of Life & Healing Leaves", "tree", 0.24f, 0.42f, "Bearing twelve manner of fruits for every season; its leaves are explicitly 'for the healing of the nations.'", "Scripture"),
            hs("Bright and Morning Star", "star", 0.50f, 0.18f, "Verse 16: 'I am the root and the offspring of David, and the bright and morning star.' Verse 21 closes the entire Bible in grace.", "Scripture")
        ),
        detours = listOf(
            detourDef(
                "Ezekiel's Healing River", "Ezekiel", "Threshold of the temple as waters flow eastward",
                "Ezekiel", 47, 1, 47, 12, "new_creation", "NEW_JERUSALEM",
                "Living waters deepen from ankle to swimming river, bearing fruit every month with leaves for medicine.",
                "Living river, Fruit every month, Healing leaves",
                "Watch the trickle beneath Ezekiel's threshold widen into the eternal turquoise river of the New Jerusalem.",
                "Direct Textual: Revelation 22:1–2 directly fulfills Ezekiel 47:1–12.",
                "Direct Quotation", "River", "Crystal turquoise river lined with lush trees beneath morning sun."
            )
        )
    )
)
