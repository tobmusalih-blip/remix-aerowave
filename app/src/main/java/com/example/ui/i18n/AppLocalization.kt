package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.LibraryFilter
import com.example.data.MusicCategory
import com.example.data.Playlist
import com.example.ui.theme.AppAccentTheme

/**
 * Extensible locale definition. Add future locales (e.g., FR, ES) here
 * and supply an [AppStrings] instance in [stringsForLanguage].
 */
enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean,
) {
    EN(code = "en", nativeLabel = "English", isRtl = false),
    AR(code = "ar", nativeLabel = "العربية", isRtl = true),
}

@Immutable
data class AppStrings(
    // Navigation
    val navHome: String,
    val navExplore: String,
    val navLibrary: String,
    val navPremium: String,
    val navEqualizer: String,
    val navSettings: String,
    val navSectionTitle: String,

    // Drawer Controls
    val memberLabel: String,
    val listenerLabel: String,
    val appearanceTitle: String,
    val modeLight: String,
    val modeDark: String,
    val languageTitle: String,
    val themesTitle: String,

    // Themes
    val themeLavender: String,
    val themeCyan: String,
    val themeEmerald: String,
    val themeCoral: String,
    val themeAmber: String,

    // Home
    val goodMorning: String,
    val searchPlaceholder: String,
    val todaysPick: String,
    val featuredMix: String,
    val eveningGlow: String,
    val dreamyEscape: String,
    val neonHorizons: String,
    val twilightPalms: String,
    val dreamyEscapeSub: String,
    val neonHorizonsSub: String,
    val twilightPalmsSub: String,
    val categories: String,
    val seeAll: String,
    val clearFilter: String,
    val recentlyPlayed: String,
    val searchResults: String,
    val noMatchesTitle: String,
    val noMatchesBody: String,

    // Categories
    val catPop: String,
    val catChill: String,
    val catWorkout: String,
    val catParty: String,
    val catFocus: String,

    // Now Playing
    val nowPlaying: String,
    val playlistPrefix: String,
    val albumPrefix: String,
    val artistPrefix: String,
    val explorePrefix: String,
    val libraryPrefix: String,
    val queueTab: String,
    val lyricsTab: String,
    val upNextQueue: String,
    val addToPlaylist: String,
    val viewLyrics: String,
    val playPlaylist: String,
    val addCurrentSong: String,
    val deletePlaylist: String,
    val playAll: String,

    // Library
    val myLibrary: String,
    val filterLibraryHint: String,
    val tabPlaylists: String,
    val tabSongs: String,
    val tabAlbums: String,
    val tabArtists: String,
    val createNewPlaylist: String,
    val createNewPlaylistSub: String,
    val songsWord: String,

    // Default Playlists
    val plFavorites: String,
    val plFavoritesSub: String,
    val plWorkoutHits: String,
    val plWorkoutHitsSub: String,
    val plChillVibes: String,
    val plChillVibesSub: String,
    val plRoadTrip: String,
    val plRoadTripSub: String,
    val plHappyMood: String,
    val plHappyMoodSub: String,
    val plCustomSub: String,

    // Explore
    val exploreSubtitle: String,
    val trendingNow: String,
    val browseMoods: String,
    val topCharts: String,

    // Premium
    val premiumTitle: String,
    val premiumSubtitle: String,
    val perkLossless: String,
    val perkOffline: String,
    val perkProEq: String,
    val billingMonthly: String,
    val billingAnnual: String,
    val badgeActive: String,
    val badgePopular: String,
    val planIndividual: String,
    val planDuo: String,
    val planFamily: String,
    val perMonth: String,
    val startTrialCta: String,
    val planActiveSuffix: String,
    val explorePremiumCta: String,

    // Equalizer & Modals
    val equalizerTitle: String,
    val bassBoost: String,
    val bassBoostSub: String,
    val ambientSynth: String,
    val ambientSynthSub: String,
    val newPlaylistDialogTitle: String,
    val newPlaylistDialogSub: String,
    val playlistNameHint: String,
    val coverVibe: String,
    val createBtn: String,
    val cancelBtn: String,
    val notificationsTitle: String,
    val playlistsStat: String,
    val favoritesStat: String,
    val presetPrefix: String,
    val freeListenerDesc: String,
    val premiumMemberDesc: String,
)

