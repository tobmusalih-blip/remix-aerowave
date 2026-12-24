package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object MusicRepository {

    val songs: List<Song> = listOf(
        Song(
            id = "blinding_lights",
            title = "Blinding Lights",
            artist = "The Weeknd",
            album = "After Hours",
            durationSeconds = 200, // 3:20
            category = MusicCategory.POP,
            artwork = ArtworkType.NEON_HEADPHONES,
            baseFrequencyHz = 174.61, // F3
            bpm = 171,
            lyrics = listOf(
                "Midnight skyline shimmering in violet glow",
                "Neon reflections drifting past the avenue",
                "Heartbeats echo through the lavender mist",
                "Racing the horizon where the streetlights bend",
                "Hold the frequency until the morning breaks",
                "Golden silhouettes beneath a velvet sky",
                "Every pulse is spinning back to where we started",
                "Lost inside the rhythm of the glowing city",
            ),
        ),
        Song(
            id = "peaches",
            title = "Peaches",
            artist = "Justin Bieber",
            album = "Justice",
            durationSeconds = 198, // 3:18
            category = MusicCategory.CHILL,
            artwork = ArtworkType.CHILL_PALMS,
            baseFrequencyHz = 196.00, // G3
            bpm = 90,
            lyrics = listOf(
                "Warm breeze rolling off the pastel shore",
                "Palm leaves swaying to a gentle tide",
                "Sunset colors melting into rose and gold",
                "Easy summer minutes floating through the air",
                "Windows down along the quiet coastal drive",
                "Nothing rushing us beneath the open dusk",
                "Sweet soft echoes humming on the stereo",
            ),
        ),
        Song(
            id = "dreamy_escape_track",
            title = "Dreamy Escape",
            artist = "Aurora Vale",
            album = "Pastel Horizons",
            durationSeconds = 224,
            category = MusicCategory.CHILL,
            artwork = ArtworkType.DREAMY_ESCAPE,
            baseFrequencyHz = 220.00, // A3
            bpm = 84,
            lyrics = listOf(
                "Step inside the glowing portal by the sea",
                "Silver ripples mirror every fading star",
                "Weightless clouds drifting softly overhead",
                "Leave the noise behind the violet skyline",
                "Floating on a wave of calm electric blue",
                "Breathing in the silence of a lucid dream",
            ),
        ),
        Song(
            id = "starlight_pulse",
            title = "Starlight Pulse",
            artist = "Luna Rivera",
            album = "Velvet Echoes",
            durationSeconds = 212,
            category = MusicCategory.PARTY,
            artwork = ArtworkType.FAVORITES_HEART,
            baseFrequencyHz = 246.94, // B3
            bpm = 122,
            lyrics = listOf(
                "Diamonds dancing underneath the strobe haze",
                "Hands up reaching for the lilac ceiling",
                "Feel the sub-bass shimmer on the marble floor",
                "Every spark connects us in the midnight rush",
                "Turn the dial higher till the shadows shine",
            ),
        ),
        Song(
            id = "power_surge",
            title = "Power Surge",
            artist = "Kai Mercer",
            album = "Velocity",
            durationSeconds = 186,
            category = MusicCategory.WORKOUT,
            artwork = ArtworkType.WORKOUT_HIT,
            baseFrequencyHz = 164.81, // E3
            bpm = 138,
            lyrics = listOf(
                "Chasing down the sunrise mile after mile",
                "Steady thunder echoing inside my chest",
                "No slowing down when the climb gets steep",
                "Every stride is lighting up the morning track",
                "Push past the limit into clear open sky",
            ),
        ),
        Song(
            id = "coastline_drift",
            title = "Coastline Drift",
            artist = "Sora & Bloom",
            album = "Golden Highway",
            durationSeconds = 235,
            category = MusicCategory.CHILL,
            artwork = ArtworkType.ROAD_TRIP,
            baseFrequencyHz = 185.00, // F#3
            bpm = 96,
            lyrics = listOf(
                "Amber taillights stretching down the canyon road",
                "Ocean mist rising past the winding bridge",
                "Turn the compass west into the tangerine light",
                "Miles of open canvas with the radio loud",
            ),
        ),
        Song(
            id = "sunbeam_pop",
            title = "Sunbeam Pop",
            artist = "Mina Park",
            album = "Bright Side",
            durationSeconds = 179,
            category = MusicCategory.POP,
            artwork = ArtworkType.HAPPY_MOOD,
            baseFrequencyHz = 261.63, // C4
            bpm = 118,
            lyrics = listOf(
                "Color spilling over every sidewalk square",
                "Sneakers skipping lightly to a catchy hook",
                "Laughter echoing between the corner cafes",
                "Bright blue skies turning clouds into confetti",
            ),
        ),
        Song(
            id = "quiet_orbit",
            title = "Quiet Orbit",
            artist = "Elias Ward",
            album = "Deep Study",
            durationSeconds = 268,
            category = MusicCategory.FOCUS,
            artwork = ArtworkType.MIDNIGHT_FOCUS,
            baseFrequencyHz = 146.83, // D3
            bpm = 72,
            lyrics = listOf(
                "Instrumental ambient drift for deep focus",
                "Soft glass arpeggios suspended in calm air",
                "Steady harmonic waves clearing the mind",
                "Gentle tempo keeping every thought aligned",
            ),
        ),
        Song(
            id = "electric_mirage",
            title = "Electric Mirage",
            artist = "Nova Pulse",
            album = "Prism Nights",
            durationSeconds = 205,
            category = MusicCategory.PARTY,
            artwork = ArtworkType.SOLAR_PARTY,
            baseFrequencyHz = 207.65, // G#3
            bpm = 128,
            lyrics = listOf(
                "Laser ribbons weaving through the indigo mist",
                "Crowd moving smoothly like a tidal wave",
                "Echoes bouncing softly off the rooftop glass",
                "Night feels endless underneath the glowing arch",
            ),
        ),
        Song(
            id = "neon_sprint",
            title = "Neon Sprint",
            artist = "Dax Orion",
            album = "Overdrive",
            durationSeconds = 191,
            category = MusicCategory.WORKOUT,
            artwork = ArtworkType.ELECTRIC_NIGHT,
            baseFrequencyHz = 233.08, // A#3
            bpm = 144,
            lyrics = listOf(
                "Lock into the tempo and ignite the spark",
                "Fast lane motion with a fearless stride",
                "Rhythm surging stronger through every round",
                "Keep the fire steady till the final bell",
            ),
        ),
    )

    val heroPicks: List<HeroPick> = listOf(
        HeroPick(
            id = "pick_dreamy",
            eyebrow = "Today's Pick",
            title = "Dreamy Escape",
            subtitle = "Chill Vibes · 50 Songs",
            artwork = ArtworkType.DREAMY_ESCAPE,
            targetPlaylistId = "chill_vibes",
        ),
        HeroPick(
            id = "pick_synth",
            eyebrow = "Featured Mix",
            title = "Neon Horizons",
            subtitle = "Pop Waves · 38 Songs",
            artwork = ArtworkType.NEON_HEADPHONES,
            targetPlaylistId = "favorites",
        ),
        HeroPick(
            id = "pick_sunset",
            eyebrow = "Evening Glow",
            title = "Twilight Palms",
            subtitle = "Sunset Chill · 42 Songs",
            artwork = ArtworkType.CHILL_PALMS,
            targetPlaylistId = "road_trip",
        ),
    )

    val defaultPlaylists: List<Playlist> = listOf(
        Playlist(
            id = "favorites",
            title = "Favorites",
            subtitle = "Your most loved tracks",
            baseSongCount = 128,
            artwork = ArtworkType.FAVORITES_HEART,
            songIds = listOf("blinding_lights", "starlight_pulse", "dreamy_escape_track", "peaches"),
        ),
        Playlist(
            id = "workout_hits",
            title = "Workout Hits",
            subtitle = "High-energy cardio beats",
            baseSongCount = 56,
            artwork = ArtworkType.WORKOUT_HIT,
            songIds = listOf("power_surge", "neon_sprint", "electric_mirage", "blinding_lights"),
        ),
        Playlist(
            id = "chill_vibes",
            title = "Chill Vibes",
            subtitle = "Soft synth & twilight calm",
            baseSongCount = 80,
            artwork = ArtworkType.CHILL_PALMS,
            songIds = listOf("dreamy_escape_track", "peaches", "coastline_drift", "quiet_orbit"),
        ),
        Playlist(
            id = "road_trip",
            title = "Road Trip",
            subtitle = "Open highway anthems",
            baseSongCount = 42,
            artwork = ArtworkType.ROAD_TRIP,
            songIds = listOf("coastline_drift", "peaches", "sunbeam_pop", "blinding_lights"),
        ),
        Playlist(
            id = "happy_mood",
            title = "Happy Mood",
            subtitle = "Feel-good sunny pop",
            baseSongCount = 75,
            artwork = ArtworkType.HAPPY_MOOD,
            songIds = listOf("sunbeam_pop", "starlight_pulse", "peaches", "electric_mirage"),
        ),
    )

    val albums: List<AlbumInfo> = listOf(
        AlbumInfo("alb_after_hours", "After Hours", "The Weeknd", "2020", 14, ArtworkType.NEON_HEADPHONES, "blinding_lights"),
        AlbumInfo("alb_justice", "Justice", "Justin Bieber", "2021", 16, ArtworkType.CHILL_PALMS, "peaches"),
        AlbumInfo("alb_pastel", "Pastel Horizons", "Aurora Vale", "2025", 10, ArtworkType.DREAMY_ESCAPE, "dreamy_escape_track"),
        AlbumInfo("alb_velvet", "Velvet Echoes", "Luna Rivera", "2025", 12, ArtworkType.FAVORITES_HEART, "starlight_pulse"),
        AlbumInfo("alb_golden", "Golden Highway", "Sora & Bloom", "2024", 9, ArtworkType.ROAD_TRIP, "coastline_drift"),
        AlbumInfo("alb_bright", "Bright Side", "Mina Park", "2026", 11, ArtworkType.HAPPY_MOOD, "sunbeam_pop"),
    )

    val artists: List<ArtistInfo> = listOf(
        ArtistInfo("art_weeknd", "The Weeknd", "108.4M monthly listeners", "Synth Pop · R&B", ArtworkType.NEON_HEADPHONES, "blinding_lights"),
        ArtistInfo("art_bieber", "Justin Bieber", "76.2M monthly listeners", "Pop · Chill R&B", ArtworkType.CHILL_PALMS, "peaches"),
        ArtistInfo("art_aurora", "Aurora Vale", "18.5M monthly listeners", "Dream Pop · Ambient", ArtworkType.DREAMY_ESCAPE, "dreamy_escape_track"),
        ArtistInfo("art_luna", "Luna Rivera", "12.9M monthly listeners", "Dance · Electronic", ArtworkType.FAVORITES_HEART, "starlight_pulse"),
        ArtistInfo("art_kai", "Kai Mercer", "8.4M monthly listeners", "Workout · Electro", ArtworkType.WORKOUT_HIT, "power_surge"),
        ArtistInfo("art_mina", "Mina Park", "15.1M monthly listeners", "Indie Pop", ArtworkType.HAPPY_MOOD, "sunbeam_pop"),
    )

    val exploreMoods: List<ExploreMoodCard> = listOf(
        ExploreMoodCard("mood_dream", "Dream Pop", "Ethos & shimmering vocals", MusicCategory.POP, ArtworkType.DREAMY_ESCAPE),
        ExploreMoodCard("mood_chill", "Twilight Chill", "Smooth sunset electronics", MusicCategory.CHILL, ArtworkType.CHILL_PALMS),
        ExploreMoodCard("mood_workout", "Sweat & Sprint", "130+ BPM adrenaline", MusicCategory.WORKOUT, ArtworkType.WORKOUT_HIT),
        ExploreMoodCard("mood_party", "Neon Club", "After-hours dance floor", MusicCategory.PARTY, ArtworkType.SOLAR_PARTY),
        ExploreMoodCard("mood_focus", "Deep Focus", "Minimal ambient textures", MusicCategory.FOCUS, ArtworkType.MIDNIGHT_FOCUS),
        ExploreMoodCard("mood_road", "Coastal Drive", "Breezy golden-hour cuts", MusicCategory.CHILL, ArtworkType.ROAD_TRIP),
    )

    val eqPresets: List<EqPreset> = listOf(
        EqPreset("Dreamy", listOf(0.25f, 0.1f, -0.05f, 0.3f, 0.45f)),
        EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f)),
        EqPreset("Bass Boost", listOf(0.75f, 0.45f, 0.0f, -0.1f, 0.1f)),
        EqPreset("Vocal", listOf(-0.2f, 0.1f, 0.55f, 0.4f, 0.1f)),
        EqPreset("Electronic", listOf(0.55f, 0.2f, -0.15f, 0.35f, 0.6f)),
    )

    val eqBandLabels: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6k", "14k")

    val premiumPlans: List<PremiumPlan> = listOf(
        PremiumPlan(
            id = "individual",
            name = "Individual",
            monthlyPrice = 9.99,
            annualMonthlyPrice = 7.49,
            tagline = "1 account · Pure lossless sound",
            features = listOf(
                "Ad-free spatial & lossless audio",
                "Offline downloads anywhere",
                "Unlimited skips & custom EQ",
            ),
            isPopular = true,
        ),
        PremiumPlan(
            id = "duo",
            name = "Duo",
            monthlyPrice = 12.99,
            annualMonthlyPrice = 9.99,
            tagline = "2 accounts · Shared taste blends",
            features = listOf(
                "2 separate Premium profiles",
                "Duo Blend auto-updated weekly",
                "Full offline & ad-free access",
            ),
        ),
        PremiumPlan(
            id = "family",
            name = "Family",
            monthlyPrice = 16.99,
            annualMonthlyPrice = 12.99,
            tagline = "Up to 6 accounts · Parental filter",
            features = listOf(
                "6 individual accounts & libraries",
                "Family Mix curated playlists",
                "Explicit content toggle per profile",
            ),
        ),
    )

    val defaultNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "n1",
            title = "New Release · Aurora Vale",
            body = "\"Dreamy Escape\" is now featured in Today's Pick.",
            timeAgo = "12m ago",
            unread = true,
        ),
        AppNotification(
            id = "n2",
            title = "Chill Vibes updated",
            body = "4 fresh twilight synth tracks were added to your mix.",
            timeAgo = "2h ago",
            unread = true,
        ),
        AppNotification(
            id = "n3",
            title = "Your Weekly Pulse is ready",
            body = "You streamed 14.5 hours of Pop & Chill this week.",
            timeAgo = "Yesterday",
            unread = false,
        ),
    )

    // Lightweight local persistence for user-created playlists, favorites, and selected plan
    private const val PREFS_NAME = "aerowave_prefs"
    private const val KEY_CUSTOM_PLAYLISTS = "custom_playlists"
    private const val KEY_FAVORITES = "favorite_song_ids"
    private const val KEY_ACTIVE_PLAN = "active_plan_id"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ACCENT_THEME_ID = "accent_theme_id"
    private const val KEY_LANGUAGE = "app_language"

    fun loadLanguage(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, "en") ?: "en"

    fun saveLanguage(context: Context, code: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, code)
            .apply()
    }

    fun loadThemeMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_MODE, "light") ?: "light"

    fun saveThemeMode(context: Context, modeKey: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, modeKey)
            .apply()
    }

    fun loadAccentThemeId(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACCENT_THEME_ID, "lavender") ?: "lavender"

    fun saveAccentThemeId(context: Context, themeId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACCENT_THEME_ID, themeId)
            .apply()
    }

    fun loadFavoriteIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getStringSet(KEY_FAVORITES, null)
        return stored ?: setOf("blinding_lights", "dreamy_escape_track")
    }

    fun saveFavoriteIds(context: Context, ids: Set<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_FAVORITES, ids)
            .apply()
    }

    fun loadActivePlanId(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVE_PLAN, null)

    fun saveActivePlanId(context: Context, planId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACTIVE_PLAN, planId)
            .apply()
    }

    fun loadCustomPlaylists(context: Context): List<Playlist> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_PLAYLISTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val songsArr = obj.optJSONArray("songIds") ?: JSONArray()
                    val songIds = buildList {
                        for (j in 0 until songsArr.length()) {
                            add(songsArr.getString(j))
                        }
                    }
                    val artName = obj.optString("artwork", ArtworkType.DREAMY_ESCAPE.name)
                    val artwork = runCatching { ArtworkType.valueOf(artName) }
                        .getOrDefault(ArtworkType.DREAMY_ESCAPE)
                    add(
                        Playlist(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            subtitle = obj.optString("subtitle", "Custom collection"),
                            baseSongCount = 0,
                            artwork = artwork,
                            songIds = songIds,
                            isCustom = true,
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomPlaylists(context: Context, playlists: List<Playlist>) {
        val arr = JSONArray()
        playlists.filter { it.isCustom }.forEach { pl ->
            val obj = JSONObject()
                .put("id", pl.id)
                .put("title", pl.title)
                .put("subtitle", pl.subtitle)
                .put("artwork", pl.artwork.name)
                .put("songIds", JSONArray(pl.songIds))
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_PLAYLISTS, arr.toString())
            .apply()
    }
}
