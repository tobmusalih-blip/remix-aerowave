package com.example.data

import androidx.compose.runtime.Immutable

enum class BottomTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    LIBRARY("Library"),
    PREMIUM("Premium"),
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE,
}

enum class SongDisplayMode(val storageKey: String) {
    STANDARD("standard"),
    COMPACT("compact"),
    GRID("grid"),
}

enum class ArtworkType {
    DEFAULT,
    DREAMY_ESCAPE,
    NEON_HEADPHONES,
    CHILL_PALMS,
    FAVORITES_HEART,
    WORKOUT_HIT,
    ROAD_TRIP,
    HAPPY_MOOD,
    ELECTRIC_NIGHT,
    MIDNIGHT_FOCUS,
    SOLAR_PARTY,
}

@Immutable
data class Song(
    val id: String,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val artwork: ArtworkType = ArtworkType.DEFAULT,
)

@Immutable
data class Playlist(
    val id: String,
    val title: String,
    val subtitle: String,
    val artwork: ArtworkType,
    val songIds: List<String>,
    val isCustom: Boolean = false,
)

@Immutable
data class EqPreset(
    val name: String,
    val gains: List<Float>, // 5 bands: -1f..1f
)

@Immutable
data class PremiumPlan(
    val id: String,
    val name: String,
    val monthlyPrice: Double,
    val annualMonthlyPrice: Double,
    val tagline: String,
    val features: List<String>,
    val isPopular: Boolean = false,
)

@Immutable
data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val unread: Boolean,
)
