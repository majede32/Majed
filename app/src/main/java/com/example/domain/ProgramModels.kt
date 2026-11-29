package com.example.domain

enum class DayPhase(
    val arabicTitle: String,
    val arabicSubtitle: String,
    val defaultWindowLabel: String
) {
    BEFORE_WORK(
        arabicTitle = "قبل العمل",
        arabicSubtitle = "تهيئة القلب والعقل لبداية هادئة",
        defaultWindowLabel = "6:30 – 8:30"
    ),
    DURING_WORK(
        arabicTitle = "أثناء العمل",
        arabicSubtitle = "العبادة من خلال الإتقان وحسن المعاملة",
        defaultWindowLabel = "9:00 – 17:00"
    ),
    AFTER_WORK(
        arabicTitle = "بعد العمل",
        arabicSubtitle = "العودة إلى النفس والأسرة والراحة",
        defaultWindowLabel = "17:00 – 21:00"
    ),
    BEFORE_SLEEP(
        arabicTitle = "قبل النوم",
        arabicSubtitle = "محاسبة هادئة واستعداد ليوم جديد",
        defaultWindowLabel = "5 إلى 10 دقائق"
    )
}

enum class LibraryDestination {
    MORNING_ADHKAR,
    EVENING_ADHKAR,
    WORK_ADHKAR,
    SLEEP_ADHKAR,
    QURAN_HADITH,
    SCHOLARS
}

data class ProgramItem(
    val id: String,
    val phase: DayPhase,
    val title: String,
    val description: String,
    val isCoreFive: Boolean = false,
    val coreTitle: String? = null,
    val restDayTitle: String? = null,
    val restDayDescription: String? = null,
    val scholarNote: String? = null,
    val linkedDestination: LibraryDestination? = null
)

data class ScholarInsight(
    val title: String,
    val guidance: String,
    val practicalStep: String,
    val reference: String
)

data class ScholarGuide(
    val id: String,
    val name: String,
    val roleBadge: String,
    val domainFocus: String,
    val classicWork: String,
    val summary: String,
    val dailyQuestion: String?,
    val insights: List<ScholarInsight>
)

enum class DhikrCategory(val arabicTitle: String) {
    MORNING("أذكار الصباح"),
    WORK("أذكار العمل والرزق"),
    EVENING("أذكار المساء"),
    SLEEP("أذكار النوم")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val text: String,
    val targetCount: Int,
    val source: String,
    val benefit: String
)

enum class WisdomTopic(val arabicLabel: String) {
    ALL("الكل"),
    WORK_EXCELLENCE("الإتقان والأمانة"),
    LAWFUL_PROVISION("الرزق الحلال"),
    CHARACTER_ANGER("ضبط الغضب والرفق"),
    TRUST_PATIENCE("التوكل والصبر"),
    GRATITUDE_FAMILY("الشكر والأسرة")
}

data class AuthenticPause(
    val id: String,
    val isQuran: Boolean,
    val arabicText: String,
    val source: String,
    val practicalReflection: String,
    val scholarLens: String,
    val topic: WisdomTopic
)

data class UserSettings(
    val cityId: String = "tunis",
    val useDeviceLocation: Boolean = false,
    val customLatitude: Double? = null,
    val customLongitude: Double? = null,
    val customLocationName: String? = null,
    val workStartHour: Int = 9,
    val workStartMinute: Int = 0,
    val workEndHour: Int = 17,
    val workEndMinute: Int = 0,
    // Calendar.SUNDAY = 1, ..., Calendar.SATURDAY = 7
    val restDays: Set<Int> = setOf(1, 7),
    val notificationsEnabled: Boolean = false,
    val muteDuringWork: Boolean = false,
    val morningReminderEnabled: Boolean = true,
    val prayerReminderEnabled: Boolean = true,
    val eveningMuhasabahEnabled: Boolean = true
)
