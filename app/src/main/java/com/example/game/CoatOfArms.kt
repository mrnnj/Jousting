package com.example.game

import androidx.compose.ui.graphics.Color

enum class ShieldShape(val id: String, val label: String) {
    HEATER("heater", "Heater"),
    TOURNAMENT("tournament", "Targe"),
    KITE("kite", "Kite"),
    ROUND("round", "Buckler"),
    PAVISE("pavise", "Pavise"),
    LOZENGE("lozenge", "Lozenge");

    companion object {
        fun fromId(raw: String?): ShieldShape =
            entries.firstOrNull { it.id == raw } ?: HEATER
    }
}

enum class HeraldicTincture(val id: String, val label: String, val hex: Long) {
    CRIMSON("crimson", "Gules Red", 0xFF9E1F24),
    SAPPHIRE("sapphire", "Azure Blue", 0xFF1A4378),
    GOLD("gold", "Or Gold", 0xFFB88618),
    SABLE("sable", "Sable Black", 0xFF282422),
    EMERALD("emerald", "Vert Green", 0xFF1F5D40),
    PURPLE("purple", "Purpure", 0xFF53286B),
    BURGUNDY("burgundy", "Murrey", 0xFF661A2E),
    STEEL("steel", "Cendrée", 0xFF4A5563);

    val color: Color get() = Color(hex)

    fun toBaseHeraldry(): KnightHeraldry = when (this) {
        CRIMSON, BURGUNDY -> KnightHeraldry.CRIMSON
        SAPPHIRE, EMERALD, STEEL -> KnightHeraldry.SAPPHIRE
        GOLD -> KnightHeraldry.GOLD
        SABLE, PURPLE -> KnightHeraldry.SABLE
    }

    companion object {
        fun fromId(raw: String?): HeraldicTincture =
            entries.firstOrNull { it.id == raw } ?: CRIMSON

        fun fromHeraldry(h: KnightHeraldry): HeraldicTincture = when (h) {
            KnightHeraldry.CRIMSON -> CRIMSON
            KnightHeraldry.SAPPHIRE -> SAPPHIRE
            KnightHeraldry.GOLD -> GOLD
            KnightHeraldry.SABLE -> SABLE
        }
    }
}

enum class TrimMetal(val id: String, val label: String, val hex: Long, val highlightHex: Long) {
    GOLD("gold", "Gilded Gold", 0xFFD2A33A, 0xFFFFE7A3),
    SILVER("silver", "Polished Silver", 0xFFBFC8D2, 0xFFF2F6FA),
    IVORY("ivory", "Pearl Ivory", 0xFFEAE1CE, 0xFFFFFBF2),
    BRONZE("bronze", "Aged Bronze", 0xFFB27545, 0xFFE5B486),
    IRON("iron", "Dark Iron", 0xFF3F3D40, 0xFF7B777F),
    CRIMSON("crimson", "Ruby Enamel", 0xFFA6262C, 0xFFE2666A);

    val color: Color get() = Color(hex)
    val highlightColor: Color get() = Color(highlightHex)

    companion object {
        fun fromId(raw: String?): TrimMetal =
            entries.firstOrNull { it.id == raw } ?: GOLD
    }
}

enum class FieldDivision(val id: String, val label: String) {
    STRIPE("stripe", "Pale"),
    QUARTERED("quartered", "Quartered"),
    CHEVRON("chevron", "Chevron"),
    CROSS("cross", "Cross"),
    HALVED("halved", "Per Pale"),
    BEND("bend", "Bend"),
    SALTIRE("saltire", "Saltire"),
    CHEQUY("chequy", "Checkered");

    fun toBasePattern(): ShieldPattern = when (this) {
        STRIPE, BEND -> ShieldPattern.STRIPE
        QUARTERED, CHEQUY -> ShieldPattern.QUARTERED
        CHEVRON -> ShieldPattern.CHEVRON
        CROSS, SALTIRE -> ShieldPattern.CROSS
        HALVED -> ShieldPattern.HALVED
    }

    companion object {
        fun fromId(raw: String?): FieldDivision =
            entries.firstOrNull { it.id == raw } ?: QUARTERED

        fun fromPattern(p: ShieldPattern): FieldDivision = when (p) {
            ShieldPattern.STRIPE -> STRIPE
            ShieldPattern.QUARTERED -> QUARTERED
            ShieldPattern.CHEVRON -> CHEVRON
            ShieldPattern.CROSS -> CROSS
            ShieldPattern.HALVED -> HALVED
        }
    }
}