private val EnglishStrings = AppStrings(
    navHome = "Home",
    navExplore = "Explore",
    navLibrary = "Library",
    navPremium = "Premium",
    navEqualizer = "Equalizer",
    navSettings = "Settings",
    navSectionTitle = "Navigation",

    memberLabel = "AeroWave Premium",
    listenerLabel = "AeroWave Listener",
    appearanceTitle = "Appearance",
    modeLight = "Light",
    modeDark = "Dark",
    languageTitle = "Language",
    themesTitle = "Themes",

    themeLavender = "Lavender Glass",
    themeCyan = "Aurora Cyan",
    themeEmerald = "Emerald Pulse",
    themeCoral = "Sunset Coral",
    themeAmber = "Royal Amber",

    goodMorning = "Good Morning",
    searchPlaceholder = "Search songs, artists...",
    todaysPick = "Today's Pick",
    featuredMix = "Featured Mix",
    eveningGlow = "Evening Glow",
    dreamyEscape = "Dreamy Escape",
    neonHorizons = "Neon Horizons",
    twilightPalms = "Twilight Palms",
    dreamyEscapeSub = "Chill Vibes · 50 Songs",
    neonHorizonsSub = "Pop Waves · 38 Songs",
    twilightPalmsSub = "Sunset Chill · 42 Songs",
    categories = "Categories",
    seeAll = "See All",
    clearFilter = "Clear",
    recentlyPlayed = "Recently Played",
    searchResults = "Search Results",
    noMatchesTitle = "No matching tracks found",
    noMatchesBody = "Try clearing your search or picking another mood.",

    catPop = "Pop",
    catChill = "Chill",
    catWorkout = "Workout",
    catParty = "Party",
    catFocus = "Focus",

    nowPlaying = "Now Playing",
    playlistPrefix = "Playlist",
    albumPrefix = "Album",
    artistPrefix = "Artist",
    explorePrefix = "Explore",
    libraryPrefix = "Library",
    queueTab = "Up Next Queue",
    lyricsTab = "Lyrics",
    upNextQueue = "Up Next Queue",
    addToPlaylist = "Add to Playlist",
    viewLyrics = "View Lyrics",
    playPlaylist = "Play Playlist",
    addCurrentSong = "Add Current Song",
    deletePlaylist = "Delete Playlist",
    playAll = "Play All",

    myLibrary = "My Library",
    filterLibraryHint = "Filter your library...",
    tabPlaylists = "Playlists",
    tabSongs = "Songs",
    tabAlbums = "Albums",
    tabArtists = "Artists",
    createNewPlaylist = "Create New Playlist",
    createNewPlaylistSub = "Build your own collection",
    songsWord = "Songs",

    plFavorites = "Favorites",
    plFavoritesSub = "Your most loved tracks",
    plWorkoutHits = "Workout Hits",
    plWorkoutHitsSub = "High-energy cardio beats",
    plChillVibes = "Chill Vibes",
    plChillVibesSub = "Soft synth & twilight calm",
    plRoadTrip = "Road Trip",
    plRoadTripSub = "Open highway anthems",
    plHappyMood = "Happy Mood",
    plHappyMoodSub = "Feel-good sunny pop",
    plCustomSub = "Created by Hitesh",

    exploreSubtitle = "Discover moods, trends & fresh drops",
    trendingNow = "Trending Now",
    browseMoods = "Browse Moods",
    topCharts = "Top Charts",

    premiumTitle = "AeroWave Premium",
    premiumSubtitle = "Lossless audio, zero ads & dreamy offline vibes",
    perkLossless = "Lossless",
    perkOffline = "Offline",
    perkProEq = "Pro EQ",
    billingMonthly = "Monthly",
    billingAnnual = "Annual · Save 25%",
    badgeActive = "Active",
    badgePopular = "Popular",
    planIndividual = "Individual",
    planDuo = "Duo",
    planFamily = "Family",
    perMonth = "/mo",
    startTrialCta = "Start 1-Month Free Trial",
    planActiveSuffix = "Plan Active",
    explorePremiumCta = "Explore AeroWave Premium",

    equalizerTitle = "Equalizer",
    bassBoost = "Bass Boost",
    bassBoostSub = "Enhance low-end warmth",
    ambientSynth = "Ambient Synth Audio",
    ambientSynthSub = "Play live chord synth on Play",
    newPlaylistDialogTitle = "New Playlist",
    newPlaylistDialogSub = "Give your collection a name and vibe cover.",
    playlistNameHint = "Playlist name",
    coverVibe = "Cover Vibe",
    createBtn = "Create",
    cancelBtn = "Cancel",
    notificationsTitle = "Notifications",
    playlistsStat = "Playlists",
    favoritesStat = "Favorites",
    presetPrefix = "Preset",
    freeListenerDesc = "Free Listener · Upgrade anytime",
    premiumMemberDesc = "AeroWave Premium Member",
)

