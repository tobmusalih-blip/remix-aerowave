package com.example.data

import android.content.Context
import android.content.ContentUris
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object MusicRepository {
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
                "Family Mix curated weekly",
                "Explicit content toggle per profile",
            ),
        ),
    )

    private const val PREFS_NAME = "aerowave_prefs"
    private const val KEY_CUSTOM_PLAYLISTS = "custom_playlists"
    private const val KEY_FAVORITES = "favorite_song_ids"
    private const val KEY_LAST_PLAYED_SONG_ID = "last_played_song_id"
    private const val KEY_ACTIVE_PLAN = "active_plan_id"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ACCENT_THEME_ID = "accent_theme_id"
    private const val KEY_LANGUAGE = "app_language"
    private const val KEY_SONG_DISPLAY_MODE = "song_display_mode"

    suspend fun loadDeviceSongs(context: Context): List<Song> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
        )
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC, ${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val cursor = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder,
        ) ?: throw IOException("MediaStore did not return an audio query cursor.")

        cursor.use { result ->
            val idColumn = result.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = result.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val displayNameColumn = result.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val artistColumn = result.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = result.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = result.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            buildList {
                while (result.moveToNext()) {
                    val mediaId = result.getLong(idColumn)
                    val displayName = result.getString(displayNameColumn).orEmpty()
                    val title = result.getString(titleColumn)
                        ?.takeIf(String::isNotBlank)
                        ?: displayName.substringBeforeLast('.', displayName).ifBlank { "Untitled audio" }
                    val durationSeconds = (result.getLong(durationColumn).coerceAtLeast(0L) / 1000L)
                        .coerceAtMost(Int.MAX_VALUE.toLong())
                        .toInt()

                    add(
                        Song(
                            id = mediaId.toString(),
                            uri = ContentUris.withAppendedId(
                                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                                mediaId,
                            ).toString(),
                            title = title,
                            artist = result.getString(artistColumn)?.takeIf(String::isNotBlank) ?: "Unknown artist",
                            album = result.getString(albumColumn)?.takeIf(String::isNotBlank) ?: "Unknown album",
                            durationSeconds = durationSeconds,
                        ),
                    )
                }
            }
        }
    }

    fun loadLastPlayedSongId(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_PLAYED_SONG_ID, null)

    fun saveLastPlayedSongId(context: Context, songId: String?) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (songId == null) {
            editor.remove(KEY_LAST_PLAYED_SONG_ID)
        } else {
            editor.putString(KEY_LAST_PLAYED_SONG_ID, songId)
        }
        editor.apply()
    }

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

    fun loadSongDisplayMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SONG_DISPLAY_MODE, "standard") ?: "standard"

    fun saveSongDisplayMode(context: Context, modeKey: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SONG_DISPLAY_MODE, modeKey)
            .apply()
    }

    fun loadFavoriteIds(context: Context): Set<String> {
        val stored = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_FAVORITES, null)
        return stored?.toSet() ?: emptySet()
    }

    fun saveFavoriteIds(context: Context, ids: Set<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_FAVORITES, ids.toSet())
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
                    val artName = obj.optString("artwork", ArtworkType.DEFAULT.name)
                    val artwork = runCatching { ArtworkType.valueOf(artName) }
                        .getOrDefault(ArtworkType.DEFAULT)
                    add(
                        Playlist(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            subtitle = obj.optString("subtitle", "Custom playlist"),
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
        playlists.filter { it.isCustom }.forEach { playlist ->
            val obj = JSONObject()
                .put("id", playlist.id)
                .put("title", playlist.title)
                .put("subtitle", playlist.subtitle)
                .put("artwork", playlist.artwork.name)
                .put("songIds", JSONArray(playlist.songIds))
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_PLAYLISTS, arr.toString())
            .apply()
    }
}
