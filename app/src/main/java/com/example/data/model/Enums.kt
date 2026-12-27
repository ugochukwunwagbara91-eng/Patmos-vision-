package com.example.data.model

enum class AppMode(val displayName: String, val subtitle: String) {
    READ("READ", "Full passage, minimal motion"),
    WALK("WALK", "Interactive visual pilgrimage"),
    WATCH("WATCH", "Guided narration auto-advance")
}

enum class SceneStatus(val displayName: String) {
    DRAFT("Draft"),
    AUTO_GENERATED("Auto-Generated"),
    CREATOR_EDITED("Creator-Edited"),
    APPROVED("Approved"),
    PUBLISHED("Published"),
    ARCHIVED("Archived");

    companion object {
        fun fromString(value: String): SceneStatus =
            entries.firstOrNull { it.name.equals(value, true) || it.displayName.equals(value, true) } ?: DRAFT
    }
}

enum class VisualStyle(val displayName: String, val description: String) {
    CINEMATIC_EPIC("Cinematic Biblical Epic", "Deep midnight contrast, radiant gold shafts, sweeping horizon depth."),
    CLASSICAL_SACRED("Classical Sacred Painting", "Museum oil glaze, warm ivory highlights, antique bronze shadows."),
    SYMBOLIC_SURREALISM("Symbolic Surrealism", "Luminous geometric rings, ethereal floating symbols, violet haze."),
    DARK_MANUSCRIPT("Dark Illuminated Manuscript", "Obsidian vellum, gilded gold borders, crisp silver filigree."),
    HISTORICAL_REALISM("Historical Realism", "Grounded Aegean limestone, linen ivory, weathered bronze, calm sea."),
    ETHEREAL_HEAVENLY("Ethereal Heavenly Vision", "Translucent azure, pearl white glow, emerald rainbow light."),
    WATERCOLOR_PROPHETIC("Watercolor Prophetic", "Soft mineral washes, gentle dawn gradients, diffused edges."),
    ANCIENT_MIDDLE_EASTERN("Ancient Middle Eastern", "Sandstone ochre, cedar brown, hammered brass, twilight indigo.");

    companion object {
        fun fromString(value: String): VisualStyle =
            entries.firstOrNull { it.name.equals(value, true) || it.displayName.equals(value, true) } ?: CLASSICAL_SACRED
    }
}

enum class ContentLabel(val displayName: String) {
    SCRIPTURE("Scripture"),
    CREATOR_NARRATION("Creator Narration"),
    COMMENTARY("Commentary"),
    INTERPRETATION("Interpretation"),
    USER_NOTES("User Notes"),
    AUTO_SUGGESTION("Auto Suggestion"),
    PROCEDURAL_VISUAL("Procedural Visual")
}

enum class ConnectionType(val displayName: String) {
    DIRECT_QUOTATION("Direct Quotation"),
    STRONG_TEXTUAL("Strong Textual"),
    SHARED_IMAGERY("Shared Imagery"),
    SHARED_SYMBOL("Shared Symbol"),
    THEMATIC("Thematic"),
    TRADITIONAL("Traditional"),
    CREATOR_INTERPRETATION("Creator Interpretation"),
    DEBATED("Debated");

    companion object {
        fun fromString(value: String): ConnectionType =
            entries.firstOrNull { it.name.equals(value, true) || it.displayName.equals(value, true) } ?: THEMATIC
    }
}

enum class DetourPortalType(val displayName: String) {
    DOORWAY_OF_LIGHT("Doorway of Light"),
    OPEN_SCROLL("Open Scroll"),
    GLOWING_SYMBOL("Glowing Symbol"),
    RIVER("River"),
    CLOUD("Cloud"),
    LAMPSTAND("Lampstand"),
    STAR_PORTAL("Star Portal");

    companion object {
        fun fromString(value: String): DetourPortalType =
            entries.firstOrNull { it.name.equals(value, true) || it.displayName.equals(value, true) } ?: DOORWAY_OF_LIGHT
    }
}

enum class SceneArtworkKey(val displayName: String, val isBundledPainting: Boolean) {
    PATMOS("Isle of Patmos Painting", true),
    THRONE("Heavenly Throne Painting", true),
    JUDGMENT("Prophetic Storm Painting", true),
    NEW_JERUSALEM("New Jerusalem Painting", true),
    PROCEDURAL("Procedural Visual", false);

    companion object {
        fun fromString(value: String): SceneArtworkKey =
            entries.firstOrNull { it.name.equals(value, true) } ?: PROCEDURAL
    }
}

enum class HotspotTargetType(val displayName: String) {
    SYMBOL("Symbol"),
    DETOUR("Detour"),
    NOTE("Note"),
    INFO("Info"),
    PATH("Path");

    companion object {
        fun fromString(value: String): HotspotTargetType =
            entries.firstOrNull { it.name.equals(value, true) } ?: SYMBOL
    }
}