private val ArabicStrings = AppStrings(
    navHome = "الرئيسية",
    navExplore = "استكشاف",
    navLibrary = "المكتبة",
    navPremium = "بريميوم",
    navEqualizer = "المعادل الصوتي",
    navSettings = "الإعدادات",
    navSectionTitle = "التنقل",

    memberLabel = "عضو بريميوم",
    listenerLabel = "مستمع AeroWave",
    appearanceTitle = "المظهر",
    modeLight = "فاتح",
    modeDark = "داكن",
    languageTitle = "اللغة",
    themesTitle = "الثيمات",

    themeLavender = "زجاج لافندر",
    themeCyan = "أورورا سماوي",
    themeEmerald = "نبض زمردي",
    themeCoral = "مرجان الغروب",
    themeAmber = "عنبر ملكي",

    goodMorning = "صباح الخير",
    searchPlaceholder = "ابحث عن أغنية أو فنان...",
    todaysPick = "اختيار اليوم",
    featuredMix = "تشكيلة مميزة",
    eveningGlow = "وهج المساء",
    dreamyEscape = "هروب حالم",
    neonHorizons = "آفاق نيون",
    twilightPalms = "نخيل الغسق",
    dreamyEscapeSub = "أجواء هادئة · 50 أغنية",
    neonHorizonsSub = "موجات بوب · 38 أغنية",
    twilightPalmsSub = "هدوء الغروب · 42 أغنية",
    categories = "التصنيفات",
    seeAll = "عرض الكل",
    clearFilter = "مسح",
    recentlyPlayed = "المستمع إليها مؤخراً",
    searchResults = "نتائج البحث",
    noMatchesTitle = "لم يتم العثور على أغاني مطابقة",
    noMatchesBody = "جرّب مسح البحث أو اختيار مزاج آخر.",

    catPop = "بوب",
    catChill = "هادئ",
    catWorkout = "تمرين",
    catParty = "حفلة",
    catFocus = "تركيز",

    nowPlaying = "قيد التشغيل",
    playlistPrefix = "قائمة",
    albumPrefix = "ألبوم",
    artistPrefix = "فنان",
    explorePrefix = "استكشاف",
    libraryPrefix = "المكتبة",
    queueTab = "قائمة الانتظار",
    lyricsTab = "الكلمات",
    upNextQueue = "التشغيل التالي",
    addToPlaylist = "إضافة إلى قائمة",
    viewLyrics = "عرض الكلمات",
    playPlaylist = "تشغيل القائمة",
    addCurrentSong = "إضافة الأغنية الحالية",
    deletePlaylist = "حذف القائمة",
    playAll = "تشغيل الكل",

    myLibrary = "مكتبتي",
    filterLibraryHint = "تصفية مكتبتك...",
    tabPlaylists = "القوائم",
    tabSongs = "الأغاني",
    tabAlbums = "الألبومات",
    tabArtists = "الفنانون",
    createNewPlaylist = "إنشاء قائمة جديدة",
    createNewPlaylistSub = "أنشئ مجموعتك الخاصة",
    songsWord = "أغنية",

    plFavorites = "المفضلة",
    plFavoritesSub = "الأغاني الأقرب لقلبك",
    plWorkoutHits = "حماس التمرين",
    plWorkoutHitsSub = "إيقاعات طاقة عالية",
    plChillVibes = "أجواء هادئة",
    plChillVibesSub = "موسيقى هادئة ومسائية",
    plRoadTrip = "رحلة طريق",
    plRoadTripSub = "أغاني الطريق المفتوح",
    plHappyMood = "مزاج سعيد",
    plHappyMoodSub = "بوب مشرق ومبهج",
    plCustomSub = "من إنشاء Hitesh",

    exploreSubtitle = "اكتشف الأجواء والترندات والإصدارات الجديدة",
    trendingNow = "الأكثر تداولاً",
    browseMoods = "تصفح الأجواء",
    topCharts = "أفضل الأغاني",

    premiumTitle = "AeroWave بريميوم",
    premiumSubtitle = "صوت نقي بدون إعلانات واستماع بدون إنترنت",
    perkLossless = "صوت نقي",
    perkOffline = "أوفلاين",
    perkProEq = "معادل متقدم",
    billingMonthly = "شهري",
    billingAnnual = "سنوي · وفّر 25%",
    badgeActive = "مفعّل",
    badgePopular = "الأكثر طلباً",
    planIndividual = "فردي",
    planDuo = "ثنائي",
    planFamily = "عائلي",
    perMonth = "/شهر",
    startTrialCta = "ابدأ تجربة مجانية لمدة شهر",
    planActiveSuffix = "مفعّلة الآن",
    explorePremiumCta = "استكشف AeroWave بريميوم",

    equalizerTitle = "المعادل الصوتي",
    bassBoost = "تعزيز الجهير (Bass)",
    bassBoostSub = "تقوية الترددات المنخفضة",
    ambientSynth = "صوت سينث محيطي",
    ambientSynthSub = "تشغيل نغمات هادئة عند الضغط على تشغيل",
    newPlaylistDialogTitle = "قائمة جديدة",
    newPlaylistDialogSub = "اختر اسماً وغلافاً مناسباً لقائمتك.",
    playlistNameHint = "اسم القائمة",
    coverVibe = "غلاف القائمة",
    createBtn = "إنشاء",
    cancelBtn = "إلغاء",
    notificationsTitle = "الإشعارات",
    playlistsStat = "القوائم",
    favoritesStat = "المفضلة",
    presetPrefix = "الوضع",
    freeListenerDesc = "باقة مجانية · يمكنك الترقية بأي وقت",
    premiumMemberDesc = "عضو AeroWave بريميوم",
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.AR -> ArabicStrings
}

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

