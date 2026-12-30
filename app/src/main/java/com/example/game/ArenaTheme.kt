package com.example.game

import androidx.compose.ui.graphics.Color

enum class WeatherKind { NONE, RAIN, SNOW, LEAVES, EMBERS, GOLD_MOTES }

enum class ArenaTheme(
    val id: String,
    val label: String,
    val subtitle: String,
    val frameDarkHex: Long,
    val frameAccentHex: Long,
    val turfTopHex: Long,
    val turfBottomHex: Long,
    val laneLightHex: Long,
    val laneDarkHex: Long,
    val sandTrackHex: Long,
    val sunlightTopHex: Long,
    val skyTintHex: Long,
    val weather: WeatherKind,
) {
    ROYAL_LISTS(
        id = "royal",
        label = "Royal Lists",
        subtitle = "Sunlit mowed turf & golden pavilions",
        frameDarkHex = 0xFF3A271B,
        frameAccentHex = 0xFFD2A33A,
        turfTopHex = 0xFF537B3E,
        turfBottomHex = 0xFF3A5A2B,
        laneLightHex = 0xFF7B9957,
        laneDarkHex = 0xFF6B8A49,
        sandTrackHex = 0xFFD1BFA0,
        sunlightTopHex = 0x30FFEBB8,
        skyTintHex = 0xFF2B4631,
        weather = WeatherKind.NONE,
    ),
    SUNSET_KEEP(
        id = "sunset",
        label = "Sunset Keep",
        subtitle = "Amber dusk & flickering corner braziers",
        frameDarkHex = 0xFF2B1814,
        frameAccentHex = 0xFFF29D4B,
        turfTopHex = 0xFF5E5631,
        turfBottomHex = 0xFF332D1F,
        laneLightHex = 0xFF7C6B43,
        laneDarkHex = 0xFF665635,
        sandTrackHex = 0xFFD2A679,
        sunlightTopHex = 0x42FF9E44,
        skyTintHex = 0xFF47251F,
        weather = WeatherKind.EMBERS,
    ),
    HIGHLAND_RAIN(
        id = "rain",
        label = "Highland Rain",
        subtitle = "Stormy skies & rain-slicked lists",
        frameDarkHex = 0xFF202529,
        frameAccentHex = 0xFF9EB1C2,
        turfTopHex = 0xFF354F3D,
        turfBottomHex = 0xFF223328,
        laneLightHex = 0xFF4A644F,
        laneDarkHex = 0xFF3D5241,
        sandTrackHex = 0xFF8C7E6A,
        sunlightTopHex = 0x26AFCBE0,
        skyTintHex = 0xFF1E2B33,
        weather = WeatherKind.RAIN,
    ),
    WINTER_FROST(
        id = "winter",
        label = "Winter Frost",
        subtitle = "Snow-dusted timber & gentle flurries",
        frameDarkHex = 0xFF282E36,
        frameAccentHex = 0xFFCDE4F5,
        turfTopHex = 0xFF8DA2AD,
        turfBottomHex = 0xFF607480,
        laneLightHex = 0xFFB8CAD4,
        laneDarkHex = 0xFF9EB3BF,
        sandTrackHex = 0xFFDDE6EB,
        sunlightTopHex = 0x38FFFFFF,
        skyTintHex = 0xFF4B5E6B,
        weather = WeatherKind.SNOW,
    ),
    AUTUMN_TOURNEY(
        id = "autumn",
        label = "Autumn Tourney",
        subtitle = "Russet meadows & drifting gold leaves",
        frameDarkHex = 0xFF361F17,
        frameAccentHex = 0xFFE39E4D,
        turfTopHex = 0xFF7B6334,
        turfBottomHex = 0xFF4E3A20,
        laneLightHex = 0xFF9D7E46,
        laneDarkHex = 0xFF836636,
        sandTrackHex = 0xFFDAB98A,
        sunlightTopHex = 0x36FFC56B,
        skyTintHex = 0xFF4A2E1A,
        weather = WeatherKind.LEAVES,
    ),
    IMPERIAL_PAVILION(
        id = "imperial",
        label = "Imperial",
        subtitle = "Royal velvet, gilded marble & golden motes",
        frameDarkHex = 0xFF1F1229,
        frameAccentHex = 0xFFFFDF73,
        turfTopHex = 0xFF3E3156,
        turfBottomHex = 0xFF231936,
        laneLightHex = 0xFF5A4878,
        laneDarkHex = 0xFF4A3A63,
        sandTrackHex = 0xFFE6D5B0,
        sunlightTopHex = 0x45FFE88A,
        skyTintHex = 0xFF29193D,
        weather = WeatherKind.GOLD_MOTES,
    );

    val frameDark: Color get() = Color(frameDarkHex)
    val frameAccent: Color get() = Color(frameAccentHex)
    val turfTop: Color get() = Color(turfTopHex)
    val turfBottom: Color get() = Color(turfBottomHex)
    val laneLight: Color get() = Color(laneLightHex)
    val laneDark: Color get() = Color(laneDarkHex)
    val sandTrack: Color get() = Color(sandTrackHex)
    val sunlightTop: Color get() = Color(sunlightTopHex)
    val skyTint: Color get() = Color(skyTintHex)

    companion object {
        fun fromId(raw: String?): ArenaTheme =
            entries.firstOrNull { it.id == raw } ?: ROYAL_LISTS
    }
}