enum class HeraldicCharge(val id: String, val label: String) {
    NONE("none", "Plain"),
    CROWN("crown", "Crown"),
    FLEUR("fleur", "Fleur-de-lis"),
    SWORDS("swords", "Crossed Blades"),
    SUN("sun", "Sunburst"),
    STAR("star", "North Star"),
    TOWER("tower", "Keep Tower"),
    LION("lion", "Lion Crest"),
    ROSE("rose", "Tudor Rose"),
    WINGS("wings", "Eagle Wings");

    companion object {
        fun fromId(raw: String?): HeraldicCharge =
            entries.firstOrNull { it.id == raw } ?: CROWN
    }
}

enum class ShieldFinish(val id: String, val label: String) {
    ENAMEL("enamel", "Gloss Enamel"),
    GILDED("gilded", "Royal Gilded"),
    WEATHERED("weathered", "Battle-Worn");

    companion object {
        fun fromId(raw: String?): ShieldFinish =
            entries.firstOrNull { it.id == raw } ?: ENAMEL
    }
}

data class CoatOfArms(
    val shape: ShieldShape = ShieldShape.HEATER,
    val primary: HeraldicTincture = HeraldicTincture.CRIMSON,
    val secondary: HeraldicTincture = HeraldicTincture.SABLE,
    val trim: TrimMetal = TrimMetal.GOLD,
    val division: FieldDivision = FieldDivision.QUARTERED,
    val charge: HeraldicCharge = HeraldicCharge.CROWN,
    val finish: ShieldFinish = ShieldFinish.GILDED,
) {
    fun encode(): String = listOf(
        shape.id,
        primary.id,
        secondary.id,
        trim.id,
        division.id,
        charge.id,
        finish.id,
    ).joinToString("|")

    companion object {
        fun defaultFor(
            heraldry: KnightHeraldry,
            pattern: ShieldPattern = ShieldPattern.QUARTERED,
            charge: HeraldicCharge? = null,
        ): CoatOfArms {
            val pri = HeraldicTincture.fromHeraldry(heraldry)
            val sec = when (heraldry) {
                KnightHeraldry.CRIMSON -> HeraldicTincture.SABLE
                KnightHeraldry.SAPPHIRE -> HeraldicTincture.STEEL
                KnightHeraldry.GOLD -> HeraldicTincture.SAPPHIRE
                KnightHeraldry.SABLE -> HeraldicTincture.BURGUNDY
            }
            val trim = when (heraldry) {
                KnightHeraldry.CRIMSON -> TrimMetal.GOLD
                KnightHeraldry.SAPPHIRE -> TrimMetal.SILVER
                KnightHeraldry.GOLD -> TrimMetal.GOLD
                KnightHeraldry.SABLE -> TrimMetal.BRONZE
            }
            val autoCharge = charge ?: when (heraldry) {
                KnightHeraldry.CRIMSON -> HeraldicCharge.LION
                KnightHeraldry.SAPPHIRE -> HeraldicCharge.FLEUR
                KnightHeraldry.GOLD -> HeraldicCharge.SUN
                KnightHeraldry.SABLE -> HeraldicCharge.SWORDS
            }
            return CoatOfArms(
                shape = ShieldShape.HEATER,
                primary = pri,
                secondary = sec,
                trim = trim,
                division = FieldDivision.fromPattern(pattern),
                charge = autoCharge,
                finish = ShieldFinish.ENAMEL,
            )
        }

        fun decode(
            raw: String?,
            fallbackHeraldry: KnightHeraldry = KnightHeraldry.CRIMSON,
            fallbackPattern: ShieldPattern = ShieldPattern.QUARTERED,
        ): CoatOfArms {
            if (raw.isNullOrBlank()) return defaultFor(fallbackHeraldry, fallbackPattern)
            val parts = raw.split("|")
            if (parts.size < 7) return defaultFor(fallbackHeraldry, fallbackPattern)
            return CoatOfArms(
                shape = ShieldShape.fromId(parts[0]),
                primary = HeraldicTincture.fromId(parts[1]),
                secondary = HeraldicTincture.fromId(parts[2]),
                trim = TrimMetal.fromId(parts[3]),
                division = FieldDivision.fromId(parts[4]),
                charge = HeraldicCharge.fromId(parts[5]),
                finish = ShieldFinish.fromId(parts[6]),
            )
        }
    }
}