object AeroStrings {
    val current: AppStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalAppStrings.current

    val language: AppLanguage
        @Composable
        @ReadOnlyComposable
        get() = LocalAppLanguage.current
}

fun AppStrings.categoryLabel(category: MusicCategory): String = when (category) {
    MusicCategory.POP -> catPop
    MusicCategory.CHILL -> catChill
    MusicCategory.WORKOUT -> catWorkout
    MusicCategory.PARTY -> catParty
    MusicCategory.FOCUS -> catFocus
}

fun AppStrings.libraryFilterLabel(filter: LibraryFilter): String = when (filter) {
    LibraryFilter.PLAYLISTS -> tabPlaylists
    LibraryFilter.SONGS -> tabSongs
    LibraryFilter.ALBUMS -> tabAlbums
    LibraryFilter.ARTISTS -> tabArtists
}

fun AppStrings.themeTitle(theme: AppAccentTheme): String = when (theme) {
    AppAccentTheme.LAVENDER -> themeLavender
    AppAccentTheme.CYAN -> themeCyan
    AppAccentTheme.EMERALD -> themeEmerald
    AppAccentTheme.CORAL -> themeCoral
    AppAccentTheme.AMBER -> themeAmber
}

fun AppStrings.playlistTitle(playlist: Playlist): String = when (playlist.id) {
    "favorites" -> plFavorites
    "workout_hits" -> plWorkoutHits
    "chill_vibes" -> plChillVibes
    "road_trip" -> plRoadTrip
    "happy_mood" -> plHappyMood
    else -> playlist.title
}

fun AppStrings.playlistSubtitle(playlist: Playlist): String = when (playlist.id) {
    "favorites" -> plFavoritesSub
    "workout_hits" -> plWorkoutHitsSub
    "chill_vibes" -> plChillVibesSub
    "road_trip" -> plRoadTripSub
    "happy_mood" -> plHappyMoodSub
    else -> if (playlist.isCustom) plCustomSub else playlist.subtitle
}

fun AppStrings.heroEyebrow(pickId: String): String = when (pickId) {
    "pick_dreamy" -> todaysPick
    "pick_synth" -> featuredMix
    "pick_sunset" -> eveningGlow
    else -> todaysPick
}

fun AppStrings.heroTitle(pickId: String): String = when (pickId) {
    "pick_dreamy" -> dreamyEscape
    "pick_synth" -> neonHorizons
    "pick_sunset" -> twilightPalms
    else -> dreamyEscape
}

fun AppStrings.heroSubtitle(pickId: String): String = when (pickId) {
    "pick_dreamy" -> dreamyEscapeSub
    "pick_synth" -> neonHorizonsSub
    "pick_sunset" -> twilightPalmsSub
    else -> dreamyEscapeSub
}

fun AppStrings.planName(planId: String): String = when (planId) {
    "individual" -> planIndividual
    "duo" -> planDuo
    "family" -> planFamily
    else -> planIndividual
}

fun AppStrings.songsCountLabel(count: Int): String = "$count $songsWord"
