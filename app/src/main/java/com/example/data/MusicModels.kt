package com.example.data

import androidx.compose.runtime.Immutable

enum class BottomTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    LIBRARY("Library"),
    PREMIUM("Premium"),
}

enum class MusicCategory(val label: String) {
    POP("Pop"),
    CHILL("Chill"),
    WORKOUT("Workout"),
    PARTY("Party"),
    FOCUS("Focus"),
}

enum class LibraryFilter(val label: String) {
    PLAYLISTS("Playlists"),
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE,
}

enum class ArtworkType {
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
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val category: MusicCategory,
    val artwork: ArtworkType,
    val baseFrequencyHz: Double,
    val bpm: Int,
    val lyrics: List<String>,
)

@Immutable
data class Playlist(
    val id: String,
    val title: String,
    val subtitle: String,
    val baseSongCount: Int,
    val artwork: ArtworkType,
    val songIds: List<String>,
    val isCustom: Boolean = false,
)

@Immutable
data class HeroPick(
    val id: String,
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val artwork: ArtworkType,
    val targetPlaylistId: String,
)

@Immutable
data class AlbumInfo(
    val id: String,
    val title: String,
    val artist: String,
    val year: String,
    val trackCount: Int,
    val artwork: ArtworkType,
    val primarySongId: String,
)

@Immutable
data class ArtistInfo(
    val id: String,
    val name: String,
    val monthlyListeners: String,
    val genre: String,
    val artwork: ArtworkType,
    val primarySongId: String,
)

@Immutable
data class EqPreset(
    val name: String,
    val gains: List<Float>, // 5 bands: -1f..1f
)

@Immutable
data class ExploreMoodCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: MusicCategory,
    val artwork: ArtworkType,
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
