package com.example.game

/**
 * Saved local knight profile for family/friends Pass & Play and party tournaments.
 * Serialized cleanly into DataStore without extra JSON dependencies.
 */
data class SavedLocalKnight(
    val id: String,
    val name: String,
    val motto: String,
    val trait: KnightTrait,
    val coatOfArms: CoatOfArms,
    val wins: Int = 0,
    val losses: Int = 0,
) {
    fun toKnightProfile(): KnightProfile {
        val baseH = coatOfArms.primary.toBaseHeraldry()
        val baseP = coatOfArms.division.toBasePattern()
        return KnightProfile(
            id = id,
            name = name,
            heraldry = baseH,
            isHuman = true,
            pattern = baseP,
            motto = motto,
            trait = trait,
            coatOfArms = coatOfArms,
        )
    }

    fun encode(): String {
        val safeName = name.replace("~", " ").replace(";", " ").trim().take(24)
        val safeMotto = motto.replace("~", " ").replace(";", " ").trim().take(48)
        return listOf(
            id,
            safeName,
            safeMotto,
            trait.id,
            coatOfArms.encode(),
            wins.toString(),
            losses.toString(),
        ).joinToString("~")
    }

    companion object {
        fun decode(raw: String): SavedLocalKnight? {
            val parts = raw.split("~")
            if (parts.size < 5) return null
            val arms = CoatOfArms.decode(parts[4])
            return SavedLocalKnight(
                id = parts[0].ifBlank { return null },
                name = parts[1].ifBlank { arms.primary.toBaseHeraldry().defaultName },
                motto = parts[2],
                trait = KnightTrait.fromId(parts[3]),
                coatOfArms = arms,
                wins = parts.getOrNull(5)?.toIntOrNull() ?: 0,
                losses = parts.getOrNull(6)?.toIntOrNull() ?: 0,
            )
        }

        fun encodeList(list: List<SavedLocalKnight>): String =
            list.take(12).joinToString(";") { it.encode() }

        fun decodeList(raw: String?): List<SavedLocalKnight> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(";").mapNotNull { decode(it) }
        }
    }
}
