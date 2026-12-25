package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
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
    val onDeviceSongs: String,
    val lastPlayedTitle: String,
    val noLastPlayedTitle: String,
    val noLastPlayedBody: String,
    val favoritesTitle: String,
    val noFavoriteSongs: String,
    val recentlyAddedTitle: String,
    val browseDeviceAudio: String,
    val audioPermissionTitle: String,
    val audioPermissionBody: String,
    val grantAudioPermission: String,
    val openAppSettings: String,
    val loadingAudio: String,
    val noAudioFilesTitle: String,
    val noAudioFilesBody: String,
    val audioLoadFailed: String,
    val audioLoadErrorBody: String,
    val retry: String,
    val emptyPlaylist: String,

    // Now Playing
    val nowPlaying: String,
    val albumPrefix: String,
    val artistPrefix: String,
    val explorePrefix: String,
    val libraryPrefix: String,
    val playlistPrefix: String,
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
    val createNewPlaylist: String,
    val createNewPlaylistSub: String,
    val noPlaylistsTitle: String,
    val noPlaylistsBody: String,
    val noPlaylistMatches: String,
    val songsWord: String,
    val plCustomSub: String,

    // Explore
    val exploreSubtitle: String,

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
    val audioOutput: String,
    val audioOutputSub: String,
    val audioOutputOn: String,
    val audioOutputOff: String,
    val trackPlaybackFailed: String,
    val lyricsUnavailable: String,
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

    // Settings
    val settingsTitle: String,
    val settingsBack: String,
    val settingsDisplayMode: String,
    val settingsStandard: String,
    val settingsCompact: String,
    val settingsGrid: String,
    val settingsCredits: String,
    val settingsAppVersion: String,
    val settingsRights: String,
    val settingsDeveloper: String,
    val settingsLocalFilesNotice: String,

    // Navigation drawer
    val drawerFree: String,
    val drawerTimer: String,
    val drawerQueue: String,
    val drawerDeveloperSupport: String,
    val drawerChangeLanguage: String,
    val drawerRate: String,
    val drawerPrivacy: String,
    val drawerShare: String,
    val drawerContact: String,
    val drawerActionUnavailable: String,
    val drawerTimerUnavailable: String,
    val drawerPrivacyUnavailable: String,
    val drawerContactUnavailable: String,
    val drawerQueueUnavailable: String,
    val drawerShareText: String,
)

private val EnglishStrings = AppStrings(
    navHome = "Home",
    navExplore = "Explore",
    navLibrary = "Library",
    navPremium = "Premium",
    navEqualizer = "Equalizer",
    navSettings = "Settings",
    navSectionTitle = "Navigation",

    memberLabel = "MUVY Premium",
    listenerLabel = "MUVY Listener",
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
    onDeviceSongs = "Music on your device",
    lastPlayedTitle = "Last played",
    noLastPlayedTitle = "Nothing played yet",
    noLastPlayedBody = "Choose a track from your device to get started.",
    favoritesTitle = "Favorites",
    noFavoriteSongs = "No favorite songs yet.",
    recentlyAddedTitle = "Recently Added",
    browseDeviceAudio = "Browse device audio",
    audioPermissionTitle = "Allow audio access",
    audioPermissionBody = "MUVY needs access to audio files on this device.",
    grantAudioPermission = "Grant access",
    openAppSettings = "Settings",
    loadingAudio = "Scanning device audio...",
    noAudioFilesTitle = "No audio files found",
    noAudioFilesBody = "Add audio files to this device and try again.",
    audioLoadFailed = "Couldn't read device audio",
    audioLoadErrorBody = "Check permission and try again.",
    retry = "Retry",
    emptyPlaylist = "This playlist has no available tracks.",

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
    createNewPlaylist = "Create New Playlist",
    createNewPlaylistSub = "Build your own collection",
    noPlaylistsTitle = "No playlists yet",
    noPlaylistsBody = "Create a playlist to collect your favorite tracks.",
    noPlaylistMatches = "No matching playlists found.",
    songsWord = "Songs",

    plCustomSub = "Created by you",

    exploreSubtitle = "Browse audio files stored on this device.",

    premiumTitle = "MUVY Premium",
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
    explorePremiumCta = "Explore MUVY Premium",

    equalizerTitle = "Equalizer",
    bassBoost = "Bass Boost",
    bassBoostSub = "Enhance low-end warmth",
    audioOutput = "Audio output",
    audioOutputSub = "Mute or unmute device audio",
    audioOutputOn = "Audio output on",
    audioOutputOff = "Audio output muted",
    trackPlaybackFailed = "This audio file couldn't be played.",
    lyricsUnavailable = "Lyrics aren't available for this device audio file.",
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
    premiumMemberDesc = "MUVY Premium Member",

    settingsTitle = "Settings",
    settingsBack = "Back",
    settingsDisplayMode = "Song display",
    settingsStandard = "Standard list",
    settingsCompact = "Compact cards",
    settingsGrid = "Large artwork grid",
    settingsCredits = "About MUVY",
    settingsAppVersion = "Version",
    settingsRights = "© 2026 MUVY. All rights reserved.",
    settingsDeveloper = "Developed by the MUVY team",
    settingsLocalFilesNotice = "Audio files stay on your device. MUVY reads local files only after you grant access.",

    drawerFree = "Free",
    drawerTimer = "Timer",
    drawerQueue = "Queue",
    drawerDeveloperSupport = "Support the developer",
    drawerChangeLanguage = "Change language",
    drawerRate = "Rate",
    drawerPrivacy = "Privacy policy",
    drawerShare = "Share",
    drawerContact = "Contact us",
    drawerActionUnavailable = "This action isn't available right now.",
    drawerTimerUnavailable = "No timer app is available on this device.",
    drawerPrivacyUnavailable = "The privacy policy link isn't available yet.",
    drawerContactUnavailable = "Contact details aren't available yet.",
    drawerQueueUnavailable = "Play a song first to open the queue.",
    drawerShareText = "Listen with MUVY — music on your device.",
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
    listenerLabel = "مستمع MUVY",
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
    onDeviceSongs = "الأغاني على جهازك",
    lastPlayedTitle = "آخر ما تم تشغيله",
    noLastPlayedTitle = "لم يتم تشغيل أي أغنية بعد",
    noLastPlayedBody = "اختر أغنية من جهازك للبدء.",
    favoritesTitle = "المفضلة",
    noFavoriteSongs = "لا توجد أغانٍ مفضلة بعد.",
    recentlyAddedTitle = "أحدث الأغاني المضافة",
    browseDeviceAudio = "تصفح ملفات الجهاز",
    audioPermissionTitle = "السماح بالوصول إلى الصوت",
    audioPermissionBody = "يحتاج MUVY إلى إذن لقراءة الملفات الصوتية على هذا الجهاز.",
    grantAudioPermission = "منح الإذن",
    openAppSettings = "الإعدادات",
    loadingAudio = "جارٍ البحث عن الملفات الصوتية...",
    noAudioFilesTitle = "لم يتم العثور على ملفات صوتية",
    noAudioFilesBody = "أضف ملفات صوتية إلى الجهاز ثم حاول مجدداً.",
    audioLoadFailed = "تعذرت قراءة الملفات الصوتية",
    audioLoadErrorBody = "تحقق من الإذن وحاول مجدداً.",
    retry = "إعادة المحاولة",
    emptyPlaylist = "لا توجد أغانٍ متاحة في هذه القائمة.",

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
    createNewPlaylist = "إنشاء قائمة جديدة",
    createNewPlaylistSub = "أنشئ مجموعتك الخاصة",
    noPlaylistsTitle = "لا توجد قوائم بعد",
    noPlaylistsBody = "أنشئ قائمة لتجميع أغانيك المفضلة.",
    noPlaylistMatches = "لم يتم العثور على قوائم مطابقة.",
    songsWord = "أغنية",

    plCustomSub = "من إنشائك",

    exploreSubtitle = "تصفّح الملفات الصوتية المخزنة على هذا الجهاز.",

    premiumTitle = "MUVY بريميوم",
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
    explorePremiumCta = "استكشف MUVY بريميوم",

    equalizerTitle = "المعادل الصوتي",
    bassBoost = "تعزيز الجهير (Bass)",
    bassBoostSub = "تقوية الترددات المنخفضة",
    audioOutput = "إخراج الصوت",
    audioOutputSub = "كتم أو تشغيل صوت ملفات الجهاز",
    audioOutputOn = "تم تشغيل الصوت",
    audioOutputOff = "تم كتم الصوت",
    trackPlaybackFailed = "تعذر تشغيل هذا الملف الصوتي.",
    lyricsUnavailable = "لا تتوفر كلمات لهذا الملف الصوتي.",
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
    premiumMemberDesc = "عضو MUVY بريميوم",

    settingsTitle = "الإعدادات",
    settingsBack = "رجوع",
    settingsDisplayMode = "طريقة عرض الأغاني",
    settingsStandard = "قائمة قياسية",
    settingsCompact = "بطاقات مدمجة",
    settingsGrid = "شبكة بأغلفة كبيرة",
    settingsCredits = "حول MUVY",
    settingsAppVersion = "الإصدار",
    settingsRights = "© 2026 MUVY. جميع الحقوق محفوظة.",
    settingsDeveloper = "تطوير فريق MUVY",
    settingsLocalFilesNotice = "تبقى الملفات الصوتية على جهازك. لا يصل MUVY إلى الملفات المحلية إلا بعد منح الإذن.",

    drawerFree = "مجاني",
    drawerTimer = "المؤقت",
    drawerQueue = "قائمة الانتظار",
    drawerDeveloperSupport = "دعم المطور",
    drawerChangeLanguage = "تغيير اللغة",
    drawerRate = "تقييم",
    drawerPrivacy = "سياسة الخصوصية",
    drawerShare = "مشاركة",
    drawerContact = "تواصل معنا",
    drawerActionUnavailable = "هذا الإجراء غير متاح حالياً.",
    drawerTimerUnavailable = "لا يتوفر تطبيق مؤقت على هذا الجهاز.",
    drawerPrivacyUnavailable = "رابط سياسة الخصوصية غير متاح حالياً.",
    drawerContactUnavailable = "معلومات التواصل غير متاحة حالياً.",
    drawerQueueUnavailable = "شغّل أغنية أولاً لفتح قائمة الانتظار.",
    drawerShareText = "استمع مع MUVY — موسيقى على جهازك.",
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

fun AppStrings.themeTitle(theme: AppAccentTheme): String = when (theme) {
    AppAccentTheme.LAVENDER -> themeLavender
    AppAccentTheme.CYAN -> themeCyan
    AppAccentTheme.EMERALD -> themeEmerald
    AppAccentTheme.CORAL -> themeCoral
    AppAccentTheme.AMBER -> themeAmber
}

fun AppStrings.playlistTitle(playlist: Playlist): String = playlist.title

fun AppStrings.playlistSubtitle(playlist: Playlist): String = when (playlist.id) {
    else -> if (playlist.isCustom) plCustomSub else playlist.subtitle
}

fun AppStrings.planName(planId: String): String = when (planId) {
    "individual" -> planIndividual
    "duo" -> planDuo
    "family" -> planFamily
    else -> planIndividual
}

fun AppStrings.songsCountLabel(count: Int): String = "$count $songsWord"
